import kotlinx.coroutines.*
class C(val v: Int) { var eaten = false; fun eat() { eaten = true } }
inline fun <T> List<T>.each(action: (T) -> Unit) { for (i in indices) { val e = get(i); action(e) } }
suspend fun wait1(l: List<C>, d: Boolean) {
  try {
    val r = withTimeoutOrNull(1000) { yield(); 1 }
    if (r != null) { yield(); if (d) { l.each { if (it.v > 1) it.eat() } } else { println("no") } }
  } catch (c: CancellationException) { throw c }
}
fun main() = runBlocking { val l = listOf(C(1), C(4)); wait1(l, true); println(l.map { it.eaten }) }
