// PausableComposition: resume at once and in steps, isComplete, apply, a state change between resume and apply, wrong
// use, and cancel. Its state is an enum in an atomic, where DotKt's compareAndSet always fails (atomic-boxed-value).
// And movable content that moves behind other nodes: DotKt created OffsetApplier by reflection, which NativeAOT only can with roots for it.
import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ComposeNode
import androidx.compose.runtime.PausableComposition
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.Composition
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield

class Node { val children = ArrayList<Node>(); var text = "" }

class Nodes(root: Node) : AbstractApplier<Node>(root) {
    override fun insertTopDown(index: Int, instance: Node) {}
    override fun insertBottomUp(index: Int, instance: Node) { current.children.add(index, instance) }
    override fun remove(index: Int, count: Int) { repeat(count) { current.children.removeAt(index) } }
    override fun move(from: Int, to: Int, count: Int) = error("not used")
    override fun onClear() { root.children.clear() }
}

var failures = 0

fun check(name: String, actual: Any?, expected: Any?) {
    val ok = actual == expected
    if (!ok) failures++
    println("${if (ok) "ok  " else "FAIL"} $name${if (ok) "" else ": $actual, expected $expected"}")
}

fun failure(block: () -> Unit): String? = try { block(); null } catch (e: IllegalStateException) { e.message }

val count = mutableStateOf(0)

@Composable
fun Text(text: String) {
    ComposeNode<Node, Nodes>(factory = { Node() }, update = { set(text) { this.text = it } })
}

@Composable
fun Content() {
    Text("count ${count.value}")
    Text("b")
    Text("c")
}

val inSecond = mutableStateOf(false)
var created = 0

@Composable
fun Group(content: @Composable () -> Unit) {
    ComposeNode<Node, Nodes>(factory = { Node() }, update = {}, content = content)
}

@Composable
fun Moving() {
    val moved = remember { movableContentOf { val id = remember { ++created }; Text("moved $id"); Text("too") } }
    Group { Text("a"); if (!inSecond.value) moved() }
    Group { Text("b"); Text("c"); if (inSecond.value) moved(); Text("d") }
}

fun Node.texts() = children.joinToString { it.text }

fun main() = runBlocking {
    val clock = BroadcastFrameClock()
    val recomposer = Recomposer(coroutineContext + clock)
    val runner = launch(clock) { recomposer.runRecomposeAndApplyChanges() }
    suspend fun frame() {
        Snapshot.sendApplyNotifications()
        yield()
        clock.sendFrame(0L)
        repeat(3) { yield() }
    }
    yield()

    // Twice on the same composition: the second time it replaces its content.
    val root = Node()
    val composition = PausableComposition(Nodes(root), recomposer)
    for (n in 1..2) {
        val paused = composition.setPausableContent { Content() }
        check("$n: not complete yet", paused.isComplete, false)
        check("$n: other content while this one is pending", failure { composition.setPausableContent { Content() } } != null, true)
        check("$n: resume", paused.resume { false }, true)
        check("$n: isComplete", paused.isComplete, true)
        paused.apply()
        check("$n: isApplied", paused.isApplied, true)
        check("$n: nodes", root.texts(), "count 0, b, c")
        check("$n: apply again", failure { paused.apply() }, "The paused composition has already been applied")
    }
    composition.dispose()

    val steps = Node()
    val stepped = PausableComposition(Nodes(steps), recomposer)
    val paused = stepped.setPausableContent { Content() }
    var resumes = 1
    while (!paused.resume { true } && resumes < 100) resumes++
    check("resumed in several steps", resumes in 2..10, true)
    check("nothing is applied before apply()", steps.texts(), "")
    // What it has read changes before it is applied: it is incomplete again, and the next resume composes the new value.
    for (n in 1..3) {
        count.value = n
        frame()
        check("change $n: incomplete again", paused.isComplete, false)
        check("change $n: resume", paused.resume { false }, true)
    }
    paused.apply()
    check("the newest value is applied", steps.texts(), "count 3, b, c")
    count.value = 4
    frame()
    check("then it recomposes as usual", steps.texts(), "count 4, b, c")
    stepped.dispose()

    val cancelled = Node()
    val dropped = PausableComposition(Nodes(cancelled), recomposer)
    val started = dropped.setPausableContent { Content() }
    started.resume { true }
    started.cancel()
    check("isCancelled", started.isCancelled, true)
    check("resume after cancel", failure { started.resume { false } }, "The paused composition has been cancelled")
    check("nothing was applied", cancelled.texts(), "")
    dropped.dispose()

    val moving = Node()
    val movable = Composition(Nodes(moving), recomposer)
    movable.setContent { Moving() }
    for (n in 1..4) {
        check("movable content $n: first group", moving.children[0].texts(), if (inSecond.value) "a" else "a, moved 1, too")
        check("movable content $n: second group", moving.children[1].texts(), if (inSecond.value) "b, c, moved 1, too, d" else "b, c, d")
        inSecond.value = !inSecond.value
        frame()
    }
    movable.dispose()

    recomposer.cancel()
    runner.join()
    println(if (failures == 0) "paused-composition-smoke OK" else "paused-composition-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("paused-composition-smoke failed")
}
