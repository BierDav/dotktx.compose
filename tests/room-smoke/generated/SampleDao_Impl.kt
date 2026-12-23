package androidx.room3.integration.multiplatformtestapp.test

import androidx.collection.LongSparseArray
import androidx.room3.AmbiguousColumnResolver
import androidx.room3.EntityDeleteOrUpdateAdapter
import androidx.room3.EntityInsertAdapter
import androidx.room3.EntityUpsertAdapter
import androidx.room3.RoomDatabase
import androidx.room3.RoomRawQuery
import androidx.room3.coroutines.createFlow
import androidx.room3.util.ByteArrayWrapper
import androidx.room3.util.appendPlaceholders
import androidx.room3.util.getColumnIndex
import androidx.room3.util.getColumnIndexOrThrow
import androidx.room3.util.getLastInsertedRowId
import androidx.room3.util.getTotalChangedRows
import androidx.room3.util.performInTransactionSuspending
import androidx.room3.util.performSuspending
import androidx.room3.util.recursiveFetchLongSparseArray
import androidx.room3.util.recursiveFetchMap
import androidx.room3.util.wrapMappedColumns
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import kotlin.Array
import kotlin.Boolean
import kotlin.ByteArray
import kotlin.Int
import kotlin.IntArray
import kotlin.Long
import kotlin.LongArray
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.LinkedHashMap
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.coroutines.SuspendFunction0
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL", "MemberExtensionConflict"])
internal class SampleDao_Impl(
  __db: RoomDatabase,
) : SampleDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSampleEntity: EntityInsertAdapter<SampleEntity>

  private val __insertAdapterOfSampleEntity1Byte: EntityInsertAdapter<SampleEntity1Byte>

  private val __insertAdapterOfSampleEntity2Byte: EntityInsertAdapter<SampleEntity2Byte>

  private val __insertAdapterOfSampleEntity2: EntityInsertAdapter<SampleEntity2>

  private val __insertAdapterOfSampleEntity3: EntityInsertAdapter<SampleEntity3>

  private val __insertAdapterOfSampleEntityCopy: EntityInsertAdapter<SampleEntityCopy>

  private val __insertAdapterOfSample1Sample2XRef: EntityInsertAdapter<Sample1Sample2XRef>

  private val __insertAdapterOfNoCaseParent: EntityInsertAdapter<NoCaseParent>

  private val __insertAdapterOfNoCaseChild: EntityInsertAdapter<NoCaseChild>

  private val __insertAdapterOfStringSampleEntity1: EntityInsertAdapter<StringSampleEntity1>

  private val __insertAdapterOfStringSampleEntity2: EntityInsertAdapter<StringSampleEntity2>

  private val __deleteAdapterOfSampleEntity: EntityDeleteOrUpdateAdapter<SampleEntity>

  private val __updateAdapterOfSampleEntity: EntityDeleteOrUpdateAdapter<SampleEntity>

  private val __upsertAdapterOfSampleEntity: EntityUpsertAdapter<SampleEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSampleEntity = object : EntityInsertAdapter<SampleEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `SampleEntity` (`pk`,`data`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SampleEntity) {
        statement.bindLong(1, entity.pk)
        statement.bindLong(2, entity.data)
      }
    }
    this.__insertAdapterOfSampleEntity1Byte = object : EntityInsertAdapter<SampleEntity1Byte>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `SampleEntity1Byte` (`pk`) VALUES (?)"

      protected override fun bind(statement: SQLiteStatement, entity: SampleEntity1Byte) {
        statement.bindBlob(1, entity.pk)
      }
    }
    this.__insertAdapterOfSampleEntity2Byte = object : EntityInsertAdapter<SampleEntity2Byte>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `SampleEntity2Byte` (`pk2`) VALUES (?)"

      protected override fun bind(statement: SQLiteStatement, entity: SampleEntity2Byte) {
        statement.bindBlob(1, entity.pk2)
      }
    }
    this.__insertAdapterOfSampleEntity2 = object : EntityInsertAdapter<SampleEntity2>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `SampleEntity2` (`pk2`,`data2`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SampleEntity2) {
        statement.bindLong(1, entity.pk2)
        statement.bindLong(2, entity.data2)
      }
    }
    this.__insertAdapterOfSampleEntity3 = object : EntityInsertAdapter<SampleEntity3>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `SampleEntity3` (`pk3`,`data3`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SampleEntity3) {
        statement.bindLong(1, entity.pk3)
        statement.bindLong(2, entity.data3)
      }
    }
    this.__insertAdapterOfSampleEntityCopy = object : EntityInsertAdapter<SampleEntityCopy>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `SampleEntityCopy` (`pk`,`dataCopy`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SampleEntityCopy) {
        statement.bindLong(1, entity.pk)
        statement.bindLong(2, entity.dataCopy)
      }
    }
    this.__insertAdapterOfSample1Sample2XRef = object : EntityInsertAdapter<Sample1Sample2XRef>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `Sample1Sample2XRef` (`sample1Key`,`sample2Key`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Sample1Sample2XRef) {
        statement.bindText(1, entity.sample1Key)
        statement.bindText(2, entity.sample2Key)
      }
    }
    this.__insertAdapterOfNoCaseParent = object : EntityInsertAdapter<NoCaseParent>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `NoCaseParent` (`id`) VALUES (?)"

      protected override fun bind(statement: SQLiteStatement, entity: NoCaseParent) {
        statement.bindText(1, entity.id)
      }
    }
    this.__insertAdapterOfNoCaseChild = object : EntityInsertAdapter<NoCaseChild>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `NoCaseChild` (`id`,`parentId`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: NoCaseChild) {
        statement.bindText(1, entity.id)
        val _tmpParentId: String? = entity.parentId
        if (_tmpParentId == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpParentId)
        }
      }
    }
    this.__insertAdapterOfStringSampleEntity1 = object : EntityInsertAdapter<StringSampleEntity1>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `StringSampleEntity1` (`stringPk1`,`data1`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: StringSampleEntity1) {
        statement.bindText(1, entity.stringPk1)
        statement.bindText(2, entity.data1)
      }
    }
    this.__insertAdapterOfStringSampleEntity2 = object : EntityInsertAdapter<StringSampleEntity2>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `StringSampleEntity2` (`stringPk2`,`data2`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: StringSampleEntity2) {
        statement.bindText(1, entity.stringPk2)
        statement.bindText(2, entity.data2)
      }
    }
    this.__deleteAdapterOfSampleEntity = object : EntityDeleteOrUpdateAdapter<SampleEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `SampleEntity` WHERE `pk` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SampleEntity) {
        statement.bindLong(1, entity.pk)
      }
    }
    this.__updateAdapterOfSampleEntity = object : EntityDeleteOrUpdateAdapter<SampleEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `SampleEntity` SET `pk` = ?,`data` = ? WHERE `pk` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SampleEntity) {
        statement.bindLong(1, entity.pk)
        statement.bindLong(2, entity.data)
        statement.bindLong(3, entity.pk)
      }
    }
    this.__upsertAdapterOfSampleEntity = EntityUpsertAdapter<SampleEntity>(object : EntityInsertAdapter<SampleEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `SampleEntity` (`pk`,`data`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SampleEntity) {
        statement.bindLong(1, entity.pk)
        statement.bindLong(2, entity.data)
      }
    }, object : EntityDeleteOrUpdateAdapter<SampleEntity>() {
      protected override fun createQuery(): String = "UPDATE `SampleEntity` SET `pk` = ?,`data` = ? WHERE `pk` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SampleEntity) {
        statement.bindLong(1, entity.pk)
        statement.bindLong(2, entity.data)
        statement.bindLong(3, entity.pk)
      }
    })
  }

  public override suspend fun insert(entity: SampleEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSampleEntity.insert(_connection, entity)
  }

  public override suspend fun insert(entity: SampleEntity1Byte): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSampleEntity1Byte.insert(_connection, entity)
  }

  public override suspend fun insert(entity: SampleEntity2Byte): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSampleEntity2Byte.insert(_connection, entity)
  }

  public override suspend fun insert(entity: SampleEntity2): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSampleEntity2.insert(_connection, entity)
  }

  public override suspend fun insert(entity: SampleEntity3): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSampleEntity3.insert(_connection, entity)
  }

  public override suspend fun insert(entity: SampleEntityCopy): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSampleEntityCopy.insert(_connection, entity)
  }

  public override suspend fun insert(entity: Sample1Sample2XRef): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSample1Sample2XRef.insert(_connection, entity)
  }

  public override suspend fun insert(entity: NoCaseParent): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfNoCaseParent.insert(_connection, entity)
  }

  public override suspend fun insert(entity: NoCaseChild): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfNoCaseChild.insert(_connection, entity)
  }

  public override suspend fun insertArray(entities: Array<SampleEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSampleEntity.insert(_connection, entities)
  }

  public override suspend fun insertSampleEntityList(entities: List<SampleEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSampleEntity.insert(_connection, entities)
  }

  public override suspend fun insertSampleEntity1WithString(entities: List<StringSampleEntity1>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfStringSampleEntity1.insert(_connection, entities)
  }

  public override suspend fun insertSampleEntity2WithString(entities: List<StringSampleEntity2>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfStringSampleEntity2.insert(_connection, entities)
  }

  public override suspend fun insertSampleEntity2List(entities: List<SampleEntity2>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSampleEntity2.insert(_connection, entities)
  }

  public override suspend fun delete(entity: SampleEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfSampleEntity.handle(_connection, entity)
  }

  public override suspend fun update(entity: SampleEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfSampleEntity.handle(_connection, entity)
  }

  public override suspend fun deleteList(pks: List<Long>, withError: Boolean): Unit = performInTransactionSuspending(__db) {
    super@SampleDao_Impl.deleteList(pks, withError)
  }

  public override suspend fun deleteArray(entities: Array<SampleEntity>, withError: Boolean): Unit = performInTransactionSuspending(__db) {
    super@SampleDao_Impl.deleteArray(entities, withError)
  }

  public override suspend fun runInTransaction(tx: SuspendFunction0<Unit>): Unit = performInTransactionSuspending(__db) {
    super@SampleDao_Impl.runInTransaction(tx)
  }

  public override suspend fun upsert(entity: SampleEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfSampleEntity.upsert(_connection, entity)
  }

  public override suspend fun getSingleItem(): SampleEntity {
    val _sql: String = "SELECT * FROM SampleEntity"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _result: SampleEntity
        if (_stmt.step()) {
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _result = SampleEntity(_tmpPk,_tmpData)
        } else {
          error("The query result was empty, but expected a single row to return a NON-NULL object of type 'androidx.room3.integration.multiplatformtestapp.test.SampleEntity'.")
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSingleItemSkipVerification(): SampleEntity {
    val _sql: String = "SELECT * FROM SampleEntity"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: SampleEntity
        if (_stmt.step()) {
          _result = __entityStatementConverter_androidxRoom3IntegrationMultiplatformtestappTestSampleEntity(_stmt)
        } else {
          error("The query result was empty, but expected a single row to return a NON-NULL object of type 'androidx.room3.integration.multiplatformtestapp.test.SampleEntity'.")
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getItemList(): List<SampleEntity> {
    val _sql: String = "SELECT * FROM SampleEntity"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _result: MutableList<SampleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _item = SampleEntity(_tmpPk,_tmpData)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getItemArray(): Array<SampleEntity> {
    val _sql: String = "SELECT * FROM SampleEntity"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _listResult: MutableList<SampleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _item = SampleEntity(_tmpPk,_tmpData)
          _listResult.add(_item)
        }
        val _result: Array<SampleEntity> = _listResult.toTypedArray()
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getItemListFlow(): Flow<List<SampleEntity>> {
    val _sql: String = "SELECT * FROM SampleEntity"
    return createFlow(__db, false, arrayOf("SampleEntity")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _result: MutableList<SampleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _item = SampleEntity(_tmpPk,_tmpData)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSingleItemWithColumn(): SampleEntity {
    val _sql: String = "SELECT * FROM SampleEntity"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _result: SampleEntity
        if (_stmt.step()) {
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _result = SampleEntity(_tmpPk,_tmpData)
        } else {
          error("The query result was empty, but expected a single row to return a NON-NULL object of type 'androidx.room3.integration.multiplatformtestapp.test.SampleEntity'.")
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSimpleMapReturnType(): Map<SampleEntity, SampleEntity2> {
    val _sql: String = "SELECT * FROM SampleEntity JOIN SampleEntity2 ON SampleEntity.pk = SampleEntity2.pk2"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _columnIndexOfPk2: Int = getColumnIndexOrThrow(_stmt, "pk2")
        val _columnIndexOfData2: Int = getColumnIndexOrThrow(_stmt, "data2")
        val _result: MutableMap<SampleEntity, SampleEntity2> = LinkedHashMap<SampleEntity, SampleEntity2>()
        while (_stmt.step()) {
          val _key: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _key = SampleEntity(_tmpPk,_tmpData)
          if (_stmt.isNull(_columnIndexOfPk2) && _stmt.isNull(_columnIndexOfData2)) {
            error("The column(s) of the map value object of type 'SampleEntity2' are NULL but the map's value type argument expect it to be NON-NULL")
          }
          val _value: SampleEntity2
          val _tmpPk2: Long
          _tmpPk2 = _stmt.getLong(_columnIndexOfPk2)
          val _tmpData2: Long
          _tmpData2 = _stmt.getLong(_columnIndexOfData2)
          _value = SampleEntity2(_tmpPk2,_tmpData2)
          if (!_result.containsKey(_key)) {
            _result.put(_key, _value)
          }
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getMapWithDupeColumns(): Map<SampleEntity, SampleEntityCopy> {
    val _sql: String = "SELECT * FROM SampleEntity JOIN SampleEntityCopy ON SampleEntity.pk = SampleEntityCopy.pk"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _statementIndices: Array<IntArray> = AmbiguousColumnResolver.resolve(_stmt.getColumnNames(), arrayOf(arrayOf("pk", "data"), arrayOf("pk", "dataCopy")))
        val _result: MutableMap<SampleEntity, SampleEntityCopy> = LinkedHashMap<SampleEntity, SampleEntityCopy>()
        while (_stmt.step()) {
          val _key: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_statementIndices[0][0])
          val _tmpData: Long
          _tmpData = _stmt.getLong(_statementIndices[0][1])
          _key = SampleEntity(_tmpPk,_tmpData)
          if (_stmt.isNull(_statementIndices[1][0]) && _stmt.isNull(_statementIndices[1][1])) {
            error("The column(s) of the map value object of type 'SampleEntityCopy' are NULL but the map's value type argument expect it to be NON-NULL")
          }
          val _value: SampleEntityCopy
          val _tmpPk_1: Long
          _tmpPk_1 = _stmt.getLong(_statementIndices[1][0])
          val _tmpDataCopy: Long
          _tmpDataCopy = _stmt.getLong(_statementIndices[1][1])
          _value = SampleEntityCopy(_tmpPk_1,_tmpDataCopy)
          if (!_result.containsKey(_key)) {
            _result.put(_key, _value)
          }
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getMapWithDupeColumnsSkipVerification(): Map<SampleEntity, SampleEntityCopy> {
    val _sql: String = "SELECT * FROM SampleEntity JOIN SampleEntityCopy ON SampleEntity.pk = SampleEntityCopy.pk"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _statementIndices: Array<IntArray> = AmbiguousColumnResolver.resolve(_stmt.getColumnNames(), arrayOf(arrayOf("pk", "data"), arrayOf("pk", "dataCopy")))
        val _wrappedStmt: SQLiteStatement = wrapMappedColumns(_stmt, arrayOf("pk", "data"), intArrayOf(_statementIndices[0][0], _statementIndices[0][1]))
        val _wrappedStmt_1: SQLiteStatement = wrapMappedColumns(_stmt, arrayOf("pk", "dataCopy"), intArrayOf(_statementIndices[1][0], _statementIndices[1][1]))
        val _result: MutableMap<SampleEntity, SampleEntityCopy> = LinkedHashMap<SampleEntity, SampleEntityCopy>()
        while (_stmt.step()) {
          val _key: SampleEntity
          _key = __entityStatementConverter_androidxRoom3IntegrationMultiplatformtestappTestSampleEntity(_wrappedStmt)
          if (_stmt.isNull(_statementIndices[1][0]) && _stmt.isNull(_statementIndices[1][1])) {
            error("The column(s) of the map value object of type 'SampleEntityCopy' are NULL but the map's value type argument expect it to be NON-NULL")
          }
          val _value: SampleEntityCopy
          _value = __entityStatementConverter_androidxRoom3IntegrationMultiplatformtestappTestSampleEntityCopy(_wrappedStmt_1)
          if (!_result.containsKey(_key)) {
            _result.put(_key, _value)
          }
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getMapReturnTypeWithList(): Map<SampleEntity, List<SampleEntity2>> {
    val _sql: String = "SELECT * FROM SampleEntity JOIN SampleEntity2 ON SampleEntity.pk = SampleEntity2.pk2"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _columnIndexOfPk2: Int = getColumnIndexOrThrow(_stmt, "pk2")
        val _columnIndexOfData2: Int = getColumnIndexOrThrow(_stmt, "data2")
        val _result: MutableMap<SampleEntity, MutableList<SampleEntity2>> = LinkedHashMap<SampleEntity, MutableList<SampleEntity2>>()
        while (_stmt.step()) {
          val _key: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _key = SampleEntity(_tmpPk,_tmpData)
          val _values: MutableList<SampleEntity2>
          if (_result.containsKey(_key)) {
            _values = _result.getValue(_key)
          } else {
            _values = mutableListOf()
            _result.put(_key, _values)
          }
          if (_stmt.isNull(_columnIndexOfPk2) && _stmt.isNull(_columnIndexOfData2)) {
            continue
          }
          val _value: SampleEntity2
          val _tmpPk2: Long
          _tmpPk2 = _stmt.getLong(_columnIndexOfPk2)
          val _tmpData2: Long
          _tmpData2 = _stmt.getLong(_columnIndexOfData2)
          _value = SampleEntity2(_tmpPk2,_tmpData2)
          _values.add(_value)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getMapReturnTypeWithSet(): Map<SampleEntity, Set<SampleEntity2>> {
    val _sql: String = "SELECT * FROM SampleEntity JOIN SampleEntity2 ON SampleEntity.pk = SampleEntity2.pk2"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _columnIndexOfPk2: Int = getColumnIndexOrThrow(_stmt, "pk2")
        val _columnIndexOfData2: Int = getColumnIndexOrThrow(_stmt, "data2")
        val _result: MutableMap<SampleEntity, MutableSet<SampleEntity2>> = LinkedHashMap<SampleEntity, MutableSet<SampleEntity2>>()
        while (_stmt.step()) {
          val _key: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _key = SampleEntity(_tmpPk,_tmpData)
          val _values: MutableSet<SampleEntity2>
          if (_result.containsKey(_key)) {
            _values = _result.getValue(_key)
          } else {
            _values = mutableSetOf()
            _result.put(_key, _values)
          }
          if (_stmt.isNull(_columnIndexOfPk2) && _stmt.isNull(_columnIndexOfData2)) {
            continue
          }
          val _value: SampleEntity2
          val _tmpPk2: Long
          _tmpPk2 = _stmt.getLong(_columnIndexOfPk2)
          val _tmpData2: Long
          _tmpData2 = _stmt.getLong(_columnIndexOfData2)
          _value = SampleEntity2(_tmpPk2,_tmpData2)
          _values.add(_value)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSimpleNestedMapReturnType(): Map<SampleEntity, Map<SampleEntity2, SampleEntity3>> {
    val _sql: String = """
        |
        |        SELECT * FROM SampleEntity
        |        JOIN SampleEntity2 ON (SampleEntity.pk = SampleEntity2.pk2)
        |        JOIN SampleEntity3 ON (SampleEntity2.pk2 = SampleEntity3.pk3)
        |        
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _columnIndexOfPk2: Int = getColumnIndexOrThrow(_stmt, "pk2")
        val _columnIndexOfData2: Int = getColumnIndexOrThrow(_stmt, "data2")
        val _columnIndexOfPk3: Int = getColumnIndexOrThrow(_stmt, "pk3")
        val _columnIndexOfData3: Int = getColumnIndexOrThrow(_stmt, "data3")
        val _result: MutableMap<SampleEntity, MutableMap<SampleEntity2, SampleEntity3>> = LinkedHashMap<SampleEntity, MutableMap<SampleEntity2, SampleEntity3>>()
        while (_stmt.step()) {
          val _key: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _key = SampleEntity(_tmpPk,_tmpData)
          val _values: MutableMap<SampleEntity2, SampleEntity3>
          if (_result.containsKey(_key)) {
            _values = _result.getValue(_key)
          } else {
            _values = LinkedHashMap<SampleEntity2, SampleEntity3>()
            _result.put(_key, _values)
          }
          if (_stmt.isNull(_columnIndexOfPk2) && _stmt.isNull(_columnIndexOfData2)) {
            continue
          }
          val _key_1: SampleEntity2
          val _tmpPk2: Long
          _tmpPk2 = _stmt.getLong(_columnIndexOfPk2)
          val _tmpData2: Long
          _tmpData2 = _stmt.getLong(_columnIndexOfData2)
          _key_1 = SampleEntity2(_tmpPk2,_tmpData2)
          if (_stmt.isNull(_columnIndexOfPk3) && _stmt.isNull(_columnIndexOfData3)) {
            error("The column(s) of the map value object of type 'SampleEntity3' are NULL but the map's value type argument expect it to be NON-NULL")
          }
          val _value: SampleEntity3
          val _tmpPk3: Long
          _tmpPk3 = _stmt.getLong(_columnIndexOfPk3)
          val _tmpData3: Long
          _tmpData3 = _stmt.getLong(_columnIndexOfData3)
          _value = SampleEntity3(_tmpPk3,_tmpData3)
          if (!_values.containsKey(_key_1)) {
            _values.put(_key_1, _value)
          }
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSimpleNestedMapColumnMap(): Map<SampleEntity, Map<SampleEntity2, Long>> {
    val _sql: String = """
        |SELECT `pk`, `data`, `pk2`, `data2`, `data3` FROM (
        |        SELECT * FROM SampleEntity
        |        JOIN SampleEntity2 ON (SampleEntity.pk = SampleEntity2.pk2)
        |        JOIN SampleEntity3 ON (SampleEntity2.pk2 = SampleEntity3.pk3)
        |        )
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = 0
        val _columnIndexOfData: Int = 1
        val _columnIndexOfPk2: Int = 2
        val _columnIndexOfData2: Int = 3
        val _columnIndexOfData3: Int = getColumnIndexOrThrow(_stmt, "data3")
        val _result: MutableMap<SampleEntity, MutableMap<SampleEntity2, Long>> = LinkedHashMap<SampleEntity, MutableMap<SampleEntity2, Long>>()
        while (_stmt.step()) {
          val _key: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _key = SampleEntity(_tmpPk,_tmpData)
          val _values: MutableMap<SampleEntity2, Long>
          if (_result.containsKey(_key)) {
            _values = _result.getValue(_key)
          } else {
            _values = LinkedHashMap<SampleEntity2, Long>()
            _result.put(_key, _values)
          }
          if (_stmt.isNull(_columnIndexOfPk2) && _stmt.isNull(_columnIndexOfData2)) {
            continue
          }
          val _key_1: SampleEntity2
          val _tmpPk2: Long
          _tmpPk2 = _stmt.getLong(_columnIndexOfPk2)
          val _tmpData2: Long
          _tmpData2 = _stmt.getLong(_columnIndexOfData2)
          _key_1 = SampleEntity2(_tmpPk2,_tmpData2)
          if (_stmt.isNull(_columnIndexOfData3)) {
            error("The column(s) of the map value object of type '[@MapColumn(\"data3\")] Long' are NULL but the map's value type argument expect it to be NON-NULL")
          }
          val _value: Long
          _value = _stmt.getLong(_columnIndexOfData3)
          if (!_values.containsKey(_key_1)) {
            _values.put(_key_1, _value)
          }
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun queryOfArray(): Array<SampleEntity> {
    val _sql: String = "SELECT * FROM SampleEntity"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _listResult: MutableList<SampleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _item = SampleEntity(_tmpPk,_tmpData)
          _listResult.add(_item)
        }
        val _result: Array<SampleEntity> = _listResult.toTypedArray()
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun queryOfArrayWithLong(): Array<Long> {
    val _sql: String = "SELECT pk FROM SampleEntity"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _listResult: MutableList<Long> = mutableListOf()
        while (_stmt.step()) {
          val _item: Long
          _item = _stmt.getLong(0)
          _listResult.add(_item)
        }
        val _result: Array<Long> = _listResult.toTypedArray()
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun queryOfLongArray(): LongArray {
    val _sql: String = "SELECT pk FROM SampleEntity"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _listResult: MutableList<Long> = mutableListOf()
        while (_stmt.step()) {
          val _item: Long
          _item = _stmt.getLong(0)
          _listResult.add(_item)
        }
        val _result: LongArray = _listResult.toLongArray()
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSample1To2(): SampleDao.Sample1And2 {
    val _sql: String = "SELECT * FROM SampleEntity"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _collectionSample2: LongSparseArray<SampleEntity2?> = LongSparseArray<SampleEntity2?>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfPk)
          _collectionSample2.put(_tmpKey, null)
        }
        _stmt.reset()
        __fetchRelationshipSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestSampleEntity2(_connection, _collectionSample2)
        val _result: SampleDao.Sample1And2
        if (_stmt.step()) {
          val _tmpSample1: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _tmpSample1 = SampleEntity(_tmpPk,_tmpData)
          val _tmpSample2: SampleEntity2?
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfPk)
          _tmpSample2 = _collectionSample2.get(_tmpKey_1)
          if (_tmpSample2 == null) {
            error("Relationship item 'sample2' was expected to be NON-NULL but is NULL in @Relation involving parent columns named 'pk' and entityColumns named 'pk2''.")
          }
          _result = SampleDao.Sample1And2(_tmpSample1,_tmpSample2)
        } else {
          error("The query result was empty, but expected a single row to return a NON-NULL object of type 'androidx.room3.integration.multiplatformtestapp.test.SampleDao.Sample1And2'.")
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getRandomSample1To2(limit: Int): List<SampleDao.Sample1And2> {
    val _sql: String = "SELECT * FROM SampleEntity ORDER BY RANDOM() ASC LIMIT ?"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _collectionSample2: LongSparseArray<SampleEntity2?> = LongSparseArray<SampleEntity2?>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfPk)
          _collectionSample2.put(_tmpKey, null)
        }
        _stmt.reset()
        __fetchRelationshipSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestSampleEntity2(_connection, _collectionSample2)
        val _result: MutableList<SampleDao.Sample1And2> = mutableListOf()
        while (_stmt.step()) {
          val _item: SampleDao.Sample1And2
          val _tmpSample1: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _tmpSample1 = SampleEntity(_tmpPk,_tmpData)
          val _tmpSample2: SampleEntity2?
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfPk)
          _tmpSample2 = _collectionSample2.get(_tmpKey_1)
          if (_tmpSample2 == null) {
            error("Relationship item 'sample2' was expected to be NON-NULL but is NULL in @Relation involving parent columns named 'pk' and entityColumns named 'pk2''.")
          }
          _item = SampleDao.Sample1And2(_tmpSample1,_tmpSample2)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSample1To2Byte(): SampleDao.Sample1And2Byte {
    val _sql: String = "SELECT * FROM SampleEntity1Byte"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _collectionSample2: MutableMap<ByteArrayWrapper, SampleEntity2Byte?> = mutableMapOf()
        while (_stmt.step()) {
          val _tmpKey: ByteArrayWrapper
          _tmpKey = ByteArrayWrapper(_stmt.getBlob(_columnIndexOfPk))
          _collectionSample2.put(_tmpKey, null)
        }
        _stmt.reset()
        __fetchRelationshipSampleEntity2ByteAsandroidxRoom3IntegrationMultiplatformtestappTestSampleEntity2Byte(_connection, _collectionSample2)
        val _result: SampleDao.Sample1And2Byte
        if (_stmt.step()) {
          val _tmpSample1: SampleEntity1Byte
          val _tmpPk: ByteArray
          _tmpPk = _stmt.getBlob(_columnIndexOfPk)
          _tmpSample1 = SampleEntity1Byte(_tmpPk)
          val _tmpSample2: SampleEntity2Byte?
          val _tmpKey_1: ByteArrayWrapper
          _tmpKey_1 = ByteArrayWrapper(_stmt.getBlob(_columnIndexOfPk))
          _tmpSample2 = _collectionSample2.get(_tmpKey_1)
          if (_tmpSample2 == null) {
            error("Relationship item 'sample2' was expected to be NON-NULL but is NULL in @Relation involving parent columns named 'pk' and entityColumns named 'pk2''.")
          }
          _result = SampleDao.Sample1And2Byte(_tmpSample1,_tmpSample2)
        } else {
          error("The query result was empty, but expected a single row to return a NON-NULL object of type 'androidx.room3.integration.multiplatformtestapp.test.SampleDao.Sample1And2Byte'.")
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSample1ToMany(): SampleDao.Sample1AndMany {
    val _sql: String = "SELECT * FROM SampleEntity"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPk: Int = getColumnIndexOrThrow(_stmt, "pk")
        val _columnIndexOfData: Int = getColumnIndexOrThrow(_stmt, "data")
        val _collectionSample2s: LongSparseArray<MutableList<SampleEntity2>> = LongSparseArray<MutableList<SampleEntity2>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfPk)
          if (!_collectionSample2s.containsKey(_tmpKey)) {
            _collectionSample2s.put(_tmpKey, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshipSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestSampleEntity2_1(_connection, _collectionSample2s)
        val _result: SampleDao.Sample1AndMany
        if (_stmt.step()) {
          val _tmpSample1: SampleEntity
          val _tmpPk: Long
          _tmpPk = _stmt.getLong(_columnIndexOfPk)
          val _tmpData: Long
          _tmpData = _stmt.getLong(_columnIndexOfData)
          _tmpSample1 = SampleEntity(_tmpPk,_tmpData)
          val _tmpSample2sCollection: MutableList<SampleEntity2>
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfPk)
          _tmpSample2sCollection = checkNotNull(_collectionSample2s.get(_tmpKey_1))
          _result = SampleDao.Sample1AndMany(_tmpSample1,_tmpSample2sCollection)
        } else {
          error("The query result was empty, but expected a single row to return a NON-NULL object of type 'androidx.room3.integration.multiplatformtestapp.test.SampleDao.Sample1AndMany'.")
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSampleManyToMany(): SampleDao.SampleManyAndMany {
    val _sql: String = "SELECT * FROM StringSampleEntity1"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfStringPk1: Int = getColumnIndexOrThrow(_stmt, "stringPk1")
        val _columnIndexOfData1: Int = getColumnIndexOrThrow(_stmt, "data1")
        val _collectionSample2s: MutableMap<String, MutableList<StringSampleEntity2>> = mutableMapOf()
        while (_stmt.step()) {
          val _tmpKey: String
          _tmpKey = _stmt.getText(_columnIndexOfStringPk1)
          if (!_collectionSample2s.containsKey(_tmpKey)) {
            _collectionSample2s.put(_tmpKey, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshipStringSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestStringSampleEntity2WithSample1Sample2XRef(_connection, _collectionSample2s)
        val _result: SampleDao.SampleManyAndMany
        if (_stmt.step()) {
          val _tmpSample1: StringSampleEntity1
          val _tmpStringPk1: String
          _tmpStringPk1 = _stmt.getText(_columnIndexOfStringPk1)
          val _tmpData1: String
          _tmpData1 = _stmt.getText(_columnIndexOfData1)
          _tmpSample1 = StringSampleEntity1(_tmpStringPk1,_tmpData1)
          val _tmpSample2sCollection: MutableList<StringSampleEntity2>
          val _tmpKey_1: String
          _tmpKey_1 = _stmt.getText(_columnIndexOfStringPk1)
          _tmpSample2sCollection = _collectionSample2s.getValue(_tmpKey_1)
          _result = SampleDao.SampleManyAndMany(_tmpSample1,_tmpSample2sCollection)
        } else {
          error("The query result was empty, but expected a single row to return a NON-NULL object of type 'androidx.room3.integration.multiplatformtestapp.test.SampleDao.SampleManyAndMany'.")
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getStringSample1To2List(): List<SampleDao.StringSample1And2> {
    val _sql: String = "SELECT * FROM StringSampleEntity1"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfStringPk1: Int = getColumnIndexOrThrow(_stmt, "stringPk1")
        val _columnIndexOfData1: Int = getColumnIndexOrThrow(_stmt, "data1")
        val _collectionSample2: MutableMap<String, StringSampleEntity2?> = mutableMapOf()
        while (_stmt.step()) {
          val _tmpKey: String
          _tmpKey = _stmt.getText(_columnIndexOfStringPk1)
          _collectionSample2.put(_tmpKey, null)
        }
        _stmt.reset()
        __fetchRelationshipStringSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestStringSampleEntity2(_connection, _collectionSample2)
        val _result: MutableList<SampleDao.StringSample1And2> = mutableListOf()
        while (_stmt.step()) {
          val _item: SampleDao.StringSample1And2
          val _tmpSample1: StringSampleEntity1
          val _tmpStringPk1: String
          _tmpStringPk1 = _stmt.getText(_columnIndexOfStringPk1)
          val _tmpData1: String
          _tmpData1 = _stmt.getText(_columnIndexOfData1)
          _tmpSample1 = StringSampleEntity1(_tmpStringPk1,_tmpData1)
          val _tmpSample2: StringSampleEntity2?
          val _tmpKey_1: String
          _tmpKey_1 = _stmt.getText(_columnIndexOfStringPk1)
          _tmpSample2 = _collectionSample2.get(_tmpKey_1)
          _item = SampleDao.StringSample1And2(_tmpSample1,_tmpSample2)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getNoCaseParentsWithChildren(): List<SampleDao.NoCaseParentWithChildren> {
    val _sql: String = "SELECT * FROM NoCaseParent"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _collectionChildren: MutableMap<String, MutableList<NoCaseChild>> = mutableMapOf()
        while (_stmt.step()) {
          val _tmpKey: String
          _tmpKey = _stmt.getText(_columnIndexOfId)
          if (!_collectionChildren.containsKey(_tmpKey)) {
            _collectionChildren.put(_tmpKey, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshipNoCaseChildAsandroidxRoom3IntegrationMultiplatformtestappTestNoCaseChild(_connection, _collectionChildren)
        val _result: MutableList<SampleDao.NoCaseParentWithChildren> = mutableListOf()
        while (_stmt.step()) {
          val _item: SampleDao.NoCaseParentWithChildren
          val _tmpParent: NoCaseParent
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          _tmpParent = NoCaseParent(_tmpId)
          val _tmpChildrenCollection: MutableList<NoCaseChild>
          val _tmpKey_1: String
          _tmpKey_1 = _stmt.getText(_columnIndexOfId)
          _tmpChildrenCollection = _collectionChildren.getValue(_tmpKey_1)
          _item = SampleDao.NoCaseParentWithChildren(_tmpParent,_tmpChildrenCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun insertItem(pk: Long): Long {
    val _sql: String = "INSERT INTO SampleEntity (pk) VALUES (?)"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, pk)
        _stmt.step()
        getLastInsertedRowId(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteItem(pk: Long): Int {
    val _sql: String = "DELETE FROM SampleEntity WHERE pk = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, pk)
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSingleItemRaw(query: RoomRawQuery): SampleEntity {
    val _sql: String = query.sql
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        query.getBindingFunction().invoke(_stmt)
        val _result: SampleEntity
        if (_stmt.step()) {
          _result = __entityStatementConverter_androidxRoom3IntegrationMultiplatformtestappTestSampleEntity(_stmt)
        } else {
          error("The query result was empty, but expected a single row to return a NON-NULL object of type 'androidx.room3.integration.multiplatformtestapp.test.SampleEntity'.")
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  private fun __entityStatementConverter_androidxRoom3IntegrationMultiplatformtestappTestSampleEntity(statement: SQLiteStatement): SampleEntity {
    val _entity: SampleEntity
    val _columnIndexOfPk: Int = getColumnIndex(statement, "pk")
    val _columnIndexOfData: Int = getColumnIndex(statement, "data")
    val _tmpPk: Long
    if (_columnIndexOfPk == -1) {
      _tmpPk = 0
    } else {
      _tmpPk = statement.getLong(_columnIndexOfPk)
    }
    val _tmpData: Long
    if (_columnIndexOfData == -1) {
      _tmpData = 0
    } else {
      _tmpData = statement.getLong(_columnIndexOfData)
    }
    _entity = SampleEntity(_tmpPk,_tmpData)
    return _entity
  }

  private fun __entityStatementConverter_androidxRoom3IntegrationMultiplatformtestappTestSampleEntityCopy(statement: SQLiteStatement): SampleEntityCopy {
    val _entity: SampleEntityCopy
    val _columnIndexOfPk: Int = getColumnIndex(statement, "pk")
    val _columnIndexOfDataCopy: Int = getColumnIndex(statement, "dataCopy")
    val _tmpPk: Long
    if (_columnIndexOfPk == -1) {
      _tmpPk = 0
    } else {
      _tmpPk = statement.getLong(_columnIndexOfPk)
    }
    val _tmpDataCopy: Long
    if (_columnIndexOfDataCopy == -1) {
      _tmpDataCopy = 0
    } else {
      _tmpDataCopy = statement.getLong(_columnIndexOfDataCopy)
    }
    _entity = SampleEntityCopy(_tmpPk,_tmpDataCopy)
    return _entity
  }

  private suspend fun __fetchRelationshipSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestSampleEntity2(_connection: SQLiteConnection, _map: LongSparseArray<SampleEntity2?>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, false) { _tmpMap ->
        __fetchRelationshipSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestSampleEntity2(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `pk2`, `data2` FROM `SampleEntity2`")
    _stringBuilder.append(" WHERE `pk2` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex_0: Int = getColumnIndex(_stmt, "pk2")
      if (_itemKeyIndex_0 == -1) {
        return
      }
      val _columnIndexOfPk2: Int = 0
      val _columnIndexOfData2: Int = 1
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex_0)
        if (_map.containsKey(_tmpKey)) {
          val _item_1: SampleEntity2
          val _tmpPk2: Long
          _tmpPk2 = _stmt.getLong(_columnIndexOfPk2)
          val _tmpData2: Long
          _tmpData2 = _stmt.getLong(_columnIndexOfData2)
          _item_1 = SampleEntity2(_tmpPk2,_tmpData2)
          _map.put(_tmpKey, _item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private suspend fun __fetchRelationshipSampleEntity2ByteAsandroidxRoom3IntegrationMultiplatformtestappTestSampleEntity2Byte(_connection: SQLiteConnection, _map: MutableMap<ByteArrayWrapper, SampleEntity2Byte?>) {
    val __mapKeySet: Set<ByteArrayWrapper> = _map.keys
    if (__mapKeySet.isEmpty()) {
      return
    }
    if (_map.size > 999) {
      recursiveFetchMap(_map, false) { _tmpMap ->
        __fetchRelationshipSampleEntity2ByteAsandroidxRoom3IntegrationMultiplatformtestappTestSampleEntity2Byte(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `pk2` FROM `SampleEntity2Byte`")
    _stringBuilder.append(" WHERE `pk2` IN (")
    val _inputSize: Int = __mapKeySet.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (_item: ByteArrayWrapper in __mapKeySet) {
      _stmt.bindBlob(_argIndex, _item.array)
      _argIndex++
    }
    try {
      val _itemKeyIndex_0: Int = getColumnIndex(_stmt, "pk2")
      if (_itemKeyIndex_0 == -1) {
        return
      }
      val _columnIndexOfPk2: Int = 0
      while (_stmt.step()) {
        val _tmpKey: ByteArrayWrapper
        _tmpKey = ByteArrayWrapper(_stmt.getBlob(_itemKeyIndex_0))
        if (_map.containsKey(_tmpKey)) {
          val _item_1: SampleEntity2Byte
          val _tmpPk2: ByteArray
          _tmpPk2 = _stmt.getBlob(_columnIndexOfPk2)
          _item_1 = SampleEntity2Byte(_tmpPk2)
          _map.put(_tmpKey, _item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private suspend fun __fetchRelationshipSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestSampleEntity2_1(_connection: SQLiteConnection, _map: LongSparseArray<MutableList<SampleEntity2>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshipSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestSampleEntity2_1(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `pk2`, `data2` FROM `SampleEntity2`")
    _stringBuilder.append(" WHERE `pk2` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex_0: Int = getColumnIndex(_stmt, "pk2")
      if (_itemKeyIndex_0 == -1) {
        return
      }
      val _columnIndexOfPk2: Int = 0
      val _columnIndexOfData2: Int = 1
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex_0)
        val _tmpRelation: MutableList<SampleEntity2>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: SampleEntity2
          val _tmpPk2: Long
          _tmpPk2 = _stmt.getLong(_columnIndexOfPk2)
          val _tmpData2: Long
          _tmpData2 = _stmt.getLong(_columnIndexOfData2)
          _item_1 = SampleEntity2(_tmpPk2,_tmpData2)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private suspend fun __fetchRelationshipStringSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestStringSampleEntity2WithSample1Sample2XRef(_connection: SQLiteConnection, _map: MutableMap<String, MutableList<StringSampleEntity2>>) {
    val __mapKeySet: Set<String> = _map.keys
    if (__mapKeySet.isEmpty()) {
      return
    }
    if (_map.size > 999) {
      recursiveFetchMap(_map, true) { _tmpMap ->
        __fetchRelationshipStringSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestStringSampleEntity2WithSample1Sample2XRef(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `StringSampleEntity2`.`stringPk2` AS `stringPk2`, `StringSampleEntity2`.`data2` AS `data2`, _junction.`sample1Key` FROM `Sample1Sample2XRef` AS _junction INNER JOIN `StringSampleEntity2` ON _junction.`sample2Key` = `StringSampleEntity2`.`stringPk2`")
    _stringBuilder.append(" WHERE _junction.`sample1Key` IN (")
    val _inputSize: Int = __mapKeySet.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (_item: String in __mapKeySet) {
      _stmt.bindText(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex_0: Int = 2
      if (_itemKeyIndex_0 == -1) {
        return
      }
      val _columnIndexOfStringPk2: Int = 0
      val _columnIndexOfData2: Int = 1
      while (_stmt.step()) {
        val _tmpKey: String
        _tmpKey = _stmt.getText(_itemKeyIndex_0)
        val _tmpRelation: MutableList<StringSampleEntity2>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: StringSampleEntity2
          val _tmpStringPk2: String
          _tmpStringPk2 = _stmt.getText(_columnIndexOfStringPk2)
          val _tmpData2: String
          _tmpData2 = _stmt.getText(_columnIndexOfData2)
          _item_1 = StringSampleEntity2(_tmpStringPk2,_tmpData2)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private suspend fun __fetchRelationshipStringSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestStringSampleEntity2(_connection: SQLiteConnection, _map: MutableMap<String, StringSampleEntity2?>) {
    val __mapKeySet: Set<String> = _map.keys
    if (__mapKeySet.isEmpty()) {
      return
    }
    if (_map.size > 999) {
      recursiveFetchMap(_map, false) { _tmpMap ->
        __fetchRelationshipStringSampleEntity2AsandroidxRoom3IntegrationMultiplatformtestappTestStringSampleEntity2(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `stringPk2`, `data2` FROM `StringSampleEntity2`")
    _stringBuilder.append(" WHERE `stringPk2` IN (")
    val _inputSize: Int = __mapKeySet.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (_item: String in __mapKeySet) {
      _stmt.bindText(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex_0: Int = getColumnIndex(_stmt, "stringPk2")
      if (_itemKeyIndex_0 == -1) {
        return
      }
      val _columnIndexOfStringPk2: Int = 0
      val _columnIndexOfData2: Int = 1
      while (_stmt.step()) {
        val _tmpKey: String
        _tmpKey = _stmt.getText(_itemKeyIndex_0)
        if (_map.containsKey(_tmpKey)) {
          val _item_1: StringSampleEntity2?
          val _tmpStringPk2: String
          _tmpStringPk2 = _stmt.getText(_columnIndexOfStringPk2)
          val _tmpData2: String
          _tmpData2 = _stmt.getText(_columnIndexOfData2)
          _item_1 = StringSampleEntity2(_tmpStringPk2,_tmpData2)
          _map.put(_tmpKey, _item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private suspend fun __fetchRelationshipNoCaseChildAsandroidxRoom3IntegrationMultiplatformtestappTestNoCaseChild(_connection: SQLiteConnection, _map: MutableMap<String, MutableList<NoCaseChild>>) {
    val __mapKeySet: Set<String> = _map.keys
    if (__mapKeySet.isEmpty()) {
      return
    }
    if (_map.size > 999) {
      recursiveFetchMap(_map, true) { _tmpMap ->
        __fetchRelationshipNoCaseChildAsandroidxRoom3IntegrationMultiplatformtestappTestNoCaseChild(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`, `parentId` FROM `NoCaseChild`")
    _stringBuilder.append(" WHERE `parentId` IN (")
    val _inputSize: Int = __mapKeySet.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (_item: String in __mapKeySet) {
      _stmt.bindText(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex_0: Int = getColumnIndex(_stmt, "parentId")
      if (_itemKeyIndex_0 == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfParentId: Int = 1
      while (_stmt.step()) {
        val _tmpKey: String?
        if (_stmt.isNull(_itemKeyIndex_0)) {
          _tmpKey = null
        } else {
          _tmpKey = _stmt.getText(_itemKeyIndex_0)
        }
        if (_tmpKey != null) {
          val _tmpRelation: MutableList<NoCaseChild>? = _map.get(_tmpKey)
          if (_tmpRelation != null) {
            val _item_1: NoCaseChild
            val _tmpId: String
            _tmpId = _stmt.getText(_columnIndexOfId)
            val _tmpParentId: String?
            if (_stmt.isNull(_columnIndexOfParentId)) {
              _tmpParentId = null
            } else {
              _tmpParentId = _stmt.getText(_columnIndexOfParentId)
            }
            _item_1 = NoCaseChild(_tmpId,_tmpParentId)
            _tmpRelation.add(_item_1)
          }
        }
      }
    } finally {
      _stmt.close()
    }
  }

  public companion object {
    public fun getRequiredColumnConverters(): List<KClass<*>> = emptyList()

    public fun getRequiredDaoReturnTypeConverters(): List<KClass<*>> = emptyList()
  }
}
