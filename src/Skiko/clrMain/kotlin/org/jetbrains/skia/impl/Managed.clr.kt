package org.jetbrains.skia.impl

import System.IntPtr
import System.Runtime.InteropServices.CallingConvention
import System.Runtime.InteropServices.DllImportAttribute
import System.Runtime.InteropServices.SafeHandle
import kotlin.concurrent.Volatile

// close() frees the native object on the calling thread. An object that is dropped without close() is freed after a
// garbage collection, see NativeReleaseQueue.
actual abstract class Managed actual constructor(
    ptr: NativePointer, finalizer: NativePointer, managed: Boolean
) : Native(ptr) {
    private val handle: NativeHandle?

    init {
        if (managed) {
            require(ptr != NullPointer) { "Managed ptr is nullptr" }
            require(finalizer != NullPointer) { "Managed finalizer is nullptr" }
            handle = NativeHandle(ptr, finalizer)
        } else {
            handle = null
        }
    }

    actual open fun close() {
        require(_ptr != NullPointer) { "Object already closed: ${this::class.simpleName}, _ptr=$_ptr" }
        require(handle != null) { "Object is not managed, can't close(): ${this::class.simpleName}, _ptr=$_ptr" }
        _ptr = NullPointer
        handle.close(releaseHere = true)
    }

    actual open val isClosed: Boolean
        get() = _ptr == NullPointer
}

/** Owns one native object. The base class calls [ReleaseHandle] exactly once, whether close() or the finalizer is first. */
private class NativeHandle(ptr: NativePointer, private val finalizer: NativePointer) : SafeHandle(IntPtr.Zero, true) {
    @Volatile private var releaseHere = false

    init {
        SetHandle(ptr)
        NativeReleaseQueue.onCreated()
    }

    override val IsInvalid: Boolean
        get() = this.handle == IntPtr.Zero

    fun close(releaseHere: Boolean) {
        this.releaseHere = releaseHere
        Dispose()
    }

    override fun ReleaseHandle(): Boolean {
        NativeReleaseQueue.release(finalizer, this.handle, releaseHere)
        return true
    }
}

/**
 * Where native objects go that were garbage collected without close().
 *
 * Skia's GPU resources must be freed on the thread that owns the GPU context, and almost any object can hold one (a
 * Picture or a Paint may reference a GPU image). So while a thread is attached, the finalizer thread only queues
 * objects, and the attached thread frees them in [drain]. Without one, the finalizer thread frees them directly.
 *
 * `ClrComposeHost` attaches with its first `render` and drains before every frame. A program that draws to the GPU
 * without it calls these functions itself, all on its render thread.
 */
object NativeReleaseQueue {
    private val lock = Any()
    private val finalizers = ArrayList<NativePointer>()
    private val pointers = ArrayList<NativePointer>()
    private var attached = 0
    private var live = 0

    /** Native objects that Kotlin objects own and that have not been freed. */
    val liveCount: Int
        get() = locked { live }

    /**
     * Native pixel memory of live bitmaps, images and raster surfaces, as reported to the garbage collector with
     * `GC.AddMemoryPressure`. Programs that load images must not report it themselves.
     */
    val reportedPixelBytes: Long
        get() = PixelMemory.reportedBytes

    /**
     * A background garbage collection starts after this many bytes of new pixels, so that dropped bitmaps don't pile up.
     * 0 turns it off.
     */
    var collectAfterPixelBytes: Long
        get() = PixelMemory.collectAfterBytes
        set(value) { PixelMemory.collectAfterBytes = value }

    /** The least time between two such collections, so that an animation that creates bitmaps doesn't collect each frame. */
    var minPixelCollectIntervalMillis: Long
        get() = PixelMemory.minCollectIntervalMillis
        set(value) { PixelMemory.minCollectIntervalMillis = value }

    /** How many collections new pixels have started. */
    val pixelCollections: Int
        get() = PixelMemory.collections

    fun attach() {
        locked { attached++ }
    }

    /** Frees what is queued. Later garbage is freed by the finalizer thread, unless another host is attached. */
    fun detach() {
        drain()
        locked { attached-- }
        drain()
    }

    fun drain() {
        while (true) {
            var finalizer = IntPtr.Zero
            var pointer = IntPtr.Zero
            // Free outside the lock: a native destructor can take long.
            System.Threading.Monitor.Enter(lock)
            try {
                val last = pointers.size - 1
                if (last >= 0) {
                    finalizer = finalizers.removeAt(last)
                    pointer = pointers.removeAt(last)
                }
            } finally {
                System.Threading.Monitor.Exit(lock)
            }
            if (pointer == IntPtr.Zero) return
            free(finalizer, pointer)
        }
    }

    internal fun onCreated() {
        locked { live++ }
    }

    internal fun release(finalizer: NativePointer, pointer: NativePointer, here: Boolean) {
        val queued = locked {
            if (here || attached == 0) {
                false
            } else {
                finalizers.add(finalizer)
                pointers.add(pointer)
                true
            }
        }
        if (!queued) free(finalizer, pointer)
    }

    private fun free(finalizer: NativePointer, pointer: NativePointer) {
        PixelMemory.onFree(finalizer, pointer)
        _nInvokeFinalizer(finalizer, pointer)
        locked { live-- }
    }

    private fun <T> locked(block: () -> T): T {
        System.Threading.Monitor.Enter(lock)
        try {
            return block()
        } finally {
            System.Threading.Monitor.Exit(lock)
        }
    }
}

@DllImportAttribute("skiko", EntryPoint = "org_jetbrains_skia_impl_Managed__invokeFinalizer", CallingConvention = CallingConvention.Cdecl, ExactSpelling = true)
internal external fun _nInvokeFinalizer(finalizer: NativePointer, ptr: NativePointer)
