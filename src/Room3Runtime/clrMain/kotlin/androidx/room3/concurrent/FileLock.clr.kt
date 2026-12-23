/*
 * Copyright 2026 The Android Open Source Project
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

package androidx.room3.concurrent

import System.IO.FileAccess
import System.IO.FileMode
import System.IO.FileShare
import System.IO.FileStream
import System.Threading.Thread

/**
 * Keeps other processes out while a database is opened, as upstream's does: by locking a file with the database's name and `.lck`.
 * .NET can't wait for such a lock, so this tries again until it has it.
 */
internal actual class FileLock actual constructor(filename: String) {
    private val lockFilename = "$filename.lck"
    private var stream: FileStream? = null

    actual fun lock() {
        if (stream != null) return
        System.IO.Path.GetDirectoryName(lockFilename)
            ?.takeIf { it.isNotEmpty() }
            ?.let { System.IO.Directory.CreateDirectory(it) }
        while (true) {
            try {
                stream = FileStream(lockFilename, FileMode.OpenOrCreate, FileAccess.ReadWrite, FileShare.None)
                return
            } catch (e: System.IO.IOException) {
                if (!isHeld(e)) throw IllegalStateException("Unable to lock file: '$lockFilename'.", e)
                Thread.Sleep(10)
            }
        }
    }

    actual fun unlock() {
        stream?.Dispose()
        stream = null
    }

    /** Whether opening failed because another process has the file: EWOULDBLOCK (Linux, macOS) or ERROR_SHARING_VIOLATION. */
    private fun isHeld(e: System.IO.IOException): Boolean = when (e.HResult and 0xFFFF) {
        11, 35, 32 -> true
        else -> false
    }
}
