package org.jetbrains.skia

import org.jetbrains.skia.impl.*
import org.jetbrains.skia.impl.Library.Companion.staticLoad

class RuntimeEffect internal constructor(ptr: NativePointer) : RefCnt(ptr) {
    companion object {
        fun makeForShader(sksl: String): RuntimeEffect {
            Stats.onNativeCall()
            return interopScope {
                makeFromResultPtr(RuntimeEffect__nMakeForShader(toInterop(sksl)))
            }
        }

        fun makeForColorFilter(sksl: String): RuntimeEffect {
            Stats.onNativeCall()
            return interopScope {
                makeFromResultPtr(RuntimeEffect__nMakeForColorFilter(toInterop(sksl)))
            }
        }

        fun makeForBlender(sksl: String): RuntimeEffect {
            Stats.onNativeCall()
            return interopScope {
                makeFromResultPtr(RuntimeEffect__nMakeForBlender(toInterop(sksl)))
            }
        }

        init {
            staticLoad()
        }
    }

    fun makeShader(
        uniforms: Data?, children: Array<Shader?>?, localMatrix: Matrix33?
    ): Shader {
        Stats.onNativeCall()
        val childCount = children?.size ?: 0
        val childrenPtrs = NativePointerArray(childCount)
        for (i in 0 until childCount) childrenPtrs[i] = getPtr(children!![i])
        val matrix = localMatrix?.mat
        return try {
            interopScope {
                Shader(RuntimeEffect__nMakeShader(_ptr, getPtr(uniforms), toInterop(childrenPtrs), childCount, toInterop(matrix)))
            }
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(uniforms)
            reachabilityBarrier(children)
        }
    }

    fun makeBlender(uniforms: Data?): Blender {
        Stats.onNativeCall()
        return try {
            interopScope {
                Blender(RuntimeEffect__nMakeBlender(_ptr, getPtr(uniforms)))
            }
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(uniforms)
        }
    }
}

internal expect fun RuntimeEffect.Companion.makeFromResultPtr(ptr: NativePointer): RuntimeEffect

internal expect fun RuntimeEffect__nMakeShader(runtimeEffectPtr: NativePointer, uniformPtr: NativePointer, childrenPtrs: InteropPointer, childCount: Int, localMatrix: InteropPointer): NativePointer

internal expect fun RuntimeEffect__nMakeBlender(runtimeEffectPtr: NativePointer, uniformPtr: NativePointer): NativePointer

internal expect fun RuntimeEffect__nMakeForShader(sksl: InteropPointer): NativePointer

internal expect fun RuntimeEffect__nMakeForColorFilter(sksl: InteropPointer): NativePointer

internal expect fun RuntimeEffect__nMakeForBlender(sksl: InteropPointer): NativePointer

//  The functions below can be used only in JS and native targets

internal expect fun Result_nGetPtr(ptr: NativePointer): NativePointer

internal expect fun Result_nGetError(ptr: NativePointer): NativePointer

internal expect fun Result_nDestroy(ptr: NativePointer)
