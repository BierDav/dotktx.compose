/*
 * Copyright 2024 JetBrains s.r.o. and respective authors and developers.
 * Use of this source code is governed by the Apache 2.0 license.
 *
 * DotKtX: the UI-free declarations of ImageResources.kt and FontResources.kt, compiled instead of
 * those files while androidx.compose.ui is not available on the CLR (DotKtXResourcesWithUi=false).
 * Generated Res accessors reference DrawableResource/FontResource, so they must exist.
 */

package org.jetbrains.compose.resources

import androidx.compose.runtime.Immutable

@Immutable
class DrawableResource
@InternalResourceApi constructor(id: String, items: Set<ResourceItem>) : Resource(id, items)

suspend fun getDrawableResourceBytes(
    environment: ResourceEnvironment,
    resource: DrawableResource
): ByteArray {
    val resourceItem = resource.getResourceItemByEnvironment(environment)
    return DefaultResourceReader.read(resourceItem.path)
}

@Immutable
class FontResource
@InternalResourceApi constructor(id: String, items: Set<ResourceItem>) : Resource(id, items)

suspend fun getFontResourceBytes(
    environment: ResourceEnvironment,
    resource: FontResource
): ByteArray {
    val resourceItem = resource.getResourceItemByEnvironment(environment)
    return DefaultResourceReader.read(resourceItem.path)
}
