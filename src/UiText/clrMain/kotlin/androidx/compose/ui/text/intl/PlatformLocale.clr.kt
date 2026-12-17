/*
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package androidx.compose.ui.text.intl

import androidx.compose.runtime.Immutable
import androidx.compose.ui.InternalComposeUiApi
import System.Globalization.CultureInfo

/** CLR actual backed by [CultureInfo]; on Tizen the current culture follows the TV's system language. */
@Immutable
actual class Locale internal constructor(internal val platformLocale: CultureInfo) {
    private val languageTag: String =
        platformLocale.Name.ifEmpty { FALLBACK_LANGUAGE_TAG }

    actual val language: String
        get() = platformLocale.TwoLetterISOLanguageName.let { if (it == "iv") "" else it }

    actual val script: String
        get() = subtagOf { it.length == 4 && it.all(Char::isLetter) }

    actual val region: String
        get() = subtagOf { (it.length == 2 && it.all(Char::isLetter)) || (it.length == 3 && it.all(Char::isDigit)) }

    // CultureInfo has no script/region accessors that work for neutral cultures; parse the BCP 47 name.
    private inline fun subtagOf(predicate: (String) -> Boolean): String =
        languageTag.split('-').drop(1).firstOrNull(predicate)?.let {
            if (it.length == 4) it.lowercase().replaceFirstChar(Char::uppercaseChar) else it.uppercase()
        }.orEmpty()

    actual fun toLanguageTag(): String = languageTag

    actual override operator fun equals(other: Any?): Boolean {
        if (other == null) return false
        if (other !is Locale) return false
        if (this === other) return true
        return toLanguageTag() == other.toLanguageTag()
    }

    actual override fun hashCode(): Int = toLanguageTag().hashCode()

    actual override fun toString(): String = toLanguageTag()

    actual companion object {
        actual val current: Locale
            get() = platformLocaleDelegate.current[0]
    }

    actual constructor(languageTag: String) : this(cultureFor(languageTag))
}

private const val FALLBACK_LANGUAGE_TAG = "en-001"

private fun cultureFor(languageTag: String): CultureInfo =
    try {
        CultureInfo.GetCultureInfo(languageTag)
    } catch (_: Throwable) {
        // Invariant-globalization mode (or an unknown tag) throws; keep the tag as a custom culture name.
        CultureInfo.InvariantCulture
    }

internal actual fun createPlatformLocaleDelegate(): PlatformLocaleDelegate = ClrPlatformLocaleDelegate()

private class ClrPlatformLocaleDelegate : PlatformLocaleDelegate {
    @Deprecated("See PlatformLocaleDelegate.current")
    override val current: LocaleList
        get() {
            val culture = CultureInfo.CurrentUICulture
            val locale =
                if (culture.Name.isEmpty()) Locale(cultureFor(FALLBACK_LANGUAGE_TAG)) else Locale(culture)
            return LocaleList(listOf(locale))
        }
}

// Same list as the JVM/web actuals (java.awt.ComponentOrientation); CultureInfo.TextInfo.IsRightToLeft
// would need ICU data, which a Tizen TPK may run without (InvariantGlobalization).
private val rtlLanguagesSet = setOf("ar", "fa", "he", "iw", "ji", "ur", "yi")

@InternalComposeUiApi
fun Locale.isRtl(): Boolean = this.language in rtlLanguagesSet
