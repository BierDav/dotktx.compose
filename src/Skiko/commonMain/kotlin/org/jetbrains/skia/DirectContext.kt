package org.jetbrains.skia

import org.jetbrains.skia.impl.*
import org.jetbrains.skia.impl.Native.Companion.NullPointer
import org.jetbrains.skiko.ExperimentalSkikoApi
import org.jetbrains.skiko.InternalSkikoApi
import org.jetbrains.skiko.RenderException
import org.jetbrains.skiko.loadOpenGLLibrary

class DirectContext @InternalSkikoApi constructor(ptr: NativePointer, managed: Boolean = true) : RefCnt(ptr, managed) {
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

        /**
         * Creates Vulkan direct rendering context from Vulkan native objects.
         *
         * @param instancePtr pointer to VkInstance; must not be null
         * @param physicalDevicePtr pointer to VkPhysicalDevice; must not be null
         * @param devicePtr pointer to VkDevice; must not be null
         * @param queuePtr pointer to VkQueue; must not be null
         * @param graphicsQueueIndex index of the graphics queue used for rendering
         * @param instanceProcAddr pointer to vkGetInstanceProcAddr; must not be null
         * @param deviceProcAddr pointer to vkGetDeviceProcAddr; must not be null
         * @param apiVersion Vulkan API version
         * @param memoryAllocator custom allocator for Vulkan device memory, or null to use
         *                        Skia's built-in allocator
         */
        @ExperimentalSkikoApi
        fun makeVulkan(
            instancePtr: NativePointer,
            physicalDevicePtr: NativePointer,
            devicePtr: NativePointer,
            queuePtr: NativePointer,
            graphicsQueueIndex: Int,
            instanceProcAddr: NativePointer,
            deviceProcAddr: NativePointer,
            apiVersion: Int,
            memoryAllocator: VulkanMemoryAllocator? = null
        ): DirectContext {
            require(instancePtr != NullPointer) { "instancePtr must not be null" }
            require(physicalDevicePtr != NullPointer) { "physicalDevicePtr must not be null" }
            require(devicePtr != NullPointer) { "devicePtr must not be null" }
            require(queuePtr != NullPointer) { "queuePtr must not be null" }
            require(graphicsQueueIndex >= 0) { "graphicsQueueIndex must be non-negative" }
            require(instanceProcAddr != NullPointer) { "instanceProcAddr must not be null" }
            require(deviceProcAddr != NullPointer) { "deviceProcAddr must not be null" }

            Stats.onNativeCall()
            val ptr = nMakeVulkanImpl(
                instancePtr,
                physicalDevicePtr,
                devicePtr,
                queuePtr,
                graphicsQueueIndex,
                instanceProcAddr,
                deviceProcAddr,
                apiVersion,
                memoryAllocator
            )
            if (ptr == NullPointer) throw RenderException("Can't create Vulkan DirectContext")
            return DirectContext(ptr)
        }

        init {
            GaneshLibrary.load()
        }
    }

    fun flush(): DirectContext {
        Stats.onNativeCall()
        DirectContext_DirectContext_nFlushDefault(nativePtr)
        return this
    }

    fun flush(surface: Surface): DirectContext {
        Stats.onNativeCall()
        DirectContext_DirectContext_nFlush(nativePtr, surface.nativePtr)
        return this
    }

    fun resetAll(): DirectContext {
        Stats.onNativeCall()
        DirectContext__nReset(nativePtr, -1)
        return this
    }

    fun resetGLAll(): DirectContext {
        Stats.onNativeCall()
        DirectContext__nReset(nativePtr, 0xffff)
        return this
    }

    fun resetGL(vararg states: GLBackendState): DirectContext {
        Stats.onNativeCall()
        var flags = 0
        for (state in states) flags = flags or state._bit
        DirectContext__nReset(nativePtr, flags)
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
        DirectContext__nSubmit(nativePtr, syncCpu)
    }

    fun flushAndSubmit(surface: Surface, syncCpu: Boolean = false) {
        try {
            Stats.onNativeCall()
            DirectContext__nFlushAndSubmit(nativePtr, surface.nativePtr, syncCpu)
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
            DirectContext__nAbandon(nativePtr, 0)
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
                return DirectContext_DirectContext_nGetResourceCacheLimit(nativePtr)
            } finally {
                reachabilityBarrier(this)
            }
        }
        set(value) {
            try {
                Stats.onNativeCall()
                DirectContext_DirectContext_nSetResourceCacheLimit(nativePtr, value)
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

internal expect fun DirectContext__nMakeVulkan(instancePtr: NativePointer, physicalDevicePtr: NativePointer, devicePtr: NativePointer, queuePtr: NativePointer, graphicsQueueIndex: Int, instanceProcAddr: NativePointer, deviceProcAddr: NativePointer, apiVersion: Int, memoryAllocatorPtr: NativePointer): NativePointer

internal expect fun DirectContext__nSubmit(ptr: NativePointer, syncCpu: Boolean)

internal expect fun DirectContext__nFlushAndSubmit(ptr: NativePointer, surfacePtr: NativePointer, syncCpu: Boolean)

internal expect fun DirectContext__nReset(ptr: NativePointer, flags: Int)

internal expect fun DirectContext__nAbandon(ptr: NativePointer, flags: Int)

internal fun nMakeVulkanNoAllocator(
    instancePtr: NativePointer,
    physicalDevicePtr: NativePointer,
    devicePtr: NativePointer,
    queuePtr: NativePointer,
    graphicsQueueIndex: Int,
    instanceProcAddr: NativePointer,
    deviceProcAddr: NativePointer,
    apiVersion: Int
): NativePointer = DirectContext__nMakeVulkan(
    instancePtr, physicalDevicePtr, devicePtr, queuePtr,
    graphicsQueueIndex, instanceProcAddr, deviceProcAddr, apiVersion,
    NullPointer
)
