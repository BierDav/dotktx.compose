import org.jetbrains.skia.*

// Raster smoke test: draws shapes and text on a CPU surface, checks pixels, encodes PNG.
fun main() {
    val surface = Surface.makeRasterN32Premul(64, 64)
    val canvas = surface.canvas
    canvas.clear(Color.WHITE)
    val paint = Paint().apply { color = Color.RED; isAntiAlias = false }
    canvas.drawRect(Rect.makeXYWH(8f, 8f, 16f, 16f), paint)
    paint.color = Color.BLUE
    canvas.drawCircle(44f, 44f, 10f, paint)
    val font = Font(Typeface.makeEmpty(), 12f)
    paint.color = Color.BLACK
    canvas.drawString("Hi", 2f, 60f, font, paint)

    val image = surface.makeImageSnapshot()
    val bitmap = Bitmap.makeFromImage(image)
    check(bitmap.getColor(10, 10) == Color.RED) { "expected red at (10,10), got ${bitmap.getColor(10, 10).toUInt().toString(16)}" }
    check(bitmap.getColor(44, 44) == Color.BLUE) { "expected blue at (44,44)" }
    check(bitmap.getColor(60, 2) == Color.WHITE) { "expected white at (60,2)" }
    println("pixels ok")

    val png = image.encodeToData(EncodedImageFormat.PNG) ?: error("PNG encoding failed")
    val bytes = png.bytes
    check(bytes.size > 100) { "PNG too small: ${bytes.size}" }
    check(bytes[1] == 'P'.code.toByte() && bytes[2] == 'N'.code.toByte() && bytes[3] == 'G'.code.toByte()) { "not a PNG" }
    println("png ok ${bytes.size} bytes")
    paint.close()
    surface.close()
    println("skiko smoke ok")
}
