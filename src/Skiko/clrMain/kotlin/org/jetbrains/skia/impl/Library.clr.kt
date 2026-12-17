package org.jetbrains.skia.impl

// libskiko is resolved by the .NET runtime on first P/Invoke (DllImport "skiko").
actual class Library {
    actual companion object {
        actual fun staticLoad() {
        }
    }
}

actual object Stats {
    actual fun onNativeCall() {}
    actual fun onAllocated(className: String) {}
    actual fun onDeallocated(className: String) {}
}
