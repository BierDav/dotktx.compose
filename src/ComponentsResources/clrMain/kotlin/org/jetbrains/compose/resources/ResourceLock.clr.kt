/*
 * Copyright 2024 JetBrains s.r.o. and respective authors and developers.
 * Use of this source code is governed by the Apache 2.0 license.
 *
 * CLR actual for DotKtX Compose resources.
 */

package org.jetbrains.compose.resources

internal actual class ResourceLock actual constructor() {
    private val monitor = Any()

    actual fun <T> withLock(block: () -> T): T {
        System.Threading.Monitor.Enter(monitor)
        try {
            return block()
        } finally {
            System.Threading.Monitor.Exit(monitor)
        }
    }
}
