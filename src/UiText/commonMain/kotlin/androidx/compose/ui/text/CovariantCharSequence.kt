package androidx.compose.ui.text

/**
 * DOTKT-BUG(covariant-charsequence): a class that implements [CharSequence] directly and narrows the return type of
 * [subSequence] doesn't load at run time. Through this class it does. Remove when DotKt emits the bridge itself.
 */
public abstract class CovariantCharSequence internal constructor() : CharSequence {
    abstract override fun subSequence(startIndex: Int, endIndex: Int): CharSequence
}
