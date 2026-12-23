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

package androidx.sqlite.driver.bundled

import SQLitePCL.Batteries_V2
import SQLitePCL.raw
import SQLitePCL.sqlite3
import SQLitePCL.sqlite3_stmt
import SQLitePCL.utf8z
import androidx.annotation.IntRange
import androidx.annotation.RestrictTo
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.SQLiteException
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.throwSQLiteException
import kotlin.clr.byref

@Retention(AnnotationRetention.SOURCE)
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public actual annotation class OpenFlag

/** The SQLite that SQLitePCLRaw's bundle_e_sqlite3 brings, or the one an app links or ships under its name (`e_sqlite3`). */
public actual class BundledSQLiteDriver actual constructor() : SQLiteDriver {
    private val extensions = LinkedHashMap<String, String?>()

    @get:RestrictTo(RestrictTo.Scope.LIBRARY_GROUP_PREFIX)
    public actual val threadingMode: Int
        get() {
            Batteries_V2.Init()
            return raw.sqlite3_threadsafe()
        }

    public actual fun addExtension(fileName: String) {
        extensions[fileName] = null
    }

    public actual fun addExtension(fileName: String, entryPoint: String) {
        extensions[fileName] = entryPoint
    }

    actual override fun open(fileName: String): SQLiteConnection =
        open(fileName, SQLITE_OPEN_READWRITE or SQLITE_OPEN_CREATE)

    public actual fun open(fileName: String, @OpenFlag flags: Int): SQLiteConnection {
        Batteries_V2.Init()
        var handle: sqlite3? = null
        val result = raw.sqlite3_open_v2(fileName, byref(handle), flags, null)
        val db = handle ?: throwSQLiteException(result, "SQLite has no memory left")
        try {
            if (result != raw.SQLITE_OK) throwError(db, result)
            if (extensions.isNotEmpty()) {
                raw.sqlite3_enable_load_extension(db, 1)
                for ((extension, entryPoint) in extensions) load(db, extension, entryPoint)
                raw.sqlite3_enable_load_extension(db, 0)
            }
        } catch (e: SQLiteException) {
            raw.sqlite3_close_v2(db)
            throw e
        }
        return BundledSQLiteConnection(db)
    }

    private fun load(db: sqlite3, extension: String, entryPoint: String?) {
        var error: utf8z = utf8z.FromString(null)
        val result = raw.sqlite3_load_extension(db, utf8z.FromString(extension), utf8z.FromString(entryPoint), byref(error))
        if (result != raw.SQLITE_OK) throwSQLiteException(result, error.utf8_to_string())
    }
}

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public actual class BundledSQLiteConnection internal constructor(private val db: sqlite3) : SQLiteConnection {
    private var isClosed = false

    actual override fun inTransaction(): Boolean {
        checkOpen()
        return raw.sqlite3_get_autocommit(db) == 0
    }

    actual override fun prepare(sql: String): SQLiteStatement {
        checkOpen()
        var statement: sqlite3_stmt? = null
        val result = raw.sqlite3_prepare_v2(db, sql, byref(statement))
        if (result != raw.SQLITE_OK) throwError(db, result)
        return BundledSQLiteStatement(db, statement ?: throwSQLiteException(raw.SQLITE_MISUSE, "Not a statement: $sql"))
    }

    actual override fun close() {
        if (isClosed) return
        isClosed = true
        raw.sqlite3_close_v2(db)
    }

    private fun checkOpen() {
        if (isClosed) throwSQLiteException(raw.SQLITE_MISUSE, "connection is closed")
    }
}

/** Parameters count from 1 and columns from 0, as in SQLite. */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public actual class BundledSQLiteStatement
internal constructor(private val db: sqlite3, private val statement: sqlite3_stmt) : SQLiteStatement {
    private var isClosed = false

    /** Whether the last [step] returned a row, so that there is one to read. */
    private var hasRow = false

    actual override fun bindBlob(@IntRange(from = 1) index: Int, value: ByteArray) {
        checkOpen()
        // An empty span would bind NULL.
        checkBound(
            if (value.isEmpty()) raw.sqlite3_bind_zeroblob(statement, index, 0)
            else raw.sqlite3_bind_blob(statement, index, System.ReadOnlySpan<UByte>(value.asUByteArray().toTypedArray()))
        )
    }

    actual override fun bindDouble(@IntRange(from = 1) index: Int, value: Double) {
        checkOpen()
        checkBound(raw.sqlite3_bind_double(statement, index, value))
    }

    actual override fun bindLong(@IntRange(from = 1) index: Int, value: Long) {
        checkOpen()
        checkBound(raw.sqlite3_bind_int64(statement, index, value))
    }

    actual override fun bindText(@IntRange(from = 1) index: Int, value: String) {
        checkOpen()
        checkBound(raw.sqlite3_bind_text(statement, index, value))
    }

    actual override fun bindNull(@IntRange(from = 1) index: Int) {
        checkOpen()
        checkBound(raw.sqlite3_bind_null(statement, index))
    }

    actual override fun getBlob(@IntRange(from = 0) index: Int): ByteArray {
        checkRow(index)
        return raw.sqlite3_column_blob(statement, index).ToArray().toUByteArray().asByteArray()
    }

    actual override fun getDouble(@IntRange(from = 0) index: Int): Double {
        checkRow(index)
        return raw.sqlite3_column_double(statement, index)
    }

    actual override fun getLong(@IntRange(from = 0) index: Int): Long {
        checkRow(index)
        return raw.sqlite3_column_int64(statement, index)
    }

    actual override fun getText(@IntRange(from = 0) index: Int): String {
        checkRow(index)
        // NULL reads as an empty text, as in upstream's drivers.
        val text: String? = raw.sqlite3_column_text(statement, index).utf8_to_string()
        return text ?: ""
    }

    actual override fun isNull(@IntRange(from = 0) index: Int): Boolean {
        checkRow(index)
        return raw.sqlite3_column_type(statement, index) == raw.SQLITE_NULL
    }

    actual override fun getColumnCount(): Int {
        checkOpen()
        return raw.sqlite3_column_count(statement)
    }

    actual override fun getColumnName(@IntRange(from = 0) index: Int): String {
        checkOpen()
        checkColumn(index)
        return raw.sqlite3_column_name(statement, index).utf8_to_string()
    }

    actual override fun getColumnType(@IntRange(from = 0) index: Int): Int {
        checkRow(index)
        return raw.sqlite3_column_type(statement, index)
    }

    actual override fun step(): Boolean {
        checkOpen()
        val result = raw.sqlite3_step(statement)
        hasRow = result == raw.SQLITE_ROW
        if (!hasRow && result != raw.SQLITE_DONE) throwError(db, result)
        return hasRow
    }

    actual override fun reset() {
        checkOpen()
        hasRow = false
        // Its result repeats the error of the last step.
        raw.sqlite3_reset(statement)
    }

    actual override fun clearBindings() {
        checkOpen()
        raw.sqlite3_clear_bindings(statement)
    }

    actual override fun close() {
        if (isClosed) return
        isClosed = true
        raw.sqlite3_finalize(statement)
    }

    private fun checkOpen() {
        if (isClosed) throwSQLiteException(raw.SQLITE_MISUSE, "statement is closed")
    }

    private fun checkRow(index: Int) {
        checkOpen()
        if (!hasRow) throwSQLiteException(raw.SQLITE_MISUSE, "no row")
        checkColumn(index)
    }

    private fun checkColumn(index: Int) {
        if (index < 0 || index >= raw.sqlite3_column_count(statement)) {
            throwSQLiteException(raw.SQLITE_RANGE, "column index out of range")
        }
    }

    private fun checkBound(result: Int) {
        if (result != raw.SQLITE_OK) throwError(db, result)
    }
}

private fun throwError(db: sqlite3, result: Int): Nothing =
    throwSQLiteException(result, raw.sqlite3_errmsg(db).utf8_to_string())
