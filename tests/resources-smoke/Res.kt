// Shaped like the accessors the Compose resources Gradle plugin generates
// (generateComposeResClass / generateResourceAccessorsFor*): Res object + StringResource etc. with ResourceItems.
@file:OptIn(org.jetbrains.compose.resources.InternalResourceApi::class)

package dotktx.smoke.generated.resources

import org.jetbrains.compose.resources.*

private const val DIR = "composeResources/dotktx.smoke.generated.resources/"

object Res {
    object string {
        val app_name: StringResource = StringResource(
            "string:app_name", "app_name",
            setOf(
                ResourceItem(setOf(LanguageQualifier("de")), DIR + "values-de/strings.commonMain.cvr", 0, 28),
                ResourceItem(setOf(), DIR + "values/strings.commonMain.cvr", 0, 24),
            )
        )
        val greeting: StringResource = StringResource(
            "string:greeting", "greeting",
            setOf(ResourceItem(setOf(), DIR + "values/strings.commonMain.cvr", 25, 32))
        )
    }

    object plurals {
        val episodes: PluralStringResource = PluralStringResource(
            "plurals:episodes", "episodes",
            setOf(
                ResourceItem(setOf(LanguageQualifier("de")), DIR + "values-de/strings.commonMain.cvr", 29, 60),
                ResourceItem(setOf(), DIR + "values/strings.commonMain.cvr", 58, 64),
            )
        )
    }

    object array {
        val qualities: StringArrayResource = StringArrayResource(
            "string-array:qualities", "qualities",
            setOf(ResourceItem(setOf(), DIR + "values/strings.commonMain.cvr", 123, 37))
        )
    }

    suspend fun readBytes(path: String): ByteArray = readResourceBytes(path)
}
