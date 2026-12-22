// ClrComposeHost: which layer an unused D-pad key moves the focus in while dialogs and popups are open, and which
// thread Dispatchers.Main posts to when hosts are opened and closed. Nothing is drawn.
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.host.ClrComposeHost
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.PlatformContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.ClrMainDispatcher
import androidx.navigationevent.DirectNavigationEventInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

var failures = 0

fun check(name: String, actual: Any?, expected: Any?) {
    val ok = actual == expected
    if (!ok) failures++
    println("${if (ok) "ok  " else "FAIL"} $name${if (ok) "" else ": $actual, expected $expected"}")
}

val queue = UiQueue()
var frameTime = 0L
val focused = mutableSetOf<String>()

/** Stacked focus targets; [initial] gets the focus when they appear. */
@Composable
fun Targets(vararg names: String, initial: String) {
    val requester = FocusRequesters.of(initial)
    LaunchedEffect(Unit) { requester.requestFocus() }
    Layout(content = {
        for (name in names) {
            Layout(
                content = {},
                modifier = (if (name == initial) Modifier.focusRequester(requester) else Modifier)
                    .onFocusChanged { if (it.isFocused) focused.add(name) else focused.remove(name) }
                    .focusTarget(),
            ) { _, _ -> layout(200, 50) {} }
        }
    }) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        layout(200, 50 * placeables.size) {
            var y = 0
            placeables.forEach { it.place(0, y); y += it.height }
        }
    }
}

object FocusRequesters {
    private val byName = mutableMapOf<String, FocusRequester>()
    fun of(name: String): FocusRequester = byName.getOrPut(name) { FocusRequester() }
}

var dialog by mutableStateOf(false)
var inner by mutableStateOf(false)
var popup by mutableStateOf(false)
var hint by mutableStateOf(false)

fun ClrComposeHost.settle() {
    repeat(4) {
        queue.drain()
        frameTime += 16_000_000L
        frame(frameTime)
    }
}

fun ClrComposeHost.press(key: Key) {
    sendKey(key.keyCode, down = true)
    sendKey(key.keyCode, down = false)
    settle()
}

val backInput = DirectNavigationEventInput()

/** The platform host sends Back to the navigation event dispatcher; dialogs and popups listen there. */
fun ClrComposeHost.back() {
    backInput.backCompleted()
    // A closed dialog keeps the focus while it fades out.
    repeat(8) { settle() }
}

fun focusTests() {
    val platform = PlatformContext.Empty()
    platform.architectureComponentsOwner.navigationEventDispatcherOwner.navigationEventDispatcher.addInput(backInput)
    val host = ClrComposeHost(post = { queue.post(it) }, widthPx = 1920, heightPx = 1080, platformContext = platform)
    host.setContent {
        Targets("row1", "row2", initial = "row2")
        if (dialog) Dialog(onDismissRequest = { dialog = false }) {
            Targets("a1", "a2", initial = "a2")
            if (inner) Dialog(onDismissRequest = { inner = false }) { Targets("b", initial = "b") }
        }
        if (popup) Popup(onDismissRequest = { popup = false }, properties = PopupProperties(focusable = true)) { Targets("p", initial = "p") }
        if (hint) Popup(properties = PopupProperties()) { Layout(content = {}, modifier = Modifier.focusTarget()) { _, _ -> layout(100, 50) {} } }
    }
    host.settle()
    check("row 2 has the initial focus", focused, setOf("row2"))
    // Twice, because the second round starts from what the first one left behind.
    for (round in 1..2) {
        dialog = true; host.settle()
        host.press(Key.DirectionUp)
        check("$round: Up moves the focus inside the dialog", "a1" in focused, true)
        host.press(Key.DirectionUp)
        check("$round: Up at the dialog's edge", "a1" in focused && "row1" !in focused, true)
        host.press(Key.DirectionDown)
        inner = true; host.settle()
        host.press(Key.DirectionUp)
        check("$round: Up in the inner dialog", "b" in focused && "a1" !in focused && "row1" !in focused, true)
        host.back()
        check("$round: Back closes only the inner dialog", listOf(inner, dialog), listOf(false, true))
        check("$round: the outer dialog has its focus back", focused - "row2", setOf("a2"))
        host.press(Key.DirectionUp)
        check("$round: Up works in the outer dialog again", focused - "row2", setOf("a1"))
        host.back()
        check("$round: row 2 has the focus after the dialogs", focused, setOf("row2"))

        popup = true; host.settle()
        host.press(Key.DirectionUp)
        check("$round: Up in a focusable popup", "p" in focused && "row1" !in focused, true)
        host.back()
        check("$round: row 2 has the focus after the popup", focused, setOf("row2"))

        hint = true; host.settle()
        host.press(Key.DirectionUp)
        check("$round: Up under a popup that isn't focusable", focused, setOf("row1"))
        hint = false; host.settle()
        host.press(Key.DirectionDown)
        check("$round: Down on the main screen", focused, setOf("row2"))
    }
    host.close()
}

/** Which of [queues] a coroutine on Dispatchers.Main is posted to. */
fun mainQueue(queues: List<UiQueue>): Int {
    var ran = false
    CoroutineScope(Dispatchers.Main).launch { ran = true }
    for ((i, q) in queues.withIndex()) {
        q.drain()
        if (ran) return i + 1
    }
    return 0
}

fun onNewThread(block: () -> Unit) {
    val thread = System.Threading.Thread(System.Threading.ThreadStart { block() })
    thread.Start()
    thread.Join()
}

fun mainDispatcherTests() {
    val queues = List(3) { UiQueue() }
    fun open(i: Int) = ClrComposeHost(post = { queues[i - 1].post(it) }, widthPx = 100, heightPx = 100)
    val first = open(1)
    check("Main: first host", mainQueue(queues), 1)
    first.close()
    onNewThread {
        val second = open(2)
        check("Main: next host on another thread", mainQueue(queues), 2)
        check("Main: that thread is the main thread", ClrMainDispatcher.isMainThread(), true)
        val third = open(3)
        check("Main: two open hosts", mainQueue(queues), 3)
        third.close()
        check("Main: the newer one closed", mainQueue(queues), 2)
        val fourth = open(3)
        second.close()
        check("Main: the older one closed", mainQueue(queues), 3)
        fourth.close()
    }
    check("Main: this is no longer the main thread", ClrMainDispatcher.isMainThread(), false)
    val app = ClrMainDispatcher.install(post = { queues[0].post(it) }, isMainThread = { true })
    val last = open(2)
    check("Main: the app's own dispatcher stays", ClrMainDispatcher.dispatcher === app, true)
    check("Main: and gets the work", mainQueue(queues), 1)
    last.close()
}

fun main() {
    focusTests()
    mainDispatcherTests()
    println(if (failures == 0) "host-smoke OK" else "host-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("host-smoke failed")
}
