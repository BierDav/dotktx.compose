package org.jetbrains.skia

import org.jetbrains.skia.impl.*
import org.jetbrains.skia.impl.Library.Companion.staticLoad
import org.jetbrains.skiko.RenderException
import org.jetbrains.skiko.loadOpenGLLibrary

class DirectContext internal constructor(ptr: NativePointer) : RefCnt(ptr) {
    companion object {
        fun makeGL(): DirectContext {
            Stats.onNativeCall()
            loadOpenGLLibrary()
            val ptr = DirectContext__nMakeGL()
            if (ptr == NullPointer) throw RenderException("Can't create OpenGL DirectContext")
            return DirectContext(ptr)
        }

        fun makeMetal(devicePtr: NativePointer, queuePtr: NativePointer): DirectContext {
            Stats.onNativeCall()
            return DirectContext(DirectContext__nMakeMetal(devicePtr, queuePtr))
        }

        /**
         *
         * Creates Direct3D direct rendering context from D3D12 native objects.
         *
         * For more information refer to skia GrDirectContext class.
         *
         * @param adapterPtr    pointer to IDXGIAdapter1 object; must be not zero
         * @param devicePtr     pointer to ID3D12Device object, which is created with
         * provided adapter in adapterPtr; must be not zero
         * @param queuePtr      Pointer to ID3D12CommandQueue object, which
         * is created with provided device in devicePtr with
         * type D3D12_COMMAND_LIST_TYPE_DIRECT; must be not zero
         */
        fun makeDirect3D(adapterPtr: NativePointer, devicePtr: NativePointer, queuePtr: NativePointer): DirectContext {
            Stats.onNativeCall()
            return DirectContext(DirectContext__nMakeDirect3D(adapterPtr, devicePtr, queuePtr))
        }

        init {
            staticLoad()
        }
    }

    fun flush(): DirectContext {
        Stats.onNativeCall()
        DirectContext_DirectContext_nFlushDefault(_ptr)
        return this
    }

    fun flush(surface: Surface): DirectContext {
        Stats.onNativeCall()
        DirectContext_DirectContext_nFlush(_ptr, surface._ptr)
        return this
    }

    fun resetAll(): DirectContext {
        Stats.onNativeCall()
        DirectContext__nReset(_ptr, -1)
        return this
    }

    fun resetGLAll(): DirectContext {
        Stats.onNativeCall()
        DirectContext__nReset(_ptr, 0xffff)
        return this
    }

    fun resetGL(vararg states: GLBackendState): DirectContext {
        Stats.onNativeCall()
        var flags = 0
        for (state in states) flags = flags or state._bit
        DirectContext__nReset(_ptr, flags)
        return this
    }

    /**
     *
     * Submit outstanding work to the gpu from all previously un-submitted flushes.
     *
     * If the syncCpu flag is true this function will return once the gpu has finished with all submitted work.
     *
     * For more information refer to skia GrDirectContext::submit(bool syncCpu) method.
     *
     * @param syncCpu flag to sync cpu and gpu work submission
     */
    fun submit(syncCpu: Boolean) {
        Stats.onNativeCall()
        DirectContext__nSubmit(_ptr, syncCpu)
    }

    fun flushAndSubmit(surface: Surface, syncCpu: Boolean = false) {
        try {
            Stats.onNativeCall()
            DirectContext__nFlushAndSubmit(_ptr, surface._ptr, syncCpu)
        } finally {
            reachabilityBarrier(this)
        }
    }

    /**
     *
     * Abandons all GPU resources and assumes the underlying backend 3D API context is no longer
     * usable. Call this if you have lost the associated GPU context, and thus internal texture,
     * buffer, etc. references/IDs are now invalid. Calling this ensures that the destructors of the
     * context and any of its created resource objects will not make backend 3D API calls. Content
     * rendered but not previously flushed may be lost. After this function is called all subsequent
     * calls on the context will fail or be no-ops.
     *
     *
     * The typical use case for this function is that the underlying 3D context was lost and further
     * API calls may crash.
     *
     *
     * For Vulkan, even if the device becomes lost, the VkQueue, VkDevice, or VkInstance used to
     * create the context must be kept alive even after abandoning the context. Those objects must
     * live for the lifetime of the context object itself. The reason for this is so that
     * we can continue to delete any outstanding GrBackendTextures/RenderTargets which must be
     * cleaned up even in a device lost state.
     */
    fun abandon() {
        try {
            Stats.onNativeCall()
            DirectContext__nAbandon(_ptr, 0)
        } finally {
            reachabilityBarrier(this)
        }
    }

    /**
     * GPU resource cache limit. If the cache currently exceeds this limit,
     * it will be purged (LRU) to keep the cache within the limit.
     */
    var resourceCacheLimit: Long
        get() {
            try {
                Stats.onNativeCall()
                return DirectContext_DirectContext_nGetResourceCacheLimit(_ptr)
            } finally {
                reachabilityBarrier(this)
            }
        }
        set(value) {
            try {
                Stats.onNativeCall()
                DirectContext_DirectContext_nSetResourceCacheLimit(_ptr, value)
            } finally {
                reachabilityBarrier(this)
            }
        }
}

fun <R> DirectContext.useContext(block: (ctx: DirectContext) -> R): R = use {
    block(this).also { abandon() }
}

internal expect fun DirectContext_DirectContext_nFlush(ptr: NativePointer, surfacePtr: NativePointer)

internal expect fun DirectContext_DirectContext_nFlushDefault(ptr: NativePointer)

internal expect fun DirectContext_DirectContext_nGetResourceCacheLimit(ptr: NativePointer): Long

internal expect fun DirectContext_DirectContext_nSetResourceCacheLimit(ptr: NativePointer, maxResourceBytes: Long)

internal expect fun DirectContext__nMakeGL(): NativePointer

internal expect fun DirectContext__nMakeMetal(devicePtr: NativePointer, queuePtr: NativePointer): NativePointer

internal expect fun DirectContext__nMakeDirect3D(adapterPtr: NativePointer, devicePtr: NativePointer, queuePtr: NativePointer): NativePointer

internal expect fun DirectContext__nSubmit(ptr: NativePointer, syncCpu: Boolean)

internal expect fun DirectContext__nFlushAndSubmit(ptr: NativePointer, surfacePtr: NativePointer, syncCpu: Boolean)

internal expect fun DirectContext__nReset(ptr: NativePointer, flags: Int)

internal expect fun DirectContext__nAbandon(ptr: NativePointer, flags: Int)
