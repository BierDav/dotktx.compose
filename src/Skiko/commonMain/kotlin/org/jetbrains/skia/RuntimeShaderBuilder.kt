package org.jetbrains.skia

import org.jetbrains.skia.impl.*
import org.jetbrains.skia.impl.Library.Companion.staticLoad
import org.jetbrains.skia.impl.Managed
import org.jetbrains.skia.impl.NativePointer
import org.jetbrains.skia.impl.Stats
import org.jetbrains.skia.impl.interopScope
import org.jetbrains.skia.impl.reachabilityBarrier

class RuntimeShaderBuilder internal constructor(ptr: NativePointer) : Managed(ptr, _FinalizerHolder.PTR) {
    companion object {
        init {
            staticLoad()
        }
    }

    constructor(effect: RuntimeEffect) : this(RuntimeShaderBuilder__nMakeFromRuntimeEffect(effect._ptr)) {
        Stats.onNativeCall()
        reachabilityBarrier(effect)
    }

    private object _FinalizerHolder {
        val PTR = RuntimeShaderBuilder_RuntimeShaderBuilder_nGetFinalizer()
    }

    fun uniform(name: String, value: Int) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformInt(_ptr, toInterop(name), value)
        }
    }

    fun uniform(name: String, value1: Int, value2: Int) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformInt2(_ptr, toInterop(name), value1, value2)
        }
    }

    fun uniform(name: String, value1: Int, value2: Int, value3: Int) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformInt3(_ptr, toInterop(name), value1, value2, value3)
        }
    }

    fun uniform(name: String, value1: Int, value2: Int, value3: Int, value4: Int) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformInt4(_ptr, toInterop(name), value1, value2, value3, value4)
        }
    }

    fun uniform(name: String, value: Float) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformFloat(_ptr, toInterop(name), value)
        }
    }

    fun uniform(name: String, value1: Float, value2: Float) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformFloat2(_ptr, toInterop(name), value1, value2)
        }
    }

    fun uniform(name: String, value1: Float, value2: Float, value3: Float) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformFloat3(_ptr, toInterop(name), value1, value2, value3)
        }
    }

    fun uniform(name: String, value1: Float, value2: Float, value3: Float, value4: Float) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformFloat4(_ptr, toInterop(name), value1, value2, value3, value4)
        }
    }

    fun uniform(name: String, value: FloatArray) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformFloatArray(_ptr, toInterop(name), toInterop(value), value.size)
        }
    }


    fun uniform(name: String, value: Matrix22) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformFloatMatrix22(_ptr, toInterop(name), toInterop(value.mat))
        }
    }

    fun uniform(name: String, value: Matrix33) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformFloatMatrix33(_ptr, toInterop(name), toInterop(value.mat))
        }
    }

    fun uniform(name: String, value: Matrix44) {
        Stats.onNativeCall()
        interopScope {
            RuntimeShaderBuilder__nUniformFloatMatrix44(_ptr, toInterop(name), toInterop(value.mat))
        }
    }

    fun child(name: String, shader: Shader) {
        Stats.onNativeCall()
        try {
            interopScope {
                RuntimeShaderBuilder__nChildShader(_ptr, toInterop(name), getPtr(shader))
            }
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(shader)
        }
    }

    fun child(name: String, colorFilter: ColorFilter) {
        Stats.onNativeCall()
        try {
            interopScope {
                RuntimeShaderBuilder__nChildColorFilter(_ptr, toInterop(name), getPtr(colorFilter))
            }
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(colorFilter)
        }
    }

    fun makeShader(localMatrix: Matrix33? = null): Shader {
        Stats.onNativeCall()
        return try {
            interopScope {
                Shader(RuntimeShaderBuilder__nMakeShader(_ptr, toInterop(localMatrix?.mat)))
            }
        } finally {
            reachabilityBarrier(this)
        }
    }
}

internal expect fun RuntimeShaderBuilder__nMakeFromRuntimeEffect(effectPtr: NativePointer): NativePointer

internal expect fun RuntimeShaderBuilder_RuntimeShaderBuilder_nGetFinalizer(): NativePointer

internal expect fun RuntimeShaderBuilder__nUniformInt(builderPtr: NativePointer, uniformName: InteropPointer, uniformValue: Int)

internal expect fun RuntimeShaderBuilder__nUniformInt2(builderPtr: NativePointer, uniformName: InteropPointer, uniformValue1: Int, uniformValue2: Int)

internal expect fun RuntimeShaderBuilder__nUniformInt3(builderPtr: NativePointer, uniformName: InteropPointer, uniformValue1: Int, uniformValue2: Int, uniformValue3: Int)

internal expect fun RuntimeShaderBuilder__nUniformInt4(builderPtr: NativePointer, uniformName: InteropPointer, uniformValue1: Int, uniformValue2: Int, uniformValue3: Int, uniformValue4: Int)

internal expect fun RuntimeShaderBuilder__nUniformFloat(builderPtr: NativePointer, uniformName: InteropPointer, uniformValue: Float)

internal expect fun RuntimeShaderBuilder__nUniformFloat2(builderPtr: NativePointer, uniformName: InteropPointer, uniformValue1: Float, uniformValue2: Float)

internal expect fun RuntimeShaderBuilder__nUniformFloat3(builderPtr: NativePointer, uniformName: InteropPointer, uniformValue1: Float, uniformValue2: Float, uniformValue3: Float)

internal expect fun RuntimeShaderBuilder__nUniformFloat4(builderPtr: NativePointer, uniformName: InteropPointer, uniformValue1: Float, uniformValue2: Float, uniformValue3: Float, uniformValue4: Float)

internal expect fun RuntimeShaderBuilder__nUniformFloatArray(builderPtr: NativePointer, uniformName: InteropPointer, uniformFloatArray: InteropPointer, length: Int)

internal expect fun RuntimeShaderBuilder__nUniformFloatMatrix22(builderPtr: NativePointer, uniformName: InteropPointer, uniformMatrix22: InteropPointer)

internal expect fun RuntimeShaderBuilder__nUniformFloatMatrix33(builderPtr: NativePointer, uniformName: InteropPointer, uniformMatrix33: InteropPointer)

internal expect fun RuntimeShaderBuilder__nUniformFloatMatrix44(builderPtr: NativePointer, uniformName: InteropPointer, uniformMatrix44: InteropPointer)

internal expect fun RuntimeShaderBuilder__nChildShader(builderPtr: NativePointer, uniformName: InteropPointer, shaderPtr: NativePointer)

internal expect fun RuntimeShaderBuilder__nChildColorFilter(builderPtr: NativePointer, uniformName: InteropPointer, colorFilterPtr: NativePointer)

internal expect fun RuntimeShaderBuilder__nMakeShader(builderPtr: NativePointer, localMatrix: InteropPointer): NativePointer
