package org.jetbrains.skia.svg

import org.jetbrains.skia.impl.Library.Companion.staticLoad
import org.jetbrains.skia.*
import org.jetbrains.skia.ExternalSymbolName
import org.jetbrains.skia.ForceNativeThreadState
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

    /**
     * Parses [data] without a font manager or a resource provider.
     *
     * `<text>` nodes that need a font are not drawn. Use [Builder.setFontManager] when the SVG
     * contains text. `<image>` nodes are not drawn. Use [Builder.setResourceProvider] when the SVG
     * embeds or references images.
     */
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

    /**
     * Builds an [SVGDOM] the same way as [SkSVGDOM.Builder](https://api.skia.org/classSkSVGDOM_1_1Builder.html).
     *
     * A font manager has to be set before [buildFromData] for `<text>` to be drawn. A resource
     * provider has to be set before [buildFromData] for `<image>` to be drawn. Both are referenced
     * by the resulting [SVGDOM] for as long as that DOM lives, independently of this builder.
     * Images are decoded when [render] runs, not while parsing.
     */
    class Builder internal constructor(ptr: NativePointer) : Managed(ptr, _FinalizerHolder.PTR) {
        private object _FinalizerHolder {
            val PTR = SVGDOM_SVGDOM_nBuilderGetFinalizer()
        }

        constructor() : this(SVGDOM_SVGDOM_nBuilderMake()) {
            Stats.onNativeCall()
        }

        /**
         * Font manager used to load fonts for `<text>` nodes.
         *
         * Without one, text that needs a font is not drawn. [FontMgr.default] resolves families
         * from the system; a [org.jetbrains.skia.paragraph.TypefaceFontProvider] resolves only the
         * typefaces registered on it.
         *
         * Passing `null` clears a manager set earlier.
         */
        fun setFontManager(fontMgr: FontMgr?): Builder {
            return try {
                Stats.onNativeCall()
                SVGDOM_SVGDOM_nBuilderSetFontManager(_ptr, getPtr(fontMgr))
                this
            } finally {
                reachabilityBarrier(this)
                reachabilityBarrier(fontMgr)
            }
        }

        /**
         * Provider used to load images referenced by `<image>` and `<feImage>`.
         *
         * Without one, those nodes are not drawn. [SVGResourceProvider.makeDataURI] decodes
         * base64 `data:image/` payloads that are already in the document. It does not fetch
         * `http`, `https`, or `file` URLs, and it does not read the filesystem.
         *
         * Passing `null` clears a provider set earlier.
         */
        fun setResourceProvider(resourceProvider: SVGResourceProvider?): Builder {
            return try {
                Stats.onNativeCall()
                SVGDOM_SVGDOM_nBuilderSetResourceProvider(_ptr, getPtr(resourceProvider))
                this
            } finally {
                reachabilityBarrier(this)
                reachabilityBarrier(resourceProvider)
            }
        }

        /**
         * Parses [data]. Returns `null` when the stream is not an SVG document with an `<svg>` root.
         */
        fun buildFromData(data: Data): SVGDOM? {
            return try {
                Stats.onNativeCall()
                val ptr = SVGDOM_SVGDOM_nBuilderBuildFromData(_ptr, getPtr(data))
                if (ptr == NullPointer) null else SVGDOM(ptr)
            } finally {
                reachabilityBarrier(this)
                reachabilityBarrier(data)
            }
        }
    }
}

internal expect fun SVGDOM_SVGDOM_nMakeFromData(dataPtr: NativePointer): NativePointer

internal expect fun SVGDOM_SVGDOM_nGetRoot(ptr: NativePointer): NativePointer

internal expect fun SVGDOM_SVGDOM_nGetContainerSize(ptr: NativePointer, dst: InteropPointer)

internal expect fun SVGDOM_SVGDOM_nSetContainerSize(ptr: NativePointer, width: Float, height: Float)

internal expect fun SVGDOM_SVGDOM_nRender(ptr: NativePointer, canvasPtr: NativePointer)

internal expect fun SVGDOM_SVGDOM_nBuilderGetFinalizer(): NativePointer

internal expect fun SVGDOM_SVGDOM_nBuilderMake(): NativePointer

internal expect fun SVGDOM_SVGDOM_nBuilderSetFontManager(ptr: NativePointer, fontMgrPtr: NativePointer)

internal expect fun SVGDOM_SVGDOM_nBuilderSetResourceProvider(ptr: NativePointer, resourceProviderPtr: NativePointer)

internal expect fun SVGDOM_SVGDOM_nBuilderBuildFromData(ptr: NativePointer, dataPtr: NativePointer): NativePointer
