fun p(n: String, expected: Any?, f: () -> Any?) { val r = runCatching(f); println((if (r.getOrNull() == expected) "ok   " else "BAD  ") + n + " -> " + (r.exceptionOrNull()?.toString()?.lines()?.first() ?: r.getOrNull())) }
class B { val z = A.x + 1 }
object A { val x = 41; val b = B() }
class D(val n: Int) { val first = n == 0 || n == Zero.n; companion object { val Zero = D(0); val One = D(1) } }
class E(val n: Int) { val k = Base + n; companion object { val Base = 10; val One = E(1) } }
class G(val n: Int) { val k = base() + n; companion object { fun base() = 7; val One = G(1) } }
class H(val n: Int) { val k = Base + n; companion object { const val Base = 10; val One = H(1) } }
enum class C(val v: Int) { X(1), Y(2); companion object { val all = entries.map { it.v } } }
fun main() {
    p("object", 42) { A.b.z }; p("companion instance", false) { D.One.first }; p("companion val", 11) { E.One.k }
    p("companion fun", 8) { G.One.k }; p("companion const", 11) { H.One.k }; p("enum", listOf(1, 2)) { C.all }
}
