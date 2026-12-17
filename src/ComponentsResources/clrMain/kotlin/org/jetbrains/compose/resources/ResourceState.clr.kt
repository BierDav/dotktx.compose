/*
 * Copyright 2024 JetBrains s.r.o. and respective authors and developers.
 * Use of this source code is governed by the Apache 2.0 license.
 *
 * CLR actual for DotKtX Compose resources.
 */

package org.jetbrains.compose.resources

import kotlinx.coroutines.runBlocking

internal actual fun <T> runResourceBlocking(block: suspend () -> T): T = runBlocking { block() }
