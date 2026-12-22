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

## Tests

`tests/foundation-smoke` (LazyColumn, scrolling, Enter on a clickable) and `tests/render-smoke` (pixels, a clickable with
key events, 3000 frames without a leak, `close()`). Changes for DotKt bugs are marked in the sources and listed in
clr-notes-dotkt-bugs.md. Known and not patched: the `try-loop` places in Draggable, ForEachGesture and Transformable,
which no test has hit.
