// DotKtX stub until androidx.compose.ui is ported: only what ResourceEnvironment.kt uses.
package androidx.compose.ui.platform

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Density

val LocalDensity = staticCompositionLocalOf<Density> { Density(1f) }
