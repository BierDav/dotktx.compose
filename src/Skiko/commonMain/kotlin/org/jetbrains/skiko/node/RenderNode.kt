package org.jetbrains.skiko.node

import org.jetbrains.skia.*
import org.jetbrains.skia.impl.*
import org.jetbrains.skia.impl.Library.Companion.staticLoad
/**
 * <p>RenderNode is used to build hardware accelerated rendering hierarchies. Each RenderNode
 * contains both a display list as well as a set of properties that affect the rendering of the
 * display list. RenderNodes are used internally for all Views by default and are not typically
 * used directly.</p>
 *
 * <p>RenderNodes are used to divide up the rendering content of a complex scene into smaller
 * pieces that can then be updated individually more cheaply. Updating part of the scene only needs
 * to update the display list or properties of a small number of RenderNode instead of redrawing
 * everything from scratch. A RenderNode only needs its display list re-recorded when its content
 * alone should be changed. RenderNodes can also be transformed without re-recording the display
 * list through the transform properties.</p>
 *
 * <p>A tree of RenderNodes is owned by a single thread. Recording, changing a property and drawing
 * all mutate the node they are called on, and changing a property of one node may also mutate the
 * nodes drawing it, so none of them may run concurrently with each other. A picture recorded from
 * a node is immutable and can be replayed on any thread.</p>
 */
class RenderNode internal constructor(ptr: NativePointer, managed: Boolean = true) : RefCnt(ptr, managed) {
    private companion object {
        init {
            staticLoad()
        }
    }

    constructor(context: RenderNodeContext) : this(RenderNode_RenderNode_nMake(getPtr(context))) {
        Stats.onNativeCall()
    }

    /**
     * Optional paint used when compositing this RenderNode into an offscreen layer.
     *
     * When set, the paint alpha is applied to the composited layer content and therefore
     * overrides [alpha] for content rendering semantics.
     *
     * This does not affect shadow opacity: shadows are still modulated by [alpha].
     */
    var layerPaint: Paint?
        get() = try {
            Stats.onNativeCall()
            val ptr = RenderNode_RenderNode_nGetLayerPaint(_ptr)
            if (ptr == NullPointer) null else Paint(ptr, false)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetLayerPaint(_ptr, getPtr(value))
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(value)
        }


    var bounds: Rect
        get() = try {
            Stats.onNativeCall()
            Rect.fromInteropPointer { RenderNode_RenderNode_nGetBounds(_ptr, it) }
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = setNodeBounds(value.left, value.top, value.right, value.bottom)

    /**
     * Sets the bounds for this RenderNode internally and can be used to avoid Rect object creation.
     */
    fun setNodeBounds(left: Float, top: Float, right: Float, bottom: Float) {
        try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetBounds(_ptr, left, top, right, bottom)
        } finally {
            reachabilityBarrier(this)
        }
    }

    var pivot: Point
        get() = try {
            Stats.onNativeCall()
            Point.fromInteropPointer { RenderNode_RenderNode_nGetPivot(_ptr, it) }
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = setNodePivot(value.x, value.y)

    /**
     * Sets the pivot point for this RenderNode internally and can be used to avoid Point object creation.
     */
    fun setNodePivot(x: Float, y: Float) {
        try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetPivot(_ptr, x, y)
        } finally {
            reachabilityBarrier(this)
        }
    }

    /**
     * Alpha multiplier for this RenderNode.
     *
     * When [layerPaint] is null, this alpha is applied during content replay. When [layerPaint]
     * is set, content alpha is taken from [layerPaint] instead.
     *
     * Shadow opacity is always modulated by this alpha, regardless of [layerPaint].
     */
    var alpha: Float
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetAlpha(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetAlpha(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var scaleX: Float
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetScaleX(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetScaleX(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var scaleY: Float
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetScaleY(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetScaleY(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var translationX: Float
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetTranslationX(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetTranslationX(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var translationY: Float
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetTranslationY(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetTranslationY(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var shadowElevation: Float
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetShadowElevation(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetShadowElevation(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var ambientShadowColor: Int
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetAmbientShadowColor(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetAmbientShadowColor(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var spotShadowColor: Int
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetSpotShadowColor(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetSpotShadowColor(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var rotationX: Float
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetRotationX(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetRotationX(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var rotationY: Float
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetRotationY(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetRotationY(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var rotationZ: Float
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetRotationZ(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetRotationZ(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    var cameraDistance: Float
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetCameraDistance(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetCameraDistance(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    fun setClipRect(r: Rect, mode: ClipMode = ClipMode.INTERSECT, antiAlias: Boolean = false) {
        setClipRect(r.left, r.top, r.right, r.bottom, mode, antiAlias)
    }

    fun setClipRect(left: Float, top: Float, right: Float, bottom: Float, mode: ClipMode = ClipMode.INTERSECT, antiAlias: Boolean = false) {
        Stats.onNativeCall()
        RenderNode_RenderNode_nSetClipRect(
            ptr = _ptr,
            left = left,
            top = top,
            right = right,
            bottom = bottom,
            mode = mode.ordinal,
            antiAlias = antiAlias
        )
    }

    fun setClipRRect(r: RRect, mode: ClipMode = ClipMode.INTERSECT, antiAlias: Boolean = false) {
        setClipRRect(r.left, r.top, r.right, r.bottom, r.radii, mode, antiAlias)
    }

    fun setClipRRect(left: Float, top: Float, right: Float, bottom: Float, radii: FloatArray, mode: ClipMode = ClipMode.INTERSECT, antiAlias: Boolean = false) {
        Stats.onNativeCall()
        interopScope {
            RenderNode_RenderNode_nSetClipRRect(
                ptr = _ptr,
                left = left,
                top = top,
                right = right,
                bottom = bottom,
                radii = toInterop(radii),
                radiiSize = radii.size,
                mode = mode.ordinal,
                antiAlias = antiAlias
            )
        }
    }

    fun setClipPath(p: Path?, mode: ClipMode = ClipMode.INTERSECT, antiAlias: Boolean = false) {
        try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetClipPath(
                ptr = _ptr,
                pathPtr = getPtr(p),
                mode = mode.ordinal,
                antiAlias = antiAlias
            )
        } finally {
            reachabilityBarrier(this)
            reachabilityBarrier(p)
        }
    }

    var clip: Boolean
        get() = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nGetClip(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
        set(value) = try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nSetClip(_ptr, value)
        } finally {
            reachabilityBarrier(this)
        }

    fun beginRecording(): Canvas {
        return try {
            Stats.onNativeCall()
            Canvas(
                ptr = RenderNode_RenderNode_nBeginRecording(_ptr),
                managed = false,
                _owner = this
            )
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun endRecording() {
        try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nEndRecording(_ptr)
        } finally {
            reachabilityBarrier(this)
        }
    }

    fun drawInto(canvas: Canvas) {
        try {
            Stats.onNativeCall()
            RenderNode_RenderNode_nDrawInto(_ptr, getPtr(canvas))
        } finally {
            reachabilityBarrier(this)
        }
    }
}

internal expect fun RenderNode_RenderNode_nMake(context: NativePointer): NativePointer

internal expect fun RenderNode_RenderNode_nGetLayerPaint(ptr: NativePointer): NativePointer

internal expect fun RenderNode_RenderNode_nSetLayerPaint(ptr: NativePointer, paint: NativePointer)

internal expect fun RenderNode_RenderNode_nGetBounds(ptr: NativePointer, result: InteropPointer)

internal expect fun RenderNode_RenderNode_nSetBounds(ptr: NativePointer, left: Float, top: Float, right: Float, bottom: Float)

internal expect fun RenderNode_RenderNode_nGetPivot(ptr: NativePointer, result: InteropPointer)

internal expect fun RenderNode_RenderNode_nSetPivot(ptr: NativePointer, x: Float, y: Float)

internal expect fun RenderNode_RenderNode_nGetAlpha(ptr: NativePointer): Float

internal expect fun RenderNode_RenderNode_nSetAlpha(ptr: NativePointer, alpha: Float)

internal expect fun RenderNode_RenderNode_nGetScaleX(ptr: NativePointer): Float

internal expect fun RenderNode_RenderNode_nSetScaleX(ptr: NativePointer, scaleX: Float)

internal expect fun RenderNode_RenderNode_nGetScaleY(ptr: NativePointer): Float

internal expect fun RenderNode_RenderNode_nSetScaleY(ptr: NativePointer, scaleY: Float)

internal expect fun RenderNode_RenderNode_nGetTranslationX(ptr: NativePointer): Float

internal expect fun RenderNode_RenderNode_nSetTranslationX(ptr: NativePointer, translationX: Float)

internal expect fun RenderNode_RenderNode_nGetTranslationY(ptr: NativePointer): Float

internal expect fun RenderNode_RenderNode_nSetTranslationY(ptr: NativePointer, translationY: Float)

internal expect fun RenderNode_RenderNode_nGetShadowElevation(ptr: NativePointer): Float

internal expect fun RenderNode_RenderNode_nSetShadowElevation(ptr: NativePointer, elevation: Float)

internal expect fun RenderNode_RenderNode_nGetAmbientShadowColor(ptr: NativePointer): Int

internal expect fun RenderNode_RenderNode_nSetAmbientShadowColor(ptr: NativePointer, color: Int)

internal expect fun RenderNode_RenderNode_nGetSpotShadowColor(ptr: NativePointer): Int

internal expect fun RenderNode_RenderNode_nSetSpotShadowColor(ptr: NativePointer, color: Int)

internal expect fun RenderNode_RenderNode_nGetRotationX(ptr: NativePointer): Float

internal expect fun RenderNode_RenderNode_nSetRotationX(ptr: NativePointer, rotationX: Float)

internal expect fun RenderNode_RenderNode_nGetRotationY(ptr: NativePointer): Float

internal expect fun RenderNode_RenderNode_nSetRotationY(ptr: NativePointer, rotationY: Float)

internal expect fun RenderNode_RenderNode_nGetRotationZ(ptr: NativePointer): Float

internal expect fun RenderNode_RenderNode_nSetRotationZ(ptr: NativePointer, rotationZ: Float)

internal expect fun RenderNode_RenderNode_nGetCameraDistance(ptr: NativePointer): Float

internal expect fun RenderNode_RenderNode_nSetCameraDistance(ptr: NativePointer, distance: Float)

internal expect fun RenderNode_RenderNode_nSetClipRect(ptr: NativePointer, left: Float, top: Float, right: Float, bottom: Float, mode: Int, antiAlias: Boolean)

internal expect fun RenderNode_RenderNode_nSetClipRRect(ptr: NativePointer, left: Float, top: Float, right: Float, bottom: Float, radii: InteropPointer, radiiSize: Int, mode: Int, antiAlias: Boolean)

internal expect fun RenderNode_RenderNode_nSetClipPath(ptr: NativePointer, pathPtr: NativePointer, mode: Int, antiAlias: Boolean)

internal expect fun RenderNode_RenderNode_nGetClip(ptr: NativePointer): Boolean

internal expect fun RenderNode_RenderNode_nSetClip(ptr: NativePointer, clip: Boolean)

internal expect fun RenderNode_RenderNode_nBeginRecording(ptr: NativePointer): NativePointer

internal expect fun RenderNode_RenderNode_nEndRecording(ptr: NativePointer)

internal expect fun RenderNode_RenderNode_nDrawInto(ptr: NativePointer, canvas: NativePointer)
