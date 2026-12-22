// A LazyColumn with a working prefetch scheduler (the default one drops all requests). While the list scrolls, the next
// item is composed ahead: at once, or in pieces of a few milliseconds through PausedComposition. Also an item that is
// scrolled into view, or whose request is cancelled, while it is half composed. Several rounds each.
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.host.ClrComposeHost
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.PlatformContext
import androidx.compose.ui.platform.PlatformPrefetchRequest
import androidx.compose.ui.platform.PlatformPrefetchRequestScope
import androidx.compose.ui.platform.PlatformPrefetchScheduler
import androidx.compose.ui.unit.dp

const val PARTS = 6
const val ITEM = 100
const val VISIBLE = 4
val queue = UiQueue()
var frameTime = 0L
var failures = 0
lateinit var host: ClrComposeHost

fun check(name: String, ok: Boolean, detail: Any?) {
    if (!ok) failures++
    println("${if (ok) "ok  " else "FAIL"} $name${if (ok) "" else ": $detail"}")
}

class Budget(private val nanos: Long) : PlatformPrefetchRequestScope {
    override fun availableTimeNanos(): Long = nanos
}

class Scheduler : PlatformPrefetchScheduler {
    val requests = ArrayList<PlatformPrefetchRequest>()
    override fun scheduleHighPriorityPrefetch(request: PlatformPrefetchRequest) { requests.add(request) }
    override fun scheduleLowPriorityPrefetch(request: PlatformPrefetchRequest) { requests.add(request) }

    /** Gives every request [nanos] once. */
    fun run(nanos: Long) {
        for (request in requests.toList()) {
            val more = with(request) { Budget(nanos).execute() }
            if (!more) requests.remove(request)
        }
    }
}

val scheduler = Scheduler()
val parts = HashMap<Int, Int>() // how often a part of the item was composed
val composed = HashSet<Int>()   // items whose effects ran and that were not disposed
val clicks = ArrayList<Int>()

@Composable fun Part(index: Int, part: Int) {
    remember {
        System.Threading.Thread.Sleep(2) // so that a few milliseconds are not enough for all parts
        parts[index] = (parts[index] ?: 0) + 1
        part
    }
    Box(Modifier.fillMaxWidth().height(10.dp))
}

@Composable fun Item(index: Int) {
    Column(Modifier.fillMaxWidth().height(ITEM.dp).clickable(interactionSource = null, indication = null) { clicks.add(index) }) {
        for (part in 0 until PARTS) Part(index, part)
    }
    DisposableEffect(index) {
        composed.add(index)
        onDispose { composed.remove(index) }
    }
}

fun frames(n: Int) = repeat(n) {
    queue.drain()
    frameTime += 16_000_000L
    host.frame(frameTime)
}

fun click(y: Float) {
    val t = frameTime / 1_000_000L
    host.sendPointer(PointerEventType.Move, 50f, y, t)
    host.sendPointer(PointerEventType.Press, 50f, y, t + 10)
    host.sendPointer(PointerEventType.Release, 50f, y, t + 60)
    frames(2)
}

val state = LazyListState()
fun first() = state.firstVisibleItemIndex
fun visible() = state.layoutInfo.visibleItemsInfo.map { it.index }
fun scroll(items: Int) { state.dispatchRawDelta((items * ITEM).toFloat()); frames(1) }

/** Runs the requests in short steps until item [index] is half composed. */
fun composeHalf(index: Int): Boolean {
    var nanos = 3_000_000L
    // More time every round: a request does not start when it took longer than that on average.
    while (nanos < 10_000_000_000L && scheduler.requests.isNotEmpty() && (parts[index] ?: 0) == 0) {
        scheduler.run(nanos)
        nanos = nanos * 3 / 2
    }
    return (parts[index] ?: 0) in 1 until PARTS
}

fun finish() {
    var nanos = 3_000_000L
    while (nanos < 10_000_000_000L && scheduler.requests.isNotEmpty()) { scheduler.run(nanos); nanos = nanos * 3 / 2 }
    frames(1)
}

/** The item that the last scroll brought in is complete, was composed once and reacts to a click. */
fun checkShown(name: String, index: Int) {
    val expected = (index - VISIBLE + 1..index).toList()
    check("$name: item $index is shown", visible() == expected && index in composed, "${visible()}, $composed")
    check("$name: it was composed once", parts[index] == PARTS, parts[index])
    clicks.clear()
    click(ITEM * (VISIBLE - 0.5f))
    check("$name: a click reaches it", clicks == listOf(index), clicks)
}

fun main() {
    val platform = object : PlatformContext.Empty() {
        override val prefetchScheduler: PlatformPrefetchScheduler get() = scheduler
    }
    host = ClrComposeHost(post = { queue.post(it) }, widthPx = 200, heightPx = VISIBLE * ITEM, platformContext = platform)
    host.setContent { LazyColumn(Modifier.fillMaxSize(), state) { items(200) { Item(it) } } }
    frames(3)
    check("start", visible() == (0 until VISIBLE).toList(), visible())
    finish()

    var halves = 0
    for (round in 1..4) {
        scroll(1)
        var next = first() + VISIBLE
        check("$round: a prefetch of item $next is requested", scheduler.requests.isNotEmpty() && parts[next] == null, "${scheduler.requests.size}, ${parts[next]}")
        scheduler.run(Long.MAX_VALUE / 2)
        check("$round: it is composed ahead", parts[next] == PARTS && next !in visible(), "${parts[next]}, ${visible()}")
        scroll(1)
        checkShown("$round: at once", next)

        next = first() + VISIBLE
        if (composeHalf(next)) halves++
        finish()
        check("$round: in pieces: item $next is composed ahead", parts[next] == PARTS && next !in visible(), "${parts[next]}, ${visible()}")
        scroll(1)
        checkShown("$round: in pieces", next)

        next = first() + VISIBLE
        if (composeHalf(next)) halves++
        scroll(1)
        checkShown("$round: shown while half composed", next)
        finish()

        scroll(1)
        next = first() + VISIBLE
        if (composeHalf(next)) halves++
        scroll(-1)
        finish()
        check("$round: cancelled while half composed", next !in composed, composed)
        parts.remove(next)
        scroll(2)
        checkShown("$round: shown after the cancelled request", next)
        finish()
    }
    check("items were composed in pieces", halves >= 6, "$halves of 12")
    host.close()
    check("everything is disposed", composed.isEmpty(), composed)
    println(if (failures == 0) "prefetch-smoke OK" else "prefetch-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("prefetch-smoke failed")
}
