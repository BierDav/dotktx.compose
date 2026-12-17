package org.jetbrains.skiko

import System.Runtime.InteropServices.Architecture
import System.Runtime.InteropServices.OSPlatform
import System.Runtime.InteropServices.RuntimeInformation

internal actual inline fun <R> maybeSynchronized(lock: Any, block: () -> R): R {
    System.Threading.Monitor.Enter(lock)
    try {
        return block()
    } finally {
        System.Threading.Monitor.Exit(lock)
    }
}

private val stopwatch = System.Diagnostics.Stopwatch.StartNew()

actual fun currentNanoTime(): Long = stopwatch.Elapsed.Ticks * 100L

internal actual fun loadAngleLibrary() {}

internal actual fun loadOpenGLLibrary() {}

actual val hostOs: OS by lazy {
    when {
        RuntimeInformation.IsOSPlatform(OSPlatform.OSX) -> OS.MacOS
        RuntimeInformation.IsOSPlatform(OSPlatform.Windows) -> OS.Windows
        else -> OS.Linux
    }
}

actual val hostArch: Arch by lazy {
    when (RuntimeInformation.ProcessArchitecture) {
        Architecture.X64 -> Arch.X64
        Architecture.Arm64 -> Arch.Arm64
        Architecture.Arm -> Arch.Unknown // skiko has no 32-bit ARM Arch entry
        else -> Arch.Unknown
    }
}

actual val hostId: String by lazy { "${hostOs.id}-${hostArch.id}" }

actual val kotlinBackend: KotlinBackend
    get() = KotlinBackend.Native

actual suspend fun loadBytesFromPath(path: String): ByteArray {
    val bytes = System.IO.File.ReadAllBytes(path)
    return ByteArray(bytes.size) { bytes[it].toByte() }
}
