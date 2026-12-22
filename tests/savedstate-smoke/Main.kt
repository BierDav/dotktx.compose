// Values written to a SavedState come back, by each getter, also when they are missing.
import androidx.savedstate.read
import androidx.savedstate.savedState

var failures = 0

fun check(name: String, actual: Any?, expected: Any?) {
    val ok = actual == expected
    if (!ok) failures++
    println("${if (ok) "ok  " else "FAIL"} $name${if (ok) "" else ": $actual, expected $expected"}")
}

fun main() {
    val state = savedState {
        putCharSequence("text", "z")
        putCharSequenceArray("texts", arrayOf<CharSequence>("x", "y"))
        putStringArray("strings", arrayOf("p"))
        putInt("int", 5)
    }
    state.read {
        check("CharSequence", getCharSequence("text").toString(), "z")
        check("CharSequence or null", getCharSequenceOrNull("text")?.toString(), "z")
        check("missing CharSequence", getCharSequenceOrNull("int"), null)
        check("CharSequence array", getCharSequenceArray("texts").joinToString(), "x, y")
        check("CharSequence array or null", getCharSequenceArrayOrNull("texts")?.joinToString(), "x, y")
        check("missing CharSequence array", getCharSequenceArrayOrNull("int") == null, true)
        check("String array", getStringArray("strings").joinToString(), "p")
        check("Int", getIntOrNull("int"), 5)
        check("missing Int", getIntOrNull("text"), null)
    }
    println(if (failures == 0) "savedstate-smoke OK" else "savedstate-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("savedstate-smoke failed")
}
