// Compile-check stub (tests/ui-compile): only the API surface androidx.compose.ui uses. Not shipped.
package androidx.savedstate

public class SavedState internal constructor(internal val values: MutableMap<String, Any?>)

public fun savedState(initialState: Map<String, Any?> = emptyMap()): SavedState = SavedState(initialState.toMutableMap())

public class SavedStateReader internal constructor(private val source: SavedState) {
    public fun toMap(): Map<String, Any?> = source.values.toMap()
}

@Suppress("NOTHING_TO_INLINE")
public inline fun <T> SavedState.read(block: SavedStateReader.() -> T): T = SavedStateReader(this).block()

public class SavedStateRegistry internal constructor() {
    private val restored = mutableMapOf<String, SavedState>()
    private val providers = mutableMapOf<String, SavedStateProvider>()

    public fun interface SavedStateProvider {
        public fun saveState(): SavedState
    }

    public fun consumeRestoredStateForKey(key: String): SavedState? = restored.remove(key)

    public fun registerSavedStateProvider(key: String, provider: SavedStateProvider) {
        providers[key] = provider
    }

    public fun unregisterSavedStateProvider(key: String) {
        providers.remove(key)
    }
}

public interface SavedStateRegistryOwner : androidx.lifecycle.LifecycleOwner {
    public val savedStateRegistry: SavedStateRegistry
}

public class SavedStateRegistryController private constructor(public val savedStateRegistry: SavedStateRegistry) {
    public fun performAttach() {}
    public fun performRestore(savedState: SavedState?) {}
    public fun performSave(outBundle: SavedState) {}

    public companion object {
        public fun create(owner: SavedStateRegistryOwner): SavedStateRegistryController =
            SavedStateRegistryController(SavedStateRegistry())
    }
}
