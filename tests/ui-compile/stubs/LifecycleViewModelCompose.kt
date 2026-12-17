// Compile-check stub (tests/ui-compile): only the API surface androidx.compose.ui uses. Not shipped.
package androidx.lifecycle.viewmodel.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.HostDefaultKey
import androidx.lifecycle.ViewModelStoreOwner

public val ViewModelStoreOwnerHostDefaultKey: HostDefaultKey<ViewModelStoreOwner?> =
    object : HostDefaultKey<ViewModelStoreOwner?> {}

public object LocalViewModelStoreOwner {
    public val current: ViewModelStoreOwner?
        @Composable get() = null
}
