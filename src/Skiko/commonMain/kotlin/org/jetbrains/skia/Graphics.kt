package org.jetbrains.skia

import org.jetbrains.skia.impl.Library.Companion.staticLoad
import org.jetbrains.skia.impl.Stats

class Graphics {
    companion object {
        init {
            staticLoad()
        }

        /**
         * The max number of bytes that should be used by the font cache.
         */
        var fontCacheLimit: Int
            get() {
                Stats.onNativeCall()
                return Graphics__nGetFontCacheLimit()
            }
            set(value) {
                Stats.onNativeCall()
                Graphics__nSetFontCacheLimit(value)
            }

        /**
         * The number of bytes currently used by the font cache.
         */
        val fontCacheUsed: Int
            get() {
                Stats.onNativeCall()
                return Graphics__nGetFontCacheUsed()
            }

        /**
         * The max number of entries in the font cache.
         */
        var fontCacheCountLimit: Int
            get() {
                Stats.onNativeCall()
                return Graphics__nGetFontCacheCountLimit()
            }
            set(value) {
                Stats.onNativeCall()
                Graphics__nSetFontCacheCountLimit(value)
            }

        /**
         * The number of entries currently in the font cache.
         */
        val fontCacheCountUsed: Int
            get() {
                Stats.onNativeCall()
                return Graphics__nGetFontCacheCountUsed()
            }

        /**
         *  The memory usage limit in bytes for the resource cache, used for temporary bitmaps and other resources.
         *
         *  Entries are purged from the cache when the memory useage exceeds this limit.
         */
        var resourceCacheTotalLimit: Int
            get() {
                Stats.onNativeCall()
                return Graphics__nGetResourceCacheTotalByteLimit()
            }
            set(value) {
                Stats.onNativeCall()
                Graphics__nSetResourceCacheTotalByteLimit(value)
            }

        /**
         *  When the cachable entry is very large (e.g. a large scaled bitmap), adding it to the cache
         *  can cause most/all of the existing entries to be purged. To avoid this, the client can set
         *  a limit for a single allocation. If a cacheable entry would have been cached, but its size
         *  exceeds this limit, then we do not attempt to cache it at all.
         *
         *  Zero is the default value, meaning we always attempt to cache entries.
         */
        var resourceCacheSingleAllocationByteLimit: Int
            get() {
                Stats.onNativeCall()
                return Graphics__nGetResourceCacheSingleAllocationByteLimit()
            }
            set(value) {
                Stats.onNativeCall()
                Graphics__nSetResourceCacheSingleAllocationByteLimit(value)
            }

        /**
         * The memory in bytes used for temporary images and other resources.
         */
        val resourceCacheTotalUsed: Int
            get() {
                Stats.onNativeCall()
                return Graphics__nGetResourceCacheTotalBytesUsed()
            }

        /**
         * For debugging purposes, this will attempt to purge the font cache.
         *
         * It does not change the limit, but will cause subsequent font measures and draws to be recreated,
         * since they will no longer be in the cache.
         */
        fun purgeFontCache() {
            Stats.onNativeCall()
            Graphics__nPurgeFontCache()
        }

        /**
         * For debugging purposes, this will attempt to purge the resource cache.
         *
         * It does not change the limit.
         */
        fun purgeResourceCache() {
            Stats.onNativeCall()
            Graphics__nPurgeResourceCache()
        }

        /**
         *  Free as much globally cached memory as possible. This will purge all private caches in Skia,
         *  including font and image caches.
         *
         *  If there are caches associated with GPU context, those will not be affected by this call.
         */
        fun purgeAllCaches() {
            Stats.onNativeCall()
            Graphics__nPurgeAllCaches()
        }
    }
}

internal expect fun Graphics__nGetFontCacheLimit(): Int

internal expect fun Graphics__nSetFontCacheLimit(bytes: Int): Int

internal expect fun Graphics__nGetFontCacheUsed(): Int

internal expect fun Graphics__nGetFontCacheCountLimit(): Int

internal expect fun Graphics__nSetFontCacheCountLimit(count: Int): Int

internal expect fun Graphics__nGetFontCacheCountUsed(): Int

internal expect fun Graphics__nGetResourceCacheTotalByteLimit(): Int

internal expect fun Graphics__nSetResourceCacheTotalByteLimit(bytes: Int): Int

internal expect fun Graphics__nGetResourceCacheSingleAllocationByteLimit(): Int

internal expect fun Graphics__nSetResourceCacheSingleAllocationByteLimit(bytes: Int): Int

internal expect fun Graphics__nGetResourceCacheTotalBytesUsed(): Int

internal expect fun Graphics__nPurgeFontCache()

internal expect fun Graphics__nPurgeResourceCache()

internal expect fun Graphics__nPurgeAllCaches()
