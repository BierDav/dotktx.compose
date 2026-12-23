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

import androidx.annotation.RestrictTo
import kotlin.coroutines.CoroutineContext

@RestrictTo(RestrictTo.Scope.LIBRARY)
public actual class ThreadLocal<T> {
    private val local = System.Threading.ThreadLocal<Any?>()

    @Suppress("UNCHECKED_CAST") public actual fun get(): T? = local.Value as T?

    public actual fun set(value: T?) {
        local.Value = value
    }
}

/** As on Kotlin/Native: coroutines have no thread context elements here either. */
internal actual fun <T> ThreadLocal<T>.asContextElement(value: T): CoroutineContext.Element =
    ThreadContextElement()

private class ThreadContextElement : CoroutineContext.Element {
    companion object Key : CoroutineContext.Key<ThreadContextElement>

    override val key: CoroutineContext.Key<ThreadContextElement>
        get() = ThreadContextElement
}

internal actual fun currentThreadId(): Long =
    System.Environment.CurrentManagedThreadId.toLong()
