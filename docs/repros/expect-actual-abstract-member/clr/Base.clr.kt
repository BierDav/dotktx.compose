package repro

actual sealed class Base actual constructor() {
    abstract val payload: Int          // only the actual declares this member
    actual open fun isSupported(): Boolean = true
}

actual class Leaf actual constructor(private val value: Int) : Base() {
    override val payload: Int get() = value
}
