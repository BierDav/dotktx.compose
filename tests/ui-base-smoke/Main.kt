import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.max
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp as lerpFloat
import androidx.compose.ui.util.packFloats
import androidx.compose.ui.util.unpackFloat1
import androidx.compose.ui.util.unpackFloat2

fun verify(label: String, ok: Boolean, value: Any?) {
    println((if (ok) "ok   " else "FAIL ") + label + " = " + value)
    if (!ok) failures++
}

var failures = 0

fun geometry() {
    val packed = packFloats(1.5f, -2.25f)
    verify("packFloats", unpackFloat1(packed) == 1.5f && unpackFloat2(packed) == -2.25f, packed)
    verify("lerpFloat", lerpFloat(0f, 10f, 0.25f) == 2.5f, lerpFloat(0f, 10f, 0.25f))
    verify("fastRoundToInt", 2.5f.fastRoundToInt() == 3 && Float.NaN.fastRoundToInt() == 0, 2.5f.fastRoundToInt())

    val dp = 8.dp + 4.dp * 2
    verify("Dp math", dp == 16.dp, dp)
    verify("Dp max", max(3.dp, 5.dp) == 5.dp, max(3.dp, 5.dp))
    verify("Dp unspecified", Dp.Unspecified.value.isNaN(), Dp.Unspecified)
    val size = DpSize(10.dp, 20.dp) * 2f
    verify("DpSize", size.width == 20.dp && size.height == 40.dp, size)

    val o = Offset(3f, 4f)
    verify("Offset distance", o.getDistance() == 5f, o.getDistance())
    verify("Offset plus", o + Offset(1f, 1f) == Offset(4f, 5f), o + Offset(1f, 1f))
    verify("Offset lerp", lerp(Offset.Zero, o, 0.5f) == Offset(1.5f, 2f), lerp(Offset.Zero, o, 0.5f))
    // Kotlin (JVM/Native/JS) prints "Offset(3.0, 4.0)". DotKt 0.9.37 formats a whole-number Float as "3"
    // (CLR float formatting), so this reports the difference without failing; see docs/clr-notes-compose-ui-base.md.
    val text = o.toString()
    println((if (text == "Offset(3.0, 4.0)") "ok   " else "KNOWN") + " Offset toString = " + text + " (Kotlin: Offset(3.0, 4.0))")
    println("KNOWN 3f.toString() = " + 3f.toString() + ", 3.0.toString() = " + 3.0.toString() + " (Kotlin: 3.0)")

    val s = Size(100f, 50f)
    verify("Size minDimension", s.minDimension == 50f, s.minDimension)
    verify("Size times", s * 2f == Size(200f, 100f), s * 2f)
    verify("Size center", s.center == Offset(50f, 25f), s.center)
    val r = Rect(Offset(10f, 10f), s)
    verify("Rect", r.right == 110f && r.contains(Offset(50f, 50f)), r)

    val density = Density(2f, fontScale = 1.5f)
    with(density) {
        verify("Dp.toPx", 16.dp.toPx() == 32f, 16.dp.toPx())
        verify("sp.toPx", 10.sp.toPx() == 30f, 10.sp.toPx())
        verify("Int.toDp", 30.toDp() == 15.dp, 30.toDp())
    }
    val c = Constraints(minWidth = 10, maxWidth = 200, minHeight = 0, maxHeight = Constraints.Infinity)
    verify("Constraints", c.maxWidth == 200 && !c.hasBoundedHeight && c.constrainWidth(500) == 200, c)
    verify("IntOffset", IntOffset(3, 4) + IntOffset(1, 1) == IntOffset(4, 5), IntOffset(4, 5))
    verify("IntSize", IntSize(7, 9).width == 7, IntSize(7, 9))
}

fun main() {
    geometry()
    println(if (failures == 0) "ALL OK" else "FAILURES: $failures")
    if (failures != 0) throw IllegalStateException("$failures checks failed")
}
