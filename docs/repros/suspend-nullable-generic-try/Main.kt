// bir2cir: Unconsumed lowering fact on BirCallInstance (the call of t in orNull).
import kotlinx.coroutines.*
interface S { suspend fun <T> orNull(ms: Long, block: suspend S.() -> T): T?; suspend fun <T> t(ms: Long, block: suspend S.() -> T): T }
class Outer { inner class C<R>(val x: R) : S {
    override suspend fun <T> orNull(ms: Long, block: suspend S.() -> T): T? { return try { t(ms, block) } catch (_: IllegalStateException) { null } }
    override suspend fun <T> t(ms: Long, block: suspend S.() -> T): T { try { delay(1); if (ms == 0L) throw IllegalStateException("t"); return block() } finally { print("f ") } }
} }
fun main() { runBlocking { val c = Outer().C("r"); for (i in 0L..1L) { println(c.orNull(i) { yield(); "s" }); println(c.orNull(i) { yield(); 7 }); println(c.orNull(i) { yield() } == null) } } }
