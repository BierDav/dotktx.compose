package org.jetbrains.skia.impl

import System.Runtime.InteropServices.CallingConvention
import System.Runtime.InteropServices.DllImportAttribute

actual abstract class RefCnt : Managed {
    protected actual constructor(ptr: NativePointer) : super(ptr, _FinalizerHolder.PTR, true)
    protected actual constructor(ptr: NativePointer, allowClose: Boolean) : super(ptr, _FinalizerHolder.PTR, allowClose)

    actual val refCount: Int
        get() = try {
            Stats.onNativeCall()
            RefCnt_nGetRefCount(_ptr)
        } finally {
            reachabilityBarrier(this)
        }

    override fun toString() = refCntToString(super.toString(), NullPointer)

    private object _FinalizerHolder {
        val PTR = RefCnt_nGetFinalizer()
    }
}

@DllImportAttribute("skiko", EntryPoint = "org_jetbrains_skia_impl_RefCnt__getFinalizer", CallingConvention = CallingConvention.Cdecl, ExactSpelling = true)
private external fun org_jetbrains_skia_impl_RefCnt__getFinalizer(): NativePointer

internal actual fun RefCnt_nGetFinalizer(): NativePointer = org_jetbrains_skia_impl_RefCnt__getFinalizer()

@DllImportAttribute("skiko", EntryPoint = "org_jetbrains_skia_impl_RefCnt__getRefCount", CallingConvention = CallingConvention.Cdecl, ExactSpelling = true)
private external fun RefCnt_nGetRefCount(ptr: NativePointer): Int
