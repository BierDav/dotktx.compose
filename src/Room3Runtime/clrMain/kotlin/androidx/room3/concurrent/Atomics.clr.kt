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

@file:RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)

package androidx.room3.concurrent

import androidx.annotation.RestrictTo
import kotlinx.atomicfu.AtomicBoolean as AtomicFuBoolean
import kotlinx.atomicfu.AtomicInt as AtomicFuInt
import kotlinx.atomicfu.atomic

public actual class AtomicInt actual constructor(initialValue: Int) {
    private val delegate: AtomicFuInt = atomic(initialValue)

    public actual fun get(): Int = delegate.value

    public actual fun set(value: Int) {
        delegate.value = value
    }

    public actual fun compareAndSet(expect: Int, update: Int): Boolean =
        delegate.compareAndSet(expect, update)

    public actual fun incrementAndGet(): Int = delegate.incrementAndGet()

    public actual fun getAndIncrement(): Int = delegate.getAndIncrement()

    public actual fun decrementAndGet(): Int = delegate.decrementAndGet()
}

public actual class AtomicBoolean actual constructor(initialValue: Boolean) {
    private val delegate: AtomicFuBoolean = atomic(initialValue)

    public actual fun get(): Boolean = delegate.value

    public actual fun compareAndSet(expect: Boolean, update: Boolean): Boolean =
        delegate.compareAndSet(expect, update)
}
