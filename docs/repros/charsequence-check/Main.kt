fun t(name: String, f: () -> Any?) { println(name + ": " + try { f() } catch (e: Throwable) { e.toString().take(120) }) }
class Own : CharSequence { override val length = 1; override fun get(index: Int) = 'o'; override fun subSequence(startIndex: Int, endIndex: Int): CharSequence = this; override fun toString() = "own" }
fun main() {
    val s: Any? = "x"; val o: Any? = Own(); val m = HashMap<String, Any?>(); m["s"] = s; m["a"] = arrayOf<CharSequence>("p", "q")
    t("is") { s is CharSequence }; t("as?") { s as? CharSequence }; t("as") { s as CharSequence }
    t("own is") { o is CharSequence }; t("own as?") { o as? CharSequence }
    t("map as?") { m["s"] as? CharSequence }; t("map is") { m["s"] is CharSequence }
    t("when") { when (s) { is CharSequence -> s.length; else -> -1 } }
    t("array as?") { (m["a"] as? Array<CharSequence>)?.size }; t("array String as?") { (m["a"] as? Array<String>)?.size }
    t("array type") { (m["a"] as Any)::class.simpleName }
}
