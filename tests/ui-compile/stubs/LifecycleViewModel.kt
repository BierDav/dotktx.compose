// Compile-check stub (tests/ui-compile): only the API surface androidx.compose.ui uses. Not shipped.
package androidx.lifecycle

import androidx.lifecycle.viewmodel.CreationExtras

public open class ViewModelStore {
    public fun clear() {}
}

public interface ViewModelStoreOwner {
    public val viewModelStore: ViewModelStore
}

public interface ViewModelProviderFactory

public interface HasDefaultViewModelProviderFactory {
    public val defaultViewModelProviderFactory: ViewModelProviderFactory
    public val defaultViewModelCreationExtras: CreationExtras
}

public val VIEW_MODEL_STORE_OWNER_KEY: CreationExtras.Key<ViewModelStoreOwner> = object : CreationExtras.Key<ViewModelStoreOwner> {}
