// Expected: 2 for lambda and ref, 4, 4, 2. DotKt 0.9.41: InvalidCastException for all but the lambda.
fun interface H { fun h(i: Int): Int }
fun use(h: H) = h.h(1)
fun twice(i: Int) = i * 2
fun viaValue(f: (Int) -> Int) = use(f)
fun viaCtor(f: (Int) -> Int) = use(H(f))
fun t(n: String, f: () -> Any) = println(n + " " + try { f() } catch (e: Throwable) { e::class.simpleName })
fun main() { t("lambda") { use { it + 1 } }; t("ref") { use(::twice) }; t("value") { viaValue { it + 3 } }; t("ctor") { viaCtor { it + 3 } }; t("ctorref") { use(H(::twice)) } }
