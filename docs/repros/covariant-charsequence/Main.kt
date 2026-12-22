// TypeLoadException: Method 'subSequence' in type 'S' does not have an implementation. Expected: "el", "he".
class S(val t: String) : CharSequence {
    override val length: Int get() = t.length
    override fun get(index: Int): Char = t[index]
    override fun subSequence(startIndex: Int, endIndex: Int): S = S(t.substring(startIndex, endIndex))
    override fun toString() = t
}
fun main() { val s = S("hello"); println(s.subSequence(1, 3).t); val c: CharSequence = s; println(c.subSequence(0, 2)) }
