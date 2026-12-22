#!/usr/bin/env python3
"""Finds code that DotKt 0.9.41 compiles without an error but gets wrong at run time.

  find-dotkt-bugs.py [--summary] [<module> ...]     default: every built module of src/ (artifacts/obj/<module>)
Reads the compiler's own input (BIR), in the default MessagePack format or as JSON (-p:DotKtBirFormat=json).
Lines starting with `look` are only suspicious. Written by the `libs` lane; docs/clr-notes-dotkt-bugs.md has the policy.

mixed      `int + long > x`: arithmetic whose left operand is narrower than its result, used directly in a comparison,
           gets the left operand's type (InvalidCastException). Put the wider operand first.
try-loop   A suspend call inside `try` inside a loop runs once; later iterations reuse its first result. Move the
           whole try into a suspend function. A callee marked `?` is inlined and may contain a loop or a try.
loop-jump  In a suspend function, a `for` over a range or array without a suspend call, whose body has return, break,
           continue or throw inside a value (`val x = next() ?: return`, `x!!`): that value is computed once, before
           the loop. So is an inline check with a message, `check(x) { "…" }`. Use while.
elvis      `a ?: b` with a nullable primitive `a` and a `b` of another type: garbage or InvalidProgramException.
           Use `if (a != null) a else b`.
substring  `s.substring(n)` passed directly to a CharSequence parameter, as in s.substring(n).split(' '):
           EntryPointNotFoundException. Put it in a val or use substring(n, s.length).
sam        A function value or reference passed where a fun interface is expected: InvalidCastException, or an error of
           bir2cir when the interface is in another assembly. Pass a lambda that calls it: `{ handler(it) }`.
charsequence-property  an extension property on CharSequence: garbage or AccessViolationException. Use a function.
"""
import json,sys,pathlib,re,struct,zlib,collections
from concurrent.futures import ProcessPoolExecutor
ROOT=pathlib.Path(__file__).resolve().parent.parent
MAGIC=b"DOTKT\0BIR\0MSGPACK+DEFLATE\0"
LOOPERS={'forEach','repeat','map','mapTo','mapNotNull','filter','forEachIndexed','any','all','none','firstOrNull','first','fold','flatMap','onEach','associate','associateWith','consumeEach','sumOf','collect','mapIndexed','firstNotNullOfOrNull','find'}
TRIERS={'runCatching','use','withLock','withPermit','useInstance','useBuffer','consume','consumeEach','synchronized'}
PLAIN={'let','also','apply','run','with','takeIf','takeUnless','buildString','buildList','suspendCoroutine','suspendCancellableCoroutine','require','check','requireNotNull','checkNotNull','ifEmpty','orEmpty','getOrElse','lazy','trace','error'}
hits=set()
def span(o,cur):
    s=o.get('span') or o.get('pos') if isinstance(o,dict) else None
    return (s['f'],s['l']) if isinstance(s,dict) and 'l' in s and 'f' in s else cur
def name(c):
    return str(c.get('callee') or '?').rsplit('.',1)[-1]
def walk(o,cur,loop,tr):
    """loop: innermost loop description or None; tr: a try inside that loop, or None"""
    if isinstance(o,list):
        ids={}
        for i,v in enumerate(o):
            if isinstance(v,dict) and v.get('k')=='label': ids[v['id']]=i
        ends={}
        def gotos(v,acc):
            if isinstance(v,dict):
                if v.get('k') in('goto','brIf'): acc.add(v['id'])
                if v.get('k') in('newSuspendLambda','newClosure','localFun','newSam'): return
                for w in v.values(): gotos(w,acc)
            elif isinstance(v,list):
                for w in v: gotos(w,acc)
        for i,v in enumerate(o):
            acc=set(); gotos(v,acc)
            for g in acc:
                if g in ids and ids[g]<=i: ends[ids[g]]=max(ends.get(ids[g],0),i)
        for i,v in enumerate(o):
            cur=span(v,cur) if isinstance(v,dict) else cur
            inl=any(a<=i<=b for a,b in ends.items())
            walk(v,cur,'loop' if inl else loop,None if inl else tr)
        return
    if not isinstance(o,dict): return
    cur=span(o,cur); k=o.get('k')
    if k in('newSuspendLambda','newClosure','localFun','newSam') or (k is None and 'body' in o and 'params' in o and 'ret' in o):
        for v in o.values(): walk(v,cur,None,None)
        return
    if o.get('suspendCall') and loop and tr:
        n=o.get('method') or o.get('id')
        hits.add((cur[0],cur[1],'direct' if loop=='loop' and tr=='try' else 'inline',f'loop={loop}',f'try={tr}',str(n)))
    if k in('forIn','forArray'):
        for a,v in o.items(): walk(v,cur,'loop' if a=='body' else loop,None if a=='body' else tr)
        return
    if k=='try':
        for a,v in o.items():
            walk(v,cur,loop,('try' if loop else None) if a=='body' else tr)
        return
    if k=='callInline':
        n=name(o)
        l2,t2=loop,tr
        if n in LOOPERS: l2,t2=n,None
        if n in TRIERS and l2: t2=n
        if n not in LOOPERS|TRIERS|PLAIN:
            if loop: t2=t2 or n+'?'        # unknown inline callee: may contain a try
            else: l2,t2=n+'?',None         # or a loop around the lambda
        if n in TRIERS and loop and o.get('suspendCall'): hits.add((cur[0],cur[1],'inline',f'loop={loop}',f'try={n}',n))
        for v in o.values(): walk(v,cur,l2,t2)
        return
    if k=='functionInvoke' and loop and tr and 'suspend": true' in json.dumps(o.get('invokedType')): hits.add((cur[0],cur[1],'inline-param',f'loop={loop}',f'try={tr}','invoke'))
    for v in o.values(): walk(v,cur,loop,tr)

PRIMITIVES={'kotlin.'+n for n in('Int','Long','Short','Byte','Char','Boolean','Float','Double','UInt','ULong','UShort','UByte')}
bad=set(); look=set()
def tname(t): return t.get('name') if isinstance(t,dict) and t.get('t')=='fqn' else ('nullable '+str(tname(t.get('of'))) if isinstance(t,dict) and t.get('t')=='nullable' else None)
def static_type(o):
    """name of an expression's type, 'never' for one that does not return, None if the BIR does not say"""
    if not isinstance(o,dict): return None
    k=o.get('k')
    if k in('throwExpr','returnExpr'): return 'never'
    if k=='nullableValue': return tname(o.get('elem'))
    if k in('nullableWrap','nullableNull'): return 'nullable '+str(tname(o.get('elem')))
    for a in('sty','type'):
        if isinstance(o.get(a),dict): return tname(o[a])
    if k=='valueBlock': return static_type(o.get('result'))
    if k=='primitiveOperation': return tname(o.get('ret'))
    if k=='irOperation' or k in('objEq','unaryOp','nullableHasValue'): return 'kotlin.Boolean'
    if k=='cond':
        a,b=static_type(o.get('then')),static_type(o.get('else'))
        return b if a=='never' else a if b in('never',a) else None
    return None
substring_bindings=set()
def is_substring(o): return isinstance(o,dict) and (o.get('method')=='substring' and len(o.get('args',[]))==2 or o.get('k')=='bindRef' and o.get('id') in substring_bindings)
def is_function(o):
    """a function value, or a reference to a function; a lambda converted to a fun interface is a newSam instead"""
    return isinstance(o,dict) and (o.get('k') in('newDelegate','newClosure','newSuspendLambda') or isinstance(o.get('sty'),dict) and o['sty'].get('t')=='fn')
def is_fun_interface(t):
    """a named type that a function value cannot have otherwise"""
    n=tname(t)
    if n in(None,'nullable None'): return False
    n=n.replace('nullable ','')
    return n=='kotlin.Comparator' or not n.startswith(('kotlin.','System.','java.')) and '$' not in n
substring_bindings=set()
def is_substring(o): return isinstance(o,dict) and (o.get('method')=='substring' and len(o.get('args',[]))==2 or o.get('k')=='bindRef' and o.get('id') in substring_bindings)
def patterns(o,cur):
    if isinstance(o,list):
        for v in o:
            cur=span(v,cur) if isinstance(v,dict) else cur
            patterns(v,cur)
        return
    if not isinstance(o,dict): return
    cur=span(o,cur); k=o.get('k'); at=(str(cur[0]),cur[1])
    for b in o.get('bindings') or []:
        if isinstance(b,dict) and is_substring(b.get('expr')): substring_bindings.add(b.get('id'))
    if k=='irOperation':
        for a in o.get('args',[]):
            if isinstance(a,dict) and a.get('k')=='primitiveOperation' and a.get('op') in('plus','minus','times','div','rem') \
               and a.get('ownerType')!=a.get('ret') and tname(a.get('ownerType')) not in('kotlin.Byte','kotlin.Short','kotlin.Char'):
                bad.add((*at,'mixed',tname(a['ownerType']),a['op'],'->',tname(a['ret'])))
    if k=='cond' and isinstance(o.get('cond'),dict) and o['cond'].get('k')=='nullableHasValue' and isinstance(o.get('then'),dict) and o['then'].get('k')=='nullableValue':
        p,e=static_type(o['then']),static_type(o.get('else'))
        if p in PRIMITIVES and e not in(p,'never','kotlin.Nothing'): (bad if e else look).add((*at,'elvis',p,'?:',str(e)))
    if isinstance(o.get('sig'),list) and isinstance(o.get('args'),list):
        for t,a in zip(o['sig'],o['args']):
            if tname(t) in('kotlin.CharSequence','nullable kotlin.CharSequence') and is_substring(a): bad.add((*at,'substring',str(o.get('method'))))
    if k=='samConvert': bad.add((*at,'sam','converted',str(tname(o.get('type')))))
    if k=='var' and is_function(o.get('init')) and is_fun_interface(o.get('type')): bad.add((*at,'sam','value',str(tname(o['type']))))
    for t,a in zip(o.get('sig') or o.get('argTypes') or [],o.get('args') or []):
        if is_function(a) and is_fun_interface(t): bad.add((*at,'sam',str(o.get('method') or 'constructor'),str(tname(t))))
    for b in o.get('bindings') or []:
        if isinstance(b,dict) and is_function(b.get('expr')) and is_fun_interface(b.get('type')): bad.add((*at,'sam','inlined',str(tname(b['type']))))
        if isinstance(b,dict) and tname(b.get('type'))=='kotlin.CharSequence' and is_substring(b.get('expr')): bad.add((*at,'substring','inlined'))
    for v in o.values(): patterns(v,cur)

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

LAMBDAS={'newClosure','newSuspendLambda','newSam'}
JUMPS={'returnExpr','breakExpr','continueExpr','throwExpr'}
def has(o,test):
    if isinstance(o,dict):
        return bool(test(o)) or o.get('k') not in LAMBDAS and any(has(v,test) for a,v in o.items() if a!='fallback')
    return isinstance(o,list) and any(has(v,test) for v in o)
def loop_jumps(o,cur,suspends):
    if isinstance(o,list):
        for v in o: loop_jumps(v,cur,suspends)
    elif isinstance(o,dict):
        cur=span(o,cur); k=o.get('k'); call=lambda c:c.get('suspendCall'); jump=lambda c:c.get('k') in JUMPS
        if k in LAMBDAS or k is None and 'body' in o and 'params' in o: suspends=has(list(o.values()),call)
        if suspends and not has(o,call):
            if k in('forIn','forArray') and has(o.get('body'),jump): bad.add((*cur,'loop-jump',k))
            elif k in('forIn','forArray') and has(o.get('body'),lambda c:c.get('k')=='callInline'): look.add((*cur,'loop-jump','inlined call in the loop, wrong if it is a check with a message lambda'))
            if k=='callInline' and has(o.get('args'),jump): look.add((*cur,'loop-jump','inlined call, if it loops over a range'))
        for v in o.values(): loop_jumps(v,cur,suspends)

def scan(f):
    f=pathlib.Path(f); hits.clear(); bad.clear(); look.clear(); substring_bindings.clear()
    d=load(f); walk(d,(f.name,0),None,None); patterns(d,(f.name,0)); loop_jumps(d,(f.name,0),False)
    for h in hits: (bad if h[2]=='direct' or not any('?' in x for x in h[3:5]) and 'withLock' not in str(h) else look).add((*h[:2],'try-loop',*h[3:]))
    return f.relative_to(ROOT/'artifacts/obj').parts[0],[('BAD',*h) for h in bad]+[('look',*h) for h in look]

PROPERTY=re.compile(r"\b(?:val|var)\s+(?:<[^>]*>\s*)?\(?CharSequence\??\)?\.")
if __name__=='__main__':
    sys.setrecursionlimit(100000)
    summary='--summary' in sys.argv; mods=[a for a in sys.argv[1:] if a!='--summary']
    mods=mods or sorted(p.name for p in (ROOT/'artifacts/obj').iterdir() if (ROOT/'src'/p.name).is_dir())
    files=[f for m in mods for f in sorted((ROOT/'artifacts/obj'/m).rglob('*.bir.*')) if f.suffix in('.json','.msgpack')]
    if not files: sys.exit('no BIR found: build first')
    found=set(); per={m:collections.Counter() for m in mods}
    with ProcessPoolExecutor() as ex:
        for m,hs in ex.map(scan,files,chunksize=4): found|={(m,*h) for h in hs}
    for m in mods:
        for f in (ROOT/'src'/m).rglob('*.kt'):
            for i,l in enumerate(f.read_text(errors='replace').split('\n'),1):
                if PROPERTY.search(l): found.add((m,'BAD',str(f),i,'charsequence-property'))
    for m,g,f,l,kind,*rest in sorted(found,key=str):
        per[m][kind if g=='BAD' else 'look']+=1
        if not summary: print(g,m,f"{str(f).replace(str(ROOT)+'/','')}:{l}",kind,*rest)
    cols=['mixed','try-loop','loop-jump','elvis','substring','sam','charsequence-property','look']
    print('| Module | '+' | '.join(cols)+' |'); print('|---'*(len(cols)+1)+'|')
    for m in mods: print(f'| {m} | '+' | '.join(str(per[m][c]) for c in cols)+' |')
    print(f'| total ({len(files)} files) | '+' | '.join(str(sum(p[c] for p in per.values())) for c in cols)+' |')
