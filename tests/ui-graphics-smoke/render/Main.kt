import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SkikoGraphics
import androidx.compose.ui.graphics.asComposeCanvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.platform.PlatformGraphicsRegistry
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.jetbrains.skia.Surface

fun hex(argb: Int) = argb.toUInt().toString(16).padStart(8, '0')

var failures = 0
fun check(name: String, actual: Int, expected: Color) {
    val ok = actual == expected.toArgb()
    if (!ok) failures++
    println("${if (ok) "ok  " else "FAIL"} $name: ${hex(actual)} (expected ${hex(expected.toArgb())})")
}

@OptIn(InternalComposeUiApi::class)
fun main() {
    PlatformGraphicsRegistry.register(SkikoGraphics)

    // 1. Skia raster surface, drawn through the Compose Canvas wrapper and a DrawScope.
    val surface = Surface.makeRasterN32Premul(64, 64)
    val canvas: Canvas = surface.canvas.asComposeCanvas()
    canvas.drawRect(0f, 0f, 64f, 64f, Paint().apply { color = Color.White })
    canvas.drawRect(0f, 0f, 32f, 32f, Paint().apply { color = Color.Red })
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(64f, 64f)) {
        drawCircle(Color.Blue, radius = 8f, center = Offset(48f, 48f))
        val p = Path().apply { moveTo(32f, 0f); lineTo(64f, 0f); lineTo(64f, 32f); lineTo(32f, 32f); close() }
        drawPath(p, Color.Green)
    }
    val bmp = org.jetbrains.skia.Bitmap()
    bmp.allocN32Pixels(64, 64, false)
    surface.readPixels(bmp, 0, 0)
    check("surface red rect", bmp.getColor(10, 10), Color.Red)
    check("surface path", bmp.getColor(50, 10), Color.Green)
    check("surface circle", bmp.getColor(48, 48), Color.Blue)
    check("surface background", bmp.getColor(10, 50), Color.White)

    // 2. Compose ImageBitmap + Canvas(ImageBitmap), read back through toPixelMap().
    val image = ImageBitmap(16, 16)
    val c2 = Canvas(image)
    c2.drawRect(0f, 0f, 16f, 16f, Paint().apply { color = Color.Yellow })
    c2.drawRect(8f, 8f, 16f, 16f, Paint().apply { color = Color.Magenta })
    val pm = image.toPixelMap()
    check("image yellow", pm[2, 2].toArgb(), Color.Yellow)
    check("image magenta", pm[12, 12].toArgb(), Color.Magenta)

    println(if (failures == 0) "ui-graphics-smoke: PASS" else "ui-graphics-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("$failures pixel checks failed")
}
