// DotKtX stub until androidx.compose.ui is ported: only what ResourceEnvironment.kt uses.
package androidx.compose.ui.text.intl

class Locale internal constructor(private val tag: String) {
    val language: String get() = tag.split('-').getOrElse(0) { "" }
    val script: String get() = tag.split('-').drop(1).firstOrNull { it.length == 4 } ?: ""
    val region: String get() = tag.split('-').drop(1).firstOrNull { it.length != 4 } ?: ""

    override fun equals(other: Any?): Boolean = other is Locale && other.tag == tag
    override fun hashCode(): Int = tag.hashCode()
    override fun toString(): String = tag

    companion object {
        val current: Locale get() = Locale(platformLocaleTag())
    }
}

// Actual in noUiShimsClr/ (CLR fragment): CultureInfo.CurrentUICulture.Name.
internal expect fun platformLocaleTag(): String
