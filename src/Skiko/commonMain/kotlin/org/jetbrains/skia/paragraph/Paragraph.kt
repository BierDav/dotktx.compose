package org.jetbrains.skia.paragraph

import org.jetbrains.skia.*
import org.jetbrains.skia.impl.*
import org.jetbrains.skia.impl.Library.Companion.staticLoad

class Paragraph internal constructor(ptr: NativePointer, text: ManagedString?) : Managed(ptr, _FinalizerHolder.PTR) {
    companion object {
        init {
            staticLoad()
        }
    }

    private var _text: ManagedString?
    override fun close() {
        if (_text != null) {
            _text!!.close()
            _text = null
        }
        super.close()
    }

    val maxWidth: Float
        get() = try {
            Stats.onNativeCall()
            Paragraph__nGetMaxWidth(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
    val height: Float
        get() = try {
            Stats.onNativeCall()
            Paragraph__nGetHeight(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
    val minIntrinsicWidth: Float
        get() = try {
            Stats.onNativeCall()
            Paragraph__nGetMinIntrinsicWidth(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
    val maxIntrinsicWidth: Float
        get() = try {
            Stats.onNativeCall()
            Paragraph__nGetMaxIntrinsicWidth(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
    val alphabeticBaseline: Float
        get() = try {
            Stats.onNativeCall()
            Paragraph__nGetAlphabeticBaseline(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
    val ideographicBaseline: Float
        get() = try {
            Stats.onNativeCall()
            Paragraph__nGetIdeographicBaseline(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
    val longestLine: Float
        get() = try {
            Stats.onNativeCall()
            Paragraph__nGetLongestLine(_ptr)
        } finally {
            reachabilityBarrier(this)
        }

    fun didExceedMaxLines(): Boolean {
        return try {
            Stats.onNativeCall()
            Paragraph__nDidExceedMaxLines(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun layout(width: Float): Paragraph {
        Stats.onNativeCall()
        Paragraph__nLayout(_ptr, width)
        return this
    }

    fun paint(canvas: Canvas?, x: Float, y: Float): Paragraph {
        return try {
            Stats.onNativeCall()
            Paragraph__nPaint(_ptr, getPtr(canvas), x, y)
            this
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(canvas)
        }
    }

    /**
     * Returns a vector of bounding boxes that enclose all text between
     * start and end char indices, including start and excluding end.
     */
    fun getRectsForRange(
        start: Int,
        end: Int,
        rectHeightMode: RectHeightMode,
        rectWidthMode: RectWidthMode
    ): Array<TextBox> {
        return try {
            Stats.onNativeCall()
            interopScope {
                Paragraph__nGetRectsForRange(_ptr, start, end, rectHeightMode.ordinal, rectWidthMode.ordinal).fromInterop(TextBox)
            }
        } finally {
            reachabilityBarrier(this)
        }
    }

    val rectsForPlaceholders: Array<TextBox>
        get() = try {
            Stats.onNativeCall()
            interopScope {
                Paragraph__nGetRectsForPlaceholders(_ptr).fromInterop(TextBox)
            }
        } finally {
            reachabilityBarrier(this)
        }

    fun getGlyphPositionAtCoordinate(dx: Float, dy: Float): PositionWithAffinity {
        return try {
            Stats.onNativeCall()
            val res = Paragraph__nGetGlyphPositionAtCoordinate(_ptr, dx, dy)
            if (res >= 0) PositionWithAffinity(res, Affinity.DOWNSTREAM) else PositionWithAffinity(
                -res - 1,
                Affinity.UPSTREAM
            )
        } finally {
            reachabilityBarrier(this)
        }
    }



    fun getWordBoundary(offset: Int): IRange {
        return try {
            Stats.onNativeCall()
            IRange.fromInteropPointer { Paragraph__nGetWordBoundary(_ptr, offset, it) }
        } finally {
            reachabilityBarrier(this)
        }
    }

    private fun toIRange(p: Long) = IRange((p ushr 32).toInt(), (p and -1).toInt())

    val lineMetrics: Array<LineMetrics>
        get() = try {
            if (_text == null) {
                arrayOf<LineMetrics>()
            } else {
                Stats.onNativeCall()
                interopScope {
                    Paragraph__nGetLineMetrics(_ptr, getPtr(_text)).fromInterop(LineMetrics)
                }
            }
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(_text)
        }
    val lineNumber: Int
        get() = try {
            Stats.onNativeCall()
            Paragraph__nGetLineNumber(_ptr)
        } finally {
            reachabilityBarrier(this)
        }

    fun markDirty(): Paragraph {
        Stats.onNativeCall()
        Paragraph__nMarkDirty(_ptr)
        return this
    }

    val unresolvedGlyphsCount: Int
        get() = try {
            Stats.onNativeCall()
            Paragraph__nGetUnresolvedGlyphsCount(_ptr)
        } finally {
            reachabilityBarrier(this)
        }

    val unresolvedCodepointsCount: Int
        get() = try {
            Stats.onNativeCall()
            Paragraph__nGetUnresolvedCodepointsCount(_ptr)
        } finally {
            reachabilityBarrier(this)
        }

    val unresolvedCodepoints: IntArray
        get() = try {
            Stats.onNativeCall()
            val count = Paragraph__nGetUnresolvedCodepointsCount(_ptr)
            val result = IntArray(count)
            if (count > 0) {
                withResult(result) { Paragraph__nGetUnresolvedCodepoints(_ptr, it) }
            }
            result
        } finally {
            reachabilityBarrier(this)
        }

    fun updateAlignment(alignment: Alignment): Paragraph {
        Stats.onNativeCall()
        Paragraph__nUpdateAlignment(_ptr, alignment.ordinal)
        return this
    }

    // public Paragraph updateText(int from, String text) {
    //     Stats.onNativeCall();
    //     _nUpdateText(_ptr, from, text);
    //     // TODO: update _text
    //     return this;
    // }

    /**
     * `from` and `to` are ignored by skia
     * and change applies to the whole paragraph text
     * see: https://github.com/JetBrains/skia/blob/51072f3e6d263eeffed4c3038655ab1bf9cf8439/modules/skparagraph/src/ParagraphImpl.cpp#L1069
     */
    fun updateFontSize(from: Int, to: Int, size: Float): Paragraph {
        return try {
            if (_text != null) {
                Stats.onNativeCall()
                Paragraph__nUpdateFontSize(
                    _ptr,
                    from,
                    to,
                    size,
                    getPtr(_text)
                )
            }
            this
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(_text)
        }
    }

    /**
     * `from` and `to` are ignored by skia
     * and change applies to the whole paragraph text
     */
    fun updateForegroundPaint(from: Int, to: Int, paint: Paint): Paragraph {
        return try {
            if (_text != null) {
                Stats.onNativeCall()
                Paragraph__nUpdateForegroundPaint(
                    _ptr,
                    from,
                    to,
                    getPtr(paint),
                    getPtr(_text)
                )
            }
            this
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(paint)
            reachabilityBarrier(_text)
        }
    }

    /**
     * `from` and `to` are ignored by skia
     * and change applies to the whole paragraph text
     */
    fun updateBackgroundPaint(from: Int, to: Int, paint: Paint): Paragraph {
        return try {
            if (_text != null) {
                Stats.onNativeCall()
                Paragraph__nUpdateBackgroundPaint(
                    _ptr,
                    from,
                    to,
                    getPtr(paint),
                    getPtr(_text)
                )
            }
            this
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(paint)
            reachabilityBarrier(_text)
        }
    }

    fun getText(): String {
        return try {
            return _text.toString()
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(_text)
        }
    }

    private object _FinalizerHolder {
        val PTR = Paragraph_Paragraph_nGetFinalizer()
    }

    init {
        Stats.onNativeCall()
        _text = text
    }
}


internal expect fun Paragraph_Paragraph_nGetFinalizer(): NativePointer

internal expect fun Paragraph__nGetMaxWidth(ptr: NativePointer): Float

internal expect fun Paragraph__nGetHeight(ptr: NativePointer): Float

internal expect fun Paragraph__nGetMinIntrinsicWidth(ptr: NativePointer): Float

internal expect fun Paragraph__nGetMaxIntrinsicWidth(ptr: NativePointer): Float

internal expect fun Paragraph__nGetAlphabeticBaseline(ptr: NativePointer): Float

internal expect fun Paragraph__nGetIdeographicBaseline(ptr: NativePointer): Float

internal expect fun Paragraph__nGetLongestLine(ptr: NativePointer): Float

internal expect fun Paragraph__nDidExceedMaxLines(ptr: NativePointer): Boolean

internal expect fun Paragraph__nLayout(ptr: NativePointer, width: Float)

internal expect fun Paragraph__nPaint(ptr: NativePointer, canvasPtr: NativePointer, x: Float, y: Float)

internal expect fun Paragraph__nGetRectsForRange(ptr: NativePointer, start: Int, end: Int, rectHeightMode: Int, rectWidthMode: Int): InteropPointer


internal expect fun Paragraph__nGetRectsForPlaceholders(ptr: NativePointer): InteropPointer

internal expect fun Paragraph__nGetGlyphPositionAtCoordinate(ptr: NativePointer, dx: Float, dy: Float): Int

internal expect fun Paragraph__nGetWordBoundary(ptr: NativePointer, offset: Int, result: InteropPointer)

internal expect fun Paragraph__nGetLineMetrics(ptr: NativePointer, textPtr: NativePointer): InteropPointer

internal expect fun Paragraph__nGetLineNumber(ptr: NativePointer): Int

internal expect fun Paragraph__nMarkDirty(ptr: NativePointer)

internal expect fun Paragraph__nGetUnresolvedGlyphsCount(ptr: NativePointer): Int

internal expect fun Paragraph__nGetUnresolvedCodepointsCount(ptr: NativePointer): Int

internal expect fun Paragraph__nGetUnresolvedCodepoints(ptr: NativePointer, result: InteropPointer)

internal expect fun Paragraph__nUpdateAlignment(ptr: NativePointer, Align: Int)

internal expect fun Paragraph__nUpdateFontSize(ptr: NativePointer, from: Int, to: Int, size: Float, textPtr: NativePointer)

internal expect fun Paragraph__nUpdateForegroundPaint(ptr: NativePointer, from: Int, to: Int, paintPtr: NativePointer, textPtr: NativePointer)

internal expect fun Paragraph__nUpdateBackgroundPaint(ptr: NativePointer, from: Int, to: Int, paintPtr: NativePointer, textPtr: NativePointer)
