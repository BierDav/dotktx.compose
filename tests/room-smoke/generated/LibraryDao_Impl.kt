package androidx.room3.integration.multiplatformtestapp.library

import androidx.room3.EntityInsertAdapter
import androidx.room3.RoomDatabase
import androidx.room3.util.getColumnIndexOrThrow
import androidx.room3.util.performSuspending
import androidx.sqlite.SQLiteStatement
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL", "MemberExtensionConflict"])
internal class LibraryDao_Impl(
  __db: RoomDatabase,
) : LibraryDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfLibraryEntity: EntityInsertAdapter<LibraryEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfLibraryEntity = object : EntityInsertAdapter<LibraryEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `library_table` (`id`,`data`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: LibraryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.text)
      }
    }
  }

  public override suspend fun insert(entity: LibraryEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfLibraryEntity.insert(_connection, entity)
  }

  public override suspend fun getAll(): List<LibraryEntity> {
    val _sql: String = "SELECT * FROM library_table"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfText: Int = getColumnIndexOrThrow(_stmt, "data")
        val _result: MutableList<LibraryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: LibraryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpText: String
          _tmpText = _stmt.getText(_columnIndexOfText)
          _item = LibraryEntity(_tmpId,_tmpText)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllText(): List<LibraryDao.NestedLibraryText> {
    val _sql: String = "SELECT data FROM library_table"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfText: Int = 0
        val _result: MutableList<LibraryDao.NestedLibraryText> = mutableListOf()
        while (_stmt.step()) {
          val _item: LibraryDao.NestedLibraryText
          val _tmpText: String
          _tmpText = _stmt.getText(_columnIndexOfText)
          _item = LibraryDao.NestedLibraryText(_tmpText)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredColumnConverters(): List<KClass<*>> = emptyList()

    public fun getRequiredDaoReturnTypeConverters(): List<KClass<*>> = emptyList()
  }
}
