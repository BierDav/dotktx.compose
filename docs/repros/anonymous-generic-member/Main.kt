// bir2cir: Nullable owner MainKt: Source generic index 0 does not belong to frame of arity 0. Expected: "a", "3".
interface Scope { val <T> L<T>.current: T }
class L<T>(val f: () -> T)
private val detached = object : Scope { override val <T> L<T>.current: T get() = f() }
fun main() { with(detached) { println(L { "a" }.current); println(L { 3 }.current) } }
