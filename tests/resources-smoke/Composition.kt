import androidx.compose.runtime.*
import dotktx.smoke.generated.resources.Res
import kotlinx.coroutines.*
import org.jetbrains.compose.resources.*

private class NoApplier : AbstractApplier<Unit>(Unit) {
    override fun insertTopDown(index: Int, instance: Unit) {}
    override fun insertBottomUp(index: Int, instance: Unit) {}
    override fun remove(index: Int, count: Int) {}
    override fun move(from: Int, to: Int, count: Int) {}
    override fun onClear() {}
}

/** Runs stringResource/pluralStringResource/stringArrayResource inside a real composition. */
suspend fun composeStrings(): List<String> = coroutineScope {
    val out = ArrayList<String>()
    val clock = BroadcastFrameClock()
    val recomposer = Recomposer(coroutineContext + clock)
    val runner = launch(clock) { recomposer.runRecomposeAndApplyChanges() }
    val composition = Composition(NoApplier(), recomposer)
    composition.setContent {
        out += "compose.app_name=" + stringResource(Res.string.app_name)
        out += "compose.greeting=" + stringResource(Res.string.greeting, "Tizen")
        out += "compose.episodes(5)=" + pluralStringResource(Res.plurals.episodes, 5, 5)
        out += "compose.qualities=" + stringArrayResource(Res.array.qualities).joinToString(",")
    }
    composition.dispose()
    recomposer.cancel()
    runner.cancelAndJoin()
    out
}
