package org.jetbrains.skia.skottie

import org.jetbrains.skia.Data
import org.jetbrains.skia.ExternalSymbolName
import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.impl.*
import org.jetbrains.skia.impl.Library.Companion.staticLoad

class AnimationBuilder internal constructor(ptr: NativePointer) : Managed(ptr, _FinalizerHolder.PTR) {
    companion object {
        internal fun _flagsToInt(vararg builderFlags: AnimationBuilderFlag): Int {
            var flags = 0
            for (flag in builderFlags) flags = flags or flag._flag
            return flags
        }

        init {
            staticLoad()
        }
    }

    private object _FinalizerHolder {
        val PTR = AnimationBuilder_AnimationBuilder_nGetFinalizer()
    }

    constructor() : this(*emptyArray<AnimationBuilderFlag>()) {}
    constructor(vararg builderFlags: AnimationBuilderFlag) : this(AnimationBuilder_AnimationBuilder_nMake(_flagsToInt(*builderFlags))) {
        Stats.onNativeCall()
    }

    /**
     *
     * Specify a font manager for loading animation fonts.
     */
    fun setFontManager(fontMgr: FontMgr?): AnimationBuilder {
        return try {
            Stats.onNativeCall()
            AnimationBuilder__nSetFontManager(_ptr, getPtr(fontMgr))
            this
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(fontMgr)
        }
    }

    /**
     *
     * Register a [Logger] with this builder.
     */
    fun setLogger(logger: Logger?): AnimationBuilder {
        return try {
            Stats.onNativeCall()
            AnimationBuilder__nSetLogger(_ptr, getPtr(logger))
            this
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(logger)
        }
    }

    fun buildFromString(data: String): Animation {
        return try {
            Stats.onNativeCall()
            val ptr = interopScope { AnimationBuilder__nBuildFromString(_ptr, toInterop(data)) }
            require(ptr != NullPointer) { "Failed to create Animation from string: \"$data\"" }
            Animation(ptr)
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun buildFromData(data: Data): Animation {
        return try {
            Stats.onNativeCall()
            val ptr =
                AnimationBuilder__nBuildFromData(_ptr, getPtr(data))
            require(ptr != NullPointer) { "Failed to create Animation from data" }
            Animation(ptr)
        } finally {
            reachabilityBarrier(data)
            reachabilityBarrier(this)
        }
    }
}

internal expect fun AnimationBuilder_AnimationBuilder_nGetFinalizer(): NativePointer

internal expect fun AnimationBuilder_AnimationBuilder_nMake(flags: Int): NativePointer

internal expect fun AnimationBuilder__nSetFontManager(ptr: NativePointer, fontMgrPtr: NativePointer)

internal expect fun AnimationBuilder__nSetLogger(ptr: NativePointer, loggerPtr: NativePointer)

internal expect fun AnimationBuilder__nBuildFromString(ptr: NativePointer, data: InteropPointer): NativePointer

internal expect fun _nBuildFromFile(ptr: NativePointer, path: InteropPointer): NativePointer

internal expect fun AnimationBuilder__nBuildFromData(ptr: NativePointer, dataPtr: NativePointer): NativePointer
