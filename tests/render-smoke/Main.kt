// First pixels: a ComposeScene with Box, BasicText and a clickable, drawn into a Skia raster surface.
// Checks background, box and text pixels, then that Enter on the focused clickable recomposes and repaints.
// Usage: render-smoke <font.ttf> [<out.png>]
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Surface

const val W = 320
const val H = 200
val queue = ArrayDeque<() -> Unit>()
var frameTime = 0L
var failures = 0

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

fun draw(host: ClrComposeHost, surface: Surface): Bitmap {
    repeat(3) {
        while (queue.isNotEmpty()) queue.removeFirst()()
        frameTime += 16_000_000L
        surface.canvas.clear(0)
        host.render(surface.canvas, frameTime)
    }
    val bitmap = Bitmap()
    bitmap.allocN32Pixels(W, H, false)
    surface.readPixels(bitmap, 0, 0)
    return bitmap
}

fun main(args: Array<String>) {
    val raw = System.IO.File.ReadAllBytes(args[0])
    val family = FontFamily(Font("smoke-font", ByteArray(raw.size) { raw[it].toByte() }, FontWeight.Normal))
    val surface = Surface.makeRasterN32Premul(W, H)
    val host = ClrComposeHost(post = { queue.addLast(it) }, widthPx = W, heightPx = H)
    val button = FocusRequester()
    host.setContent {
        var clicks by remember { mutableStateOf(0) }
        LaunchedEffect(Unit) { button.requestFocus() }
        Box(Modifier.fillMaxSize().background(Color.White)) {
            Box(
                Modifier.offset(20.dp, 20.dp).size(80.dp, 60.dp)
                    .background(if (clicks == 0) Color.Red else Color.Green)
                    .focusRequester(button)
                    .clickable(interactionSource = null, indication = null) { clicks++ }
            )
            BasicText(
                text = "clicks $clicks",
                modifier = Modifier.offset(20.dp, 120.dp),
                style = TextStyle(color = Color.Black, fontFamily = family, fontSize = 32.sp),
            )
        }
    }

    var bitmap = draw(host, surface)
    checkPixel("background", bitmap, 5, 5, Color.White)
    checkPixel("box", bitmap, 60, 50, Color.Red)
    checkPixel("box left edge outside", bitmap, 19, 50, Color.White)
    checkPixel("box left edge inside", bitmap, 20, 50, Color.Red)
    val before = inked(bitmap, 20..200, 120..170, Color.White)
    check("text is drawn", before in 200..6000, "$before inked pixels")
    check("nothing right of the text", inked(bitmap, 250..319, 120..170, Color.White) == 0)

    val consumed = host.sendKey(Key.Enter.keyCode, down = true) or host.sendKey(Key.Enter.keyCode, down = false)
    check("Enter is consumed by the clickable", consumed)
    val textBefore = bitmap
    bitmap = draw(host, surface)
    checkPixel("box after Enter", bitmap, 60, 50, Color.Green)
    var changed = 0
    for (y in 120..170) for (x in 20..200) if (bitmap.getColor(x, y) != textBefore.getColor(x, y)) changed++
    check("text repaints after Enter", changed > 20, "$changed pixels changed")

    if (args.size > 1) {
        val png = surface.makeImageSnapshot().encodeToData()!!.bytes
        System.IO.File.WriteAllBytes(args[1], UByteArray(png.size) { png[it].toUByte() })
    }
    host.close()
    println(if (failures == 0) "render-smoke OK" else "render-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("render-smoke failed")
}
