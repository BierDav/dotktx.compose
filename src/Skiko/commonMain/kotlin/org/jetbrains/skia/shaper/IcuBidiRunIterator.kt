package org.jetbrains.skia.shaper

import org.jetbrains.skia.ExternalSymbolName
import org.jetbrains.skia.ForceNativeThreadState
import org.jetbrains.skia.ManagedString
import org.jetbrains.skia.impl.Library.Companion.staticLoad
import org.jetbrains.skia.impl.NativePointer
import org.jetbrains.skia.impl.Stats
import org.jetbrains.skia.impl.getPtr
import org.jetbrains.skia.impl.reachabilityBarrier

private fun makeIcuBidiRunIterator(text: ManagedString, bidiLevel: Int): NativePointer {
    Stats.onNativeCall()
    return try {
        IcuBidiRunIterator__nMake(getPtr(text), bidiLevel)
    } finally {
        reachabilityBarrier(text)
    }
}


class IcuBidiRunIterator(text: ManagedString, manageText: Boolean, bidiLevel: Int) : ManagedRunIterator<BidiRun?>(
    makeIcuBidiRunIterator(text, bidiLevel), text, manageText
) {
    companion object {
        init {
            staticLoad()
        }
    }

    constructor(text: String, bidiLevel: Int) : this(ManagedString(text), true, bidiLevel) {}

    override operator fun next(): BidiRun {
        return try {
            _nConsume(_ptr)
            BidiRun(_getEndOfCurrentRun(), IcuBidiRunIterator__nGetCurrentLevel(_ptr))
        } finally {
            reachabilityBarrier(this)
        }
    }

    override fun remove() {
        TODO("Not yet implemented")
    }
}

internal expect fun IcuBidiRunIterator__nMake(textPtr: NativePointer, bidiLevel: Int): NativePointer

internal expect fun IcuBidiRunIterator__nGetCurrentLevel(ptr: NativePointer): Int
