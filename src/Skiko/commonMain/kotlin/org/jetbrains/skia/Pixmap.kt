package org.jetbrains.skia

import org.jetbrains.skia.impl.*
import org.jetbrains.skiko.internal.maybeSynchronized

class Pixmap internal constructor(ptr: NativePointer, managed: Boolean) :
    Managed(ptr, _FinalizerHolder.PTR, managed) {

    /**
     * A reference to the underlying memory to prevent it from being cleaned up by GC.
     *  It's used in [reset] and [make].
     */
    private var underlyingMemoryOwner: Managed? = null

    private var _imageInfo: ImageInfo ? = null
    private val _imageInfoLock = Unit

    constructor() : this(Pixmap__nMakeNull(), true) {
        Stats.onNativeCall()
    }

    fun reset() {
        Stats.onNativeCall()
        maybeSynchronized(_imageInfoLock) {
            _imageInfo = null
            Pixmap_Pixmap_nReset(_ptr)
        }
        underlyingMemoryOwner = null
        reachabilityBarrier(this)
    }

    fun reset(info: ImageInfo, addr: NativePointer, rowBytes: Int, underlyingMemoryOwner: Managed? = null) {
        Stats.onNativeCall()
        maybeSynchronized(_imageInfoLock) {
            _imageInfo = null
            Pixmap__nResetWithInfo(
                _ptr,
                info.width, info.height,
                info.colorInfo.colorType.ordinal,
                info.colorInfo.alphaType.ordinal,
                getPtr(info.colorInfo.colorSpace), addr, rowBytes
            )
        }
        this.underlyingMemoryOwner = underlyingMemoryOwner
        reachabilityBarrier(this)
        reachabilityBarrier(info.colorInfo.colorSpace)
    }

    fun reset(info: ImageInfo, buffer: Data, rowBytes: Int) {
        reset(info = info, addr = buffer.writableData(), rowBytes = rowBytes, underlyingMemoryOwner = buffer)
    }

    fun setColorSpace(colorSpace: ColorSpace?) {
        Stats.onNativeCall()
        maybeSynchronized(_imageInfoLock) {
            _imageInfo = null
            Pixmap__nSetColorSpace(_ptr, getPtr(colorSpace))
        }
        reachabilityBarrier(this)
        reachabilityBarrier(colorSpace)
    }

    fun extractSubset(subsetPtr: NativePointer, area: IRect): Boolean {
        return try {
            Pixmap_Pixmap_nExtractSubset(
                _ptr,
                subsetPtr,
                area.left,
                area.top,
                area.right,
                area.bottom
            )
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun extractSubset(subset: Pixmap, area: IRect): Boolean {
        return extractSubset(subset._ptr, area)
    }

    val info: ImageInfo
        get() {
            Stats.onNativeCall()
            return try {
                maybeSynchronized(_imageInfoLock) {
                    if (_imageInfo == null) {
                        _imageInfo = ImageInfo.createUsing(
                            _ptr = _ptr,
                            _nGetImageInfo = ::Pixmap__nGetInfo
                        )
                    }
                    _imageInfo!!
                }
            } finally {
                reachabilityBarrier(this)
            }
        }
    val rowBytes: Int
        get() {
            Stats.onNativeCall()
            return try {
                Pixmap_Pixmap_nGetRowBytes(_ptr)
            } finally {
                reachabilityBarrier(this)
            }
        }
    val addr: NativePointer
        get() {
            Stats.onNativeCall()
            return try {
                Pixmap__nGetAddr(_ptr)
            } finally {
                reachabilityBarrier(this)
            }
        }
    val rowBytesAsPixels: Int
        get() {
            Stats.onNativeCall()
            return try {
                Pixmap_Pixmap_nGetRowBytesAsPixels(_ptr)
            } finally {
                reachabilityBarrier(this)
            }
        }

    fun computeByteSize(): Int {
        Stats.onNativeCall()
        return try {
            Pixmap_Pixmap_nComputeByteSize(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun computeIsOpaque(): Boolean {
        Stats.onNativeCall()
        return try {
            Pixmap_Pixmap_nComputeIsOpaque(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun getColor(x: Int, y: Int): Int {
        Stats.onNativeCall()
        return try {
            Pixmap_Pixmap_nGetColor(_ptr, x, y)
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun getAlphaF(x: Int, y: Int): Float {
        Stats.onNativeCall()
        return try {
            Pixmap__nGetAlphaF(_ptr, x, y)
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun getAddr(x: Int, y: Int): NativePointer {
        Stats.onNativeCall()
        return try {
            Pixmap__nGetAddrAt(_ptr, x, y)
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun readPixels(info: ImageInfo, addr: NativePointer, rowBytes: Int): Boolean {
        Stats.onNativeCall()
        return try {
            Pixmap__nReadPixels(
                _ptr,
                info.width, info.height,
                info.colorInfo.colorType.ordinal,
                info.colorInfo.alphaType.ordinal,
                getPtr(info.colorInfo.colorSpace), addr, rowBytes
            )
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(info.colorInfo.colorSpace)
        }
    }

    fun readPixels(info: ImageInfo, addr: NativePointer, rowBytes: Int, srcX: Int, srcY: Int): Boolean {
        Stats.onNativeCall()
        return try {
            Pixmap__nReadPixelsFromPoint(
                _ptr,
                info.width, info.height,
                info.colorInfo.colorType.ordinal,
                info.colorInfo.alphaType.ordinal,
                getPtr(info.colorInfo.colorSpace), addr, rowBytes,
                srcX, srcY
            )
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(info.colorInfo.colorSpace)
        }
    }

    fun readPixels(pixmap: Pixmap?): Boolean {
        Stats.onNativeCall()
        return try {
            maybeSynchronized(_imageInfoLock) {
                _imageInfo = null
                Pixmap__nReadPixelsToPixmap(
                    _ptr,
                    getPtr(pixmap)
                )
            }
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(pixmap)
        }
    }

    fun readPixels(pixmap: Pixmap, srcX: Int, srcY: Int): Boolean {
        Stats.onNativeCall()
        return try {
            maybeSynchronized(pixmap._imageInfoLock) {
                pixmap._imageInfo = null
                Pixmap__nReadPixelsToPixmapFromPoint(
                    _ptr,
                    getPtr(pixmap),
                    srcX,
                    srcY
                )
            }
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(pixmap)
        }
    }

    fun scalePixels(dstPixmap: Pixmap?, samplingMode: SamplingMode): Boolean {
        Stats.onNativeCall()
        return try {
            Pixmap__nScalePixels(
                _ptr,
                getPtr(dstPixmap),
                samplingMode._packedInt1(),
                samplingMode._packedInt2()
            )
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(dstPixmap)
        }
    }

    fun erase(color: Int): Boolean {
        Stats.onNativeCall()
        return try {
            Pixmap__nErase(_ptr, color)
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun erase(color: Int, subset: IRect): Boolean {
        Stats.onNativeCall()
        return try {
            Pixmap__nEraseSubset(
                _ptr,
                color,
                subset.left,
                subset.top,
                subset.right,
                subset.bottom
            )
        } finally {
            reachabilityBarrier(this)
        }
    }

    val buffer: Data
        get() = (underlyingMemoryOwner as? Data) ?: Data.makeWithoutCopy(
            memoryAddr = addr,
            length = computeByteSize(),
            underlyingMemoryOwner = this
        )

    private object _FinalizerHolder {
        val PTR = Pixmap_Pixmap_nGetFinalizer()
    }

    companion object {
        fun make(info: ImageInfo, buffer: Data, rowBytes: Int): Pixmap {
            return make(info, buffer.writableData(), rowBytes, underlyingMemoryOwner = buffer)
        }

        fun make(info: ImageInfo, addr: NativePointer, rowBytes: Int, underlyingMemoryOwner: Managed? = null): Pixmap {
            return try {
                val ptr = Pixmap_Pixmap_nMake(
                    info.width, info.height,
                    info.colorInfo.colorType.ordinal,
                    info.colorInfo.alphaType.ordinal,
                    getPtr(info.colorInfo.colorSpace), addr, rowBytes
                )
                require(ptr != NullPointer) { "Failed to create Pixmap." }
                Pixmap(ptr, true).also {
                    it.underlyingMemoryOwner = underlyingMemoryOwner
                }
            } finally {
                reachabilityBarrier(info.colorInfo.colorSpace)
            }
        }
    }
}


internal expect fun Pixmap_Pixmap_nGetFinalizer(): NativePointer

internal expect fun Pixmap_Pixmap_nReset(ptr: NativePointer)

internal expect fun Pixmap_Pixmap_nExtractSubset(ptr: NativePointer, subsetPtr: NativePointer, l: Int, t: Int, r: Int, b: Int): Boolean

internal expect fun Pixmap_Pixmap_nGetRowBytes(ptr: NativePointer): Int

internal expect fun Pixmap_Pixmap_nGetRowBytesAsPixels(ptr: NativePointer): Int

internal expect fun Pixmap_Pixmap_nComputeByteSize(ptr: NativePointer): Int

internal expect fun Pixmap_Pixmap_nComputeIsOpaque(ptr: NativePointer): Boolean

internal expect fun Pixmap_Pixmap_nGetColor(ptr: NativePointer, x: Int, y: Int): Int

internal expect fun Pixmap__nMakeNull(): NativePointer

internal expect fun Pixmap_Pixmap_nMake(width: Int, height: Int, colorType: Int, alphaType: Int, colorSpacePtr: NativePointer, pixelsPtr: NativePointer, rowBytes: Int): NativePointer

internal expect fun Pixmap__nResetWithInfo(ptr: NativePointer, width: Int, height: Int, colorType: Int, alphaType: Int, colorSpacePtr: NativePointer, pixelsPtr: NativePointer, rowBytes: Int)


internal expect fun Pixmap__nSetColorSpace(ptr: NativePointer, colorSpacePtr: NativePointer)

internal expect fun Pixmap__nGetInfo(ptr: NativePointer, imageInfo: InteropPointer, colorSpacePtrs: InteropPointer)

internal expect fun Pixmap__nGetAddr(ptr: NativePointer): NativePointer

// TODO methods flattening ImageInfo not included yet - use GetInfo() instead.

// TODO shiftPerPixel

internal expect fun Pixmap__nGetAlphaF(ptr: NativePointer, x: Int, y: Int): Float

internal expect fun Pixmap__nGetAddrAt(ptr: NativePointer, x: Int, y: Int): NativePointer

// methods related to C++ types(addr8/16/32/64, writable_addr8/16/32/64) not included - not needed

internal expect fun Pixmap__nReadPixels(ptr: NativePointer, width: Int, height: Int, colorType: Int, alphaType: Int, colorSpacePtr: NativePointer, dstPixelsPtr: NativePointer, dstRowBytes: Int): Boolean


internal expect fun Pixmap__nReadPixelsFromPoint(ptr: NativePointer, width: Int, height: Int, colorType: Int, alphaType: Int, colorSpacePtr: NativePointer, dstPixelsPtr: NativePointer, dstRowBytes: Int, srcX: Int, srcY: Int): Boolean


internal expect fun Pixmap__nReadPixelsToPixmap(ptr: NativePointer, dstPixmapPtr: NativePointer): Boolean

internal expect fun Pixmap__nReadPixelsToPixmapFromPoint(ptr: NativePointer, dstPixmapPtr: NativePointer, srcX: Int, srcY: Int): Boolean

internal expect fun Pixmap__nScalePixels(ptr: NativePointer, dstPixmapPtr: NativePointer, samplingOptionsVal1: Int, samplingOptionsVal2: Int): Boolean

internal expect fun Pixmap__nErase(ptr: NativePointer, color: Int): Boolean

internal expect fun Pixmap__nEraseSubset(ptr: NativePointer, color: Int, l: Int, t: Int, r: Int, b: Int): Boolean // TODO float erase methods not included
