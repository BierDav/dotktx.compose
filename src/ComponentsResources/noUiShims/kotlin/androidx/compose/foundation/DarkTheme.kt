// DotKtX stub until androidx.compose.foundation is ported: only what ResourceEnvironment.kt uses.
package androidx.compose.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalSystemDarkTheme = staticCompositionLocalOf { false }

@Composable
fun isSystemInDarkTheme(): Boolean = LocalSystemDarkTheme.current
