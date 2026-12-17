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
ui-skiko) before `Paint()`, `Path()`, `ImageBitmap()` or `Canvas(ImageBitmap)` work. A `src/UiSkiko` module
(graphics + text) is still unowned; `tests/ui-graphics-smoke/render` compiles ui-skiko's graphics files from
the upstream checkout in the meantime.

## Tests

- `tests/ui-graphics-smoke/compile`: all ui-graphics sources (referencing `src/UiUtil`, `src/UiGeometry`,
  `src/UiUnit`) against a 3-class stub of `org.jetbrains.skia`; runs backend-free code (colors, color
  spaces, matrices, path parsing). Lets ui-graphics be checked on DotKt before `src/Skiko` exists.
- `tests/ui-graphics-smoke/render`: needs `src/Skiko` and a `libskiko.so`; draws through
  `SkCanvas.asComposeCanvas()`, `CanvasDrawScope` and `Canvas(ImageBitmap)` into a raster surface and
  checks pixels.

## DotKt findings

(see below, filled in from CI runs)
