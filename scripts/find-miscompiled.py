#!/usr/bin/env python3
"""Finds code that DotKt 0.9.41 compiles cleanly but that fails at run time, in the BIR of built modules.
  find-miscompiled.py [<module> ...]     default: every module in artifacts/obj; exits 1 if anything is found
1. mixed-compare: primitive arithmetic whose result is wider than its left operand (Int + Long, Int * Float), used
   directly as an operand of < <= > >= ==: InvalidCastException. Int results (compareTo, Char - Char, Byte + Byte) are fine. Swap the operands or store the result in a val.
2. charsequence-property: an extension property on CharSequence: garbage or AccessViolationException. Use a function.
Reads JSON BIR and the default MessagePack+deflate BIR (needs `msgpack` for speed, else a slow built-in decoder)."""
import json, pathlib, re, struct, sys, zlib
from concurrent.futures import ProcessPoolExecutor
ROOT = pathlib.Path(__file__).resolve().parent.parent
MAGIC = b"DOTKT\0BIR\0MSGPACK+DEFLATE\0"
CMP = {"greater", "greaterOrEqual", "less", "lessOrEqual", "equals", "eqeq", "ieee754equals", "EQEQ", "eq"}

def unpack(b):
    try:
        import msgpack
        return msgpack.unpackb(b, raw=False, strict_map_key=False, max_buffer_size=0)
    except ImportError: pass
    p = 0
    def take(n):
        nonlocal p; p += n; return b[p - n:p]
    def num(f): return struct.unpack(">" + f, take(struct.calcsize(">" + f)))[0]
    def arr(n): return [val() for _ in range(n)]
    def mp(n): return {val(): val() for _ in range(n)}
    def st(n): return take(n).decode("utf-8", "replace")
    T = {0xc0: lambda: None, 0xc2: lambda: False, 0xc3: lambda: True, 0xca: lambda: num("f"), 0xcb: lambda: num("d"),
         0xc4: lambda: take(num("B")), 0xc5: lambda: take(num("H")), 0xc6: lambda: take(num("I")),
         0xcc: lambda: num("B"), 0xcd: lambda: num("H"), 0xce: lambda: num("I"), 0xcf: lambda: num("Q"),
         0xd0: lambda: num("b"), 0xd1: lambda: num("h"), 0xd2: lambda: num("i"), 0xd3: lambda: num("q"),
         0xd9: lambda: st(num("B")), 0xda: lambda: st(num("H")), 0xdb: lambda: st(num("I")),
         0xdc: lambda: arr(num("H")), 0xdd: lambda: arr(num("I")), 0xde: lambda: mp(num("H")), 0xdf: lambda: mp(num("I"))}
    def val():
        t = num("B")
        if t < 0x80: return t
        if t < 0x90: return mp(t & 15)
        if t < 0xa0: return arr(t & 15)
        if t < 0xc0: return st(t & 31)
        if t >= 0xe0: return t - 256
        return T[t]()
    return val()

def load(f):
    b = f.read_bytes()
    if f.suffix == ".json": return json.loads(b)
    if not b.startswith(MAGIC): raise SystemExit(f"{f}: unknown BIR format {b[:32]!r}")
    return unpack(zlib.decompress(b[len(MAGIC) + 4:], -15))

def scan(f):
    f = pathlib.Path(f); hits = set(); ops = 0
    def walk(o, line):
        nonlocal ops
        if isinstance(o, dict):
            s = o.get("span") or o.get("pos")
            if isinstance(s, dict) and "l" in s: line = s["l"]
            if o.get("k") == "irOperation" and o.get("op") in CMP:
                ops += 1
                for a in o.get("args", []):
                    if isinstance(a, dict) and a.get("k") == "primitiveOperation" and a.get("ownerType") != a.get("ret") \
                            and a["ret"].get("name") != "kotlin.Int":
                        hits.add((line, f"{a['ownerType'].get('name')}.{a['op']} -> {a['ret'].get('name')}, in {o['op']}"))
            for v in o.values(): walk(v, line)
        elif isinstance(o, list):
            for v in o:  # statements follow their sourcePoint
                if isinstance(v, dict) and isinstance(v.get("span"), dict): line = v["span"].get("l", line)
                walk(v, line)
    walk(load(f), 0)
    return str(f), ops, sorted(hits)

if __name__ == "__main__":
    sys.setrecursionlimit(100000)
    mods = sys.argv[1:] or sorted(p.name for p in (ROOT / "artifacts/obj").iterdir())
    files = [str(f) for m in mods for f in (ROOT / "artifacts/obj" / m).rglob("*.bir.*") if f.suffix in (".json", ".msgpack")]
    found = total = 0
    with ProcessPoolExecutor() as ex:
        for f, ops, hits in ex.map(scan, files, chunksize=8):
            total += ops
            for line, what in hits:
                found += 1; q = pathlib.Path(f)
                print(f"mixed-compare {q.relative_to(ROOT / 'artifacts/obj').parts[0]}/{q.name.split('.bir.')[0]}:{line}: {what}")
    prop = re.compile(r"\b(?:val|var)\s+(?:<[^>]*>\s*)?\(?CharSequence\??\)?\.")
    for m in mods:
        for f in (ROOT / "src" / m).rglob("*.kt"):
            for i, l in enumerate(f.read_text(errors="replace").split("\n"), 1):
                if prop.search(l): found += 1; print(f"charsequence-property {f.relative_to(ROOT)}:{i}: {l.strip()}")
    print(f"{len(files)} BIR files, {total} comparisons, {found} problems", file=sys.stderr)
    # No comparisons at all means the BIR layout changed and this check no longer sees anything.
    sys.exit(1 if found or (files and not total) else 0)
