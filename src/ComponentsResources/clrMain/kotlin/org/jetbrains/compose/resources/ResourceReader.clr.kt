/*
 * Copyright 2024 JetBrains s.r.o. and respective authors and developers.
 * Use of this source code is governed by the Apache 2.0 license.
 *
 * CLR actual for DotKtX Compose resources.
 */

package org.jetbrains.compose.resources

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal

@ExperimentalResourceApi
internal actual fun getPlatformResourceReader(): ResourceReader = ClrResourceReader.Default

internal actual val ProvidableCompositionLocal<ResourceReader>.currentOrPreview: ResourceReader
    @Composable get() = current

/**
 * Reads Compose resources on the CLR.
 *
 * Lookup order for a resource path such as
 * "composeResources/quay.client.generated.resources/values/strings.commonMain.cvr":
 * 1. each directory in [roots] (default: env COMPOSE_RESOURCES_DIR, the application base directory,
 *    and "../res" relative to it, which is where a Tizen TPK keeps "res/" next to "bin/");
 * 2. a manifest resource whose logical name is the path (slashes kept) in any loaded assembly,
 *    e.g. EmbeddedResource with LogicalName="composeResources/...".
 */
@ExperimentalResourceApi
class ClrResourceReader(private val roots: List<String>) : ResourceReader {

    companion object {
        internal val Default: ClrResourceReader by lazy { ClrResourceReader(defaultRoots()) }

        fun defaultRoots(): List<String> {
            val roots = mutableListOf<String>()
            val env = System.Environment.GetEnvironmentVariable("COMPOSE_RESOURCES_DIR")
            if (!env.isNullOrEmpty()) roots += env
            val base = System.AppContext.BaseDirectory
            roots += base
            roots += System.IO.Path.GetFullPath(System.IO.Path.Combine(base, "..", "res"))
            return roots
        }
    }

    override suspend fun read(path: String): ByteArray = readAll(path)

    override suspend fun readPart(path: String, offset: Long, size: Long): ByteArray {
        val stream = open(path)
        try {
            if (stream.CanSeek) {
                stream.Seek(offset, System.IO.SeekOrigin.Begin)
            } else {
                var skipped = 0L
                while (skipped < offset && stream.ReadByte() >= 0) skipped++
            }
            return readBytes(stream, size.toInt())
        } finally {
            stream.Dispose()
        }
    }

    override fun getUri(path: String): String {
        val file = findFile(path)
        if (file != null) return System.Uri(file).AbsoluteUri
        val embedded = findManifestResource(path)
        if (embedded != null) {
            embedded.Dispose()
            return "res://$path"
        }
        throw MissingResourceException(path)
    }

    internal fun readAll(path: String): ByteArray {
        val stream = open(path)
        try {
            val length = if (stream.CanSeek) stream.Length.toInt() else -1
            return readBytes(stream, length)
        } finally {
            stream.Dispose()
        }
    }

    private fun open(path: String): System.IO.Stream {
        val file = findFile(path)
        if (file != null) return System.IO.File.OpenRead(file)
        return findManifestResource(path) ?: throw MissingResourceException(path)
    }

    private fun findFile(path: String): String? {
        val relative = path.replace('/', System.IO.Path.DirectorySeparatorChar)
        for (root in roots) {
            val candidate = System.IO.Path.Combine(root, relative)
            if (System.IO.File.Exists(candidate)) return candidate
        }
        return null
    }

    private fun findManifestResource(path: String): System.IO.Stream? {
        for (assembly in System.AppDomain.CurrentDomain.GetAssemblies()) {
            if (assembly.IsDynamic) continue
            val stream = assembly.GetManifestResourceStream(path)
            if (stream != null) return stream
        }
        return null
    }

    // Byte-wise copy: avoids depending on how DotKt maps Kotlin ByteArray to CLR byte[]/sbyte[]
    // (unverified). Fine for strings (.cvr) and small files; a bulk Read is a later optimization.
    private fun readBytes(stream: System.IO.Stream, length: Int): ByteArray {
        if (length >= 0) {
            val result = ByteArray(length)
            var i = 0
            while (i < length) {
                val b = stream.ReadByte()
                if (b < 0) break
                result[i++] = b.toByte()
            }
            return if (i == length) result else result.copyOf(i)
        }
        val out = ArrayList<Byte>()
        while (true) {
            val b = stream.ReadByte()
            if (b < 0) break
            out.add(b.toByte())
        }
        return out.toByteArray()
    }
}
