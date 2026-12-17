package org.jetbrains.skia

import org.jetbrains.skia.impl.InteropPointer
import org.jetbrains.skia.impl.Library.Companion.staticLoad
import org.jetbrains.skia.impl.NativePointer
import org.jetbrains.skia.impl.Stats
import org.jetbrains.skia.impl.interopScope
import org.jetbrains.skia.impl.reachabilityBarrier

class DynamicMemoryWStream() : WStream(DynamicMemoryWStream_DynamicMemoryWStream_nMake(), _FinalizerHolder.PTR) {
    companion object {
        init {
            staticLoad()
        }
    }

    private object _FinalizerHolder {
        val PTR = DynamicMemoryWStream_DynamicMemoryWStream_nGetFinalizer()
    }

    fun bytesWritten(): Int = DynamicMemoryWStream__nBytesWritten(_ptr)

    fun read(buffer: ByteArray, offset: Int, size: Int): Boolean {
        check(buffer.size >= size) {
            "byteArray is not properly allocated. Use bytesWritten"
        }

        try {
            Stats.onNativeCall()
            interopScope {
                val byteArrayHandle = toInteropForResult(buffer)
                val successfulRead = DynamicMemoryWStream__nRead(_ptr, byteArrayHandle, offset, size)
                if (successfulRead) {
                    byteArrayHandle.fromInterop(buffer)
                }
                return successfulRead
            }
        } finally {
            reachabilityBarrier(this)
        }
    }

    init {
        Stats.onNativeCall()
    }
}

internal expect fun DynamicMemoryWStream_DynamicMemoryWStream_nMake(): NativePointer

internal expect fun DynamicMemoryWStream_DynamicMemoryWStream_nGetFinalizer(): NativePointer

internal expect fun DynamicMemoryWStream__nBytesWritten(stream: NativePointer): Int

internal expect fun DynamicMemoryWStream__nRead(stream: NativePointer, buffer: InteropPointer, offset: Int, size: Int): Boolean