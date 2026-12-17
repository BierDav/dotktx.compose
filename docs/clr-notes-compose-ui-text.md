# CLR notes: compose-ui-text

Port of `compose/ui/ui-text` from compose-multiplatform-core **v1.13.0** (commit 81dc2711, tag object 6bc0ecd7)
to DotKt, in `src/UiText` (assembly/package `DotKtX.AndroidX.Compose.Ui.Text`).

## Layout of upstream 1.13.0

- `ui-text` itself is **Skia-free** in 1.13.0. Its `nonAndroidMain` defines the platform contracts:
  `PlatformTextRegistry` / `PlatformText` (paragraph + intrinsics factory), `PlatformParagraph`,
  `PlatformTypefacesLoader`, `PlatformFont` with `SystemFont` and `LoadedFont` (font from bytes).
- The Skia implementation (`SkiaParagraph`, `SkikoParagraphBuilder`, `SkiaFontLoader` on `FontMgr`/`Typeface`,
  `ParagraphLayouter`) moved to **`compose/ui/ui-skiko`** (`nonAndroidMain/kotlin/androidx/compose/ui/text/**`,
  ~4k lines), which also holds `SkiaGraphicsContext`. It depends on ui-graphics, ui-text and skiko.
  On `clr/compose-ui` it is ported as `src/UiSkiko` (compose-ui workstream); hosts call
  `registerSkikoComposeImplementation()`, which registers `SkikoText` in `PlatformTextRegistry`.

## Source-set mapping

DotKt.Sdk.Mpp supports only a flat common/platform split (`-Xcommon-sources`, no `-Xfragments`), see
dotkt `docs/design-ktproj-mpp.md` §7. Therefore:

| upstream | CLR project |
|---|---|
| commonMain | `DotKtCommon` (common fragment) |
| nonAndroidMain, nonJvmMain | platform sources (compiled with clrMain) |
| nonAndroidMain files declaring their own `expect` (`WeakReference`, `PlatformFont`, `Locale.isRtl`, `createPlatformResolveInterceptor`) | deleted, replaced by concrete copies in `clrMain` |
| desktop/native/web actuals | rewritten in `clrMain` |

## clrMain actuals

- `Locale` wraps `System.Globalization.CultureInfo`; `Locale.current` follows `CultureInfo.CurrentUICulture`
  (falls back to `en-001` for the invariant culture). Script/region are parsed from the BCP 47 name because
  `CultureInfo` has no portable accessors for them.
- `isRtl` uses the fixed JVM/web language list instead of `TextInfo.IsRightToLeft`, because a Tizen TPK may run
  with `InvariantGlobalization` (no ICU) and then `TextInfo` knows nothing.
- String case mapping uses `CultureInfo.TextInfo.ToUpper/ToLower`. Note: .NET does not expand `ß` to `SS`
  the way Java does; the smoke expectation records what .NET actually returns once CI has run.
- `WeakReference` → `System.WeakReference`. `FontSynthesis.synthesizeTypeface` is a no-op (Skia synthesizes).

## Fonts on Tizen

Plan: no system font enumeration. Quay ships Google Sans; load it as `LoadedFont(identity, { bytes }, weight, style)`
and resolve through `createPlatformFontFamilyResolver(PlatformTypefacesLoader)` from the Skia backend
(`SkiaFontLoader` → `FontMgr.makeFromData`). `FontFamily.Default` must map to the bundled family in the
Tizen host, since the TV has no fontconfig set the Skia `FontMgr` can rely on.

## Smoke tests

- `tests/ui-text-smoke`: backend-independent (AnnotatedString, TextStyle merge, Locale via CultureInfo, case mapping,
  FontFamily of a `LoadedFont`).
- `tests/ui-text-smoke/paragraph`: registers the Skiko backend, loads a TTF from bytes (`Font(identity, ByteArray)`),
  lays out a paragraph unconstrained and wrapped at 150 px and prints line count/width/height/offsets. Needs
  `libskiko.so` from a `BierDav/skiko` CI release; the workflow skips the run (with a warning) when there is none.

## Status / dependencies

`UiText.ktproj` compiles upstream `Saver.kt` itself only while `src/RuntimeSaveable` is absent (it has since landed,
so the reference takes over). It references `RuntimeSaveable`, `UiUtil`, `UiGeometry`, `UiUnit`, `UiGraphics` projects owned by
other workstreams on `clr/compose-ui`; the CI workflow `.github/workflows/compose-ui-text.yml` warns about the
missing ones and builds once they land.

## CI state (14:45)

Run 17 (https://github.com/BierDav/dotktx.compose/actions/runs/50064020228): `ci-module.sh build UiText` failed in a
referenced project, `src/Skiko/Skiko.ktproj` (8 error lines), before UiText's own Kotlin sources were reported, so
UiText compile status is still unknown. Next: rerun once skiko-kotlin is green; the step now prints module-prefixed
errors as a public annotation (the Actions API was rate-limited for this account during the session).
