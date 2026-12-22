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
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.IRect
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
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

const val KB = 1024L

/** Pixel memory is reported to the garbage collector once, whoever shares or frees it. */
fun pixelAccounting() {
    collectGarbage()
    val start = NativeReleaseQueue.reportedPixelBytes
    fun expect(name: String, kb: Long) {
        val actual = NativeReleaseQueue.reportedPixelBytes - start
        check("pixel memory: $name", actual == kb * KB, "${actual / KB} KB, expected $kb KB")
    }
    fun bitmap(width: Int, height: Int) = Bitmap().also { it.allocPixels(ImageInfo.makeN32Premul(width, height)) }

    val a = bitmap(256, 256)
    expect("a bitmap", 256)
    a.allocPixels(ImageInfo.makeN32Premul(512, 256))
    expect("allocated again, larger", 512)
    val copy = Image.makeFromBitmap(a)
    expect("the image of a mutable bitmap is a copy", 1024)
    copy.close()
    a.setImmutable()
    val image = Image.makeFromBitmap(a)
    val clone = a.makeClone()
    val part = Bitmap()
    a.extractSubset(part, IRect.makeXYWH(100, 100, 100, 100))
    val partImage = Image.makeFromBitmap(part)
    expect("image, clone and subset of an immutable bitmap share its pixels", 512)
    val b = bitmap(128, 128)
    b.swap(clone)
    a.close(); clone.close(); part.close(); partImage.close()
    expect("the last two owners", 512)
    b.close()
    expect("the last owner is the image", 512)
    val second = try { b.close(); "accepted" } catch (e: IllegalArgumentException) { "rejected" }
    expect("a second close() is $second and counts nothing", 512)
    image.close()
    expect("all closed", 0)

    val c = bitmap(256, 256)
    c.reset()
    expect("reset", 0)
    c.installPixels(ImageInfo.makeN32Premul(128, 128), ByteArray(128 * 128 * 4), 128 * 4)
    expect("installed pixels", 64)
    c.close()
    bitmap(16, 16).close()
    expect("a small bitmap isn't reported", 0)

    val surface = Surface.makeRasterN32Premul(256, 256)
    expect("a raster surface", 256)
    val first = surface.makeImageSnapshot()
    val again = surface.makeImageSnapshot()
    expect("two snapshots of an unchanged surface", 256)
    surface.close(); first.close()
    expect("one snapshot left", 256)
    val encoded = again.encodeToData()!!.bytes
    again.close()
    Image.makeFromEncoded(encoded).close()
    expect("surface and snapshots closed", 0)
}

fun loadImage(seed: Int): Image {
    val bitmap = Bitmap()
    bitmap.allocPixels(ImageInfo.makeN32Premul(640, 480))
    bitmap.erase(seed or (0xFF shl 24))
    bitmap.setImmutable()
    return Image.makeFromBitmap(bitmap)
}

/** Like an image loader with a 32 MB cache: evicted images are dropped, not closed, and nobody collects garbage. */
fun imageLoads(name: String, maxMb: Long) {
    val started = System.Environment.TickCount64
    val collections = NativeReleaseQueue.pixelCollections
    val cache = arrayOfNulls<Image>(27)
    var peakObjects = 0
    var peakBytes = 0L
    val before = NativeReleaseQueue.liveCount
    val memory = nativeKb()
    for (i in 0 until 1200) {
        cache[i % 27] = loadImage(i)
        val live = NativeReleaseQueue.liveCount - before
        if (live > peakObjects) peakObjects = live
        val bytes = NativeReleaseQueue.reportedPixelBytes
        if (bytes > peakBytes) peakBytes = bytes
    }
    val growth = (nativeKb() - memory) / KB
    // 1200 loads are 1406 MB and 2400 objects.
    val millis = System.Environment.TickCount64 - started
    val forced = NativeReleaseQueue.pixelCollections - collections
    check("1200 image loads with a 32 MB cache, $name", peakObjects < 1200 && peakBytes < maxMb * KB * KB && growth < maxMb,
        "at most $peakObjects live objects and ${peakBytes / KB / KB} MB of pixels, memory grew by $growth MB, $forced collections in $millis ms")
    val interval = NativeReleaseQueue.minPixelCollectIntervalMillis
    if (interval > 0) check("collections keep their distance", forced <= millis / interval + 1, "$forced in $millis ms")
    for (i in 0 until 27) { cache[i]!!.close(); cache[i] = null }
}

// Usage: native-memory-smoke <font.ttf>
fun main(args: Array<String>) {
    registerSkikoComposeImplementation()
    val raw = System.IO.File.ReadAllBytes(args[0])
    val family = FontFamily(Font("smoke-font", ByteArray(raw.size) { raw[it].toByte() }, FontWeight.Normal))
    val resolver = createFontFamilyResolver()
    val surface = Surface.makeRasterN32Premul(320, 200)
    val surfaceBytes = NativeReleaseQueue.reportedPixelBytes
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

    pixelAccounting()
    imageLoads("default settings", 400)
    val interval = NativeReleaseQueue.minPixelCollectIntervalMillis
    NativeReleaseQueue.minPixelCollectIntervalMillis = 0
    imageLoads("collecting after every 8 MB", 400)
    NativeReleaseQueue.collectAfterPixelBytes = 0
    val off = NativeReleaseQueue.pixelCollections
    imageLoads("memory pressure only", 600)
    check("collecting can be turned off", NativeReleaseQueue.pixelCollections == off, "${NativeReleaseQueue.pixelCollections - off} collections")
    NativeReleaseQueue.collectAfterPixelBytes = 8 * KB * KB
    NativeReleaseQueue.minPixelCollectIntervalMillis = interval
    collectGarbage()
    check("no pixel memory left", NativeReleaseQueue.reportedPixelBytes == surfaceBytes, "${NativeReleaseQueue.reportedPixelBytes} bytes")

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
