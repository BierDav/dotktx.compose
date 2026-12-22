#!/usr/bin/env python3
"""Generate src/Skiko from JetBrains/skiko sources .

Usage: scripts/skiko-gen.py <skiko checkout>/skiko [<out dir, default src/Skiko>]

The checkout must be the commit libskiko was built from (scripts/skiko-ref.txt), or calls pass wrong arguments.

What it does, mechanically:
  * src/commonMain and skiko-ganesh/src/commonMain (GPU) -> src/Skiko/commonMain/kotlin (common sources).  Every
        @ExternalSymbolName("sym") [private|internal] external fun f(...): R
    becomes `internal expect fun <f'>(...): R` (f' = <FileStem>_<f> for private functions so names stay unique
    across files), and a generated `clrMain/.../<FileStem>.externals.clr.kt` gets the matching
        @DllImportAttribute("skiko", EntryPoint = "sym", ...) private external fun sym(...): R'
        internal actual fun f'(...): R = sym(...)
    DotKt P/Invoke does not marshal Boolean, so Boolean slots are passed as Byte (C `bool` / KBoolean is 1 byte).
  * nativeJsMain/**.kt -> src/Skiko/clrMain/kotlin (platform sources), externals rewritten to DllImport in place.
Hand-written CLR actuals live next to the generated files under clrMain as *.clr.kt (never generated).
"""
import os
import re
import shutil
import sys

SRC = sys.argv[1]
COMMON = ['src/commonMain/kotlin', 'skiko-ganesh/src/commonMain/kotlin', 'skiko-platform/src/commonMain/kotlin']
# From skiko-platform (windows, frame loop) only what compose ui's skikoMain uses.
PLATFORM_FILES = {'org/jetbrains/skiko/SystemTheme.kt', 'org/jetbrains/skiko/SkikoRenderDelegate.kt'}
OUT = sys.argv[2] if len(sys.argv) > 2 else os.path.join(os.path.dirname(__file__), '..', 'src', 'Skiko')

EXT_RE = re.compile(
    r'@ExternalSymbolName\("(?P<sym>[^"]+)"\)[^\S\n]*(?://[^\n]*)?\n'
    # comments and annotations between the symbol name and the function; both are dropped
    r'(?:[ \t]*(?://[^\n]*|@\w+(?:\([^)\n]*\))?[ \t]*(?://[^\n]*)?)?\n)*'
    r'(?P<indent>[ \t]*)(?P<mods>(?:(?:private|internal|public|actual)\s+)*)external\s+fun\s+(?P<name>\w+)\s*'
    r'\((?P<params>[^)]*)\)(?:[ \t]*:\s*(?P<ret>[\w.?]+))?')

DLL = ('@DllImportAttribute("skiko", EntryPoint = "{sym}", '
       'CallingConvention = CallingConvention.Cdecl, ExactSpelling = true)')
PINVOKE_IMPORTS = [
    'import System.Runtime.InteropServices.CallingConvention',
    'import System.Runtime.InteropServices.DllImportAttribute',
]


def parse_params(params):
    params = re.sub(r'/\*.*?\*/', '', params, flags=re.S)
    params = re.sub(r'//[^\n]*', '', params)
    out = []
    for p in params.split(','):
        p = p.strip()
        if not p:
            continue
        n, t = p.split(':', 1)
        out.append((n.strip(), t.strip()))
    return out


# Calls after which an object may own other pixels: what the generated function tells PixelMemory.clr.kt about it.
PIXEL_HOOKS = {
    'org_jetbrains_skia_Bitmap__1n' + f: 'onBitmapChanged(ptr)'
    for f in ('Reset', 'SetImageInfo', 'AllocPixelsFlags', 'AllocPixelsRowBytes', 'InstallPixels', 'AllocPixels',
              'SetPixelRef')
} | {
    'org_jetbrains_skia_Bitmap__1nMakeClone': 'onBitmapChanged(result, source = ptr)',
    'org_jetbrains_skia_Bitmap__1nExtractSubset': 'onBitmapChanged(dstPtr, source = ptr)',
    'org_jetbrains_skia_Bitmap__1nExtractAlpha': 'onBitmapChanged(dstPtr)',
    'org_jetbrains_skia_Bitmap__1nSwap': 'onBitmapsSwapped(ptr, otherPtr)',
    'org_jetbrains_skia_Image__1nMakeRaster': 'onImageCreated(result)',
    'org_jetbrains_skia_Image__1nMakeRasterData': 'onImageCreated(result)',
    'org_jetbrains_skia_Image__1nMakeFromBitmap': 'onImageCreated(result, source = bitmapPtr)',
    'org_jetbrains_skia_Image__1nMakeFromEncoded': 'onImageCreated(result, encodedBytes = encodedLength)',
    'org_jetbrains_skia_Surface__1nMakeImageSnapshot': 'onImageCreated(result)',
    'org_jetbrains_skia_Surface__1nMakeImageSnapshotR': 'onImageCreated(result)',
    'org_jetbrains_skia_Surface__1nMakeRaster': 'onSurfaceCreated(result)',
    'org_jetbrains_skia_Surface__1nMakeRasterN32Premul': 'onSurfaceCreated(result)',
    'org_jetbrains_skia_Surface__1nMakeSurface': 'onSurfaceCreated(result)',
    'org_jetbrains_skia_Surface__1nMakeSurfaceI': 'onSurfaceCreated(result)',
}
hooked = set()


def native_type(t):
    return 'Byte' if t == 'Boolean' else t


def pinvoke_decl(sym, pinvoke_name, params, ret, visibility='private'):
    ps = ', '.join(f'{n}: {native_type(t)}' for n, t in params)
    r = f': {native_type(ret)}' if ret and ret != 'Unit' else ''
    return f'{DLL.format(sym=sym)}\n{visibility} external fun {pinvoke_name}({ps}){r}\n'


def call_expr(pinvoke_name, params, ret):
    args = ', '.join((f'(if ({n}) 1 else 0).toByte()' if t == 'Boolean' else n) for n, t in params)
    call = f'{pinvoke_name}({args})'
    if ret == 'Boolean':
        call = f'{call} != 0.toByte()'
    return call


def needs_wrapper(params, ret):
    return ret == 'Boolean' or any(t == 'Boolean' for _, t in params)


def package_of(text):
    m = re.search(r'^package\s+([\w.]+)', text, re.M)
    return m.group(1) if m else ''


def imports_of(text):
    return [l for l in text.splitlines() if l.startswith('import ')]


def add_imports(text, imports):
    lines = text.split('\n')
    for i, l in enumerate(lines):
        if l.startswith('package '):
            lines[i + 1:i + 1] = [''] + imports
            break
    return '\n'.join(lines)


def transform_common(path, rel, text, clr_root):
    stem = os.path.basename(path)[:-3]
    actuals = []
    renames = {}

    def repl(m):
        sym, name, mods = m.group('sym'), m.group('name'), m.group('mods')
        params = parse_params(m.group('params'))
        ret = m.group('ret') or 'Unit'
        new = f'{stem}_{name}' if 'private' in mods.split() else name
        if new != name:
            renames[name] = new
        ps = ', '.join(f'{n}: {t}' for n, t in params)
        r = f': {ret}' if ret != 'Unit' else ''
        call = call_expr(sym, params, ret)
        if sym in PIXEL_HOOKS:
            hooked.add(sym)
            body = (f'{{\n    val result = {call}\n    org.jetbrains.skia.impl.PixelMemory.{PIXEL_HOOKS[sym]}\n'
                    '    return result\n}\n')
            if ret == 'Unit':
                body = f'{{\n    {call}\n    org.jetbrains.skia.impl.PixelMemory.{PIXEL_HOOKS[sym]}\n}}\n'
            actuals.append(pinvoke_decl(sym, sym, params, ret) + f'internal actual fun {new}({ps}){r} {body}')
        else:
            actuals.append(pinvoke_decl(sym, sym, params, ret) + f'internal actual fun {new}({ps}){r} = {call}\n')
        return f'{m.group("indent")}internal expect fun {new}({ps}){r}'

    out = EXT_RE.sub(repl, text)
    for old, new in renames.items():
        out = re.sub(r'(?<![\w.])' + re.escape(old) + r'(?=\s*\()', new, out)
        # also function references (::name)
        out = re.sub(r'::' + re.escape(old) + r'\b', '::' + new, out)
    if actuals:
        pkg = package_of(text)
        imps = sorted(set(PINVOKE_IMPORTS + [i for i in imports_of(text) if 'ExternalSymbolName' not in i]
                          + ['import org.jetbrains.skia.impl.NativePointer',
                             'import org.jetbrains.skia.impl.InteropPointer']))
        if pkg == 'org.jetbrains.skia.impl':
            imps = [i for i in imps if not i.startswith('import org.jetbrains.skia.impl.')]
        dst = os.path.join(clr_root, os.path.dirname(rel), stem + '.externals.clr.kt')
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with open(dst, 'w') as f:
            f.write('// GENERATED by scripts/skiko-gen.py from skiko commonMain/' + rel + ' -- do not edit.\n')
            f.write('@file:Suppress("FunctionName", "LocalVariableName", "unused")\n\n')
            f.write(f'package {pkg}\n\n' + '\n'.join(imps) + '\n\n' + '\n'.join(actuals))
    return out


def transform_platform(text):
    used = False

    def repl(m):
        nonlocal used
        used = True
        sym, name, mods = m.group('sym'), m.group('name'), m.group('mods')
        params = parse_params(m.group('params'))
        ret = m.group('ret') or 'Unit'
        vis = 'internal' if 'internal' in mods.split() else 'private'
        if not needs_wrapper(params, ret):
            return pinvoke_decl(sym, name, params, ret, vis).rstrip('\n')
        ps = ', '.join(f'{n}: {t}' for n, t in params)
        r = f': {ret}' if ret != 'Unit' else ''
        return (pinvoke_decl(sym, sym, params, ret)
                + f'{vis} fun {name}({ps}){r} = {call_expr(sym, params, ret)}')

    out = EXT_RE.sub(repl, text)
    if used:
        out = add_imports(out, PINVOKE_IMPORTS)
    return out


# Rewrites per file: (upstream text, CLR text). Each must match, so an upgrade can't drop one silently.
# DOTKT-BUG(charsequence-property), see docs/clr-notes-dotkt-bugs.md: CodePoint.kt, Font.kt, Typeface.kt.
DELEGATE = open(os.path.join(SRC, COMMON[2], 'org/jetbrains/skiko/SkikoRenderDelegate.kt')).read()
PATCHES = {
    # Without SkiaLayer (the window), which belongs to the host here.
    'org/jetbrains/skiko/SkikoRenderDelegate.kt': [(DELEGATE[DELEGATE.index('open class SkiaLayerRenderDelegate'):], '')],
    'org/jetbrains/skia/CodePoint.kt': [
        ('internal val CharSequence.codePoints\n    get() = codePointsAt(0)',
         '// DOTKT-BUG(charsequence-property): upstream has properties.\n'
         'internal fun CharSequence.codePoints() = codePointsAt(0)'),
        ('internal val CharSequence.codePointsAsIntArray: IntArray\n    get() = codePoints.toList().toIntArray()',
         'internal fun CharSequence.codePointsAsIntArray(): IntArray =\n    codePoints().toList().toIntArray()'),
    ],
    'org/jetbrains/skia/Font.kt': [('s.codePointsAsIntArray)', 's.codePointsAsIntArray())')],
    'org/jetbrains/skia/Typeface.kt': [('s.codePointsAsIntArray)', 's.codePointsAsIntArray())')],
}


def patch(rel, text):
    for old, new in PATCHES.get(rel, ()):
        if text.count(old) != 1:
            raise SystemExit(f'skiko-gen: patch for {rel} no longer applies: {old!r}')
        text = text.replace(old, new)
    return text


def check_done(rel, text):
    # What is left of `external fun` must be a DllImport this script wrote.
    for m in re.finditer(r'^.*external fun.*$', text, re.M):
        if '@DllImportAttribute' not in text[:m.start()].rstrip('\n').rsplit('\n', 1)[-1]:
            raise SystemExit(f'skiko-gen: not translated in {rel}: {m.group(0).strip()}')


def write(dst, text):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    with open(dst, 'w') as f:
        f.write(text)


def main():
    common_out = os.path.join(OUT, 'commonMain', 'kotlin')
    clr_gen = os.path.join(OUT, 'clrMain', 'kotlin')
    shutil.rmtree(common_out, ignore_errors=True)
    for root, _, files in os.walk(clr_gen):
        for f in files:
            if f.endswith('.externals.clr.kt') or f.endswith('.nativejs.kt'):
                os.remove(os.path.join(root, f))
    n = 0
    for base in (os.path.join(SRC, c) for c in COMMON):
        for root, _, files in os.walk(base):
            for f in files:
                if not f.endswith('.kt'):
                    continue
                p = os.path.join(root, f)
                rel = os.path.relpath(p, base)
                if 'skiko-platform' in base and rel not in PLATFORM_FILES:
                    continue
                text = open(p).read()
                out = patch(rel, transform_common(p, rel, text, clr_gen))
                check_done(rel, out)
                n += out != text
                dst = os.path.join(common_out, rel)
                if os.path.exists(dst):
                    raise SystemExit(f'skiko-gen: {rel} exists in more than one source set')
                write(dst, out)
    base = os.path.join(SRC, 'src', 'nativeJsMain', 'kotlin')
    for root, _, files in os.walk(base):
        for f in files:
            p = os.path.join(root, f)
            rel = os.path.relpath(p, base)
            dst = os.path.join(clr_gen, rel)
            out = transform_platform(open(p).read())
            check_done(rel, out)
            write(dst, out)
    if hooked != set(PIXEL_HOOKS):
        raise SystemExit(f'skiko-gen: no such function: {sorted(set(PIXEL_HOOKS) - hooked)}')
    print(f'transformed {n} common files')


main()
