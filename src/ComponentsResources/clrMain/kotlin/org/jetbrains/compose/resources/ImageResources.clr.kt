/*
 * Copyright 2024 JetBrains s.r.o. and respective authors and developers.
 * Use of this source code is governed by the Apache 2.0 license.
 *
 * CLR actual for DotKtX Compose resources, UI stage only (DotKtXResourcesWithUi=true).
 */

package org.jetbrains.compose.resources

import org.jetbrains.compose.resources.vector.xmldom.Element
import org.jetbrains.compose.resources.vector.xmldom.parseXmlElement

internal actual fun ByteArray.toXmlElement(): Element = parseXmlElement(this)
