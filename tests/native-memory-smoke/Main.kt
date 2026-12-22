import androidx.compose.ui.graphics.asComposeCanvas
import androidx.compose.ui.platform.registerSkikoComposeImplementation
import androidx.compose.ui.text.Paragraph
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Surface
import org.jetbrains.skia.impl.NativeReleaseQueue

var failures = 0

fun check(name: String, ok: Boolean, detail: String) {
    if (!ok) failures++
    println("${if (ok) "ok  " else "FAIL"} $name: $detail")
}

/** In a function of its own, so that no local keeps the last object alive. */
fun dropPaints(count: Int) {
    for (i in 0 until count) Paint()
}

// Usage: native-memory-smoke <font.ttf>
fun main(args: Array<String>) {
    registerSkikoComposeImplementation()
    val raw = System.IO.File.ReadAllBytes(args[0])
    val family = FontFamily(Font("smoke-font", ByteArray(raw.size) { raw[it].toByte() }, FontWeight.Normal))
    val resolver = createFontFamilyResolver()
    val surface = Surface.makeRasterN32Premul(320, 200)
    val style = TextStyle(fontFamily = family, fontSize = 20.sp)

    fun drawText(frame: Int) {
        surface.canvas.clear(-1)
        val text = "Frame $frame: the quick brown fox jumps over the lazy dog"
        val paragraph = Paragraph(text, style, Constraints(maxWidth = 150), Density(1f), resolver)
        paragraph.paint(surface.canvas.asComposeCanvas())
    }

    collectGarbage()
    val start = NativeReleaseQueue.liveCount
    dropPaints(1000)
    val dropped = NativeReleaseQueue.liveCount
    collectGarbage()
    val collected = NativeReleaseQueue.liveCount
    check("the finalizer thread frees unclosed objects", dropped - start > 100 && collected - start < 10, "$start -> $dropped -> $collected")

    val paint = Paint()
    val open = NativeReleaseQueue.liveCount
    paint.close()
    val closed = NativeReleaseQueue.liveCount
    val second = try { paint.close(); "accepted" } catch (e: IllegalArgumentException) { "rejected" }
    collectGarbage()
    val after = NativeReleaseQueue.liveCount
    check("close() frees once", open - closed == 1 && after == closed && second == "rejected", "$open -> $closed -> $after, second close $second")

    val unattached = LeakCheck("text, freed by the finalizer thread")
    unattached.run(3000, 12_000L) { drawText(it) }

    NativeReleaseQueue.attach()
    val before = NativeReleaseQueue.liveCount
    dropPaints(1000)
    collectGarbage()
    val queued = NativeReleaseQueue.liveCount
    NativeReleaseQueue.drain()
    val drained = NativeReleaseQueue.liveCount
    check("with a render thread attached only drain() frees", queued - before >= 990 && drained - before < 10, "$before -> $queued -> $drained")

    val attached = LeakCheck("text, freed by the render thread")
    attached.run(3000, 12_000L) { NativeReleaseQueue.drain(); drawText(it) }
    NativeReleaseQueue.detach()

    failures += unattached.failures + attached.failures
    println(if (failures == 0) "native-memory-smoke OK" else "native-memory-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("native-memory-smoke failed")
}
