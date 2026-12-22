// InvalidProgramException in q. Expected: 7, -2147483648, 7, -5, null, 4, 3.
class D(val m: Map<String, Int>) { fun calc(s: String): Int = m[s] ?: -5 }
fun q(d: D?, m: Map<String, Int>, k: String): Int = d?.calc(k) ?: m[k] ?: Int.MIN_VALUE
fun r(a: Int?, b: Int?): Int? = a ?: b
fun main() { val m = mapOf("a" to 7); println(q(null, m, "a")); println(q(null, m, "z")); println(q(D(m), m, "a")); println(q(D(m), m, "z")); println(r(null, null)); println(r(null, 4)); println(r(3, null)) }
