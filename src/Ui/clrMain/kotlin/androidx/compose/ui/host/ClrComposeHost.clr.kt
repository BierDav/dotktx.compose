/*
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package androidx.compose.ui.host

import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.asComposeCanvas
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.platform.FrameRecomposer
import androidx.compose.ui.platform.PlatformContext
import androidx.compose.ui.platform.WindowInfoImpl
import androidx.compose.ui.platform.registerSkikoComposeImplementation
import androidx.compose.ui.scene.CanvasLayersComposeScene
import androidx.compose.ui.scene.ComposeScene
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ClrMainDispatcher
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import org.jetbrains.skia.impl.NativeReleaseQueue

/**
 * Dispatches coroutines onto the host's UI thread. [post] must run the block later on that thread and
 * can be called from any thread (Tizen: `EcoreMainloop.PostAndWakeUp`, WinUI: `DispatcherQueue.TryEnqueue`).
 */
class HostUiDispatcher(private val post: (() -> Unit) -> Unit) : CoroutineDispatcher() {
    override fun dispatch(context: CoroutineContext, block: Runnable) {
        post { block.run() }
    }
}

/**
 * The minimal surface a CLR host (BierDav/dotktx.compose.tizen) drives: one window-sized
 * [ComposeScene] on a single UI thread. Create it and call all members on that thread.
 * It installs `Dispatchers.Main` unless the app has already called [ClrMainDispatcher.install].
 *
 * Frame loop: when [onInvalidate] fires, schedule a vsync/timer callback that calls
 * [render] with the frame time in nanoseconds and the Skia-backed canvas of the window surface,
 * then flushes/presents the surface.
 */
@OptIn(InternalComposeUiApi::class)
class ClrComposeHost(
    post: (() -> Unit) -> Unit,
    widthPx: Int,
    heightPx: Int,
    density: Float = 1f,
    platformContext: PlatformContext = PlatformContext.Empty(),
    private val onInvalidate: () -> Unit = {},
) : AutoCloseable {
    init {
        // ui-skiko: install the Skia backends of ui-graphics and ui-text (idempotent).
        registerSkikoComposeImplementation()
        // Compose needs Dispatchers.Main (delayed layout callbacks, font cache). An app that installed its own keeps it.
        if (ClrMainDispatcher.dispatcher == null) {
            val uiThread = System.Environment.CurrentManagedThreadId
            ClrMainDispatcher.install(post) { System.Environment.CurrentManagedThreadId == uiThread }
        }
    }

    val dispatcher: HostUiDispatcher = HostUiDispatcher(post)

    private val frameRecomposer = FrameRecomposer(dispatcher, onInvalidate)

    private val context: PlatformContext = platformContext

    val scene: ComposeScene = CanvasLayersComposeScene(
        frameRecomposer = frameRecomposer,
        density = Density(density),
        size = IntSize(widthPx, heightPx),
        platformContext = platformContext,
        invalidateLayout = onInvalidate,
        invalidateDraw = onInvalidate,
    )

    init {
        updateContainerSize(widthPx, heightPx)
    }

    private fun updateContainerSize(widthPx: Int, heightPx: Int) {
        // PlatformContext.Empty uses WindowInfoImpl; custom contexts keep their own WindowInfo.
        (context.windowInfo as? WindowInfoImpl)?.containerSize = IntSize(widthPx, heightPx)
    }

    /**
     * Like Android's ViewRootImpl: arrow keys that no node consumed move focus in that direction
     * (skiko's root owner only maps Tab / DirectionCenter / Back). Needed for TV remotes.
     */
    var dpadFocusNavigation: Boolean = true

    private var focusManager: FocusManager? = null

    fun setContent(content: @Composable () -> Unit) {
        scene.setContent {
            focusManager = LocalFocusManager.current
            content()
        }
    }

    fun resize(widthPx: Int, heightPx: Int) {
        scene.size = IntSize(widthPx, heightPx)
        updateContainerSize(widthPx, heightPx)
    }

    /** Runs recomposition, effects, animations, measure and layout for [nanoTime] without drawing. */
    fun frame(nanoTime: Long) {
        frameRecomposer.performFrame(nanoTime)
        scene.measureAndLayout()
    }

    private var ownsReleaseQueue = false

    /** [frame], then draws into [canvas] (a skia canvas wrapped with `asComposeCanvas()` from ui-skiko). */
    fun render(canvas: Canvas, nanoTime: Long) {
        // Native Skia objects that were garbage collected are freed here, where the GPU context is current.
        if (!ownsReleaseQueue) {
            ownsReleaseQueue = true
            NativeReleaseQueue.attach()
        }
        NativeReleaseQueue.drain()
        frameRecomposer.performFrame(nanoTime)
        scene.draw(canvas)
    }

    /** [render] into a skia canvas, e.g. `Surface.makeFromBackendRenderTarget(...).canvas` on the EGL surface. */
    fun render(skiaCanvas: org.jetbrains.skia.Canvas, nanoTime: Long) {
        render(skiaCanvas.asComposeCanvas(), nanoTime)
    }

    /** True when another frame should be rendered (pending recomposition, layout, draw or animation). */
    fun needsFrame(): Boolean =
        frameRecomposer.hasPendingWork() || scene.hasPendingMeasureOrLayout || scene.hasPendingDraw

    /**
     * Sends a key with a DOM keyCode ([Key.keyCode]; arrows 37..40, Enter 13). Hosts map platform
     * keys first; Tizen remote Back (XF86Back / 10009) maps to [Key.Back]. Returns true if consumed.
     */
    fun sendKey(keyCode: Long, down: Boolean, codePoint: Int = 0): Boolean {
        val key = Key(keyCode)
        val consumed = scene.sendKeyEvent(
            KeyEvent(
                key = key,
                type = if (down) KeyEventType.KeyDown else KeyEventType.KeyUp,
                codePoint = codePoint,
            )
        )
        if (consumed || !down || !dpadFocusNavigation) return consumed
        val direction = when (key) {
            Key.DirectionUp -> FocusDirection.Up
            Key.DirectionDown -> FocusDirection.Down
            Key.DirectionLeft -> FocusDirection.Left
            Key.DirectionRight -> FocusDirection.Right
            else -> return false
        }
        val manager = focusManager ?: return false
        scene.measureAndLayout()
        return manager.moveFocus(direction)
    }

    fun sendPointer(type: PointerEventType, x: Float, y: Float, timeMillis: Long, pointerType: PointerType = PointerType.Mouse) {
        scene.sendPointerEvent(eventType = type, position = Offset(x, y), timeMillis = timeMillis, type = pointerType)
    }

    /** Call it where [render] is called, while the GPU context still exists. */
    override fun close() {
        scene.close()
        frameRecomposer.close()
        if (ownsReleaseQueue) {
            ownsReleaseQueue = false
            NativeReleaseQueue.detach()
        }
    }
}
