# CLR notes: compose-ui-graphics

Port of `compose/ui/ui-graphics` from compose-multiplatform-core **v1.13.0** (`src/UiGraphics`,
assembly `DotKtX.AndroidX.Compose.UI.Graphics`).

## Layout

| Directory | Upstream source set |
|---|---|
| `src/UiGraphics/commonMain` | `commonMain`, unchanged (passed to kotc as common sources) |
| `src/UiGraphics/clrMain` | `nonAndroidMain` + `nonJvmMain` + `skikoMain`, unchanged |

No CLR-specific rewrite was needed: in 1.13.0 ui-graphics no longer contains the Skia backend. Its
`nonAndroidMain` defines backend-neutral `PlatformGraphics`/`PlatformGraphicsRegistry` interfaces, and
`skikoMain` only names three Skia types (`org.jetbrains.skia.Canvas`, `Paint`, `ImageFilter`) in typealiases
and a deprecated compat bridge.

**The Skia backend moved to `compose/ui/ui-skiko`** (`SkiaBackedCanvas`, `SkiaBackedPaint`, `SkiaBackedPath`,
`SkiaImageAsset`, `SkikoGraphics` (the `PlatformGraphics` implementation), `SkikoGraphicsLayer`, …), together
with Skia text (`SkikoParagraph`, depends on ui-text). Something must call
`PlatformGraphicsRegistry.register(SkikoGraphics)` (upstream: `registerSkikoComposeImplementation()` in
ui-skiko, now `src/UiSkiko` on this branch) before `Paint()`, `Path()`, `ImageBitmap()` or
`Canvas(ImageBitmap)` work.

## Tests

- `tests/ui-graphics-smoke/compile`: all ui-graphics sources (referencing `src/UiUtil`, `src/UiGeometry`,
  `src/UiUnit`) against a 3-class stub of `org.jetbrains.skia`; runs backend-free code (colors, color
  spaces, matrices, path parsing). Lets ui-graphics be checked on DotKt before `src/Skiko` exists.
- `tests/ui-graphics-smoke/render`: consumes the built UiGraphics, UiSkiko and Skiko modules and needs a
  `libskiko.so` (BierDav/skiko release `ci-clr-native-desktop`); draws through
  `SkCanvas.asComposeCanvas()`, `CanvasDrawScope` and `Canvas(ImageBitmap)` into a raster surface and
  checks pixels.

## DotKt findings

- CI run 50061199561 (head a576ebd): kotc on DotKt 0.9.37 rejects upstream's unchanged sources with
  `RenderEffect.kt(62,15): class 'BlurEffect' is not abstract and does not implement abstract base class member`
  (same at 82,15 for `OffsetEffect`). The `actual` classes in `clrMain/RenderEffect.skiko.kt` do override the
  `abstract val platformRenderEffect` that only the `actual sealed class RenderEffect` declares (the
  `expect` doesn't), so DotKt seems to check the `expect` class in the common fragment against the
  members of the `actual` supertype. Not yet reduced to a minimal repro. Kotlin/JVM, Native and Wasm compile it.

## Wave 2: RenderEffect workaround (w2-ui-graphics-fix)

- Deviation: in `clrMain/.../RenderEffect.skiko.kt`, `RenderEffect.platformRenderEffect` is `open` with a
  throwing default getter instead of upstream's `abstract`. Every CLR subclass (CustomPlatformRenderEffect,
  BlurEffect, OffsetEffect) still overrides it, so behaviour is unchanged. Reason: DotKt 0.9.37 checks the
  common `expect class BlurEffect/OffsetEffect : RenderEffect` against abstract members only the actual
  `RenderEffect` declares (RenderEffect.kt(62,15)/(82,15)). Minimal repro:
  `docs/repros/expect-actual-abstract-member/`.
- Verified 14:54 with a local `dotnet build` of `tests/ui-graphics-smoke/compile` (stub skia,
  dotnet-sdk_10 + jdk21 from nix): Build succeeded, 0 errors, 11 warnings, 2m42s. Not yet run
  (`compile` is a compile check only) and not yet confirmed in CI.
