import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationEndReason
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.runBlocking

var failures = 0

fun verify(label: String, ok: Boolean, value: Any?) {
    println((if (ok) "ok   " else "FAIL ") + label + " = " + value)
    if (!ok) failures++
}

/** Advances 16 ms per frame, like a 60 Hz display, without waiting. */
class TestFrameClock : MonotonicFrameClock {
    var timeNanos = 0L
    var frames = 0
    override suspend fun <R> withFrameNanos(onFrame: (frameTimeNanos: Long) -> R): R {
        timeNanos += 16_000_000L
        frames++
        return onFrame(timeNanos)
    }
}

fun main() {
    val clock = TestFrameClock()
    runBlocking(clock) {
        val a = Animatable(0f)
        val spring = a.animateTo(100f, spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium))
        verify("spring end", a.value == 100f && spring.endReason == AnimationEndReason.Finished, a.value)
        verify("spring frames", clock.frames in 5..200, clock.frames)

        val start = clock.frames
        val seen = ArrayList<Float>()
        a.animateTo(0f, tween(durationMillis = 160, easing = LinearEasing)) { seen.add(value) }
        verify("tween end", a.value == 0f, a.value)
        verify("tween frames", clock.frames - start in 10..12, clock.frames - start)
        verify("tween monotonic", seen.zipWithNext().all { (x, y) -> y <= x }, seen.size)

        val bounce = Animatable(0f)
        var overshoot = 0f
        bounce.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy)) { overshoot = maxOf(overshoot, value) }
        verify("bouncy overshoot", overshoot > 1.01f && bounce.value == 1f, overshoot)

        val offset = Animatable(Offset.Zero, Offset.VectorConverter)
        offset.animateTo(Offset(30f, 40f), tween(100))
        verify("Offset animation", offset.value == Offset(30f, 40f), offset.value)

        val dp = Animatable(0.dp, Dp.VectorConverter)
        dp.animateTo(24.dp, spring())
        verify("Dp animation", dp.value == 24.dp, dp.value)

        val fling = Animatable(0f)
        fling.animateDecay(1000f, exponentialDecay())
        verify("decay", fling.value > 100f && !fling.isRunning, fling.value)
    }
    val mid = FastOutSlowInEasing.transform(0.5f)
    verify("FastOutSlowIn(0.5)", abs(mid - 0.77f) < 0.02f, mid)
    println(if (failures == 0) "ALL OK" else "FAILURES: $failures")
    if (failures != 0) throw IllegalStateException("$failures checks failed")
}
