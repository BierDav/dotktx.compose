// DotKtX stub until androidx.compose.ui is ported (CLR fragment of noUiShims/.../Locale.kt).
package androidx.compose.ui.text.intl

internal actual fun platformLocaleTag(): String = System.Globalization.CultureInfo.CurrentUICulture.Name
