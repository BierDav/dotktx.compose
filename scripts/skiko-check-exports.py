#!/usr/bin/env python3
"""skiko-check-exports.py <libskiko-….exports.txt>: every P/Invoke entry point of src/Skiko must be exported by libskiko."""
import pathlib, re, sys
root = pathlib.Path(__file__).resolve().parent.parent / "src/Skiko/clrMain"
entry = {m for f in root.rglob("*.kt") for m in re.findall(r'EntryPoint = "([^"]+)"', f.read_text())}
exports = {l.split()[-1] for l in open(sys.argv[1]) if l.strip()}
exports |= {e[1:] for e in exports if e.startswith("_")}
missing = sorted(entry - exports)
print(f"{len(entry)} entry points, {len(missing)} missing", *missing, sep="\n")
sys.exit(1 if missing or len(entry) < 900 else 0)
