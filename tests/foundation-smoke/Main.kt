// Headless foundation smoke test on ClrComposeHost: a clickable row above a 100-item LazyColumn.
// Checks lazy composition of the visible items only, LazyListState.scrollToItem, and that Enter on the
// focused clickable invokes onClick (foundation's key-to-click handling for remotes/keyboards).
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.host.ClrComposeHost
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

val queue = ArrayDeque<() -> Unit>()
val log = mutableListOf<String>()
var listState: LazyListState? = null
var scope: CoroutineScope? = null

var frameTime = 0L

fun drain(host: ClrComposeHost, frames: Int = 3) {
    repeat(frames) {
        while (queue.isNotEmpty()) queue.removeFirst()()
        frameTime += 16_000_000L
        host.frame(frameTime)
    }
}

fun visible(): String {
    val items = listState!!.layoutInfo.visibleItemsInfo
    return "visible ${items.first().index}..${items.last().index}"
}

fun main() {
    val host = ClrComposeHost(post = { queue.addLast(it) }, widthPx = 1920, heightPx = 1080)
    val button = FocusRequester()
    host.setContent {
        val state = rememberLazyListState()
        listState = state
        scope = rememberCoroutineScope()
        LaunchedEffect(Unit) { button.requestFocus() }
        Layout(content = {
            Layout(
                content = {},
                modifier = Modifier.focusRequester(button).clickable { log.add("clicked") },
            ) { _, c -> layout(c.maxWidth, 80) {} }
            LazyColumn(state = state) {
                items(100) { i ->
                    Layout(content = {}) { _, c -> layout(c.maxWidth, 100) {} }
                }
            }
        }) { measurables, constraints ->
            val top = measurables[0].measure(constraints)
            val list = measurables[1].measure(Constraints.fixed(constraints.maxWidth, constraints.maxHeight - 80))
            layout(constraints.maxWidth, constraints.maxHeight) {
                top.place(0, 0)
                list.place(0, 80)
            }
        }
    }
    drain(host)
    log.add(visible())
    scope!!.launch { listState!!.scrollToItem(50) }
    drain(host)
    log.add(visible())
    host.sendKey(Key.Enter.keyCode, down = true); host.sendKey(Key.Enter.keyCode, down = false)
    drain(host)
    log.forEach { println(it) }
    host.close()
    val expected = listOf("visible 0..9", "visible 50..59", "clicked")
    if (log != expected) {
        println("FAIL: expected $expected")
        throw IllegalStateException("foundation-smoke failed")
    }
    println("foundation-smoke OK")
}
