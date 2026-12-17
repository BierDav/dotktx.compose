import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.roundToInt

private fun Color.hex(): String = toArgb().toUInt().toString(16)

fun main() {
    val light = lightColorScheme()
    val dark = darkColorScheme()
    println("light primary ${light.primary.hex()} onPrimary ${light.onPrimary.hex()}")
    println("dark primary ${dark.primary.hex()} surface ${dark.surface.hex()}")
    println("bodyLarge ${Typography().bodyLarge.fontSize}")
    println("shapes ${Shapes().medium != Shapes().large}")
    for (icon in listOf(Icons.Rounded.PlayArrow, Icons.Rounded.Cast, Icons.AutoMirrored.Rounded.ArrowBack)) {
        println("icon ${icon.name} ${icon.defaultWidth} ${icon.viewportWidth.roundToInt()} mirrored=${icon.autoMirror}")
    }
    val square = RoundedPolygon(numVertices = 4, radius = 1f)
    println("polygon bounds ${square.calculateBounds().map { it.roundToInt() }}")
}
