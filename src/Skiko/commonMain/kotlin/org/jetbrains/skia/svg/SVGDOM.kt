package org.jetbrains.skia.svg

import org.jetbrains.skia.impl.Library.Companion.staticLoad
import org.jetbrains.skia.*
import org.jetbrains.skia.ExternalSymbolName
import org.jetbrains.skia.impl.*

private fun makeSVGDOM(data: Data): NativePointer {
    Stats.onNativeCall()
    return try {
        SVGDOM_SVGDOM_nMakeFromData(getPtr(data))
    } finally {
        reachabilityBarrier(data)
    }
}

class SVGDOM internal constructor(ptr: NativePointer) : RefCnt(ptr) {
    companion object {
        init {
            staticLoad()
        }
    }

    constructor(data: Data) : this(makeSVGDOM(data))

    val root: SVGSVG?
        get() = try {
            Stats.onNativeCall()
            val ptr = SVGDOM_SVGDOM_nGetRoot(_ptr)
            if (ptr == NullPointer) null else SVGSVG(ptr)
        } finally {
            reachabilityBarrier(this)
        }

    /**
     * Deprecated. Use getRoot().intrinsicSize() instead
     */
    @get:Deprecated("")
    val containerSize: Point
        get() = try {
            Point.fromInteropPointer { SVGDOM_SVGDOM_nGetContainerSize(_ptr, it) }
        } finally {
            reachabilityBarrier(this)
        }

    fun setContainerSize(width: Float, height: Float) {
        Stats.onNativeCall()
        SVGDOM_SVGDOM_nSetContainerSize(_ptr, width, height)
    }

    fun setContainerSize(size: Point) {
        Stats.onNativeCall()
        SVGDOM_SVGDOM_nSetContainerSize(_ptr, size.x, size.y)
    }

    // sk_sp<SkSVGNode>* findNodeById(const char* id);
    fun render(canvas: Canvas): SVGDOM {
        return try {
            Stats.onNativeCall()
            SVGDOM_SVGDOM_nRender(_ptr, getPtr(canvas))
            this
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(canvas)
        }
    }
}

internal expect fun SVGDOM_SVGDOM_nMakeFromData(dataPtr: NativePointer): NativePointer

internal expect fun SVGDOM_SVGDOM_nGetRoot(ptr: NativePointer): NativePointer

internal expect fun SVGDOM_SVGDOM_nGetContainerSize(ptr: NativePointer, dst: InteropPointer)

internal expect fun SVGDOM_SVGDOM_nSetContainerSize(ptr: NativePointer, width: Float, height: Float)

internal expect fun SVGDOM_SVGDOM_nRender(ptr: NativePointer, canvasPtr: NativePointer)
