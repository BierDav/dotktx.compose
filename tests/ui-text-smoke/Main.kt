import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.isRtl
import androidx.compose.ui.text.platform.LoadedFont
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp

fun main() {
    val text = buildAnnotatedString {
        append("Hello, ")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Quay") }
        append("!")
    }
    println("text=${text.text} spans=${text.spanStyles.size} bold=${text.spanStyles[0].start}..${text.spanStyles[0].end}")

    val merged = TextStyle(fontSize = 16.sp).merge(TextStyle(fontWeight = FontWeight.Medium, textAlign = TextAlign.Center))
    println("style fontSize=${merged.fontSize} weight=${merged.fontWeight?.weight} align=${merged.textAlign}")

    val de = Locale("de-AT")
    println("locale language=${de.language} region=${de.region} tag=${de.toLanguageTag()} rtl=${de.isRtl()}")
    println("locale ar rtl=${Locale("ar").isRtl()}")
    println("upper=${AnnotatedString("straße").toUpperCase(de).text}")

    // Bundled fonts on Tizen are loaded from bytes (Quay ships Google Sans).
    val bytes = ByteArray(16)
    val family = FontFamily(LoadedFont("GoogleSans-Regular", { bytes }, FontWeight.Normal, FontStyle.Normal))
    println("family=${family::class.simpleName}")
    println("ok")
}
