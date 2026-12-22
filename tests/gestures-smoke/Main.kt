// Taps, drags, two-finger zoom and scrolling, each four times: in a gesture loop that DotKt compiles wrongly
// (try-loop) only the first round works, or the second one never ends.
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
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.host.ClrComposeHost
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.scene.ComposeScenePointer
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
            Box(Modifier.offset(500.dp).size(200.dp, 400.dp).verticalScroll(scroll)) { Box(Modifier.size(200.dp, 3000.dp)) }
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
    host.close()
    println(if (failures == 0) "gestures-smoke OK" else "gestures-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("gestures-smoke failed")
}
