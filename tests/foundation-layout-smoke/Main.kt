// Headless foundation-layout + animation smoke test: Column/Row/Box with padding, spacedBy, weight and
// size modifiers, plus an initially visible AnimatedVisibility, laid out in a ClrComposeHost scene.
// The positions are checked against the values the JVM implementation produces at density 1.
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.EnterTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.host.ClrComposeHost
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

val queue = ArrayDeque<() -> Unit>()
val log = sortedMapOf<String, String>()

fun Modifier.record(name: String): Modifier = onGloballyPositioned { c ->
    val p = c.positionInRoot()
    log[name] = "${p.x.toInt()},${p.y.toInt()} ${c.size.width}x${c.size.height}"
}

fun drain(host: ClrComposeHost, frames: Int = 3) {
    repeat(frames) {
        while (queue.isNotEmpty()) queue.removeFirst()()
        host.scene.measureAndLayout()
    }
}

@Composable
fun Content() {
    Column(Modifier.padding(10.dp).record("column"), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth().record("row"), horizontalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(20.dp).record("a"))
            Box(Modifier.size(30.dp).record("b"))
            Box(Modifier.size(40.dp).record("c"))
        }
        Row(Modifier.fillMaxWidth()) {
            Box(Modifier.weight(1f).size(10.dp).record("w1"))
            Box(Modifier.weight(3f).size(10.dp).record("w3"))
        }
        Box(Modifier.size(50.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(10.dp).record("centered"))
        }
        AnimatedVisibility(visible = true, enter = fadeIn() + expandVertically(), exit = fadeOut()) {
            Box(Modifier.size(15.dp).record("animated"))
        }
    }
}

fun main() {
    val failures = mutableListOf<String>()
    fun check(name: String, actual: Any?, expected: Any?) {
        println("$name = $actual")
        if (actual != expected) failures.add("$name: expected $expected, got $actual")
    }

    // Pure layout math, no scene.
    val out = IntArray(3)
    with(Arrangement.SpaceEvenly) { Density(1f).arrange(100, intArrayOf(10, 20, 30), LayoutDirection.Ltr, out) }
    check("SpaceEvenly", out.toList(), listOf(10, 40, 70))
    with(Arrangement.End) { Density(2f).arrange(100, intArrayOf(10, 20, 30), LayoutDirection.Rtl, out) }
    check("End(Rtl)", out.toList(), listOf(50, 30, 0))
    val pv = PaddingValues(start = 1.dp, top = 2.dp, end = 3.dp, bottom = 4.dp)
    check("PaddingValues.left(Rtl)", pv.calculateLeftPadding(LayoutDirection.Rtl), 3.dp)
    check("enter != None", (fadeIn() + expandVertically()) != EnterTransition.None, true)

    // Scene layout at density 1 (ClrComposeHost default).
    val host = ClrComposeHost(post = { queue.addLast(it) }, widthPx = 400, heightPx = 300)
    host.setContent { Content() }
    drain(host)
    host.close()
    val expected = sortedMapOf(
        "a" to "10,10 20x20",
        "animated" to "10,125 15x15",
        "b" to "175,10 30x30",
        "c" to "350,10 40x40",
        "centered" to "30,90 10x10",
        "column" to "10,10 380x130",
        "row" to "10,10 380x40",
        "w1" to "10,55 95x10",
        "w3" to "105,55 285x10",
    )
    for ((k, v) in expected) check(k, log[k], v)
    if (failures.isNotEmpty()) {
        failures.forEach { println("FAIL $it") }
        throw IllegalStateException("foundation-layout-smoke failed")
    }
    println("foundation-layout-smoke OK")
}
