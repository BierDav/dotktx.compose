# androidx.compose.ui on the CLR (workstream compose-ui)

`src/Ui` is `compose/ui/ui` from compose-multiplatform-core **v1.13.0**, assembly
`DotKtX.AndroidX.Compose.Ui`. CI: `.github/workflows/compose-ui-core.yml` (builds `src/Ui`, runs
`tests/ui-smoke`).

## Source sets

| Upstream | Here | Role |
|---|---|---|
| `commonMain` (244 files) | `src/Ui/commonMain` | common sources, unchanged |
| `skikoMain` (86 files) | `src/Ui/skikoMain` | common sources, unchanged (ComposeScene, PlatformContext, skia drawing) |
| `nonJvmMain` | `src/Ui/clrMain` | unchanged actuals |
| `nativeMain` | `src/Ui/clrMain` | `Actuals.native.kt`, `NativeActuals.kt` unchanged; the K/N-only files are replaced (below) |
| `macosMain` / `webMain` | `src/Ui/clrMain/*.clr.kt` | platform actuals rewritten for the CLR |

Upstream wires `skikoMain` → `commonMain`, and the native targets add `nonJvmMain` + `nativeMain` +
a platform set. The CLR plays the role of that platform set. `commonMain` and `skikoMain` are both
`DotKtCommon` (`-Xcommon-sources`), so their `expect`s are matched by `clrMain` in one compilation.

### CLR actuals

| File | Implementation |
|---|---|
| `internal/System.clr.kt` | `identityHashCode` via `RuntimeHelpers.GetHashCode` |
| `internal/Threading.clr.kt` | `getCurrentThreadId` = `Environment.CurrentManagedThreadId` |
| `node/WeakReference.clr.kt` | `System.WeakReference` (`clear()` sets `Target = null`) |
| `input/key/Key.clr.kt` | copy of `Key.web.kt`: **DOM keyCodes** (arrows 37–40, Enter 13, Back = `Key.Back`) |
| `focus/Focusability.clr.kt` | `systemDefinedCanFocus = true` (like web/macOS) |
| `input/pointer/util/PlatformVelocityTracker.clr.kt` | `Lsq2VelocityTracker` (like macOS) |
| `input/pointer/PointerIcon.clr.kt` | `ClrCursor(name)` placeholders; TVs have no cursor |
| `platform/PlatformClipboard.clr.kt` | in-process text clipboard (`ClrPlatform.clipboard`), `NativeClipboard = ClrNativeClipboard` |
| `platform/PlatformUriHandler.clr.kt` | delegates to `ClrPlatform.uriOpener` (host installs it; throws otherwise) |
| `draganddrop/DragAndDrop.clr.kt`, `viewinterop/InteropView.clr.kt` | macOS stubs (`InteropView = Any`) |
| `host/ClrComposeHost.clr.kt` | the host-facing wrapper below |

Accessibility: `PlatformContext.Empty` already uses `EmptyPlatformScreenReader` /
`NoOpAccessibilityManager`, so there are no CLR stubs to write; a Tizen screen-reader bridge would
implement `PlatformContext.semanticsOwnerListener` later.

Dispatchers: `DefaultTaskDispatchers` (skikoMain) uses `Dispatchers.Default` for Default and IO.
All UI work runs on the host's UI thread through the `HostUiDispatcher` the host gives the scene.

## Host-facing API (what BierDav/dotktx.compose.tizen calls)

Everything runs on one UI thread (the Tizen EFL main loop).

```kotlin
import androidx.compose.ui.host.ClrComposeHost
import androidx.compose.ui.graphics.asComposeCanvas      // ui-graphics (skiko)

val host = ClrComposeHost(
    post = { block -> mainLoop.post(block) },   // run block later on the UI thread
    widthPx = 1920, heightPx = 1080,
    density = 2f,                                 // TV: 1080p at ~2x looks like Android TV's 320dpi
    onInvalidate = { requestVsyncFrame() },       // schedule render() once
)
host.setContent { App() }

// vsync / timer callback:
host.render(skiaSurface.canvas.asComposeCanvas(), frameTimeNanos)
skiaSurface.flushAndSubmit(); eglSwapBuffers(...)
if (host.needsFrame()) requestVsyncFrame()         // keep animating

// input:
host.sendKey(keyCode = 38 /* DOM ArrowUp */, down = true)   // returns true when consumed
host.sendPointer(PointerEventType.Move, x, y, timeMillis)   // Smart remote pointer, if enabled
host.resize(w, h)                                            // window size changes
host.close()
```

`ClrComposeHost` is a thin layer over the upstream scene API, which hosts can also use directly:

| Step | Upstream API |
|---|---|
| frame clock + recomposer | `FrameRecomposer(coroutineContext = HostUiDispatcher(post), invalidate)` (`@InternalComposeUiApi`) |
| scene | `CanvasLayersComposeScene(frameRecomposer, density, layoutDirection, size, platformContext, invalidateLayout, invalidateDraw)` |
| content | `scene.setContent { … }` |
| frame | `frameRecomposer.performFrame(nanoTime)`, then `scene.draw(canvas)` (does measure/layout) |
| keys | `scene.sendKeyEvent(KeyEvent(key, type, codePoint, isCtrlPressed, …))` (`@InternalComposeUiApi` factory in `KeyEvent.skiko.kt`) |
| pointer | `scene.sendPointerEvent(eventType, position, scrollDelta, timeMillis, type, buttons, …)` |
| focus | `scene.focusManager` (`ComposeSceneFocusManager`: `requestFocus`, `moveFocus(FocusDirection)`, `releaseFocus`) |
| window | `PlatformContext.windowInfo` (`isWindowFocused`, `containerSize`); `ClrComposeHost` keeps `containerSize` in sync for `PlatformContext.Empty` |

### Tizen remote key mapping (host side)

`Key.keyCode` on the CLR is the DOM keyCode, the same numbers Tizen web apps receive, so the host
translates EFL key names once:

| Tizen key (`Evas_Event_Key_Down.keyname`) | Compose key |
|---|---|
| `Up`/`Down`/`Left`/`Right` | `Key.DirectionUp/Down/Left/Right` (38/40/37/39) |
| `Return`, `KP_Enter` | `Key.Enter` (13) — `Key.DirectionCenter` for the OK button if preferred |
| `XF86Back` (web 10009) | `Key.Back` |
| `XF86AudioPlay`/`Pause`/`PlayPause` | `Key.MediaPlay` / `MediaPause` / `MediaPlayPause` |
| `XF86AudioRewind`/`Forward` | `Key.MediaRewind` / `MediaFastForward` |
| digits | `Key.Zero`…`Key.Nine` (48–57) |

D-pad focus traversal is the stock `FocusOwner` two-dimensional search: an unconsumed arrow
`KeyDown` that reaches the root becomes `moveFocus(FocusDirection.Up/…)`. The initial input mode of
`PlatformContext.Empty` is `InputMode.Keyboard`, which is what TVs want.

## Dependencies

`Ui.ktproj` references sibling modules with wildcards (`../UiGraphics/*.ktproj`, …) so it picks each
up as soon as its workstream pushes it: RuntimeSaveable, RuntimeRetain, UiGeometry, UiUtil, UiUnit,
UiGraphics, UiText, Skiko, Lifecycle*, SavedState*, NavigationEvent*. Upstream `ui` uses
`androidx.lifecycle` (LocalLifecycleOwner, ViewModelStoreOwner), `savedstate`, and
`navigationevent` in skikoMain.

## Status and DotKt notes

See the CI runs of `compose-ui-core` and the section at the end of this file, updated as runs finish.
