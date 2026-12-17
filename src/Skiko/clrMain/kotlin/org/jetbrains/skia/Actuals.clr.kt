package org.jetbrains.skia

import org.jetbrains.skia.impl.Stats
import org.jetbrains.skia.impl.interopScope

internal actual fun <R> commonSynchronized(lock: Any, block: () -> R) {
    System.Threading.Monitor.Enter(lock)
    try {
        block()
    } finally {
        System.Threading.Monitor.Exit(lock)
    }
}

actual class Pattern constructor(regex: String) {
    private val _regex = Regex(regex)
    actual fun split(input: CharSequence): Array<String> = _regex.split(input).toTypedArray()
    actual fun matcher(input: CharSequence): Matcher = Matcher(_regex, input)
}

actual class Matcher constructor(private val regex: Regex, private val input: CharSequence) {
    private val matches: Boolean by lazy { regex.matches(input) }
    private val groups: MatchGroupCollection? by lazy { regex.matchEntire(input)?.groups }
    actual fun group(ix: Int): String? = groups?.get(ix)?.value
    actual fun matches(): Boolean = matches
}

internal actual fun defaultLanguageTag(): String =
    System.Globalization.CultureInfo.CurrentCulture.Name.ifEmpty { "en-US" }

internal actual fun compilePattern(regex: String): Pattern = Pattern(regex)

fun Data.Companion.makeFromFileName(path: String?): Data {
    Stats.onNativeCall()
    interopScope {
        return Data(_nMakeFromFileName(toInterop(path)))
    }
}
