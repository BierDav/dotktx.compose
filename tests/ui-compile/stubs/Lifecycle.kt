// Compile-check stub (tests/ui-compile): only the API surface androidx.compose.ui uses. Not shipped.
package androidx.lifecycle

public abstract class Lifecycle {
    public enum class State { DESTROYED, INITIALIZED, CREATED, STARTED, RESUMED }
    public abstract val currentState: State
}

public interface LifecycleOwner {
    public val lifecycle: Lifecycle
}
