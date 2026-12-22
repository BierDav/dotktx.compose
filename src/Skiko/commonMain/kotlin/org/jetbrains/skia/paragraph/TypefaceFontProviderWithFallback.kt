package org.jetbrains.skia.paragraph

import org.jetbrains.skia.ExternalSymbolName
import org.jetbrains.skia.ForceNativeThreadState
import org.jetbrains.skia.Typeface
import org.jetbrains.skia.impl.*
import org.jetbrains.skia.impl.getPtr
import org.jetbrains.skia.impl.interopScope
import org.jetbrains.skia.impl.reachabilityBarrier

class TypefaceFontProviderWithFallback private constructor(
    ptr: NativePointer,
) : TypefaceFontProvider(ptr) {

    constructor() : this(TypefaceFontProviderWithFallback__nMakeAsFallbackProvider())

    companion object {
        init {
            Library.staticLoad()
        }
    }

    override fun registerTypeface(typeface: Typeface?, alias: String?): TypefaceFontProviderWithFallback {
        return try {
            Stats.onNativeCall()
            interopScope {
                TypefaceFontProviderWithFallback__nRegisterTypefaceForFallback(
                    _ptr,
                    getPtr(typeface),
                    toInterop(alias)
                )
            }
            this
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(typeface)
        }
    }

    init {
        Stats.onNativeCall()
    }
}

internal expect fun TypefaceFontProviderWithFallback__nMakeAsFallbackProvider(): NativePointer

internal expect fun TypefaceFontProviderWithFallback__nRegisterTypefaceForFallback(ptr: NativePointer, typefacePtr: NativePointer, alias: InteropPointer): Int