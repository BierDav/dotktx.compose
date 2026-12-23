package androidx.kruth

import kotlin.reflect.KClass

fun fail(message: String): Nothing = throw AssertionError(message)

/** Arrays compare and print by their content; whole numbers by value, whatever their type (as in Truth). */
@PublishedApi
internal fun plain(value: Any?): Any? = when (value) {
    is Int -> value.toLong()
    is Short -> value.toLong()
    is Byte -> value.toLong()
    is ByteArray -> value.map { it.toLong() }
    is IntArray -> value.map { it.toLong() }
    is LongArray -> value.toList()
    is Array<*> -> value.map { plain(it) }
    is List<*> -> value.map { plain(it) }
    else -> value
}

open class Subject<T>(val actual: T, val message: String? = null) {
    @PublishedApi
    internal fun failed(text: String): Nothing = fail((if (message == null) "" else "$message: ") + text)

    fun isEqualTo(expected: Any?) {
        if (plain(expected) != plain(actual)) failed("expected <${plain(expected)}> but was <${plain(actual)}>")
    }

    fun isNotEqualTo(unexpected: Any?) {
        if (plain(unexpected) == plain(actual)) failed("expected anything but <${plain(actual)}>")
    }

    fun isNull() {
        if (actual != null) failed("expected null but was <${plain(actual)}>")
    }

    fun isNotNull() {
        if (actual == null) failed("expected a value but was null")
    }

    fun isSameInstanceAs(expected: Any?) {
        if (actual !== expected) failed("expected the instance <$expected> but was <$actual>")
    }

    inline fun <reified V> isInstanceOf() {
        if (actual !is V) failed("expected an instance of ${V::class} but was <$actual>")
    }

    inline fun <reified V> isNotInstanceOf() {
        if (actual is V) failed("expected no instance of ${V::class} but was <$actual>")
    }

    fun isIn(iterable: Iterable<*>?) {
        if (iterable == null || actual !in iterable) failed("expected one of <$iterable> but was <$actual>")
    }
}

class BooleanSubject(actual: Boolean?, message: String? = null) : Subject<Boolean?>(actual, message) {
    fun isTrue() {
        if (actual != true) failed("expected true but was $actual")
    }

    fun isFalse() {
        if (actual != false) failed("expected false but was $actual")
    }
}

open class ComparableSubject<T : Comparable<T>>(actual: T?, message: String? = null) : Subject<T?>(actual, message) {
    fun isAtMost(other: T) {
        if (actual == null || actual > other) failed("expected at most <$other> but was <$actual>")
    }

    fun isAtLeast(other: T) {
        if (actual == null || actual < other) failed("expected at least <$other> but was <$actual>")
    }

    fun isGreaterThan(other: T) {
        if (actual == null || actual <= other) failed("expected more than <$other> but was <$actual>")
    }

    fun isLessThan(other: T) {
        if (actual == null || actual >= other) failed("expected less than <$other> but was <$actual>")
    }
}

class StringSubject(actual: String?, message: String? = null) : ComparableSubject<String>(actual, message) {
    fun contains(text: String) {
        if (actual == null || actual.indexOf(text) < 0) failed("expected to contain <$text> but was <$actual>")
    }

    fun doesNotContain(text: String) {
        if (actual == null || actual.indexOf(text) >= 0) failed("expected not to contain <$text> but was <$actual>")
    }

    fun startsWith(text: String) {
        if (actual == null || !actual.startsWith(text)) failed("expected to start with <$text> but was <$actual>")
    }

    fun containsMatch(regex: String) {
        if (actual == null || Regex(regex).find(actual) == null) failed("expected a match of <$regex> but was <$actual>")
    }

    fun isEmpty() {
        if (actual != "") failed("expected an empty string but was <$actual>")
    }

    fun isNotEmpty() {
        if (actual == null || actual == "") failed("expected a string that isn't empty but was <$actual>")
    }
}

class ThrowableSubject<T : Throwable>(actual: T?, message: String? = null) : Subject<T?>(actual, message) {
    fun hasMessageThat() = StringSubject(actual?.message, "message")

    fun hasCauseThat() = ThrowableSubject(actual?.cause, "cause")
}

class Ordered internal constructor(private val check: () -> Unit) {
    fun inOrder() = check()
}

class IterableSubject<T>(actual: Iterable<T>?, message: String? = null) : Subject<Iterable<T>?>(actual, message) {
    private val list: List<Any?>
        get() = (actual ?: failed("was null")).toList()

    fun isEmpty() {
        if (list.isNotEmpty()) failed("expected to be empty but was <$list>")
    }

    fun isNotEmpty() {
        if (list.isEmpty()) failed("expected not to be empty")
    }

    fun hasSize(size: Int) {
        if (list.size != size) failed("expected $size elements but has ${list.size}: <$list>")
    }

    fun contains(element: Any?) {
        if (element !in list) failed("expected to contain <$element> but was <$list>")
    }

    fun doesNotContain(element: Any?) {
        if (element in list) failed("expected not to contain <$element> but was <$list>")
    }

    fun containsNoDuplicates() {
        if (list.toSet().size != list.size) failed("expected no duplicates but was <$list>")
    }

    fun containsExactly(vararg elements: Any?): Ordered = containsExactlyElementsIn(elements.toList())

    fun containsExactlyElementsIn(elements: Array<*>?): Ordered = containsExactlyElementsIn(elements!!.toList())

    fun containsExactlyElementsIn(elements: Iterable<*>?): Ordered {
        val expected = elements!!.toList()
        val rest = list.toMutableList()
        val missing = expected.filter { !rest.remove(it) }
        if (missing.isNotEmpty() || rest.isNotEmpty()) failed("expected exactly <$expected> but was <$list>; missing <$missing>, unexpected <$rest>")
        return Ordered { if (expected != list) failed("expected in order <$expected> but was <$list>") }
    }

    fun containsAtLeastElementsIn(elements: Iterable<*>?): Ordered {
        val expected = elements!!.toList()
        val rest = list.toMutableList()
        val missing = expected.filter { !rest.remove(it) }
        if (missing.isNotEmpty()) failed("expected at least <$expected> but was <$list>")
        return Ordered {
            var at = 0
            for (element in list) if (at < expected.size && element == expected[at]) at++
            if (at != expected.size) failed("expected in order <$expected> but was <$list>")
        }
    }
}

class MapSubject<K, V>(actual: Map<K, V>?, message: String? = null) : Subject<Map<K, V>?>(actual, message) {
    fun isEmpty() {
        if (actual == null || actual.size != 0) failed("expected to be empty but was <$actual>")
    }

    fun hasSize(size: Int) {
        if (actual == null || actual.size != size) failed("expected $size entries but was <$actual>")
    }

    fun containsExactlyEntriesIn(expected: Map<*, *>) = isEqualTo(expected)
}

fun <T> assertThat(actual: T): Subject<T> = Subject(actual)
fun assertThat(actual: Boolean?): BooleanSubject = BooleanSubject(actual)
fun assertThat(actual: String?): StringSubject = StringSubject(actual)
fun <T : Comparable<T>> assertThat(actual: T?): ComparableSubject<T> = ComparableSubject(actual)
fun <T : Throwable> assertThat(actual: T?): ThrowableSubject<T> = ThrowableSubject(actual)
fun <T> assertThat(actual: Iterable<T>?): IterableSubject<T> = IterableSubject(actual)
fun <T> assertThat(actual: Array<out T>?): IterableSubject<T> = IterableSubject(actual?.toList())
fun assertThat(actual: LongArray?): IterableSubject<Long> = IterableSubject(actual?.toList())
fun assertThat(actual: IntArray?): IterableSubject<Int> = IterableSubject(actual?.toList())
fun <K, V> assertThat(actual: Map<K, V>?): MapSubject<K, V> = MapSubject(actual)

class MessageBuilder(private val message: String) {
    fun <T> that(actual: T): Subject<T> = Subject(actual, message)
    fun that(actual: Boolean?): BooleanSubject = BooleanSubject(actual, message)
    fun <T> that(actual: Iterable<T>?): IterableSubject<T> = IterableSubject(actual, message)
}

fun assertWithMessage(message: String): MessageBuilder = MessageBuilder(message)

inline fun <reified T : Throwable> assertThrows(block: () -> Unit): ThrowableSubject<T> {
    val caught = try {
        block()
        null
    } catch (e: Throwable) {
        e
    }
    if (caught == null) fail("expected ${T::class} but nothing was thrown")
    if (caught !is T) throw AssertionError("expected ${T::class} but was $caught", caught)
    return ThrowableSubject(caught)
}
