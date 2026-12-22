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

package androidx.compose.ui.text.platform

import androidx.compose.ui.text.PlatformStringDelegate
import androidx.compose.ui.text.intl.Locale

internal class ClrStringDelegate : PlatformStringDelegate {
    override fun toUpperCase(string: String, locale: Locale): String =
        // .NET maps one char to one char and leaves ß alone; every other Compose target writes SS.
        locale.platformLocale.TextInfo.ToUpper(string.replace("ß", "SS"))

    override fun toLowerCase(string: String, locale: Locale): String =
        locale.platformLocale.TextInfo.ToLower(string)

    override fun capitalize(string: String, locale: Locale): String =
        string.replaceFirstChar {
            if (it.isLowerCase()) {
                val upper = locale.platformLocale.TextInfo.ToUpper(it.toString())
                if (upper.length > 1 && it != '\u0149') upper[0] + upper.substring(1).lowercase()
                else if (upper.length > 1) upper
                else it.titlecaseChar().toString()
            } else {
                it.toString()
            }
        }

    override fun decapitalize(string: String, locale: Locale): String =
        string.replaceFirstChar { locale.platformLocale.TextInfo.ToLower(it.toString()) }
}

internal actual fun ActualStringDelegate(): PlatformStringDelegate = ClrStringDelegate()
