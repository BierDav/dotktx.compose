import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.*
import kotlin.time.TimeSource
import System.Environment
import System.GC
import System.Runtime.InteropServices.RuntimeInformation

// Recomposition benchmark: a 200-node tree (1 column + 199 texts) that fully recomposes on every
// frame, FRAMES times. Prints timings in microseconds so results compare across x64/arm64/arm32.

class Node(val kind: String) {
    val children = ArrayList<Node>()
    var text: String = ""
}

class NodeApplier(root: Node) : AbstractApplier<Node>(root) {
    override fun insertTopDown(index: Int, instance: Node) {}
    override fun insertBottomUp(index: Int, instance: Node) { current.children.add(index, instance) }
    override fun remove(index: Int, count: Int) { repeat(count) { current.children.removeAt(index) } }
    override fun move(from: Int, to: Int, count: Int) {
        val dest = if (from > to) to else to - count
        val moved = ArrayList<Node>()
        repeat(count) { moved.add(current.children.removeAt(from)) }
        current.children.addAll(dest, moved)
    }
    override fun onClear() { root.children.clear() }
}

@Composable
fun Text(text: String) {
    ComposeNode<Node, NodeApplier>(factory = { Node("text") }, update = { set(text) { this.text = it } })
}

@Composable
fun Column(content: @Composable () -> Unit) {
    ComposeNode<Node, NodeApplier>(factory = { Node("column") }, update = {}, content = content)
}

const val NODES = 200
const val FRAMES = 1000

var itemCompositions = 0

@Composable
fun Item(i: Int, tick: State<Int>) {
    itemCompositions++
    Text("item $i @ ${tick.value}")
}

@Composable
fun Tree(tick: State<Int>) {
    Column { for (i in 0 until NODES - 1) key(i) { Item(i, tick) } }
}

fun countNodes(n: Node): Int {
    var c = 1
    for (child in n.children) c += countNodes(child)
    return c
}

fun avg(a: LongArray, from: Int, to: Int): Long {
    var s = 0L
    for (i in from until to) s += a[i]
    return s / (to - from)
}

fun main() = runBlocking {
    val start = TimeSource.Monotonic.markNow()
    println("BENCH runtime=${RuntimeInformation.FrameworkDescription} arch=${RuntimeInformation.ProcessArchitecture} cpus=${Environment.ProcessorCount}")
    println("BENCH os=${RuntimeInformation.OSDescription}")

    val root = Node("root")
    val clock = BroadcastFrameClock()
    val recomposer = Recomposer(coroutineContext + clock)
    val runner = launch(clock) { recomposer.runRecomposeAndApplyChanges() }
    val composition = Composition(NodeApplier(root), recomposer)
    val tick = mutableStateOf(0)

    suspend fun frame() {
        Snapshot.sendApplyNotifications()
        yield()
        clock.sendFrame(0L)
        var spins = 0
        do { yield(); spins++ } while (recomposer.hasPendingWork && spins < 1000)
    }

    val initialMark = TimeSource.Monotonic.markNow()
    composition.setContent { Tree(tick) }
    val initialUs = initialMark.elapsedNow().inWholeMicroseconds
    val nodes = countNodes(root) - 1 // without the applier's root
    check(nodes == NODES) { "expected $NODES nodes, got $nodes" }

    val times = LongArray(FRAMES)
    val loopMark = TimeSource.Monotonic.markNow()
    for (f in 0 until FRAMES) {
        val m = TimeSource.Monotonic.markNow()
        tick.value = f + 1
        frame()
        times[f] = m.elapsedNow().inWholeMicroseconds
    }
    val loopUs = loopMark.elapsedNow().inWholeMicroseconds

    val expected = (NODES - 1) * (FRAMES + 1)
    check(itemCompositions == expected) { "expected $expected item compositions, got $itemCompositions" }
    val last = root.children[0].children[NODES - 2].text
    check(last == "item ${NODES - 2} @ $FRAMES") { "unexpected last text: $last" }

    val sorted = times.copyOf()
    sorted.sort()
    println("BENCH nodes=$nodes frames=$FRAMES itemCompositions=$itemCompositions")
    println("BENCH initialCompositionUs=$initialUs")
    println("BENCH firstFrameUs=${times[0]}")
    println("BENCH frames1to100AvgUs=${avg(times, 0, 100)}")
    println("BENCH frames500to1000AvgUs=${avg(times, FRAMES / 2, FRAMES)}")
    println("BENCH medianUs=${sorted[FRAMES / 2]} p95Us=${sorted[FRAMES * 95 / 100]} maxUs=${sorted[FRAMES - 1]}")
    println("BENCH totalLoopMs=${loopUs / 1000}")
    println("BENCH gcHeapKb=${GC.GetTotalMemory(false) / 1024} workingSetKb=${Environment.WorkingSet / 1024}")
    println("BENCH gcCollections gen0=${GC.CollectionCount(0)} gen1=${GC.CollectionCount(1)} gen2=${GC.CollectionCount(2)}")

    composition.dispose()
    recomposer.cancel()
    runner.join()
    println("BENCH mainTotalMs=${start.elapsedNow().inWholeMilliseconds}")
    println("OK")
}
