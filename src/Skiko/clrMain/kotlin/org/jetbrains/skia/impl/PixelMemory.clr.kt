package org.jetbrains.skia.impl

import System.IntPtr
import kotlin.concurrent.Volatile
import org.jetbrains.skia.Bitmap_Bitmap_nGetFinalizer
import org.jetbrains.skia.Bitmap__nPeekPixels
import org.jetbrains.skia.Image_Image_nPeekPixels
import org.jetbrains.skia.Pixmap_Pixmap_nComputeByteSize
import org.jetbrains.skia.Pixmap_Pixmap_nGetFinalizer
import org.jetbrains.skia.Pixmap__nGetAddr
import org.jetbrains.skia.Pixmap__nMakeNull
import org.jetbrains.skia.Surface__nPeekPixels

/**
 * Tells the .NET garbage collector how much native memory bitmaps, images and raster surfaces hold. To .NET they are
 * objects of a few bytes, so without this it collects dropped ones far too late.
 *
 * Pixels that several objects share (a bitmap, its clones and subsets, an image of an immutable bitmap, a surface and
 * its snapshot) count once, until the last of them is freed. The generated externals call the `on…` functions, see
 * PIXEL_HOOKS in scripts/skiko-gen.py. An encoded image counts its encoded data: Skia keeps decoded pixels in a cache
 * of limited size. Not counted: small objects, GPU memory, and pixels that only a Picture or Shader still holds.
 */
internal object PixelMemory {
    // Reporting costs more than it helps below this. A 64x64 icon has 16 KB.
    private const val MIN_BYTES = 16 * 1024

    private class Pixels(val address: Long, val bytes: Long) {
        var owners = 0
    }

    /** A native object. Skia returns the same SkImage for two snapshots of an unchanged surface, hence [references]. */
    private class Owner(var pixels: Pixels) {
        var references = 1
    }

    private val lock = Any()
    private val byAddress = HashMap<Long, Pixels>()
    private val byObject = HashMap<Long, Owner>()
    private var reported = 0L

    // Memory pressure alone lets dropped bitmaps pile up to several times the size of a cache, see collectIfNeeded().
    @Volatile var collectAfterBytes = 8L * 1024 * 1024
    @Volatile var minCollectIntervalMillis = 250L
    @Volatile var collections = 0
        private set
    private var allocatedSinceCollection = 0L
    private var lastCollectionMillis = 0L
    private var lastCollectionCount = 0

    private val bitmapFinalizer = Bitmap_Bitmap_nGetFinalizer().ToInt64()
    // Images and surfaces, but also pictures, shaders and typefaces.
    private val refCntFinalizer = RefCnt_nGetFinalizer().ToInt64()
    private val pixmapFinalizer = Pixmap_Pixmap_nGetFinalizer()

    val reportedBytes: Long
        get() = locked { reported }

    /** The pixels of [bitmap] may have changed. They may be part of those of [source]. */
    fun onBitmapChanged(bitmap: NativePointer, source: NativePointer = IntPtr.Zero) {
        val pixmap = Bitmap__nPeekPixels(bitmap)
        val address = addressOf(pixmap)
        val bytes = sizeOf(pixmap)
        free(pixmap)
        locked {
            val key = bitmap.ToInt64()
            var owner = byObject[key]
            if (owner != null && owner.pixels.owners == 1 && owner.pixels.address == address && owner.pixels.bytes != bytes) {
                // Allocated again, at the same address.
                byObject.remove(key)
                disown(owner.pixels)
                owner = null
            }
            val old = owner?.pixels
            val new = find(address, bytes, source)
            if (new !== old) {
                // First the new ones: they may be the old ones' last owner.
                if (new != null) {
                    new.owners++
                    if (owner != null) owner.pixels = new else byObject[key] = Owner(new)
                } else {
                    byObject.remove(key)
                }
                if (old != null) disown(old)
            }
        }
        collectIfNeeded()
    }

    fun onBitmapsSwapped(a: NativePointer, b: NativePointer) {
        locked {
            val ownerA = byObject.remove(a.ToInt64())
            val ownerB = byObject.remove(b.ToInt64())
            if (ownerA != null) byObject[b.ToInt64()] = ownerA
            if (ownerB != null) byObject[a.ToInt64()] = ownerB
        }
    }

    /** [image] was returned by Skia. [encodedBytes] is the size of its data if it isn't decoded. */
    fun onImageCreated(image: NativePointer, source: NativePointer = IntPtr.Zero, encodedBytes: Int = 0) {
        if (image == IntPtr.Zero) return
        val pixmap = Image_Image_nPeekPixels(image)
        val address = addressOf(pixmap)
        val bytes = sizeOf(pixmap)
        free(pixmap)
        // Encoded data has no address here, but nobody else counts it, so the image's own will do.
        if (address == 0L) onCreated(image, image.ToInt64(), encodedBytes.toLong(), source)
        else onCreated(image, address, bytes, source)
    }

    fun onSurfaceCreated(surface: NativePointer) {
        if (surface == IntPtr.Zero) return
        val pixmap = Pixmap__nMakeNull()
        val raster = Surface__nPeekPixels(surface, pixmap)
        val address = if (raster) addressOf(pixmap) else 0L
        val bytes = if (raster) sizeOf(pixmap) else 0L
        free(pixmap)
        onCreated(surface, address, bytes, IntPtr.Zero)
    }

    /** Right before Kotlin's reference to a native object is dropped; afterwards its addresses can be reused. */
    fun onFree(finalizer: NativePointer, pointer: NativePointer) {
        val type = finalizer.ToInt64()
        if (type != bitmapFinalizer && type != refCntFinalizer) return
        locked {
            val key = pointer.ToInt64()
            val owner = byObject[key]
            if (owner != null) {
                owner.references--
                if (owner.references == 0) {
                    byObject.remove(key)
                    disown(owner.pixels)
                }
            }
        }
    }

    private fun onCreated(pointer: NativePointer, address: Long, bytes: Long, source: NativePointer) {
        locked {
            val key = pointer.ToInt64()
            val known = byObject[key]
            if (known != null) {
                known.references++
            } else {
                val pixels = find(address, bytes, source)
                if (pixels != null) {
                    pixels.owners++
                    byObject[key] = Owner(pixels)
                }
            }
        }
        collectIfNeeded()
    }

    /**
     * Starts a background collection after every [collectAfterBytes] of new pixels, unless the last one is less than
     * [minCollectIntervalMillis] ago (so not on every frame of an animation) or .NET has just collected by itself.
     */
    private fun collectIfNeeded() {
        val threshold = collectAfterBytes
        if (threshold <= 0L) return
        val due = locked {
            if (allocatedSinceCollection < threshold) {
                false
            } else {
                val now = System.Environment.TickCount64
                val count = System.GC.CollectionCount(2)
                if (count != lastCollectionCount) {
                    lastCollectionCount = count
                    allocatedSinceCollection = 0L
                    false
                } else if (now - lastCollectionMillis < minCollectIntervalMillis) {
                    false
                } else {
                    lastCollectionMillis = now
                    lastCollectionCount = count + 1 // the one that starts now
                    allocatedSinceCollection = 0L
                    collections++
                    true
                }
            }
        }
        if (due) System.GC.Collect(2, System.GCCollectionMode.Forced, false)
    }

    /** The counted pixels at [address], counting them if they are new; null if there are none or too few. */
    private fun find(address: Long, bytes: Long, source: NativePointer): Pixels? {
        if (address == 0L) return null
        val shared = byObject[source.ToInt64()]?.pixels
        if (shared != null && address >= shared.address && address < shared.address + shared.bytes) return shared
        val known = byAddress[address]
        if (known != null) return known
        if (bytes < MIN_BYTES) return null
        val pixels = Pixels(address, bytes)
        byAddress[address] = pixels
        reported += bytes
        allocatedSinceCollection += bytes
        System.GC.AddMemoryPressure(bytes)
        return pixels
    }

    private fun disown(pixels: Pixels) {
        pixels.owners--
        if (pixels.owners > 0) return
        byAddress.remove(pixels.address)
        reported -= pixels.bytes
        System.GC.RemoveMemoryPressure(pixels.bytes)
    }

    private fun addressOf(pixmap: NativePointer): Long =
        if (pixmap == IntPtr.Zero) 0L else Pixmap__nGetAddr(pixmap).ToInt64()

    private fun sizeOf(pixmap: NativePointer): Long =
        if (pixmap == IntPtr.Zero) 0L else Pixmap_Pixmap_nComputeByteSize(pixmap).toLong()

    private fun free(pixmap: NativePointer) {
        if (pixmap != IntPtr.Zero) _nInvokeFinalizer(pixmapFinalizer, pixmap)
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
