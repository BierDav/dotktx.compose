import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.NavigationEventHandler
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.*

/** DotKt prints a Boolean in a string template as .NET's "True"/"False"; see docs/clr-notes-androidx-navigation.md. */
val Boolean.kt: String get() = if (this) "true" else "false"

/** Quay's TvBackInput (client/ui/shared/.../tv/TvRemoteScope.kt), unchanged: the remote's Back key. */
class TvBackInput : NavigationEventInput() {
    private var canGoBack = false

    override fun onHasEnabledHandlersChanged(hasEnabledHandlers: Boolean) {
        canGoBack = hasEnabledHandlers
    }

    fun back(): Boolean {
        if (!canGoBack) return false
        dispatchOnBackCompleted()
        return true
    }
}

/** The host's root owner, standing in for what the Tizen host provides at the composition root. */
class HostOwner : NavigationEventDispatcherOwner {
    override val navigationEventDispatcher = NavigationEventDispatcher()
}

class Unit0 : Applier<Unit> {
    override val current: Unit get() = Unit
    override fun down(node: Unit) {}
    override fun up() {}
    override fun insertTopDown(index: Int, instance: Unit) {}
    override fun insertBottomUp(index: Int, instance: Unit) {}
    override fun remove(index: Int, count: Int) {}
    override fun move(from: Int, to: Int, count: Int) {}
    override fun clear() {}
}

fun plainDispatcher() {
    val dispatcher = NavigationEventDispatcher()
    val input = TvBackInput()
    dispatcher.addInput(input)
    println("plain: back at root=${input.back().kt}")
    var backs = 0
    val handler = object : NavigationEventHandler<NavigationEventInfo>(
        initialInfo = NavigationEventInfo.None,
        isBackEnabled = true,
    ) {
        override fun onBackCompleted() { backs++ }
    }
    dispatcher.addHandler(handler)
    println("plain: back with handler=${input.back().kt} backs=$backs")
    handler.isBackEnabled = false
    println("plain: back disabled=${input.back().kt} backs=$backs")
    handler.remove()
    dispatcher.removeInput(input)
}

fun main() = runBlocking {
    plainDispatcher()

    val clock = BroadcastFrameClock()
    val recomposer = Recomposer(coroutineContext + clock)
    val runner = launch(clock) { recomposer.runRecomposeAndApplyChanges() }
    val composition = Composition(Unit0(), recomposer)

    suspend fun frame() {
        Snapshot.sendApplyNotifications()
        yield()
        clock.sendFrame(0L)
        repeat(3) { yield() }
    }

    val host = HostOwner()
    val input = TvBackInput()
    var pages by mutableStateOf(listOf("home", "details", "player"))
    var exited = false

    composition.setContent {
        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides host) {
            // TvRemoteScope: a child owner with the remote's Back as an input.
            val owner = rememberNavigationEventDispatcherOwner()
            DisposableEffect(owner, input) {
                val dispatcher = owner.navigationEventDispatcher
                dispatcher.addInput(input)
                onDispose { dispatcher.removeInput(input) }
            }
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                val state = rememberNavigationEventState(NavigationEventInfo.None)
                NavigationBackHandler(state = state, isBackEnabled = pages.size > 1) {
                    pages = pages.dropLast(1)
                }
            }
        }
    }
    frame()
    println("compose: pages=$pages")
    repeat(3) {
        if (!input.back()) exited = true
        frame()
        println("compose: pages=$pages exited=${exited.kt}")
    }

    composition.dispose()
    recomposer.cancel()
    runner.join()
    println("OK")
}
