// Compile-check stub (tests/ui-compile): only the API surface androidx.compose.ui uses. Not shipped.
package androidx.lifecycle.viewmodel

public abstract class CreationExtras {
    public interface Key<T>
    internal val map: MutableMap<Key<*>, Any?> = mutableMapOf()
}

public class MutableCreationExtras : CreationExtras() {
    public operator fun <T> set(key: Key<T>, t: T) {
        map[key] = t
    }
}
