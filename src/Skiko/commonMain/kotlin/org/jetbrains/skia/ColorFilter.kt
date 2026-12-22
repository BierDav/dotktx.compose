package org.jetbrains.skia

import org.jetbrains.skia.impl.Library.Companion.staticLoad
import org.jetbrains.skia.impl.*

/**
 *  ColorFilters are optional objects in the drawing pipeline. When present in
 *  a paint, they are called with the "src" colors, and return new colors, which
 *  are then passed onto the next stage (either ImageFilter or Xfermode).
 *
 *  All subclasses are required to be reentrant-safe : it must be legal to share
 *  the same instance between several threads.
 */
class ColorFilter : RefCnt {
    companion object {
        fun makeComposed(outer: ColorFilter?, inner: ColorFilter?): ColorFilter {
            return try {
                Stats.onNativeCall()
                ColorFilter(
                    ColorFilter__nMakeComposed(
                        getPtr(outer),
                        getPtr(inner)
                    )
                )
            } finally {
                reachabilityBarrier(outer)
                reachabilityBarrier(inner)
            }
        }

        /**
         * Returns a filter that blends [color] into the filtered color with [mode], or null when
         * that combination leaves the color untouched. Skia collapses such no-ops away, so a null
         * result means "apply no filter": [BlendMode.DST] with any color, a fully transparent
         * [color] with [BlendMode.SRC_OVER], [BlendMode.DST_OVER], [BlendMode.DST_OUT],
         * [BlendMode.SRC_ATOP], [BlendMode.XOR] or [BlendMode.DARKEN], and an opaque [color] with
         * [BlendMode.DST_IN].
         */
        fun makeBlend(color: Int, mode: BlendMode): ColorFilter? {
            Stats.onNativeCall()
            val ptr = ColorFilter__nMakeBlend(color, mode.ordinal)
            return if (ptr == NullPointer) null else ColorFilter(ptr)
        }

        fun makeMatrix(matrix: ColorMatrix): ColorFilter {
            Stats.onNativeCall()
            return ColorFilter(
                interopScope {
                    ColorFilter__nMakeMatrix(toInterop(matrix.mat))
                }
            )
        }

        fun makeHSLAMatrix(matrix: ColorMatrix): ColorFilter {
            Stats.onNativeCall()
            return ColorFilter(
                interopScope {
                    ColorFilter__nMakeHSLAMatrix(toInterop(matrix.mat))
                }
            )
        }

        fun makeLerp(dst: ColorFilter?, src: ColorFilter?, t: Float): ColorFilter {
            return try {
                ColorFilter(
                    ColorFilter__nMakeLerp(
                        t,
                        getPtr(dst),
                        getPtr(src)
                    )
                )
            } finally {
                reachabilityBarrier(dst)
                reachabilityBarrier(src)
            }
        }

        fun makeLighting(colorMul: Int, colorAdd: Int): ColorFilter {
            return ColorFilter(ColorFilter__nMakeLighting(colorMul, colorAdd))
        }

        fun makeHighContrast(grayscale: Boolean, mode: InversionMode, contrast: Float): ColorFilter {
            return ColorFilter(ColorFilter__nMakeHighContrast(grayscale, mode.ordinal, contrast))
        }

        fun makeTable(table: ByteArray): ColorFilter {
            require(table.size == 256) { "Expected 256 elements, got " + table.size }
            return ColorFilter(
                interopScope {
                    ColorFilter__nMakeTable(toInterop(table))
                }
            )
        }

        fun makeTableARGB(a: ByteArray?, r: ByteArray?, g: ByteArray?, b: ByteArray?): ColorFilter {
            require(a == null || a.size == 256) { "Expected 256 elements in a[], got " + a!!.size }
            require(r == null || r.size == 256) { "Expected 256 elements in r[], got " + r!!.size }
            require(g == null || g.size == 256) { "Expected 256 elements in g[], got " + g!!.size }
            require(b == null || b.size == 256) { "Expected 256 elements in b[], got " + b!!.size }
            interopScope {
                return ColorFilter(ColorFilter__nMakeTableARGB(
                    toInterop(a),
                    toInterop(r),
                    toInterop(g),
                    toInterop(b),
                ))
            }
        }

        fun makeOverdraw(colors: IntArray): ColorFilter {
            require(colors.size == 6) { "Expected 6 elements, got " + colors.size }
            return ColorFilter(ColorFilter__nMakeOverdraw(colors[0], colors[1], colors[2], colors[3], colors[4], colors[5]))
        }

        init {
            staticLoad()
        }

        val sRGBToLinearGamma = ColorFilter(ColorFilter__nGetSRGBToLinearGamma(), false)
        val linearToSRGBGamma = ColorFilter(ColorFilter__nGetLinearToSRGBGamma(), false)
        val luma = ColorFilter(ColorFilter__nGetLuma(), false)
    }

    internal constructor(ptr: NativePointer) : super(ptr)

    internal constructor(ptr: NativePointer, allowClose: Boolean) : super(ptr, allowClose)
}


internal expect fun ColorFilter__nMakeComposed(outer: NativePointer, inner: NativePointer): NativePointer

internal expect fun ColorFilter__nMakeBlend(color: Int, blendMode: Int): NativePointer

internal expect fun ColorFilter__nMakeMatrix(rowMajor: InteropPointer): NativePointer

internal expect fun ColorFilter__nMakeHSLAMatrix(rowMajor: InteropPointer): NativePointer

internal expect fun ColorFilter__nGetLinearToSRGBGamma(): NativePointer

internal expect fun ColorFilter__nGetSRGBToLinearGamma(): NativePointer

internal expect fun ColorFilter__nMakeLerp(t: Float, dstPtr: NativePointer, srcPtr: NativePointer): NativePointer

internal expect fun ColorFilter__nMakeLighting(colorMul: Int, colorAdd: Int): NativePointer

internal expect fun ColorFilter__nMakeHighContrast(grayscale: Boolean, inversionMode: Int, contrast: Float): NativePointer

internal expect fun ColorFilter__nMakeTable(table: InteropPointer): NativePointer

internal expect fun ColorFilter__nMakeOverdraw(c0: Int, c1: Int, c2: Int, c3: Int, c4: Int, c5: Int): NativePointer

internal expect fun ColorFilter__nGetLuma(): NativePointer

internal expect fun ColorFilter__nMakeTableARGB(a: InteropPointer, r: InteropPointer, g: InteropPointer, b: InteropPointer): NativePointer
