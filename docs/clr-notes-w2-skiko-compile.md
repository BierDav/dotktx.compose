# CLR notes: w2-skiko-compile

`src/Skiko/Skiko.ktproj` builds locally with 0 errors (DotKt 0.9.37, dotnet-sdk_10, jdk21, `dotnet build src/Skiko/Skiko.ktproj`).

Fixes:
- `kotlin.synchronized` is JVM-only. `commonSynchronized` / `maybeSynchronized` use `System.Threading.Monitor.Enter/Exit` in try/finally.
  Calling `block()` inside the inline body directly also removes the "cannot inline 'block' … add crossinline" error.
- DotKt bug (ilemit): the build fails with `method org.jetbrains.skia.CodePointKt.get_codePoints not found` and then
  `get_codePointsAsIntArray not found`, for top-level internal extension properties on `CharSequence`
  (`internal val CharSequence.codePointsAsIntArray: IntArray get() = …`). Workaround: turn `codePointsAsIntArray` into a
  function (`CodePoint.kt`, callers in `Font.kt` and `Typeface.kt`). Minimal repro to try:
  `internal val CharSequence.foo: Int get() = length` + `fun bar(s: String) = s.foo`.
