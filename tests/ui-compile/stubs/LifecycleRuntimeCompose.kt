// Compile-check stub (tests/ui-compile): only the API surface androidx.compose.ui uses. Not shipped.
package androidx.lifecycle.compose

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.LifecycleOwner

public val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner> =
    staticCompositionLocalOf { error("CompositionLocal LocalLifecycleOwner not present") }
