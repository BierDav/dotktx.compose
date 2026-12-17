# androidx.compose.ui on the CLR (workstream compose-ui)

Modules of this workstream (all from compose-multiplatform-core **v1.13.0**):

| Directory | Upstream | Assembly |
|---|---|---|
| `src/Ui` | `compose/ui/ui` | `DotKtX.AndroidX.Compose.Ui` |
| `src/UiSkiko` | `compose/ui/ui-skiko` (Skia backend of ui-graphics + ui-text: SkiaBackedCanvas, SkiaGraphicsContext, SkikoParagraph, fonts) | `DotKtX.AndroidX.Compose.Ui.Skiko` |
| `src/RuntimeRetain` | `compose/runtime/runtime-retain` (ui's `LocalRetainedValuesStore`) | `DotKtX.AndroidX.Compose.Runtime.Retain` |
| `src/UiBackhandler` | `compose/ui/ui-backhandler` (`BackHandler` over navigationevent) | `DotKtX.JetBrains.Compose.Ui.Backhandler` |

UiSkiko and RuntimeRetain were not owned by any workstream but sit on ui's critical path, so this
workstream took them.

Tests: `tests/ui-smoke` (headless scene: focus + D-pad + Enter, no drawing) and `tests/ui-compile`
(compiles the ui sources with API stubs for lifecycle / savedstate modules that are not on the branch
yet; each stub drops out once its `src/<Module>` exists).

CI: `.github/workflows/compose-ui-core.yml` builds RuntimeRetain, UiSkiko, UiBackhandler, ui-compile
and Ui as separate steps and writes per-step error digests to the **job summary** (readable on the
public run page without the API, which is often rate-limited with ~25 agents on one account).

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

val host = ClrComposeHost(
    post = { block -> mainLoop.post(block) },   // run block later on the UI thread
    widthPx = 1920, heightPx = 1080,
    density = 2f,                                 // TV: 1080p at ~2x looks like Android TV's 320dpi
    onInvalidate = { requestVsyncFrame() },       // schedule render() once
)
host.setContent { App() }

// vsync / timer callback:
host.render(skiaSurface.canvas, frameTimeNanos)   // org.jetbrains.skia.Canvas overload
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

D-pad focus traversal: skiko's `RootNodeOwner.getFocusDirection` maps only Tab, DirectionCenter
(→ `FocusDirection.Enter`) and Back (→ `Exit`); arrow keys are left to components (desktop behaviour).
Android TV gets arrow traversal from ViewRootImpl. `ClrComposeHost.sendKey` does the same: an arrow
`KeyDown` that no node consumed calls `LocalFocusManager.moveFocus(Up/Down/Left/Right)` (the stock
two-dimensional focus search). Turn it off with `dpadFocusNavigation = false`. The initial input mode of
`PlatformContext.Empty` is `InputMode.Keyboard`, which is what TVs want.

## Dependencies

`Ui.ktproj` references sibling modules with wildcards (`../UiGraphics/*.ktproj`, …) so it picks each
up as soon as its workstream pushes it: RuntimeSaveable, RuntimeRetain, UiGeometry, UiUtil, UiUnit,
UiGraphics, UiText, Skiko, Lifecycle*, SavedState*, NavigationEvent*. Upstream `ui` uses
`androidx.lifecycle` (LocalLifecycleOwner, ViewModelStoreOwner), `savedstate`, and
`navigationevent` in skikoMain.

### UiSkiko CLR actuals

| File | Replaces | Implementation |
|---|---|---|
| `text/Cache.clr.kt` | `Cache.native.kt` | `WeakKeysCache` keys on `System.WeakReference` |
| `graphics/ImageAsset.clr.kt` | `NativeImageAsset.native.kt` (`memcpy` via cinterop) | little-endian byte packing loop |
| `text/platform/Font.clr.kt` | `NativeFont.native.kt` | `FontMgr.default` as upstream; `currentPlatform()` from `System.OperatingSystem` (Tizen → `Linux`) |
| `text/platform/ParagraphLayouter.clr.kt` | same | unchanged (`null` registry) |
| `graphics/Actuals.skikoExcludingWeb.kt`, `text/CharHelpers.nonJvm.kt` | — | unchanged |

`ClrComposeHost` calls `registerSkikoComposeImplementation()` (idempotent) so Paint/Path/Paragraph
resolve to Skia; a host that builds scenes itself must call it once.

## Porting notes

- Kotlin/Native-only APIs in copied actuals: `kotlin.native.identityHashCode`, `kotlin.native.ref.WeakReference`,
  `@ThreadLocal` counters, `kotlin.native.Platform.osFamily`, `kotlinx.cinterop` `usePinned`/`memcpy`.
  Each was replaced by its `System.*` equivalent (see tables).
- An `expect class` cannot be actualized by a typealias to an `object` (class-kind mismatch):
  `NativeClipboard` is a typealias to the class `ClrNativeClipboard`.
- DotKt globs project-directory `*.kt` into `KotlinCompile` by default, so conditional source files
  (stubs, fallbacks) need `<KotlinCompile Remove=…/>` first.

## Status (2026-12-17 14:35)

- Pushed: sources and CLR actuals of Ui, UiSkiko, RuntimeRetain and UiBackhandler, ClrComposeHost,
  tests/ui-smoke, tests/ui-compile and the compose-ui-core workflow.
- CI run https://github.com/BierDav/dotktx.compose/actions/runs/50063885723 (head 24b8566):
  **RuntimeRetain and UiBackhandler build** (`Build succeeded`). UiSkiko, ui-compile and Ui did not reach
  their own sources: their dependency `src/Skiko` (skiko-kotlin) fails with
  `clrMain/kotlin/org/jetbrains/skia/Actuals.clr.kt(7,5): unresolved reference 'synchronized'` and
  `org/jetbrains/skiko/Actuals.clr.kt(7,103): cannot inline 'block'… add crossinline`
  (`kotlin.synchronized` is JVM-only; on the CLR it needs AtomicFU's `synchronized` or `System.Threading.Monitor`).
  Rerun compose-ui-core once Skiko builds.
- Still missing on the branch for `src/Ui` itself: LifecycleCommon, LifecycleRuntime,
  LifecycleRuntimeCompose, LifecycleViewModel, LifecycleViewModelCompose, LifecycleViewModelSavedState,
  SavedState and SavedStateCompose (owned by androidx-lifecycle). `tests/ui-compile` stubs exactly that
  surface, so the ui sources can be checked before those modules land.

Next steps: read the ui-compile digest and fix CLR or DotKt issues in the 68k lines of ui; run
ui-smoke (headless focus and keys); then add a render smoke that draws a scene into a skia raster
surface (needs the skiko native library from skiko-native-desktop's release).
