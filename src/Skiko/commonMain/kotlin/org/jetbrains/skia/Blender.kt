package org.jetbrains.skia

import org.jetbrains.skia.impl.NativePointer
import org.jetbrains.skia.impl.RefCnt
import org.jetbrains.skia.impl.Stats
import org.jetbrains.skia.impl.Library.Companion.staticLoad
import org.jetbrains.skia.impl.interopScope

/**
 * Blender represents a custom blend function in the Skia pipeline.  A blender combines a source
 * color (the result of our paint) and destination color (from the canvas) into a final color.
 */
class Blender internal constructor(ptr: NativePointer) : RefCnt(ptr) {
    companion object {
        init {
            staticLoad()
        }

        fun makeMode(mode: BlendMode): Blender {
            Stats.onNativeCall()
            return Blender(Blender__nMakeMode(mode.ordinal))
        }

        fun makeArithmetic(
            k1: Float,
            k2: Float,
            k3: Float,
            k4: Float,
            enforcePMColor: Boolean,
        ): Blender {
            Stats.onNativeCall()
            return interopScope {
                Blender(
                    Blender__nMakeArithmetic(
                        k1,
                        k2,
                        k3,
                        k4,
                        enforcePMColor,
                    ),
                )
            }
        }
    }
}

internal expect fun Blender__nMakeArithmetic(k1: Float, k2: Float, k3: Float, k4: Float, enforcePMColor: Boolean): NativePointer

internal expect fun Blender__nMakeMode(mode: Int): NativePointer
