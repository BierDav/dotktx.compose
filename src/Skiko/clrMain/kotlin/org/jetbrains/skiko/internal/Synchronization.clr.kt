package org.jetbrains.skiko.internal

import org.jetbrains.skiko.InternalSkikoApi

@InternalSkikoApi
actual inline fun <R> maybeSynchronized(lock: Any, block: () -> R): R {
    System.Threading.Monitor.Enter(lock)
    try {
        return block()
    } finally {
        System.Threading.Monitor.Exit(lock)
    }
}
