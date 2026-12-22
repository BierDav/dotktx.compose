// Composable resource accessors, composed in a ClrComposeHost.
import androidx.compose.ui.host.ClrComposeHost
import dotktx.smoke.generated.resources.Res
import org.jetbrains.compose.resources.*

fun composeStrings(): List<String> {
    val out = ArrayList<String>()
    val queue = UiQueue()
    val host = ClrComposeHost(post = { queue.post(it) }, widthPx = 100, heightPx = 100)
    host.setContent {
        out += "compose.app_name=" + stringResource(Res.string.app_name)
        out += "compose.greeting=" + stringResource(Res.string.greeting, "Tizen")
        out += "compose.episodes(5)=" + pluralStringResource(Res.plurals.episodes, 5, 5)
        out += "compose.qualities=" + stringArrayResource(Res.array.qualities).joinToString(",")
    }
    queue.drain()
    host.close()
    return out
}
