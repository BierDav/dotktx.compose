/*
 * Copyright 2024 JetBrains s.r.o. and respective authors and developers.
 * Use of this source code is governed by the Apache 2.0 license.
 *
 * CLR actual for DotKtX Compose resources.
 */

package org.jetbrains.compose.resources

// Non-composable environment from the current UI culture. Theme and density are unknown without a
// window; a host can override the composable environment through LocalComposeEnvironment.
internal actual fun getSystemEnvironment(): ResourceEnvironment {
    val culture = System.Globalization.CultureInfo.CurrentUICulture
    val parts = culture.Name.split('-')
    val language = parts.getOrElse(0) { "" }
    var script = ""
    var region = ""
    for (part in parts.drop(1)) {
        if (part.length == 4) script = part else if (region.isEmpty()) region = part
    }
    return ResourceEnvironment(
        language = LanguageQualifier(language),
        script = ScriptQualifier(script),
        region = RegionQualifier(region),
        theme = ThemeQualifier.selectByValue(false),
        density = DensityQualifier.MDPI
    )
}
