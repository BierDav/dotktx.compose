import kotlinx.coroutines.*
inline fun <T> List<T>.each(action: (T) -> Unit) { for (i in indices) action(get(i)) }
fun main() = runBlocking { println(a(listOf("x", "yy", "x"))) }
inline fun <T, K> List<T>.f(sel: (T) -> K): Int { var n = 0; each { e -> val key = sel(e); if (key != null) n++ }; return n }
suspend fun a(l: List<String>): Int { val s = l.f { it }; yield(); return s }
