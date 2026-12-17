# CLR notes: compose-foundation (src/Foundation)

Port of `compose/foundation/foundation` from compose-multiplatform-core **v1.13.0** (6bc0ecd7).

## Source layout

| Directory | Upstream source set | Fragment |
|---|---|---|
| `commonMain/` | commonMain, unchanged | common |
| `skikoMain/` | skikoMain, unchanged | CLR, except `v2/Scrollbar.skiko.kt` (declares the `expect fun runBlockingIfPossible`, so it is compiled as common) |
| `nonJvmMain/` | nonJvmMain, unchanged | CLR |
| `nativeMain/` | nativeMain, minus `internal/System.native.kt` (`kotlin.native.identityHashCode`) | CLR |
| `macosMain/` | macosMain (desktop-style mouse/keyboard text and selection behavior), minus the two AppKit files | CLR |
| `clrMain/` | CLR rewrites | CLR |

`clrMain` files:

| File | Replaces | CLR implementation |
|---|---|---|
| `internal/System.clr.kt` | `nativeMain/internal/System.native.kt` | `RuntimeHelpers.GetHashCode` |
| `internal/ClipboardUtils.clr.kt` | `macosMain/internal/ClipboardUtils.macos.kt` | `NativeClipboard` is `ClrNativeClipboard` (src/Ui), text check via its `text` instead of `NSPasteboard` |
| `gestures/ClrScrollable.clr.kt` | `macosMain/gestures/MacosScrollable.macos.kt` | wheel delta from `PointerInputChange.scrollDelta` (×64 dp per line, like desktop Linux), no `NSEvent` |

`shape/PolygonShape.kt` and `shape/MorphPolygonShape.kt` need `androidx.graphics.shapes`; they are left out
until `src/GraphicsShapes` (compose-material3 workstream) is on the branch, then compiled automatically.

## Dependencies

Referenced by wildcard (picked up when they land): RuntimeSaveable, UiUtil, UiGeometry, UiUnit, UiGraphics,
UiText, Ui, AnimationCore, Animation, FoundationLayout, GraphicsShapes.

## Status (2026-12-17 14:30)

- Sources, project, `tests/foundation-smoke` and `.github/workflows/compose-foundation.yml` are on the branch.
- **Not compiled yet**: the first compose-foundation run (run 2) was still queued behind the branch's other
  workflows at the time box, so nothing here is verified by DotKt. Unverified points:
  - `skikoMain/v2/Scrollbar.skiko.kt` as a common source: it imports `kotlin.js.JsName`/`kotlin.jvm.JvmName`
    (both optional-expectation annotations in the common stdlib; should resolve).
  - macosMain chosen as the leaf for the text/selection/context-menu actuals (desktop-style, keyboard + mouse);
    nativeMain's `runBlocking` for `runBlockingIfPossible` needs `kotlinx.coroutines.runBlocking` in DotKtX.Coroutines.
  - foundation-smoke expectations (`visible 0..9`, `visible 50..59`, `clicked` on Enter) are computed by hand
    for a 1920x1080 scene at density 1 (80 px clickable row + 1000 px LazyColumn of 100 px items).

## DotKt compiler findings

None yet (no compile has run). Add minimal repros here from the compose-foundation runs.
