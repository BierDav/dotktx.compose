/*
 * Copyright 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package androidx.compose.ui.graphics


// Little-endian, like the Native memcpy it replaces (ARM and x64 CLRs are little-endian).
internal actual fun ByteArray.putBytesInto(array: IntArray, offset: Int, length: Int) {
    for (i in 0 until length) {
        val b = i * 4
        array[offset + i] = (this[b].toInt() and 0xFF) or
            ((this[b + 1].toInt() and 0xFF) shl 8) or
            ((this[b + 2].toInt() and 0xFF) shl 16) or
            ((this[b + 3].toInt() and 0xFF) shl 24)
    }
}
