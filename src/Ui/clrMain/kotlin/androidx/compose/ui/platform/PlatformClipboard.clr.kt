/*
 * Copyright 2024 The Android Open Source Project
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

package androidx.compose.ui.platform

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.text.AnnotatedString

/**
 * TVs have no system clipboard, so the CLR clipboard keeps text in process ([ClrPlatform.clipboardText]).
 */
actual typealias NativeClipboard = ClrPlatform

@Suppress("DEPRECATION")
private class ClrPlatformClipboardManager : ClipboardManager {
    override fun getText(): AnnotatedString? = ClrPlatform.clipboardText?.let { AnnotatedString(it) }

    override fun setText(annotatedString: AnnotatedString) {
        ClrPlatform.clipboardText = annotatedString.text
    }

    override fun hasText(): Boolean = !ClrPlatform.clipboardText.isNullOrEmpty()

    override fun getClip(): ClipEntry? = ClrPlatform.clipboardText?.let { ClipEntry.withPlainText(it) }

    @Suppress("GetterSetterNames")
    override fun setClip(clipEntry: ClipEntry?) {
        ClrPlatform.clipboardText = clipEntry?.plainText
    }
}

internal class ClrPlatformClipboard : Clipboard {
    override suspend fun getClipEntry(): ClipEntry? =
        ClrPlatform.clipboardText?.takeIf { it.isNotEmpty() }?.let { ClipEntry.withPlainText(it) }

    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        ClrPlatform.clipboardText = clipEntry?.plainText
    }

    override val nativeClipboard: NativeClipboard
        get() = ClrPlatform
}

@Suppress("DEPRECATION")
internal actual fun createPlatformClipboardManager(): ClipboardManager = ClrPlatformClipboardManager()

internal actual fun createPlatformClipboard(): Clipboard = ClrPlatformClipboard()

/** A plain-text clipboard item. */
actual class ClipEntry internal constructor() {
    actual val clipMetadata: ClipMetadata
        get() = TODO("ClipMetadata is not implemented on the CLR")

    internal var plainText: String? = null

    @ExperimentalComposeUiApi
    fun getPlainText(): String? = plainText

    companion object {
        @ExperimentalComposeUiApi
        fun withPlainText(text: String): ClipEntry = ClipEntry().apply { plainText = text }
    }
}
