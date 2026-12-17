package org.jetbrains.skia

import org.jetbrains.skia.impl.Library.Companion.staticLoad
import org.jetbrains.skia.impl.*

class ColorSpace : Managed {
    companion object {

        init {
            staticLoad()
        }

        val sRGB = ColorSpace(ColorSpace__nMakeSRGB(), false)
        val sRGBLinear = ColorSpace(ColorSpace__nMakeSRGBLinear(), false)
        val displayP3 = ColorSpace(ColorSpace__nMakeDisplayP3(), false)
    }


    fun convert(toColor: ColorSpace?, color: Color4f): Color4f {
        var to = toColor
        to = to ?: sRGB
        return try {
            Color4f(withResult(FloatArray(4)) {
                    ColorSpace__nConvert(
                        _ptr,
                        getPtr(to),
                        color.r,
                        color.g,
                        color.b,
                        color.a,
                        it
                    )
            })
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(to)
        }
    }

    internal constructor(ptr: NativePointer) : super(ptr, _FinalizerHolder.PTR, true)

    internal constructor(ptr: NativePointer, managed: Boolean) : super(ptr, _FinalizerHolder.PTR, managed)

    /**
     * @return  true if the color space gamma is near enough to be approximated as sRGB
     */
    val isGammaCloseToSRGB: Boolean
        get() = try {
            Stats.onNativeCall()
            ColorSpace__nIsGammaCloseToSRGB(_ptr)
        } finally {
            reachabilityBarrier(this)
        }

    /**
     * @return  true if the color space gamma is linear
     */
    val isGammaLinear: Boolean
        get() = try {
            Stats.onNativeCall()
            ColorSpace__nIsGammaLinear(_ptr)
        } finally {
            reachabilityBarrier(this)
        }

    /**
     *
     * Returns true if the color space is sRGB. Returns false otherwise.
     *
     *
     * This allows a little bit of tolerance, given that we might see small numerical error
     * in some cases: converting ICC fixed point to float, converting white point to D50,
     * rounding decisions on transfer function and matrix.
     *
     *
     * This does not consider a 2.2f exponential transfer function to be sRGB.  While these
     * functions are similar (and it is sometimes useful to consider them together), this
     * function checks for logical equality.
     */
    val isSRGB: Boolean
        get() = try {
            Stats.onNativeCall()
            ColorSpace__nIsSRGB(_ptr)
        } finally {
            reachabilityBarrier(this)
        }

    private object _FinalizerHolder {
        val PTR = ColorSpace_ColorSpace_nGetFinalizer()
    }
}

internal expect fun ColorSpace_ColorSpace_nGetFinalizer(): NativePointer

internal expect fun ColorSpace__nConvert(fromPtr: NativePointer, toPtr: NativePointer, r: Float, g: Float, b: Float, a: Float, result: InteropPointer)

internal expect fun ColorSpace__nMakeSRGB(): NativePointer

internal expect fun ColorSpace__nMakeDisplayP3(): NativePointer

internal expect fun ColorSpace__nMakeSRGBLinear(): NativePointer

internal expect fun ColorSpace__nIsGammaCloseToSRGB(ptr: NativePointer): Boolean

internal expect fun ColorSpace__nIsGammaLinear(ptr: NativePointer): Boolean

internal expect fun ColorSpace__nIsSRGB(ptr: NativePointer): Boolean
