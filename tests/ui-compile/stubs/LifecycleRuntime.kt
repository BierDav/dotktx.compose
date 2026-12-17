// Compile-check stub (tests/ui-compile): only the API surface androidx.compose.ui uses. Not shipped.
package androidx.lifecycle

public open class LifecycleRegistry(owner: LifecycleOwner) : Lifecycle() {
    override var currentState: State = State.INITIALIZED

    public companion object {
        public fun createUnsafe(owner: LifecycleOwner): LifecycleRegistry = LifecycleRegistry(owner)
    }
}
