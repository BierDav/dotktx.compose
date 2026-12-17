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

/** Process-wide hooks a CLR host (Tizen, desktop) installs before creating a scene. */
object ClrPlatform {
    /** Opens a URI in the platform's browser or handler app. */
    var uriOpener: ((String) -> Unit)? = null

    /** In-process clipboard text, used when the host has no system clipboard (TVs). */
    var clipboardText: String? = null
}
