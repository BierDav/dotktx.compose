// NavDisplay on ClrComposeHost: push, Back and replace, three rounds, with fades. Checks what is on
// the screen, and that rememberSaveable state survives below another entry and is gone after a pop. Then
// rememberNavBackStack: saved when the UI goes away, restored in the next one. And pages declared with
// `entryProvider { entry<T> { … } }`, which crashed with DotKt 0.9.41.
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.host.ClrComposeHost
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.PlatformContext
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.DirectNavigationEventInput
import androidx.savedstate.serialization.SavedStateConfiguration
import androidx.savedstate.serialization.decodeFromSavedState
import androidx.savedstate.serialization.encodeToSavedState
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Surface

const val W = 320
const val H = 200
val queue = UiQueue()
var frameTime = 0L
var failures = 0
val counts = HashMap<String, Int>()

fun check(name: String, actual: Any?, expected: Any?) {
    val ok = actual == expected
    if (!ok) failures++
    println("${if (ok) "ok  " else "FAIL"} $name${if (ok) "" else ": $actual, expected $expected"}")
}

val colors = mapOf("home" to Color.Red, "details" to Color.Green, "player" to Color.Blue)
val back = mutableStateListOf("home")
val surface = Surface.makeRasterN32Premul(W, H)

@Serializable data object Home : NavKey
@Serializable data class Details(val id: Int, val title: String) : NavKey

val configuration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Home::class, Home.serializer())
            subclass(Details::class, Details.serializer())
        }
    }
}

fun saveTests() {
    val keys = listOf(Home, Details(7, "seven"), Details(8, "eight"))
    // Not NavBackStack.serializer(…): DotKt bug generated-serializer-bound.
    val serializer = NavBackStackSerializer(PolymorphicSerializer(NavKey::class))
    val saved = encodeToSavedState(serializer, NavBackStack<NavKey>(*keys.toTypedArray()), configuration)
    check("NavBackStackSerializer", decodeFromSavedState(serializer, saved, configuration).toList(), keys)

    var state: Map<String, List<Any?>>? = null
    val seen = ArrayList<List<NavKey>>()
    for (n in 1..3) {
        val host = ClrComposeHost(post = { queue.post(it) }, widthPx = W, heightPx = H)
        val registry = SaveableStateRegistry(restoredValues = state) { true }
        lateinit var stack: NavBackStack<NavKey>
        host.setContent {
            CompositionLocalProvider(LocalSaveableStateRegistry provides registry) {
                stack = rememberNavBackStack(configuration, Home)
            }
        }
        seen.add(stack.toList())
        stack.add(Details(n, "round $n"))
        state = registry.performSave()
        host.close()
    }
    check("rememberNavBackStack is restored", seen, listOf(listOf(Home), listOf(Home, Details(1, "round 1")), listOf(Home, Details(1, "round 1"), Details(2, "round 2"))))
}

/** Pages by key type, with arguments, a content key and metadata, as an app declares them. */
fun entryTests() {
    val stack = mutableStateListOf<NavKey>(Home)
    val shown = ArrayList<String>()
    val host = ClrComposeHost(post = { queue.post(it) }, widthPx = W, heightPx = H)
    val prefix = "page"
    val provider = entryProvider<NavKey> {
        entry<Home>(metadata = mapOf("kind" to "start")) { Page("$prefix home", shown) }
        entry<Details>(clazzContentKey = { "details ${it.id}" }) { route -> Page("$prefix ${route.id} ${route.title}", shown) }
    }
    check("entry<T>: metadata", provider(Home).metadata["kind"], "start")
    check("entry<T>: content key", provider(Details(3, "x")).contentKey, "details 3")
    host.setContent {
        NavDisplay(backStack = stack, entryProvider = entryProvider {
            entry<Home> { Page("$prefix home", shown) }
            entry<Details> { route -> Page("$prefix ${route.id} ${route.title}", shown) }
        })
    }
    fun settle(): List<String> {
        repeat(60) { queue.drain(); frameTime += 16_000_000L; host.frame(frameTime) }
        return shown.distinct().also { shown.clear() }
    }
    check("entry<T>: start", settle(), listOf("page home"))
    for (n in 1..3) {
        stack.add(Details(n, "title $n"))
        check("entry<T> $n: push", settle().last(), "page $n title $n")
        stack.removeAt(1)
        check("entry<T> $n: pop", settle().last(), "page home")
    }
    host.close()
}

@Composable fun Page(text: String, shown: MutableList<String>) {
    shown.add(text)
    Box(Modifier.fillMaxSize())
}

fun fade() = fadeIn(tween(300)) togetherWith fadeOut(tween(300))

fun main() {
    val platform = PlatformContext.Empty()
    val input = DirectNavigationEventInput()
    platform.architectureComponentsOwner.navigationEventDispatcherOwner.navigationEventDispatcher.addInput(input)
    val host = ClrComposeHost(post = { queue.post(it) }, widthPx = W, heightPx = H, platformContext = platform)
    host.setContent {
        NavDisplay(backStack = back, transitionSpec = { fade() }, popTransitionSpec = { fade() }, entryProvider = { key ->
            NavEntry(key) {
                var count by rememberSaveable { mutableStateOf(0) }
                counts[key] = count
                Box(Modifier.fillMaxSize().background(colors.getValue(key)).clickable(interactionSource = null, indication = null) { count++ })
            }
        })
    }

    /** Long enough for a fade. Returns the entry that is on the screen. */
    fun settle(): String {
        repeat(40) {
            queue.drain()
            frameTime += 16_000_000L
            surface.canvas.clear(0)
            host.render(surface.canvas, frameTime)
        }
        val shot = Bitmap()
        shot.allocN32Pixels(W, H, false)
        surface.readPixels(shot, 0, 0)
        val color = shot.getColor(W / 2, H / 2)
        shot.close()
        return colors.entries.firstOrNull { it.value.toArgb() == color }?.key ?: color.toUInt().toString(16)
    }
    fun click() {
        val t = frameTime / 1_000_000L
        host.sendPointer(PointerEventType.Move, 50f, 50f, t)
        host.sendPointer(PointerEventType.Press, 50f, 50f, t + 10)
        host.sendPointer(PointerEventType.Release, 50f, 50f, t + 60)
    }

    check("start", settle(), "home")
    for (round in 1..3) {
        click()
        check("$round: home is still shown after a click", settle(), "home")
        check("$round: home's counter", counts["home"], round)
        back.add("details")
        check("$round: push", settle(), "details")
        check("$round: details starts with new state", counts["details"], 0)
        click(); click()
        settle()
        check("$round: details' counter", counts["details"], 2)
        back.add("player")
        check("$round: push another", settle(), "player")
        input.backCompleted()
        check("$round: Back", settle(), "details")
        check("$round: the stack", back.toList(), listOf("home", "details"))
        check("$round: details kept its state", counts["details"], 2)
        back[1] = "player"
        check("$round: replace the top", settle(), "player")
        input.backCompleted()
        check("$round: Back to the start", settle(), "home")
        check("$round: home kept its state", counts["home"], round)
    }
    host.close()
    saveTests()
    entryTests()
    println(if (failures == 0) "navigation3-smoke OK" else "navigation3-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("navigation3-smoke failed")
}
