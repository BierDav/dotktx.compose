// Headless ComposeScene smoke test: three focusable rows, D-pad Down moves focus, Enter is delivered
// to the focused row. Nothing is drawn, so the skiko native library is not needed.
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.host.ClrComposeHost
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.Layout
import androidx.compose.runtime.LaunchedEffect

val queue = ArrayDeque<() -> Unit>()
val log = mutableListOf<String>()

fun drain(host: ClrComposeHost, frames: Int = 3) {
    var t = 0L
    repeat(frames) {
        while (queue.isNotEmpty()) queue.removeFirst()()
        host.scene.measureAndLayout()
        t += 16_000_000L
        // render() without a canvas: run the frame only.
    }
}

fun main() {
    val host = ClrComposeHost(post = { queue.addLast(it) }, widthPx = 1920, heightPx = 1080)
    val first = FocusRequester()
    host.setContent {
        LaunchedEffect(Unit) { first.requestFocus() }
        Layout(content = {
            for (i in 0 until 3) {
                var focused by remember { mutableStateOf(false) }
                Layout(
                    content = {},
                    modifier = (if (i == 0) Modifier.focusRequester(first) else Modifier)
                        .onFocusChanged { if (it.isFocused && !focused) log.add("focus row $i"); focused = it.isFocused }
                        .onKeyEvent {
                            if (it.type == KeyEventType.KeyDown && it.key == Key.Enter) { log.add("enter row $i"); true } else false
                        }
                        .focusTarget(),
                ) { _, _ -> layout(1920, 100) {} }
            }
        }) { measurables, constraints ->
            val placeables = measurables.map { it.measure(constraints) }
            layout(constraints.maxWidth, constraints.maxHeight) {
                var y = 0
                placeables.forEach { it.place(0, y); y += it.height }
            }
        }
    }
    drain(host)
    host.sendKey(Key.DirectionDown.keyCode, down = true); host.sendKey(Key.DirectionDown.keyCode, down = false)
    drain(host)
    host.sendKey(Key.Enter.keyCode, down = true); host.sendKey(Key.Enter.keyCode, down = false)
    drain(host)
    log.forEach { println(it) }
    host.close()
    val expected = listOf("focus row 0", "focus row 1", "enter row 1")
    if (log != expected) {
        println("FAIL: expected $expected")
        throw IllegalStateException("ui-smoke failed")
    }
    println("ui-smoke OK")
}
