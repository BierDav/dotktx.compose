package androidx.room3.integration.multiplatformtestapp.test

import androidx.room3.InvalidationTracker
import androidx.room3.RoomOpenDelegate
import androidx.room3.integration.multiplatformtestapp.library.LibraryDao
import androidx.room3.integration.multiplatformtestapp.library.LibraryDao_Impl
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.room3.util.TableInfo
import androidx.room3.util.TableInfo.Companion.read
import androidx.room3.util.dropFtsSyncTriggers
import androidx.room3.util.performClear
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL", "MemberExtensionConflict"])
internal class SampleDatabase_Impl : SampleDatabase() {
  private val _sampleDao: Lazy<SampleDao> = lazy {
    SampleDao_Impl(this)
  }

  private val _libraryDao: Lazy<LibraryDao> = lazy {
    LibraryDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1, "3ba815404bd328e94eaa93730a6f98f5", "422f3f55ce110df2fc6715eb4d10f13f") {
      public override suspend fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `SampleEntity` (`pk` INTEGER NOT NULL, `data` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`pk`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `SampleEntity2` (`pk2` INTEGER NOT NULL, `data2` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`pk2`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `SampleEntity3` (`pk3` INTEGER NOT NULL, `data3` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`pk3`), FOREIGN KEY(`pk3`) REFERENCES `SampleEntity2`(`pk2`) ON UPDATE NO ACTION ON DELETE NO ACTION )")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `SampleEntity1Byte` (`pk` BLOB NOT NULL, PRIMARY KEY(`pk`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `SampleEntity2Byte` (`pk2` BLOB NOT NULL, PRIMARY KEY(`pk2`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `SampleEntityCopy` (`pk` INTEGER NOT NULL, `dataCopy` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`pk`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `StringSampleEntity1` (`stringPk1` TEXT NOT NULL, `data1` TEXT NOT NULL DEFAULT '0', PRIMARY KEY(`stringPk1`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `StringSampleEntity2` (`stringPk2` TEXT NOT NULL, `data2` TEXT NOT NULL DEFAULT '0', PRIMARY KEY(`stringPk2`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `Sample1Sample2XRef` (`sample1Key` TEXT NOT NULL COLLATE NOCASE, `sample2Key` TEXT NOT NULL, PRIMARY KEY(`sample1Key`, `sample2Key`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_Sample1Sample2XRef_sample1Key` ON `Sample1Sample2XRef` (`sample1Key`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_Sample1Sample2XRef_sample2Key` ON `Sample1Sample2XRef` (`sample2Key`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `NoCaseParent` (`id` TEXT NOT NULL COLLATE NOCASE, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `NoCaseChild` (`id` TEXT NOT NULL, `parentId` TEXT COLLATE NOCASE, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `library_table` (`id` INTEGER NOT NULL, `data` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '3ba815404bd328e94eaa93730a6f98f5')")
      }

      public override suspend fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `SampleEntity`")
        connection.execSQL("DROP TABLE IF EXISTS `SampleEntity2`")
        connection.execSQL("DROP TABLE IF EXISTS `SampleEntity3`")
        connection.execSQL("DROP TABLE IF EXISTS `SampleEntity1Byte`")
        connection.execSQL("DROP TABLE IF EXISTS `SampleEntity2Byte`")
        connection.execSQL("DROP TABLE IF EXISTS `SampleEntityCopy`")
        connection.execSQL("DROP TABLE IF EXISTS `StringSampleEntity1`")
        connection.execSQL("DROP TABLE IF EXISTS `StringSampleEntity2`")
        connection.execSQL("DROP TABLE IF EXISTS `Sample1Sample2XRef`")
        connection.execSQL("DROP TABLE IF EXISTS `NoCaseParent`")
        connection.execSQL("DROP TABLE IF EXISTS `NoCaseChild`")
        connection.execSQL("DROP TABLE IF EXISTS `library_table`")
      }

      public override suspend fun onCreate(connection: SQLiteConnection) {
      }

      public override suspend fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override suspend fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override suspend fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override suspend fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsSampleEntity: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSampleEntity.put("pk", TableInfo.Column("pk", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSampleEntity.put("data", TableInfo.Column("data", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSampleEntity: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSampleEntity: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSampleEntity: TableInfo = TableInfo("SampleEntity", _columnsSampleEntity, _foreignKeysSampleEntity, _indicesSampleEntity)
        val _existingSampleEntity: TableInfo = read(connection, "SampleEntity")
        if (!_infoSampleEntity.equals(_existingSampleEntity)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |SampleEntity(androidx.room3.integration.multiplatformtestapp.test.SampleEntity).
              | Expected:
              |""".trimMargin() + _infoSampleEntity + """
              |
              | Found:
              |""".trimMargin() + _existingSampleEntity)
        }
        val _columnsSampleEntity2: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSampleEntity2.put("pk2", TableInfo.Column("pk2", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSampleEntity2.put("data2", TableInfo.Column("data2", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSampleEntity2: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSampleEntity2: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSampleEntity2: TableInfo = TableInfo("SampleEntity2", _columnsSampleEntity2, _foreignKeysSampleEntity2, _indicesSampleEntity2)
        val _existingSampleEntity2: TableInfo = read(connection, "SampleEntity2")
        if (!_infoSampleEntity2.equals(_existingSampleEntity2)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |SampleEntity2(androidx.room3.integration.multiplatformtestapp.test.SampleEntity2).
              | Expected:
              |""".trimMargin() + _infoSampleEntity2 + """
              |
              | Found:
              |""".trimMargin() + _existingSampleEntity2)
        }
        val _columnsSampleEntity3: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSampleEntity3.put("pk3", TableInfo.Column("pk3", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSampleEntity3.put("data3", TableInfo.Column("data3", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSampleEntity3: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysSampleEntity3.add(TableInfo.ForeignKey("SampleEntity2", "NO ACTION", "NO ACTION", listOf("pk3"), listOf("pk2")))
        val _indicesSampleEntity3: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSampleEntity3: TableInfo = TableInfo("SampleEntity3", _columnsSampleEntity3, _foreignKeysSampleEntity3, _indicesSampleEntity3)
        val _existingSampleEntity3: TableInfo = read(connection, "SampleEntity3")
        if (!_infoSampleEntity3.equals(_existingSampleEntity3)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |SampleEntity3(androidx.room3.integration.multiplatformtestapp.test.SampleEntity3).
              | Expected:
              |""".trimMargin() + _infoSampleEntity3 + """
              |
              | Found:
              |""".trimMargin() + _existingSampleEntity3)
        }
        val _columnsSampleEntity1Byte: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSampleEntity1Byte.put("pk", TableInfo.Column("pk", "BLOB", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSampleEntity1Byte: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSampleEntity1Byte: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSampleEntity1Byte: TableInfo = TableInfo("SampleEntity1Byte", _columnsSampleEntity1Byte, _foreignKeysSampleEntity1Byte, _indicesSampleEntity1Byte)
        val _existingSampleEntity1Byte: TableInfo = read(connection, "SampleEntity1Byte")
        if (!_infoSampleEntity1Byte.equals(_existingSampleEntity1Byte)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |SampleEntity1Byte(androidx.room3.integration.multiplatformtestapp.test.SampleEntity1Byte).
              | Expected:
              |""".trimMargin() + _infoSampleEntity1Byte + """
              |
              | Found:
              |""".trimMargin() + _existingSampleEntity1Byte)
        }
        val _columnsSampleEntity2Byte: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSampleEntity2Byte.put("pk2", TableInfo.Column("pk2", "BLOB", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSampleEntity2Byte: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSampleEntity2Byte: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSampleEntity2Byte: TableInfo = TableInfo("SampleEntity2Byte", _columnsSampleEntity2Byte, _foreignKeysSampleEntity2Byte, _indicesSampleEntity2Byte)
        val _existingSampleEntity2Byte: TableInfo = read(connection, "SampleEntity2Byte")
        if (!_infoSampleEntity2Byte.equals(_existingSampleEntity2Byte)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |SampleEntity2Byte(androidx.room3.integration.multiplatformtestapp.test.SampleEntity2Byte).
              | Expected:
              |""".trimMargin() + _infoSampleEntity2Byte + """
              |
              | Found:
              |""".trimMargin() + _existingSampleEntity2Byte)
        }
        val _columnsSampleEntityCopy: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSampleEntityCopy.put("pk", TableInfo.Column("pk", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSampleEntityCopy.put("dataCopy", TableInfo.Column("dataCopy", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSampleEntityCopy: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSampleEntityCopy: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSampleEntityCopy: TableInfo = TableInfo("SampleEntityCopy", _columnsSampleEntityCopy, _foreignKeysSampleEntityCopy, _indicesSampleEntityCopy)
        val _existingSampleEntityCopy: TableInfo = read(connection, "SampleEntityCopy")
        if (!_infoSampleEntityCopy.equals(_existingSampleEntityCopy)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |SampleEntityCopy(androidx.room3.integration.multiplatformtestapp.test.SampleEntityCopy).
              | Expected:
              |""".trimMargin() + _infoSampleEntityCopy + """
              |
              | Found:
              |""".trimMargin() + _existingSampleEntityCopy)
        }
        val _columnsStringSampleEntity1: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsStringSampleEntity1.put("stringPk1", TableInfo.Column("stringPk1", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStringSampleEntity1.put("data1", TableInfo.Column("data1", "TEXT", true, 0, "'0'", TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysStringSampleEntity1: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesStringSampleEntity1: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoStringSampleEntity1: TableInfo = TableInfo("StringSampleEntity1", _columnsStringSampleEntity1, _foreignKeysStringSampleEntity1, _indicesStringSampleEntity1)
        val _existingStringSampleEntity1: TableInfo = read(connection, "StringSampleEntity1")
        if (!_infoStringSampleEntity1.equals(_existingStringSampleEntity1)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |StringSampleEntity1(androidx.room3.integration.multiplatformtestapp.test.StringSampleEntity1).
              | Expected:
              |""".trimMargin() + _infoStringSampleEntity1 + """
              |
              | Found:
              |""".trimMargin() + _existingStringSampleEntity1)
        }
        val _columnsStringSampleEntity2: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsStringSampleEntity2.put("stringPk2", TableInfo.Column("stringPk2", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStringSampleEntity2.put("data2", TableInfo.Column("data2", "TEXT", true, 0, "'0'", TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysStringSampleEntity2: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesStringSampleEntity2: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoStringSampleEntity2: TableInfo = TableInfo("StringSampleEntity2", _columnsStringSampleEntity2, _foreignKeysStringSampleEntity2, _indicesStringSampleEntity2)
        val _existingStringSampleEntity2: TableInfo = read(connection, "StringSampleEntity2")
        if (!_infoStringSampleEntity2.equals(_existingStringSampleEntity2)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |StringSampleEntity2(androidx.room3.integration.multiplatformtestapp.test.StringSampleEntity2).
              | Expected:
              |""".trimMargin() + _infoStringSampleEntity2 + """
              |
              | Found:
              |""".trimMargin() + _existingStringSampleEntity2)
        }
        val _columnsSample1Sample2XRef: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSample1Sample2XRef.put("sample1Key", TableInfo.Column("sample1Key", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSample1Sample2XRef.put("sample2Key", TableInfo.Column("sample2Key", "TEXT", true, 2, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSample1Sample2XRef: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSample1Sample2XRef: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSample1Sample2XRef.add(TableInfo.Index("index_Sample1Sample2XRef_sample1Key", false, listOf("sample1Key"), listOf("ASC")))
        _indicesSample1Sample2XRef.add(TableInfo.Index("index_Sample1Sample2XRef_sample2Key", false, listOf("sample2Key"), listOf("ASC")))
        val _infoSample1Sample2XRef: TableInfo = TableInfo("Sample1Sample2XRef", _columnsSample1Sample2XRef, _foreignKeysSample1Sample2XRef, _indicesSample1Sample2XRef)
        val _existingSample1Sample2XRef: TableInfo = read(connection, "Sample1Sample2XRef")
        if (!_infoSample1Sample2XRef.equals(_existingSample1Sample2XRef)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |Sample1Sample2XRef(androidx.room3.integration.multiplatformtestapp.test.Sample1Sample2XRef).
              | Expected:
              |""".trimMargin() + _infoSample1Sample2XRef + """
              |
              | Found:
              |""".trimMargin() + _existingSample1Sample2XRef)
        }
        val _columnsNoCaseParent: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNoCaseParent.put("id", TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNoCaseParent: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesNoCaseParent: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoNoCaseParent: TableInfo = TableInfo("NoCaseParent", _columnsNoCaseParent, _foreignKeysNoCaseParent, _indicesNoCaseParent)
        val _existingNoCaseParent: TableInfo = read(connection, "NoCaseParent")
        if (!_infoNoCaseParent.equals(_existingNoCaseParent)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |NoCaseParent(androidx.room3.integration.multiplatformtestapp.test.NoCaseParent).
              | Expected:
              |""".trimMargin() + _infoNoCaseParent + """
              |
              | Found:
              |""".trimMargin() + _existingNoCaseParent)
        }
        val _columnsNoCaseChild: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNoCaseChild.put("id", TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNoCaseChild.put("parentId", TableInfo.Column("parentId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNoCaseChild: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesNoCaseChild: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoNoCaseChild: TableInfo = TableInfo("NoCaseChild", _columnsNoCaseChild, _foreignKeysNoCaseChild, _indicesNoCaseChild)
        val _existingNoCaseChild: TableInfo = read(connection, "NoCaseChild")
        if (!_infoNoCaseChild.equals(_existingNoCaseChild)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |NoCaseChild(androidx.room3.integration.multiplatformtestapp.test.NoCaseChild).
              | Expected:
              |""".trimMargin() + _infoNoCaseChild + """
              |
              | Found:
              |""".trimMargin() + _existingNoCaseChild)
        }
        val _columnsLibraryTable: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsLibraryTable.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLibraryTable.put("data", TableInfo.Column("data", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysLibraryTable: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesLibraryTable: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoLibraryTable: TableInfo = TableInfo("library_table", _columnsLibraryTable, _foreignKeysLibraryTable, _indicesLibraryTable)
        val _existingLibraryTable: TableInfo = read(connection, "library_table")
        if (!_infoLibraryTable.equals(_existingLibraryTable)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |library_table(androidx.room3.integration.multiplatformtestapp.library.LibraryEntity).
              | Expected:
              |""".trimMargin() + _infoLibraryTable + """
              |
              | Found:
              |""".trimMargin() + _existingLibraryTable)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "SampleEntity", "SampleEntity2", "SampleEntity3", "SampleEntity1Byte", "SampleEntity2Byte", "SampleEntityCopy", "StringSampleEntity1", "StringSampleEntity2", "Sample1Sample2XRef", "NoCaseParent", "NoCaseChild", "library_table")
  }

  public override suspend fun clearAllTables() {
    performClear(this, true, "SampleEntity", "SampleEntity3", "SampleEntity2", "SampleEntity1Byte", "SampleEntity2Byte", "SampleEntityCopy", "StringSampleEntity1", "StringSampleEntity2", "Sample1Sample2XRef", "NoCaseParent", "NoCaseChild", "library_table")
  }

  protected override fun getRequiredColumnTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _columnTypeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _columnTypeConvertersMap.put(SampleDao::class, SampleDao_Impl.getRequiredColumnConverters())
    _columnTypeConvertersMap.put(LibraryDao::class, LibraryDao_Impl.getRequiredColumnConverters())
    return _columnTypeConvertersMap
  }

  protected override fun getRequiredDaoReturnTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _daoReturnTypeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _daoReturnTypeConvertersMap.put(SampleDao::class, SampleDao_Impl.getRequiredDaoReturnTypeConverters())
    _daoReturnTypeConvertersMap.put(LibraryDao::class, LibraryDao_Impl.getRequiredDaoReturnTypeConverters())
    return _daoReturnTypeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun dao(): SampleDao = _sampleDao.value

  public override fun libraryDao(): LibraryDao = _libraryDao.value
}
