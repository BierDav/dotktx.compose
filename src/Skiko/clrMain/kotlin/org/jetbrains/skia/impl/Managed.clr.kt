package org.jetbrains.skia.impl

import System.Runtime.InteropServices.CallingConvention
import System.Runtime.InteropServices.DllImportAttribute

// TODO(clr): no GC-driven finalization yet (needs a CLR finalizer / SafeHandle subclass from Kotlin);
// objects are released by close(), otherwise they leak.
actual abstract class Managed actual constructor(
    ptr: NativePointer, finalizer: NativePointer, managed: Boolean
) : Native(ptr) {
    private val finalizerPtr: NativePointer = finalizer
    private val isManaged: Boolean = managed

    init {
        if (managed) {
            require(ptr != NullPointer) { "Managed ptr is nullptr" }
            require(finalizer != NullPointer) { "Managed finalizer is nullptr" }
            Stats.onAllocated(this::class.simpleName ?: "<kotlin>")
        }
    }

    actual open fun close() {
        require(_ptr != NullPointer) { "Object already closed: ${this::class.simpleName}, _ptr=$_ptr" }
        require(isManaged) { "Object is not managed, can't close(): ${this::class.simpleName}, _ptr=$_ptr" }
        val ptr = _ptr
        _ptr = NullPointer
        Stats.onDeallocated(this::class.simpleName ?: "<kotlin>")
        Stats.onNativeCall()
        _nInvokeFinalizer(finalizerPtr, ptr)
    }

    actual open val isClosed: Boolean
        get() = _ptr == NullPointer
}

@DllImportAttribute("skiko", EntryPoint = "org_jetbrains_skia_impl_Managed__invokeFinalizer", CallingConvention = CallingConvention.Cdecl, ExactSpelling = true)
internal external fun _nInvokeFinalizer(finalizer: NativePointer, ptr: NativePointer)
