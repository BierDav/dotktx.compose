import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser

// Backend-free parts of ui-graphics: color math, color spaces, matrices, path parsing.
fun main() {
    val c = Color(0xFF3366CCu.toLong().toInt())
    println("argb=" + c.toArgb().toUInt().toString(16))
    println("lerp=" + lerp(Color.Red, Color.Blue, 0.5f).toArgb().toUInt().toString(16))
    println("p3=" + Color.Red.convert(ColorSpaces.DisplayP3))
    val m = Matrix().apply { translate(10f, 20f); scale(2f, 2f) }
    println("map=" + m.map(Offset(1f, 1f)))
    println("size=" + Size(3f, 4f))
    val nodes = PathParser().parsePathString("M0,0 L10,0 L10,10 Z").toNodes()
    println("nodes=" + nodes.size)
}
