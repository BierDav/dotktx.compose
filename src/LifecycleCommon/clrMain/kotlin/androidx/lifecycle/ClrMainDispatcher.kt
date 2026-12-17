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

package androidx.lifecycle

import kotlin.concurrent.Volatile
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.MainCoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.setMain

/**
 * The CLR has no UI thread of its own, so `Dispatchers.Main` (used by `lifecycleScope`,
 * `repeatOnLifecycle`, `withStateAtLeast` and `viewModelScope`) is whatever the host installs here.
 *
 * A host (WinUI, AppKit, the Tizen TV host) calls [install] once, on its UI thread, before it
 * creates lifecycle owners or view models. Until then lifecycle behaves as on Kotlin/Native
 * targets without a main dispatcher: [isMainThread] answers `true` and `viewModelScope` runs in
 * the caller's context.
 *
 * See docs/clr-notes-lifecycle.md.
 */
public object ClrMainDispatcher {
    @Volatile private var mainThreadCheck: (() -> Boolean)? = null
    @Volatile private var installed: MainCoroutineDispatcher? = null

    /** The dispatcher installed as `Dispatchers.Main`, or `null` if the host has not installed one. */
    public val dispatcher: MainCoroutineDispatcher?
        get() = installed

    /**
     * Installs `Dispatchers.Main`.
     *
     * @param post schedules a block on the UI loop; it must not run the block synchronously.
     * @param isMainThread answers whether the calling thread is the UI thread; it lets
     *   `Dispatchers.Main.immediate` run without a post when already on the UI thread.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    public fun install(
        post: (block: () -> Unit) -> Unit,
        isMainThread: () -> Boolean,
    ): MainCoroutineDispatcher {
        val main = HostMainDispatcher(post, isMainThread, isImmediate = false)
        mainThreadCheck = isMainThread
        installed = main
        Dispatchers.setMain(main)
        return main
    }

    /**
     * Installs `Dispatchers.Main` on top of a .NET `System.Threading.SynchronizationContext`, the
     * usual way a .NET UI loop (TizenFX, WinUI, Avalonia) accepts work. Call it on the UI thread:
     * the calling thread is recorded as the main thread.
     */
    public fun install(context: System.Threading.SynchronizationContext): MainCoroutineDispatcher {
        val uiThreadId = System.Environment.CurrentManagedThreadId
        return install(
            post = { block -> context.Post({ _ -> block() }, null) },
            isMainThread = { System.Environment.CurrentManagedThreadId == uiThreadId },
        )
    }

    /**
     * Whether the calling thread is the host's UI thread; `true` when no dispatcher is installed,
     * like upstream lifecycle on platforms without `Dispatchers.Main`.
     */
    public fun isMainThread(): Boolean = mainThreadCheck?.invoke() ?: true
}

private class HostMainDispatcher(
    private val post: (block: () -> Unit) -> Unit,
    private val isMainThread: () -> Boolean,
    private val isImmediate: Boolean,
) : MainCoroutineDispatcher() {
    private var immediateDispatcher: HostMainDispatcher? = null

    override val immediate: MainCoroutineDispatcher
        get() {
            if (isImmediate) return this
            val existing = immediateDispatcher
            if (existing != null) return existing
            val created = HostMainDispatcher(post, isMainThread, isImmediate = true)
            immediateDispatcher = created
            return created
        }

    override fun isDispatchNeeded(context: CoroutineContext): Boolean =
        !isImmediate || !isMainThread()

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        post { block.run() }
    }

    override fun toString(): String =
        if (isImmediate) "Dispatchers.Main.immediate[clr host]" else "Dispatchers.Main[clr host]"
}
