package org.jetbrains.skia.paragraph

import org.jetbrains.skia.impl.Library.Companion.staticLoad
import org.jetbrains.skia.ExternalSymbolName
import org.jetbrains.skia.ForceNativeThreadState
import org.jetbrains.skia.FontEdging
import org.jetbrains.skia.FontHinting
import org.jetbrains.skia.impl.*
import org.jetbrains.skia.impl.getPtr
import org.jetbrains.skia.impl.interopScope
import org.jetbrains.skia.impl.reachabilityBarrier
import org.jetbrains.skia.impl.withResult
import org.jetbrains.skia.impl.withStringResult

class ParagraphStyle : Managed(ParagraphStyle_ParagraphStyle_nMake(), _FinalizerHolder.PTR) {
    companion object {
        init {
            staticLoad()
        }
    }

    override fun nativeEquals(other: Native?): Boolean {
        return try {
            Stats.onNativeCall()
            ParagraphStyle__nEquals(_ptr, getPtr(other))
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(other)
        }
    }

    /**
     * Controls whether tab characters are replaced with spaces in text layout.
     *
     * Note:
     * All the platforms except web do not render tab characters even when this is 'false', but put a space instead.
     * With this property we can make web behave similarly, by setting true.
     */
    var replaceTabCharacters: Boolean
        get() = try {
            Stats.onNativeCall()
            ParagraphStyle__nGetReplaceTabCharacters(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            ParagraphStyle__nSetReplaceTabCharacters(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var strutStyle: StrutStyle
        get() = try {
            Stats.onNativeCall()
            StrutStyle(ParagraphStyle__nGetStrutStyle(_ptr))
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            ParagraphStyle__nSetStrutStyle(_ptr, getPtr(value))
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(value)
        }

    var textStyle: TextStyle
        get() = try {
            Stats.onNativeCall()
            TextStyle(ParagraphStyle__nGetTextStyle(_ptr))
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            ParagraphStyle__nSetTextStyle(_ptr, getPtr(value))
        } finally {
            reachabilityBarrier(value)
            reachabilityBarrier(this)
        }

    var direction: Direction
        get() = try {
            Stats.onNativeCall()
            Direction.entries[ParagraphStyle__nGetDirection(_ptr)]
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            ParagraphStyle__nSetDirection(_ptr, value.ordinal)
        } finally {
            reachabilityBarrier(this)
        }


    var alignment: Alignment
        get() = try {
            Stats.onNativeCall()
            Alignment.entries[ParagraphStyle__nGetAlignment(_ptr)]
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            ParagraphStyle__nSetAlignment(_ptr, value.ordinal)
        } finally {
            reachabilityBarrier(this)
        }

    var maxLinesCount: Int
        get() = try {
            Stats.onNativeCall()
            ParagraphStyle__nGetMaxLinesCount(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            ParagraphStyle__nSetMaxLinesCount(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var ellipsis: String?
        get() = try {
            Stats.onNativeCall()
            val ellipsis = ParagraphStyle__nGetEllipsis(_ptr)
            if (ellipsis == NullPointer) null else withStringResult { ellipsis }
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            interopScope {
                ParagraphStyle__nSetEllipsis(_ptr, toInterop(value))
            }
        } finally {
            reachabilityBarrier(this)
        }

    var height: Float
        get() = try {
            Stats.onNativeCall()
            ParagraphStyle_ParagraphStyle_nGetHeight(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            ParagraphStyle__nSetHeight(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }


    var heightMode: HeightMode
        get() = try {
            Stats.onNativeCall()
            HeightMode.entries[ParagraphStyle__nGetHeightMode(_ptr)]
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            ParagraphStyle__nSetHeightMode(_ptr, value.ordinal)
        } finally {
            reachabilityBarrier(this)
        }

    val effectiveAlignment: Alignment
        get() = try {
            Stats.onNativeCall()
            Alignment.entries[ParagraphStyle__nGetEffectiveAlignment(_ptr)]
        } finally {
            reachabilityBarrier(this)
        }

    val isHintingEnabled: Boolean
        get() = try {
            Stats.onNativeCall()
            ParagraphStyle__nIsHintingEnabled(_ptr)
        } finally {
            reachabilityBarrier(this)
        }

    fun disableHinting(): ParagraphStyle {
        Stats.onNativeCall()
        ParagraphStyle__nDisableHinting(_ptr)
        return this
    }

    @Suppress("DEPRECATION_ERROR")
    @Deprecated(
        message = "Replaced by separate properties in TextStyle: fontEdging, fontHinting, subpixel",
        level = DeprecationLevel.ERROR,
    )
    var fontRastrSettings: FontRastrSettings
        get() = textStyle.let {
            FontRastrSettings(it.fontEdging, it.fontHinting, it.subpixel)
        }
        set(value) = textStyle.let {
            it.fontEdging = value.edging
            it.fontHinting = value.hinting
            it.subpixel = value.subpixel
        }

    var isApplyRoundingHackEnabled: Boolean
        get() = try {
            Stats.onNativeCall()
            ParagraphStyle__nGetApplyRoundingHack(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            ParagraphStyle__nSetApplyRoundingHack(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var textIndent: TextIndent
        get() = try {
            Stats.onNativeCall()
            val indents = withResult(FloatArray(2)) {
                ParagraphStyle__nGetTextIndent(_ptr, it)
            }
            TextIndent(indents[0], indents[1])
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            ParagraphStyle__nSetTextIndent(_ptr, value.firstLine, value.restLine)
        } finally {
            reachabilityBarrier(this)
        }

    internal object _FinalizerHolder {
        val PTR = ParagraphStyle_ParagraphStyle_nGetFinalizer()
    }

    init {
        Stats.onNativeCall()
    }
}

internal expect fun ParagraphStyle_ParagraphStyle_nGetFinalizer(): NativePointer

internal expect fun ParagraphStyle_ParagraphStyle_nMake(): NativePointer

internal expect fun ParagraphStyle_ParagraphStyle_nGetHeight(ptr: NativePointer): Float

internal expect fun ParagraphStyle__nEquals(ptr: NativePointer, otherPtr: NativePointer): Boolean

internal expect fun ParagraphStyle__nGetStrutStyle(ptr: NativePointer): NativePointer

internal expect fun ParagraphStyle__nSetStrutStyle(ptr: NativePointer, stylePtr: NativePointer)

internal expect fun ParagraphStyle__nGetTextStyle(ptr: NativePointer): NativePointer

internal expect fun ParagraphStyle__nSetTextStyle(ptr: NativePointer, textStylePtr: NativePointer)

internal expect fun ParagraphStyle__nGetDirection(ptr: NativePointer): Int

internal expect fun ParagraphStyle__nSetDirection(ptr: NativePointer, direction: Int)

internal expect fun ParagraphStyle__nGetAlignment(ptr: NativePointer): Int

internal expect fun ParagraphStyle__nSetAlignment(ptr: NativePointer, align: Int)

internal expect fun ParagraphStyle__nGetMaxLinesCount(ptr: NativePointer): Int

internal expect fun ParagraphStyle__nSetMaxLinesCount(ptr: NativePointer, maxLines: Int)

internal expect fun ParagraphStyle__nGetEllipsis(ptr: NativePointer): NativePointer

internal expect fun ParagraphStyle__nSetEllipsis(ptr: NativePointer, ellipsis: InteropPointer)

internal expect fun ParagraphStyle__nSetHeight(ptr: NativePointer, height: Float)

internal expect fun ParagraphStyle__nGetHeightMode(ptr: NativePointer): Int

internal expect fun ParagraphStyle__nSetHeightMode(ptr: NativePointer, v: Int)

internal expect fun ParagraphStyle__nGetEffectiveAlignment(ptr: NativePointer): Int

internal expect fun ParagraphStyle__nIsHintingEnabled(ptr: NativePointer): Boolean

internal expect fun ParagraphStyle__nDisableHinting(ptr: NativePointer)

internal expect fun ParagraphStyle__nGetApplyRoundingHack(ptr: NativePointer): Boolean

internal expect fun ParagraphStyle__nSetApplyRoundingHack(ptr: NativePointer, value: Boolean)

internal expect fun ParagraphStyle__nSetTextIndent(ptr: NativePointer, firstLine: Float, restLine: Float)

internal expect fun ParagraphStyle__nGetTextIndent(ptr: NativePointer, result: InteropPointer)

internal expect fun ParagraphStyle__nGetReplaceTabCharacters(ptr: NativePointer): Boolean

internal expect fun ParagraphStyle__nSetReplaceTabCharacters(ptr: NativePointer, value: Boolean)
