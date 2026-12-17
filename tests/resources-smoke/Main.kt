@file:OptIn(org.jetbrains.compose.resources.InternalResourceApi::class,
    org.jetbrains.compose.resources.ExperimentalResourceApi::class)

import dotktx.smoke.generated.resources.Res
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.*

fun main() = runBlocking {
    // Files next to the assembly (AppContext.BaseDirectory), as in a TPK's bin/ or res/.
    System.Globalization.CultureInfo.CurrentUICulture = System.Globalization.CultureInfo("en-US")
    val en = getSystemResourceEnvironment()
    println("app_name=" + getString(en, Res.string.app_name))
    println("greeting=" + getString(en, Res.string.greeting, "TV"))
    println("episodes(1)=" + getPluralString(en, Res.plurals.episodes, 1, 1))
    println("episodes(3)=" + getPluralString(en, Res.plurals.episodes, 3, 3))
    println("qualities=" + getStringArray(en, Res.array.qualities).joinToString(","))

    // Composable accessors (shim Locale.current reads the same CultureInfo).
    for (line in composeStrings()) println(line)

    // Qualifier selection from the CLR culture.
    System.Globalization.CultureInfo.CurrentUICulture = System.Globalization.CultureInfo("de-AT")
    val de = getSystemResourceEnvironment()
    println("de.app_name=" + getString(de, Res.string.app_name))
    println("de.episodes(2)=" + getPluralString(de, Res.plurals.episodes, 2, 2))
    println("de.greeting=" + getString(de, Res.string.greeting, "TV"))

    // Embedded manifest resource (not on disk).
    println("embedded=" + Res.readBytes("composeResources/dotktx.smoke.generated.resources/files/hello.txt").decodeToString())

    // Missing resource.
    try {
        Res.readBytes("composeResources/missing.bin")
        println("missing=NO EXCEPTION")
    } catch (e: MissingResourceException) {
        println("missing=MissingResourceException")
    }
}
