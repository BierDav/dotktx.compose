import org.jetbrains.skia.impl.NativeReleaseQueue

/** Collects everything unreachable and lets the finalizers finish. */
fun collectGarbage() {
    repeat(3) {
        System.GC.Collect()
        System.GC.WaitForPendingFinalizers()
    }
}

/** Resident memory outside the .NET heap, in KB. */
fun nativeKb(): Long {
    val process = System.Diagnostics.Process.GetCurrentProcess()
    val resident = process.WorkingSet64
    process.Dispose()
    return (resident - System.GC.GetGCMemoryInfo().TotalCommittedBytes) / 1024L
}

/** Live native objects and native memory while [frame] runs [frames] times; the first third is warm-up. */
class LeakCheck(val name: String) {
    var failures = 0

    fun run(frames: Int, maxGrowthKb: Long, frame: (Int) -> Unit) {
        var baseLive = 0
        var baseKb = 0L
        for (i in 1..frames) {
            frame(i)
            if (i % 250 == 0) {
                collectGarbage()
                NativeReleaseQueue.drain()
            }
            if (i == frames / 3) {
                baseLive = NativeReleaseQueue.liveCount
                baseKb = nativeKb()
            }
        }
        collectGarbage()
        NativeReleaseQueue.drain()
        val live = NativeReleaseQueue.liveCount
        val growth = nativeKb() - baseKb
        // One frame's objects may still be referenced from the stack.
        val ok = live - baseLive < 60 && growth < maxGrowthKb
        if (!ok) failures++
        println("${if (ok) "ok  " else "FAIL"} $name: live $baseLive -> $live, native memory grew by $growth KB in ${frames - frames / 3} frames")
    }
}
