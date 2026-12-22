// Material 3 components in a Scaffold, drawn into a Skia raster surface: each is operated more than once, and its state
// and its pixels are checked every time, because a gesture or an animation loop may work only once.
// Usage: material3-render-smoke <font.ttf> [<out.png>]
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.host.ClrComposeHost
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.dp
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Surface

const val W = 480
const val H = 640
val queue = UiQueue()
var frameTime = 0L
var failures = 0
var shot = Bitmap()

fun check(name: String, ok: Boolean, detail: String = "") {
    if (!ok) failures++
    println("${if (ok) "ok  " else "FAIL"} $name${if (ok) "" else ": $detail"}")
}

/** The color at ([x], [y]) is [expected], give or take a state layer or a ripple. */
fun near(x: Int, y: Int, expected: Color): Boolean {
    val a = shot.getColor(x, y)
    val b = expected.toArgb()
    return listOf(16, 8, 0).all { kotlin.math.abs(((a shr it) and 255) - ((b shr it) and 255)) <= 48 }
}

fun checkNear(name: String, x: Int, y: Int, expected: Color) =
    check(name, near(x, y, expected), "${shot.getColor(x, y).toUInt().toString(16)}, expected about ${expected.toArgb().toUInt().toString(16)}")

val scheme = lightColorScheme(primary = Color.Blue, onPrimary = Color.White, surface = Color.White, background = Color.White)
val bar = Color(0xFF00A000)

var clicks by mutableStateOf(0)
var on by mutableStateOf(false)
var ticked by mutableStateOf(false)
var level by mutableStateOf(0f)
var typed by mutableStateOf("")
var dialog by mutableStateOf(false)

@Composable
fun Screen() {
    Scaffold(topBar = { TopAppBar(title = { Text("Title") }, colors = TopAppBarDefaults.topAppBarColors(containerColor = bar)) }) {
        Box(Modifier.fillMaxSize()) {
            Button(onClick = { clicks++ }, modifier = Modifier.offset(20.dp, 100.dp).size(200.dp, 48.dp)) { Text("Clicks $clicks") }
            Switch(checked = on, onCheckedChange = { on = it }, modifier = Modifier.offset(20.dp, 160.dp))
            Checkbox(checked = ticked, onCheckedChange = { ticked = it }, modifier = Modifier.offset(120.dp, 160.dp))
            Slider(value = level, onValueChange = { level = it }, modifier = Modifier.offset(20.dp, 210.dp).width(400.dp))
            TextField(value = typed, onValueChange = { typed = it }, label = { Text("Label") }, modifier = Modifier.offset(20.dp, 270.dp).width(300.dp))
            LinearProgressIndicator(Modifier.offset(20.dp, 360.dp).width(400.dp))
            LinearWavyProgressIndicator(Modifier.offset(20.dp, 400.dp).width(400.dp))
            CircularProgressIndicator(Modifier.offset(20.dp, 440.dp))
            LoadingIndicator(Modifier.offset(120.dp, 440.dp))
        }
    }
    if (dialog) AlertDialog(
        onDismissRequest = { dialog = false },
        confirmButton = { TextButton(onClick = { dialog = false }) { Text("OK") } },
        title = { Text("Question") },
        text = { Text("Something longer to read") },
    )
}

var lists by mutableStateOf(false)
var boxes by mutableStateOf(3)
var trailing by mutableStateOf(false)

/** Components that keep composable lambdas in lists: DotKt treats function objects in collections differently. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Lists() {
    Box(Modifier.fillMaxSize().background(Color.White)) {
        ListItem(
            headlineContent = { Text("Headline") },
            leadingContent = { Box(Modifier.size(40.dp).background(Color.Red)) },
            trailingContent = if (trailing) ({ Box(Modifier.size(40.dp).background(Color.Blue)) }) else null,
        )
        FlowRow(Modifier.offset(20.dp, 200.dp).width(200.dp)) {
            repeat(boxes) { Box(Modifier.size(60.dp, 30.dp).background(if (it % 2 == 0) bar else Color.Blue)) }
        }
    }
}

lateinit var host: ClrComposeHost
val surface = Surface.makeRasterN32Premul(W, H)

/** Runs [frames] frames, enough for the usual animations, and takes a picture. */
fun draw(frames: Int = 40) {
    repeat(frames) {
        queue.drain()
        frameTime += 16_000_000L
        surface.canvas.clear(0)
        host.render(surface.canvas, frameTime)
    }
    shot.close()
    shot = Bitmap()
    shot.allocN32Pixels(W, H, false)
    surface.readPixels(shot, 0, 0)
}

fun click(x: Float, y: Float) {
    val t = frameTime / 1_000_000L
    host.sendPointer(PointerEventType.Move, x, y, t)
    host.sendPointer(PointerEventType.Press, x, y, t + 1)
    draw(3)
    host.sendPointer(PointerEventType.Release, x, y, frameTime / 1_000_000L)
    draw()
}

fun type(char: Char) {
    host.sendKey(char.uppercaseChar().code.toLong(), down = true, codePoint = char.code)
    host.sendKey(char.uppercaseChar().code.toLong(), down = false, codePoint = char.code)
    draw(5)
}

/** A fingerprint of the picture in a rectangle. */
fun print(xs: IntRange, ys: IntRange): Int {
    var h = 0
    for (y in ys) for (x in xs) h = h * 31 + shot.getColor(x, y)
    return h
}

fun dark(xs: IntRange, ys: IntRange): Int {
    var n = 0
    for (y in ys) for (x in xs) if (near(x, y, Color.Black)) n++
    return n
}

/** How many pixels of each column belong to dark text. Label, cursor and underline are blue and don't count. */
fun inkPerColumn(xs: IntRange, ys: IntRange): List<Int> = xs.map { x -> ys.count { y -> (shot.getColor(x, y) and 255) < 180 } }

fun main(args: Array<String>) {
    val raw = System.IO.File.ReadAllBytes(args[0])
    val family = FontFamily(Font("smoke-font", ByteArray(raw.size) { raw[it].toByte() }, FontWeight.Normal))
    val type = Typography(fontFamily = family)
    host = ClrComposeHost(post = { queue.post(it) }, widthPx = W, heightPx = H)
    host.setContent { MaterialTheme(colorScheme = scheme, typography = type) { if (lists) Lists() else Screen() } }
    draw()
    checkNear("top app bar", 400, 30, bar)
    check("title", dark(10..120, 10..55) > 40)
    checkNear("background", 460, 300, Color.White)
    checkNear("button", 40, 124, Color.Blue)

    for (n in 1..3) {
        val before = print(60..180, 110..138)
        click(120f, 124f)
        check("button click $n", clicks == n, "$clicks")
        checkNear("button click $n: color", 40, 124, Color.Blue)
        check("button click $n: text", print(60..180, 110..138) != before)
    }
    for (n in 1..4) {
        click(46f, 184f)
        check("switch click $n", on == (n % 2 == 1), "$on")
        // The track is 52x32; checked, its left part is free, otherwise its right part.
        checkNear("switch click $n: track", if (on) 32 else 60, 184, if (on) scheme.primary else scheme.surfaceContainerHighest)
        click(144f, 184f)
        check("checkbox click $n", ticked == (n % 2 == 1), "$ticked")
        checkNear("checkbox click $n: box", 137, 177, if (ticked) scheme.primary else Color.White)
    }
    for (x in listOf(320f, 120f, 220f)) {
        click(x, 232f)
        val want = (x - 20f) / 400f
        check("slider click at $x", kotlin.math.abs(level - want) < 0.03f, "$level, expected about $want")
        checkNear("slider click at $x: active track", 40, 234, scheme.primary)
        checkNear("slider click at $x: other track", 400, 234, scheme.secondaryContainer)
    }
    host.sendPointer(PointerEventType.Press, 220f, 232f, frameTime / 1_000_000L, PointerType.Touch)
    val seen = ArrayList<Float>()
    for (step in 1..8) {
        host.sendPointer(PointerEventType.Move, 220f + step * 20f, 232f, frameTime / 1_000_000L, PointerType.Touch)
        draw(1)
        seen.add(level)
    }
    host.sendPointer(PointerEventType.Release, 380f, 232f, frameTime / 1_000_000L, PointerType.Touch)
    draw()
    check("slider follows a drag", seen.distinct().size >= 6 && seen == seen.sorted() && level > 0.8f, "$seen, then $level")

    click(150f, 300f)
    val shown = ArrayList<List<Int>>()
    for (c in "tv 4k") {
        type(c)
        shown.add(inkPerColumn(30..300, 290..325))
    }
    check("typing in the text field", typed == "tv 4k", "'$typed'")
    // Whatever the font is, each character adds to the right of the others, and the space adds nothing.
    val ends = shown.map { columns -> columns.indexOfLast { it > 0 } }
    check("typed text is drawn", ends[0] in 0 until ends[1] && ends[1] == ends[2] && ends[2] < ends[3] && ends[3] < ends[4], "the text ends at $ends")
    repeat(2) { host.sendKey(Key.Backspace.keyCode, down = true); host.sendKey(Key.Backspace.keyCode, down = false); draw(5) }
    check("Backspace twice", typed == "tv ", "'$typed'")
    check("Backspace twice: text", inkPerColumn(30..300, 290..325) == shown[2], "ends at ${inkPerColumn(30..300, 290..325).indexOfLast { it > 0 }}, expected ${ends[2]}")

    // Indeterminate indicators: several rounds of their animation (at most 1.75 s, or 6 s for the circular one).
    val places = listOf("linear" to (355..370), "wavy" to (395..415), "circular" to (440..480), "loading" to (440..488))
    val prints = places.map { HashSet<Int>() }
    for (n in 1..12) {
        draw(29)
        places.forEachIndexed { i, (name, ys) ->
            prints[i].add(print(if (name == "circular") 20..70 else if (name == "loading") 120..170 else 20..420, ys))
        }
    }
    places.forEachIndexed { i, (name, _) -> check("$name indicator keeps moving", prints[i].size >= 10, "${prints[i].size} of 12 pictures differ") }

    if (args.size > 1) {
        val png = surface.makeImageSnapshot().encodeToData()!!.bytes
        System.IO.File.WriteAllBytes(args[1], UByteArray(png.size) { png[it].toUByte() })
    }
    for (n in 1..3) {
        dialog = true
        draw()
        check("dialog $n dims the screen", !near(460, 600, Color.White))
        check("dialog $n shows its text", dark(80..400, 250..400) > 100, "${dark(80..400, 250..400)}")
        val clicked = clicks
        click(120f, 124f) // outside: closes the dialog, does not reach the button
        check("dialog $n: a click outside closes it", !dialog && clicks == clicked, "open=$dialog clicks=$clicks")
        checkNear("dialog $n: the screen is back", 460, 600, Color.White)
        click(120f, 124f)
        check("dialog $n: the button works again", clicks == clicked + 1, "$clicks")
    }
    lists = true
    for (n in 1..3) {
        trailing = false; boxes = 3
        draw()
        checkNear("lists $n: the list item's leading box", 36, 28, Color.Red)
        checkNear("lists $n: no trailing box", 444, 28, Color.White)
        val inked = inkPerColumn(72..300, 10..46).count { it > 0 }
        check("lists $n: the headline", inked > 20, "$inked columns")
        checkNear("lists $n: third box of the FlowRow", 170, 215, bar)
        checkNear("lists $n: one row", 50, 245, Color.White)
        trailing = true; boxes = 5
        draw()
        checkNear("lists $n: trailing box", 444, 28, Color.Blue)
        checkNear("lists $n: fourth box in a second row", 50, 245, Color.Blue)
        checkNear("lists $n: fifth box", 110, 245, bar)
    }
    host.close()
    println(if (failures == 0) "material3-render-smoke OK" else "material3-render-smoke: $failures FAILED")
    if (failures != 0) throw IllegalStateException("material3-render-smoke failed")
}
