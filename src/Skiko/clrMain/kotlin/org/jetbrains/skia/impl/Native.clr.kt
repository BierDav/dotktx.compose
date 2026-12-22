package org.jetbrains.skia.impl

import System.GC
import System.IntPtr
import System.Runtime.InteropServices.GCHandle
import System.Runtime.InteropServices.GCHandleType
import System.Runtime.InteropServices.Marshal
import org.jetbrains.skiko.InternalSkikoApi

// CLR port: native pointers are System.IntPtr, so 32-bit ARM (Tizen) and 64-bit hosts both pass the native width.
actual typealias NativePointer = IntPtr

@InternalSkikoApi
actual typealias InteropPointer = IntPtr

actual abstract class Native actual constructor(ptr: NativePointer) {
    internal actual var _ptr: NativePointer

    @InternalSkikoApi
    actual val nativePtr: NativePointer
        get() = _ptr

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (null == other) return false
        if (other !is Native) return false
        return if (_ptr == other._ptr) true else nativeEquals(other)
    }

    override fun hashCode(): Int = _ptr.ToInt64().hashCode()

    internal actual open fun nativeEquals(other: Native?): Boolean = false

    actual companion object {
        actual val NullPointer: NativePointer
            get() = IntPtr.Zero
    }

    actual override fun toString(): String =
        this::class.simpleName + "(_ptr=0x" + _ptr.ToInt64().toString(16) + ")"

    init {
        if (ptr == IntPtr.Zero) throw RuntimeException("Can't wrap nullptr")
        _ptr = ptr
    }
}

@InternalSkikoApi
actual fun reachabilityBarrier(obj: Any?) {
    GC.KeepAlive(obj)
}

@InternalSkikoApi
actual inline fun <T> interopScope(block: InteropScope.() -> T): T {
    val scope = InteropScope()
    try {
        return scope.block()
    } finally {
        scope.release()
    }
}

internal fun nativePointerOf(value: Long): NativePointer = IntPtr(value)

/**
 * Arrays are pinned with GCHandle for the duration of the scope (same semantics as Kotlin/Native's `pin()`),
 * so results written by native code land directly in the Kotlin array and `fromInterop` is a no-op.
 */
@InternalSkikoApi
actual class InteropScope actual constructor() {
    private val handles = ArrayList<GCHandle>()
    private val pointerArrays = ArrayList<Pair<IntPtr, NativePointerArray>>()

    private fun pin(array: Any?): InteropPointer {
        if (array == null) return IntPtr.Zero
        val handle = GCHandle.Alloc(array, GCHandleType.Pinned)
        handles.add(handle)
        return handle.AddrOfPinnedObject()
    }

    actual fun toInterop(string: String?): InteropPointer =
        if (string == null) IntPtr.Zero else pin(convertToZeroTerminatedString(string))

    actual fun toInterop(array: ByteArray?): InteropPointer = pin(array)
    actual fun toInteropForResult(array: ByteArray?): InteropPointer = pin(array)
    actual fun InteropPointer.fromInterop(result: ByteArray) {}

    actual fun toInterop(array: ShortArray?): InteropPointer = pin(array)
    actual fun toInteropForResult(array: ShortArray?): InteropPointer = pin(array)
    actual fun InteropPointer.fromInterop(result: ShortArray) {}

    actual fun toInterop(array: IntArray?): InteropPointer = pin(array)
    actual fun toInteropForResult(array: IntArray?): InteropPointer = pin(array)
    actual fun InteropPointer.fromInterop(result: IntArray) {}

    actual fun toInterop(array: LongArray?): InteropPointer = pin(array)
    actual fun InteropPointer.fromInterop(result: LongArray) {}

    actual fun toInterop(array: FloatArray?): InteropPointer = pin(array)
    actual fun toInteropForResult(array: FloatArray?): InteropPointer = pin(array)
    actual fun InteropPointer.fromInterop(result: FloatArray) {}

    actual fun toInterop(array: DoubleArray?): InteropPointer = pin(array)
    actual fun toInteropForResult(array: DoubleArray?): InteropPointer = pin(array)
    actual fun InteropPointer.fromInterop(result: DoubleArray) {}

    // Pointer arrays are copied to unmanaged memory in the native pointer width.
    actual fun toInterop(array: NativePointerArray?): InteropPointer {
        if (array == null) return IntPtr.Zero
        val size = IntPtr.Size
        val mem = Marshal.AllocHGlobal(maxOf(1, array.size) * size)
        for (i in 0 until array.size) Marshal.WriteIntPtr(mem, i * size, array[i])
        pointerArrays.add(Pair(mem, array))
        return mem
    }

    actual fun toInteropForResult(array: NativePointerArray?): InteropPointer = toInterop(array)

    actual fun InteropPointer.fromInterop(result: NativePointerArray) {
        val size = IntPtr.Size
        for (i in 0 until result.size) result[i] = Marshal.ReadIntPtr(this, i * size)
    }

    actual fun toInterop(stringArray: Array<String>?): InteropPointer {
        if (stringArray.isNullOrEmpty()) return IntPtr.Zero
        val pointers = NativePointerArray(stringArray.size)
        stringArray.forEachIndexed { index, str -> pointers[index] = toInterop(str) }
        return toInterop(pointers)
    }

    actual inline fun <reified T> InteropPointer.fromInterop(decoder: ArrayInteropDecoder<T>): Array<T> {
        val size = decoder.getArraySize(this)
        val result = Array<T>(size) { decoder.getArrayElement(this, it) }
        decoder.disposeArray(this)
        return result
    }

    actual fun InteropPointer.fromInteropNativePointerArray(): NativePointerArray {
        TODO("fromInteropNativePointerArray is not implemented on CLR")
    }

    actual fun toInteropForArraysOfPointers(interopPointers: Array<InteropPointer>): InteropPointer {
        if (interopPointers.isEmpty()) return IntPtr.Zero
        val pointers = NativePointerArray(interopPointers.size)
        interopPointers.forEachIndexed { i, p -> pointers[i] = p }
        return toInterop(pointers)
    }

    // TODO(clr): native->managed callbacks need skiko_initCallbacks with function pointers to managed delegates
    // (Marshal.GetFunctionPointerForDelegate / UnmanagedCallersOnly), which DotKt cannot express yet.
    actual fun callback(callback: (() -> Unit)?): InteropPointer = callbackImpl(callback)
    actual fun intCallback(callback: (() -> Int)?): InteropPointer = callbackImpl(callback)
    actual fun nativePointerCallback(callback: (() -> NativePointer)?): InteropPointer = callbackImpl(callback)
    actual fun interopPointerCallback(callback: (() -> InteropPointer)?): InteropPointer = callbackImpl(callback)
    actual fun booleanCallback(callback: (() -> Boolean)?): InteropPointer = callbackImpl(callback)

    actual fun virtual(method: () -> Unit): InteropPointer = callbackImpl(method)
    actual fun virtualInt(method: () -> Int): InteropPointer = callbackImpl(method)
    actual fun virtualNativePointer(method: () -> NativePointer): InteropPointer = callbackImpl(method)
    actual fun virtualInteropPointer(method: () -> InteropPointer): InteropPointer = callbackImpl(method)
    actual fun virtualBoolean(method: () -> Boolean): InteropPointer = callbackImpl(method)

    actual fun release() {
        for (h in handles) h.Free()
        handles.clear()
        for (p in pointerArrays) Marshal.FreeHGlobal(p.first)
        pointerArrays.clear()
    }

    private fun <T> callbackImpl(callback: (() -> T)?): InteropPointer {
        if (callback == null) return IntPtr.Zero
        throw NotImplementedError("skiko native->managed callbacks are not supported on CLR yet")
    }
}

actual class NativePointerArray actual constructor(size: Int) {
    private val backing = LongArray(size)

    actual operator fun get(index: Int): NativePointer = IntPtr(backing[index])

    actual operator fun set(index: Int, value: NativePointer) {
        backing[index] = value.ToInt64()
    }

    actual val size: Int
        get() = backing.size
}
