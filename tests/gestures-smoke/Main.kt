// Taps, drags, two-finger zoom and scrolling with a finger, the wheel and a trackpad, each four times: in a gesture loop
// that DotKt compiles wrongly (try-loop) only the first round works, or the second one never ends. The end of a wheel or
// trackpad scroll calls a suspend function that upstream passes as a reference to an ordinary one (suspend-reference).
@file:Suppress("DEPRECATION")

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.forEachGesture
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.rememberScrollable2DState
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.scrollable2D
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.host.ClrComposeHost
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.scene.ComposeScenePointer
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.abs

const val ROUNDS = 4
val queue = UiQueue()
var frameTime = 0L
var failures = 0
lateinit var host: ClrComposeHost

fun check(name: String, ok: Boolean, detail: Any?) {
    if (!ok) failures++
    println("${if (ok) "ok  " else "FAIL"} $name${if (ok) "" else ": $detail"}")
}

fun frames(n: Int) = repeat(n) {
    queue.drain()
    frameTime += 16_000_000L
    host.frame(frameTime)
}

fun send(type: PointerEventType, pressed: Boolean, first: Offset, second: Offset? = null) {
    host.scene.sendPointerEvent(
        eventType = type,
        pointers = listOfNotNull(first, second).mapIndexed { i, p -> ComposeScenePointer(PointerId(i.toLong()), p, pressed, PointerType.Touch) },
        timeMillis = frameTime / 1_000_000L,
    )
    frames(1)
}

fun tap(x: Float, y: Float) {
    send(PointerEventType.Press, true, Offset(x, y))
    send(PointerEventType.Release, false, Offset(x, y))
    frames(30) // longer than a double tap may take
}

/** Moves one finger by ([dx], 0) or (0, [dy]) in ten steps and holds it still, so that nothing is flung. */
fun drag(x: Float, y: Float, dx: Float, dy: Float) {
    send(PointerEventType.Press, true, Offset(x, y))
    for (i in 1..10) send(PointerEventType.Move, true, Offset(x + dx * i / 10, y + dy * i / 10))
    for (i in 1..10) send(PointerEventType.Move, true, Offset(x + dx, y + dy))
    send(PointerEventType.Release, false, Offset(x + dx, y + dy))
    frames(30)
}

fun pinch(x: Float, y: Float) {
    send(PointerEventType.Press, true, Offset(x - 20, y), Offset(x + 20, y))
    for (i in 1..10) send(PointerEventType.Move, true, Offset(x - 20 - 4 * i, y), Offset(x + 20 + 4 * i, y))
    send(PointerEventType.Release, false, Offset(x - 60, y), Offset(x + 60, y))
    frames(10)
}

/** Until the scroll is over: it waits up to 100 ms of real time for the next event. */
fun settle(scrolling: () -> Boolean) {
    var n = 0
    while (n < 40 || (scrolling() && n < 1000)) { frames(1); System.Threading.Thread.Sleep(5); n++ }
}

fun wheel(x: Float, y: Float, notches: Float) {
    host.scene.sendPointerEvent(PointerEventType.Scroll, Offset(x, y), scrollDelta = Offset(0f, notches), timeMillis = frameTime / 1_000_000L)
    frames(1)
}

/** Moves two fingers on a trackpad by [dy] in ten steps. */
fun pan(x: Float, y: Float, dy: Float) {
    fun send(type: PointerEventType, by: Float) {
        host.scene.sendPointerEvent(type, Offset(x, y), timeMillis = frameTime / 1_000_000L, panGestureOffset = Offset(0f, by))
        frames(1)
    }
    send(PointerEventType.PanStart, 0f)
    for (i in 1..10) send(PointerEventType.PanMove, dy / 10)
    send(PointerEventType.PanEnd, 0f)
}

var flings = 0
val countFlings = object : NestedScrollConnection {
    override suspend fun onPreFling(available: Velocity): Velocity { flings++; return available }
}
var moved2D = Offset.Zero
var taps = 0
val dragged = ArrayList<String>()
var dragSum = 0f
// The fingers go from 40 to 120 apart. Up to 64 the movement only starts the gesture (touch slop).
const val ZOOM = 120f / 64f
var zoomA = 1f
var zoomB = 1f
var presses = 0
val scroll = ScrollState(0)

fun main() {
    host = ClrComposeHost(post = { queue.post(it) }, widthPx = 800, heightPx = 400)
    host.setContent {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.size(100.dp).pointerInput(Unit) { detectTapGestures(onTap = { taps++ }) })
            Box(Modifier.offset(200.dp).size(200.dp, 100.dp).pointerInput(Unit) {
                detectDragGestures(onDragStart = { dragged.add("start") }, onDragEnd = { dragged.add("end") }, onDragCancel = { dragged.add("cancel") }) { _, by -> dragSum += by.x }
            })
            Box(Modifier.offset(200.dp, 100.dp).size(200.dp, 100.dp).draggable(
                rememberDraggableState { dragSum += it }, Orientation.Horizontal,
                onDragStarted = { dragged.add("start") }, onDragStopped = { dragged.add("end") },
            ))
            Box(Modifier.offset(0.dp, 200.dp).size(200.dp).transformable(rememberTransformableState { zoom, _, _ -> zoomA *= zoom }))
            Box(Modifier.offset(200.dp, 200.dp).size(200.dp).pointerInput(Unit) { detectTransformGestures { _, _, zoom, _ -> zoomB *= zoom } })
            Box(Modifier.offset(0.dp, 100.dp).size(100.dp).pointerInput(Unit) {
                forEachGesture { awaitPointerEventScope { awaitFirstDown(); presses++ } }
            })
            Box(Modifier.offset(700.dp).size(100.dp, 400.dp).nestedScroll(countFlings).scrollable2D(rememberScrollable2DState { moved2D += it; it }))
            Box(Modifier.offset(500.dp).size(200.dp, 400.dp).nestedScroll(countFlings).verticalScroll(scroll)) { Box(Modifier.size(200.dp, 3000.dp)) }
        }
    }
    frames(5)
    for (n in 1..ROUNDS) {
        tap(50f, 50f)
        check("tap $n", taps == n, taps)
    }
    for (n in 1..ROUNDS) {
        tap(50f, 150f)
        check("forEachGesture $n", presses == n, presses)
    }
    for ((name, y) in listOf("detectDragGestures" to 50f, "draggable" to 150f)) for (n in 1..ROUNDS) {
        dragged.clear(); dragSum = 0f
        drag(230f, y, 120f, 0f)
        // Less than 120: the first pixels only start the drag.
        check("$name $n", dragged == listOf("start", "end") && dragSum in 90f..120f, "$dragged, moved $dragSum")
    }
    for (n in 1..ROUNDS) {
        zoomA = 1f; zoomB = 1f
        pinch(100f, 300f)
        check("transformable $n", abs(zoomA - ZOOM) < 0.01f && zoomB == 1f, zoomA)
        pinch(300f, 300f)
        check("detectTransformGestures $n", abs(zoomB - ZOOM) < 0.01f, zoomB)
    }
    for (n in 1..ROUNDS) {
        val before = scroll.value
        drag(600f, 350f, 0f, -200f)
        check("scroll $n", scroll.value - before in 170..200, scroll.value - before)
    }
    for (n in 1..ROUNDS) {
        val before = scroll.value
        wheel(600f, 200f, 1f); wheel(600f, 200f, 1f)
        settle { scroll.isScrollInProgress }
        check("wheel $n", abs(scroll.value - before - 128) <= 2 && !scroll.isScrollInProgress, "${scroll.value - before}, ${scroll.isScrollInProgress}")
    }
    for (n in 1..ROUNDS) {
        val before = scroll.value; flings = 0
        pan(600f, 200f, 100f)
        settle { scroll.isScrollInProgress }
        check("trackpad $n", abs(scroll.value - before) in 98..102 && flings == 1 && !scroll.isScrollInProgress, "${scroll.value - before}, $flings flings, ${scroll.isScrollInProgress}")
    }
    for (n in 1..ROUNDS) {
        moved2D = Offset.Zero; flings = 0
        wheel(750f, 200f, 1f)
        settle { false }
        check("2D wheel $n", abs(abs(moved2D.y) - 64f) < 2f, moved2D)
        moved2D = Offset.Zero; flings = 0
        pan(750f, 200f, 100f)
        settle { false }
        check("2D trackpad $n", abs(abs(moved2D.y) - 100f) < 2f && flings == 1, "$moved2D, $flings flings")
    }
    host.close()
    println(if (failures == 0) "gestures-smoke OK" else "gestures-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("gestures-smoke failed")
}
