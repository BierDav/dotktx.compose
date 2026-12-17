package org.jetbrains.skia

import org.jetbrains.skia.impl.*
import org.jetbrains.skia.impl.Library.Companion.staticLoad

class ManagedString internal constructor(ptr: NativePointer, managed: Boolean = true) : Managed(ptr, _FinalizerHolder.PTR, managed) {
    companion object {
        init {
            staticLoad()
        }
    }

    constructor(s: String?) : this(
        interopScope {  ManagedString__nMake(toInterop(s)) }
    ) {
        Stats.onNativeCall()
    }

    override fun toString(): String {
        return try {
            Stats.onNativeCall()
            val size = ManagedString__nStringSize(_ptr)
            withResult(ByteArray(size)) {
                ManagedString__nStringData(_ptr, it, size)
            }.decodeToString()
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun insert(offset: Int, s: String): ManagedString {
        Stats.onNativeCall()
        interopScope {
            ManagedString__nInsert(_ptr, offset, toInterop(s))
        }
        return this
    }

    fun append(s: String): ManagedString {
        Stats.onNativeCall()
        interopScope {
            ManagedString__nAppend(_ptr, toInterop(s))
        }
        return this
    }

    fun remove(from: Int): ManagedString {
        Stats.onNativeCall()
        ManagedString__nRemoveSuffix(_ptr, from)
        return this
    }

    fun remove(from: Int, length: Int): ManagedString {
        Stats.onNativeCall()
        ManagedString__nRemove(_ptr, from, length)
        return this
    }

    internal object _FinalizerHolder {
        val PTR = ManagedString_nGetFinalizer()
    }
}

internal expect fun ManagedString_nGetFinalizer(): NativePointer

internal expect fun ManagedString__nMake(s: InteropPointer): NativePointer

internal expect fun ManagedString__nStringSize(ptr: NativePointer): Int

internal expect fun ManagedString__nStringData(ptr: NativePointer, result: InteropPointer, size: Int)

internal expect fun ManagedString__nInsert(ptr: NativePointer, offset: Int, s: InteropPointer)

internal expect fun ManagedString__nAppend(ptr: NativePointer, s: InteropPointer)

internal expect fun ManagedString__nRemoveSuffix(ptr: NativePointer, from: Int)

internal expect fun ManagedString__nRemove(ptr: NativePointer, from: Int, length: Int)
