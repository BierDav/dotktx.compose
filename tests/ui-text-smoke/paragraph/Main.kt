import androidx.compose.ui.platform.registerSkikoComposeImplementation
import androidx.compose.ui.text.Paragraph
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// Usage: paragraph <path to a .ttf>
fun main(args: Array<String>) {
    registerSkikoComposeImplementation()

    val raw = System.IO.File.ReadAllBytes(args[0])
    val bytes = ByteArray(raw.size) { raw[it].toByte() }
    val family = FontFamily(Font("smoke-font", bytes, FontWeight.Normal))
    val resolver = createFontFamilyResolver()

    val text = "The quick brown fox jumps over the lazy dog"
    val style = TextStyle(fontFamily = family, fontSize = 20.sp)
    val density = Density(1f)
    val locales = LocaleList(Locale("en-US"))

    val oneLine = Paragraph(text, style, Constraints(maxWidth = 10_000), density, resolver, locales)
    println("single: lines=${oneLine.lineCount} width>0=${oneLine.maxIntrinsicWidth > 0f} height>0=${oneLine.height > 0f}")

    val wrapped = Paragraph(text, style, Constraints(maxWidth = 150), density, resolver, locales)
    println("wrapped: lines>1=${wrapped.lineCount > 1} width=${wrapped.width.roundToInt()} taller=${wrapped.height > oneLine.height}")
    println("metrics: intrinsic=${oneLine.maxIntrinsicWidth} height=${oneLine.height} baseline=${oneLine.firstBaseline} lines=${wrapped.lineCount}")
    println("line0: 0..${wrapped.getLineEnd(0)} offsetAt(5,5)=${wrapped.getOffsetForPosition(androidx.compose.ui.geometry.Offset(5f, 5f))}")
    println("ok")
}
