// First pixels: a ComposeScene with Box, BasicText and a clickable, drawn into a Skia raster surface.
// Checks background, box and text pixels, then that each of two Enter presses on the focused clickable, three mouse
// clicks and two taps recompose and repaint. Repeated, because a gesture or frame loop may work only once. At the end,
// that close() frees the Skia objects of its scene, not a later garbage collection.
// Usage: render-smoke <font.ttf> [<out.png>]
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.host.ClrComposeHost
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Surface
import org.jetbrains.skia.impl.NativeReleaseQueue

const val W = 320
const val H = 200
val queue = UiQueue()
var frameTime = 0L
var failures = 0
val colors = listOf(Color.Red, Color.Green, Color.Blue)

fun hex(argb: Int) = argb.toUInt().toString(16).padStart(8, '0')

fun check(name: String, ok: Boolean, detail: String = "") {
    if (!ok) failures++
    println("${if (ok) "ok  " else "FAIL"} $name${if (ok) "" else ": $detail"}")
}

fun checkPixel(name: String, bitmap: Bitmap, x: Int, y: Int, expected: Color) {
    val actual = bitmap.getColor(x, y)
    check(name, actual == expected.toArgb(), "${hex(actual)}, expected ${hex(expected.toArgb())}")
}

/** Pixels in the rectangle that differ from [background]: the glyphs. */
fun inked(bitmap: Bitmap, xs: IntRange, ys: IntRange, background: Color): Int {
    var n = 0
    for (y in ys) for (x in xs) if (bitmap.getColor(x, y) != background.toArgb()) n++
    return n
}

var ticker by mutableStateOf(0)

fun frame(host: ClrComposeHost, surface: Surface) {
    queue.drain()
    frameTime += 16_000_000L
    surface.canvas.clear(0)
    host.render(surface.canvas, frameTime)
}

fun draw(host: ClrComposeHost, surface: Surface): Bitmap {
    repeat(3) { frame(host, surface) }
    val bitmap = Bitmap()
    bitmap.allocN32Pixels(W, H, false)
    surface.readPixels(bitmap, 0, 0)
    return bitmap
}

@Composable
fun Screen(button: FocusRequester, family: FontFamily) {
    var clicks by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) { button.requestFocus() }
    Box(Modifier.fillMaxSize().background(Color.White)) {
        Box(
            Modifier.offset(20.dp, 20.dp).size(80.dp, 60.dp)
                .background(colors[clicks % colors.size])
                .focusRequester(button)
                .clickable(interactionSource = null, indication = null) { clicks++ }
        )
        BasicText(
            text = if (ticker == 0) "clicks $clicks" else "frame $ticker",
            modifier = Modifier.offset(20.dp, 120.dp),
            style = TextStyle(color = Color.Black, fontFamily = family, fontSize = 32.sp),
        )
    }
}

/** Opens, draws and closes a scene. Returns the live Skia objects while it was open and right after close(). */
fun openAndClose(surface: Surface, family: FontFamily): Pair<Int, Int> {
    val host = ClrComposeHost(post = { queue.post(it) }, widthPx = W, heightPx = H)
    val button = FocusRequester()
    host.setContent { Screen(button, family) }
    for (i in 1..20) { ticker = i; frame(host, surface) }
    val open = NativeReleaseQueue.liveCount
    host.close()
    return Pair(open, NativeReleaseQueue.liveCount)
}

fun main(args: Array<String>) {
    val raw = System.IO.File.ReadAllBytes(args[0])
    val family = FontFamily(Font("smoke-font", ByteArray(raw.size) { raw[it].toByte() }, FontWeight.Normal))
    val surface = Surface.makeRasterN32Premul(W, H)
    val host = ClrComposeHost(post = { queue.post(it) }, widthPx = W, heightPx = H)
    val button = FocusRequester()
    host.setContent { Screen(button, family) }

    var bitmap = draw(host, surface)
    checkPixel("background", bitmap, 5, 5, Color.White)
    checkPixel("box", bitmap, 60, 50, Color.Red)
    checkPixel("box left edge outside", bitmap, 19, 50, Color.White)
    checkPixel("box left edge inside", bitmap, 20, 50, Color.Red)
    val before = inked(bitmap, 20..200, 120..170, Color.White)
    check("text is drawn", before in 200..6000, "$before inked pixels")
    check("nothing right of the text", inked(bitmap, 250..319, 120..170, Color.White) == 0)

    var clicks = 0
    fun expectClick(name: String, input: () -> Unit) {
        val textBefore = bitmap
        input()
        clicks++
        bitmap = draw(host, surface)
        checkPixel("$name: box", bitmap, 60, 50, colors[clicks % colors.size])
        var changed = 0
        for (y in 120..170) for (x in 20..200) if (bitmap.getColor(x, y) != textBefore.getColor(x, y)) changed++
        check("$name: text repaints", changed > 20, "$changed pixels changed")
    }
    for (n in 1..2) expectClick("Enter $n") {
        val down = host.sendKey(Key.Enter.keyCode, down = true)
        val up = host.sendKey(Key.Enter.keyCode, down = false)
        check("Enter $n is consumed", down || up)
    }
    fun press(type: PointerType, x: Float, y: Float) {
        val t = frameTime / 1_000_000L
        if (type == PointerType.Mouse) host.sendPointer(PointerEventType.Move, x, y, t, type)
        host.sendPointer(PointerEventType.Press, x, y, t + 10, type)
        host.sendPointer(PointerEventType.Release, x, y, t + 60, type)
    }
    for (n in 1..3) expectClick("mouse click $n") { press(PointerType.Mouse, 60f, 50f) }
    for (n in 1..2) expectClick("tap $n") { press(PointerType.Touch, 60f, 50f) }
    press(PointerType.Mouse, 200f, 50f)
    bitmap = draw(host, surface)
    checkPixel("click outside does nothing", bitmap, 60, 50, colors[clicks % colors.size])

    // Text that changes every frame: recomposed, laid out, recorded and drawn, never closed by hand.
    val leaks = LeakCheck("3000 frames of changing text")
    leaks.run(3000, 16_000L) { ticker = it; frame(host, surface) }
    failures += leaks.failures

    if (args.size > 1) {
        val png = surface.makeImageSnapshot().encodeToData()!!.bytes
        System.IO.File.WriteAllBytes(args[1], UByteArray(png.size) { png[it].toUByte() })
    }
    host.close()

    // Compose keeps the fonts of the last 16 scenes in a global cache (GlobalTypefaceRequestCache), so what is left
    // grows by a font collection, a font provider and a typeface per scene until that cache is full.
    val scenes = List(40) { openAndClose(surface, family) }
    val left = scenes.map { it.second }
    val perScene = left.zipWithNext { a, b -> b - a }
    println("     live Skia objects after close(): $left")
    check("close() frees the scene's Skia objects", perScene.all { it <= 3 } && scenes.all { it.first - it.second > 40 }, scenes.toString())
    check("what is left is limited", left[39] == left[25], left.toString())
    println(if (failures == 0) "render-smoke OK" else "render-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("render-smoke failed")
}
