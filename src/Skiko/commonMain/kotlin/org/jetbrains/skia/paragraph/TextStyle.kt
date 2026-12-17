package org.jetbrains.skia.paragraph

import org.jetbrains.skia.*
import org.jetbrains.skia.impl.*
import org.jetbrains.skia.impl.Library.Companion.staticLoad

class TextStyle internal constructor(ptr: NativePointer) : Managed(ptr, _FinalizerHolder.PTR) {
    companion object {
        init {
            staticLoad()
        }
    }

    constructor() : this(TextStyle_TextStyle_nMake()) {
        Stats.onNativeCall()
    }

    override fun nativeEquals(other: Native?): Boolean {
        return try {
            Stats.onNativeCall()
            TextStyle_TextStyle_nEquals(
                _ptr,
                getPtr(other)
            )
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(other)
        }
    }

    fun equals(attribute: TextStyleAttribute, other: TextStyle?): Boolean {
        return try {
            Stats.onNativeCall()
            TextStyle__nAttributeEquals(
                _ptr,
                attribute.ordinal,
                getPtr(other)
            )
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(other)
        }
    }

    var color: Int
        get() = try {
            Stats.onNativeCall()
            TextStyle__nGetColor(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setColor(value)
        }

    fun setColor(color: Int): TextStyle {
        try {
            Stats.onNativeCall()
            TextStyle__nSetColor(_ptr, color)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    var foreground: Paint?
        get() = try {
            Stats.onNativeCall()
            val ptr = TextStyle__nGetForeground(_ptr)
            if (ptr == NullPointer) null else Paint(ptr, true)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setForeground(value)
        }

    fun setForeground(paint: Paint?): TextStyle {
        return try {
            Stats.onNativeCall()
            TextStyle__nSetForeground(
                _ptr,
                getPtr(paint)
            )
            this
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(paint)
        }
    }

    var background: Paint?
        get() = try {
            Stats.onNativeCall()
            val ptr = TextStyle__nGetBackground(_ptr)
            if (ptr == NullPointer) null else Paint(ptr, true)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setBackground(value)
        }

    fun setBackground(paint: Paint?): TextStyle {
        return try {
            Stats.onNativeCall()
            TextStyle__nSetBackground(
                _ptr,
                getPtr(paint)
            )
            this
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(paint)
        }
    }

    var decorationStyle: DecorationStyle
        get() = try {
            Stats.onNativeCall()
            DecorationStyle.fromInteropPointer {
                TextStyle__nGetDecorationStyle(_ptr, it)
            }
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setDecorationStyle(value)
        }

    fun setDecorationStyle(d: DecorationStyle): TextStyle {
        try {
            Stats.onNativeCall()
            TextStyle__nSetDecorationStyle(
                _ptr,
                d._underline,
                d._overline,
                d._lineThrough,
                d._gaps,
                d.color,
                d._lineStyle.ordinal,
                d.thicknessMultiplier
            )
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    var fontStyle: FontStyle
        get() = try {
            Stats.onNativeCall()
            FontStyle(TextStyle_TextStyle_nGetFontStyle(_ptr))
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setFontStyle(value)
        }

    fun setFontStyle(s: FontStyle): TextStyle {
        try {
            Stats.onNativeCall()
            TextStyle_TextStyle_nSetFontStyle(_ptr, s._value)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    val shadows: Array<Shadow>
        get() = try {
            Stats.onNativeCall()
            Shadow.fromInteropPointer(TextStyle__nGetShadowsCount(_ptr)) {
                TextStyle__nGetShadows(_ptr, it)
            }
        } finally {
            reachabilityBarrier(this)
        }

    fun addShadow(s: Shadow): TextStyle {
        try {
            Stats.onNativeCall()
            TextStyle__nAddShadow(_ptr, s.color, s.offsetX, s.offsetY, s.blurSigma)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    fun addShadows(shadows: Array<Shadow>): TextStyle {
        for (s in shadows) addShadow(s)
        return this
    }

    fun clearShadows(): TextStyle {
        try {
            Stats.onNativeCall()
            TextStyle__nClearShadows(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    val fontFeatures: Array<FontFeature>
        get() = try {
            Stats.onNativeCall()
            val size = TextStyle__nGetFontFeaturesSize(_ptr)
            withResult(IntArray(size * 2)) {
                Stats.onNativeCall()
                TextStyle__nGetFontFeatures(_ptr, it)
            }.let {
                FontFeature.fromInteropEncodedBy2Ints(it)
            }
        } finally {
            reachabilityBarrier(this)
        }

    fun addFontFeature(f: FontFeature): TextStyle {
        try {
            Stats.onNativeCall()
            interopScope {
                TextStyle__nAddFontFeature(_ptr, toInterop(f.tag), f.value)
            }
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    fun addFontFeatures(FontFeatures: Array<FontFeature>): TextStyle {
        for (s in FontFeatures) addFontFeature(s)
        return this
    }

    fun clearFontFeatures(): TextStyle {
        try {
            Stats.onNativeCall()
            TextStyle__nClearFontFeatures(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    var fontSize: Float
        get() = try {
            Stats.onNativeCall()
            TextStyle_TextStyle_nGetFontSize(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setFontSize(value)
        }

    fun setFontSize(size: Float): TextStyle {
        check(!size.isNaN())
        try {
            Stats.onNativeCall()
            TextStyle_TextStyle_nSetFontSize(_ptr, size)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    var fontFamilies: Array<String>
        get() = try {
            Stats.onNativeCall()
            arrayDecoderScope({ ArrayDecoder(TextStyle_TextStyle_nGetFontFamilies(_ptr), ManagedString_nGetFinalizer()) }) { arrayDecoder ->
                (0 until arrayDecoder.size).map { i -> withStringResult(arrayDecoder.release(i)) }
            }.toTypedArray()
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setFontFamilies(value)
        }

    fun setFontFamily(family: String): TextStyle {
        return setFontFamilies(arrayOf(family))
    }

    fun setFontFamilies(families: Array<String>?): TextStyle {
        Stats.onNativeCall()
        interopScope {
            TextStyle__nSetFontFamilies(_ptr, toInterop(families), families?.size ?: 0)
        }
        return this
    }

    var height: Float?
        get() = try {
            Stats.onNativeCall()
            val height = TextStyle_TextStyle_nGetHeight(_ptr)
            if (height.isNaN()) null else height
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setHeight(value)
        }

    fun setHeight(height: Float?): TextStyle {
        if (height == null) {
            try {
                Stats.onNativeCall()
                TextStyle_TextStyle_nSetHeight(_ptr, false, 0f)
            } finally {
                reachabilityBarrier(this)
            }
        } else {
            check(!height.isNaN())
            try {
                Stats.onNativeCall()
                TextStyle_TextStyle_nSetHeight(_ptr, true, height)
            } finally {
                reachabilityBarrier(this)
            }
        }
        return this
    }

    @Deprecated("Replaced by topRatio")
    var isHalfLeading: Boolean
        get() = try {
            Stats.onNativeCall()
            TextStyle_TextStyle_nGetHalfLeading(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            @Suppress("DEPRECATION")
            setHalfLeading(value)
        }

    // Same as topRatio = halfLeading ? 0.5f : -1.0f
    @Deprecated("Replaced by topRatio")
    fun setHalfLeading(value: Boolean): TextStyle {
        try {
            Stats.onNativeCall()
            TextStyle_TextStyle_nSetHalfLeading(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    // [0..1]: the ratio of ascent to ascent+descent
    // -1: proportional to the ascent/descent
    var topRatio: Float
        get() = try {
            Stats.onNativeCall()
            TextStyle_TextStyle_nGetTopRatio(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setTopRatio(value)
        }

    fun setTopRatio(topRatio: Float): TextStyle {
        try {
            Stats.onNativeCall()
            TextStyle_TextStyle_nSetTopRatio(_ptr, topRatio)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    var letterSpacing: Float
        get() = try {
            Stats.onNativeCall()
            TextStyle__nGetLetterSpacing(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setLetterSpacing(value)
        }

    fun setLetterSpacing(letterSpacing: Float): TextStyle {
        check(!letterSpacing.isNaN())
        try {
            Stats.onNativeCall()
            TextStyle__nSetLetterSpacing(_ptr, letterSpacing)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    var baselineShift: Float
        get() = try {
            Stats.onNativeCall()
            TextStyle_TextStyle_nGetBaselineShift(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setBaselineShift(value)
        }

    fun setBaselineShift(baselineShift: Float): TextStyle {
        check(!baselineShift.isNaN())
        try {
            Stats.onNativeCall()
            TextStyle_TextStyle_nSetBaselineShift(_ptr, baselineShift)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    var wordSpacing: Float
        get() = try {
            Stats.onNativeCall()
            TextStyle__nGetWordSpacing(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setWordSpacing(value)
        }

    fun setWordSpacing(wordSpacing: Float): TextStyle {
        check(!wordSpacing.isNaN())
        try {
            Stats.onNativeCall()
            TextStyle__nSetWordSpacing(_ptr, wordSpacing)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    var typeface: Typeface?
        get() = try {
            Stats.onNativeCall()
            val ptr = TextStyle__nGetTypeface(_ptr)
            if (ptr == NullPointer) null else Typeface(ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setTypeface(value)
        }

    fun setTypeface(typeface: Typeface?): TextStyle {
        return try {
            Stats.onNativeCall()
            TextStyle__nSetTypeface(
                _ptr,
                getPtr(typeface)
            )
            this
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(typeface)
        }
    }

    var locale: String
        get() = try {
            Stats.onNativeCall()
            withStringResult {
                TextStyle__nGetLocale(_ptr)
            }
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setLocale(value)
        }

    fun setLocale(locale: String?): TextStyle {
        try {
            Stats.onNativeCall()
            interopScope {
                TextStyle__nSetLocale(_ptr, toInterop(locale))
            }
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    var baselineMode: BaselineMode
        get() = try {
            Stats.onNativeCall()
            BaselineMode.entries[TextStyle__nGetBaselineMode(_ptr)]
        } finally {
            reachabilityBarrier(this)
        }
        set(value) {
            setBaselineMode(value)
        }

    fun setBaselineMode(baseline: BaselineMode): TextStyle {
        try {
            Stats.onNativeCall()
            TextStyle__nSetBaselineMode(_ptr, baseline.ordinal)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    val fontMetrics: FontMetrics
        get() = try {
            Stats.onNativeCall()
            FontMetrics.fromInteropPointer {
                TextStyle__nGetFontMetrics(_ptr, it)
            }
        } finally {
            reachabilityBarrier(this)
        }

    val isPlaceholder: Boolean
        get() = try {
            Stats.onNativeCall()
            TextStyle__nIsPlaceholder(_ptr)
        } finally {
            reachabilityBarrier(this)
        }

    fun setPlaceholder(): TextStyle {
        try {
            Stats.onNativeCall()
            TextStyle__nSetPlaceholder(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        return this
    }

    var fontEdging: FontEdging
        get() = try {
            Stats.onNativeCall()
            FontEdging.entries[TextStyle__nGetFontEdging(_ptr)]
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            TextStyle__nSetFontEdging(_ptr, value.ordinal)
        } finally {
            reachabilityBarrier(this)
        }

    var subpixel: Boolean
        get() = try {
            Stats.onNativeCall()
            TextStyle__nGetSubpixel(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            TextStyle__nSetSubpixel(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var fontHinting: FontHinting
        get() = try {
            Stats.onNativeCall()
            FontHinting.entries[TextStyle__nGetFontHinting(_ptr)]
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            TextStyle__nSetFontHinting(_ptr, value.ordinal)
        } finally {
            reachabilityBarrier(this)
        }

    internal object _FinalizerHolder {
        val PTR = TextStyle_TextStyle_nGetFinalizer()
    }
}

internal expect fun TextStyle_TextStyle_nGetFinalizer(): NativePointer

internal expect fun TextStyle_TextStyle_nMake(): NativePointer

internal expect fun TextStyle_TextStyle_nEquals(ptr: NativePointer, otherPtr: NativePointer): Boolean

internal expect fun TextStyle_TextStyle_nGetFontStyle(ptr: NativePointer): Int

internal expect fun TextStyle_TextStyle_nSetFontStyle(ptr: NativePointer, fontStyle: Int)

internal expect fun TextStyle_TextStyle_nGetFontSize(ptr: NativePointer): Float

internal expect fun TextStyle_TextStyle_nSetFontSize(ptr: NativePointer, size: Float)

internal expect fun TextStyle_TextStyle_nGetFontFamilies(ptr: NativePointer): NativePointer

internal expect fun TextStyle_TextStyle_nGetHeight(ptr: NativePointer): Float

internal expect fun TextStyle_TextStyle_nSetHeight(ptr: NativePointer, override: Boolean, height: Float)

internal expect fun TextStyle_TextStyle_nGetHalfLeading(ptr: NativePointer): Boolean

internal expect fun TextStyle_TextStyle_nSetHalfLeading(ptr: NativePointer, value: Boolean)

internal expect fun TextStyle_TextStyle_nGetTopRatio(ptr: NativePointer): Float

internal expect fun TextStyle_TextStyle_nSetTopRatio(ptr: NativePointer, value: Float)

internal expect fun TextStyle_TextStyle_nGetBaselineShift(ptr: NativePointer): Float

internal expect fun TextStyle_TextStyle_nSetBaselineShift(ptr: NativePointer, baselineShift: Float)

internal expect fun TextStyle__nAttributeEquals(ptr: NativePointer, attribute: Int, otherPtr: NativePointer): Boolean

internal expect fun TextStyle__nGetColor(ptr: NativePointer): Int

internal expect fun TextStyle__nSetColor(ptr: NativePointer, color: Int)

internal expect fun TextStyle__nGetForeground(ptr: NativePointer): NativePointer

internal expect fun TextStyle__nSetForeground(ptr: NativePointer, paintPtr: NativePointer)

internal expect fun TextStyle__nGetBackground(ptr: NativePointer): NativePointer

internal expect fun TextStyle__nSetBackground(ptr: NativePointer, paintPtr: NativePointer)

internal expect fun TextStyle__nGetDecorationStyle(ptr: NativePointer, decorationStyle: InteropPointer)

internal expect fun TextStyle__nSetDecorationStyle(ptr: NativePointer, underline: Boolean, overline: Boolean, lineThrough: Boolean, gaps: Boolean, color: Int, style: Int, thicknessMultiplier: Float)

internal expect fun TextStyle__nGetShadowsCount(ptr: NativePointer): Int

internal expect fun TextStyle__nGetShadows(ptr: NativePointer, res: InteropPointer)

internal expect fun TextStyle__nAddShadow(ptr: NativePointer, color: Int, offsetX: Float, offsetY: Float, blurSigma: Double)

internal expect fun TextStyle__nClearShadows(ptr: NativePointer)

internal expect fun TextStyle__nGetFontFeatures(ptr: NativePointer, resultIntsArray: InteropPointer)

internal expect fun TextStyle__nGetFontFeaturesSize(ptr: NativePointer): Int

internal expect fun TextStyle__nAddFontFeature(ptr: NativePointer, name: InteropPointer, value: Int)

internal expect fun TextStyle__nClearFontFeatures(ptr: NativePointer)

internal expect fun TextStyle__nSetFontFamilies(ptr: NativePointer, families: InteropPointer, familiesSize: Int)

internal expect fun TextStyle__nGetLetterSpacing(ptr: NativePointer): Float

internal expect fun TextStyle__nSetLetterSpacing(ptr: NativePointer, letterSpacing: Float)

internal expect fun TextStyle__nGetWordSpacing(ptr: NativePointer): Float

internal expect fun TextStyle__nSetWordSpacing(ptr: NativePointer, wordSpacing: Float)

internal expect fun TextStyle__nGetTypeface(ptr: NativePointer): NativePointer

internal expect fun TextStyle__nSetTypeface(ptr: NativePointer, typefacePtr: NativePointer)

internal expect fun TextStyle__nGetLocale(ptr: NativePointer): NativePointer

internal expect fun TextStyle__nSetLocale(ptr: NativePointer, locale: InteropPointer)

internal expect fun TextStyle__nGetBaselineMode(ptr: NativePointer): Int

internal expect fun TextStyle__nSetBaselineMode(ptr: NativePointer, mode: Int)

internal expect fun TextStyle__nGetFontMetrics(ptr: NativePointer, fontMetrics: InteropPointer)

internal expect fun TextStyle__nIsPlaceholder(ptr: NativePointer): Boolean

internal expect fun TextStyle__nSetPlaceholder(ptr: NativePointer)

internal expect fun TextStyle__nGetFontEdging(ptr: NativePointer): Int

internal expect fun TextStyle__nSetFontEdging(ptr: NativePointer, fontEdging: Int)

internal expect fun TextStyle__nGetSubpixel(ptr: NativePointer): Boolean

internal expect fun TextStyle__nSetSubpixel(ptr: NativePointer, subpixel: Boolean)

internal expect fun TextStyle__nGetFontHinting(ptr: NativePointer): Int

internal expect fun TextStyle__nSetFontHinting(ptr: NativePointer, fontHinting: Int)
