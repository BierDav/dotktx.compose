// Compile-check stub (tests/ui-compile): only the API surface androidx.compose.ui uses. Not shipped.
package androidx.lifecycle

import androidx.lifecycle.viewmodel.CreationExtras
import androidx.savedstate.SavedStateRegistryOwner

public class SavedStateViewModelFactory : ViewModelProviderFactory

public val SAVED_STATE_REGISTRY_OWNER_KEY: CreationExtras.Key<SavedStateRegistryOwner> = object : CreationExtras.Key<SavedStateRegistryOwner> {}

public fun <T> T.enableSavedStateHandles() where T : SavedStateRegistryOwner, T : ViewModelStoreOwner {}
