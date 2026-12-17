@file:Suppress("OPTIONAL_DECLARATION_USAGE_IN_NON_COMMON_SOURCE") // https://youtrack.jetbrains.com/issue/KT-50727

package org.jetbrains.skia

import System.Runtime.InteropServices.CallingConvention
import System.Runtime.InteropServices.DllImportAttribute

import org.jetbrains.skia.impl.InteropPointer
import org.jetbrains.skia.impl.NativePointer
import org.jetbrains.skia.impl.interopScope

internal actual fun PaintFilterCanvas.doInit(ptr: NativePointer) {
    interopScope {
        val onFilter = virtualBoolean {
            onFilter(PaintFilterCanvas_nGetOnFilterPaint(ptr))
        }
        PaintFilterCanvas_nInit(ptr, onFilter)
    }
}

@DllImportAttribute("skiko", EntryPoint = "org_jetbrains_skia_PaintFilterCanvas__1nInit", CallingConvention = CallingConvention.Cdecl, ExactSpelling = true)
internal external fun PaintFilterCanvas_nInit(ptr: NativePointer, onFilter: InteropPointer)

@DllImportAttribute("skiko", EntryPoint = "org_jetbrains_skia_PaintFilterCanvas__1nGetOnFilterPaint", CallingConvention = CallingConvention.Cdecl, ExactSpelling = true)
internal external fun PaintFilterCanvas_nGetOnFilterPaint(ptr: NativePointer): NativePointer
