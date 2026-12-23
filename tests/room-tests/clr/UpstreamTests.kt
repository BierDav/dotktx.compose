@file:Suppress("unused")

package androidx.room3.integration.multiplatformtestapp.test

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

// Upstream's nativeTest classes, with .NET's files and the databases' constructors passed to the builders.

private val temp: String = System.IO.Path.GetTempPath()

private fun file(name: String): String = System.IO.Path.Combine(temp, "$name-${Random.nextInt()}.db")

private fun delete(path: String) {
    for (suffix in listOf("", "-wal", "-shm", ".lck")) System.IO.File.Delete(path + suffix)
}

private val schemas: String = System.IO.Path.Combine(System.AppContext.BaseDirectory, "schemas")

class QueryTest : BaseQueryTest() {
    override fun getRoomDatabase(): SampleDatabase =
        Room.inMemoryDatabaseBuilder<SampleDatabase>(SampleDatabaseConstructor::initialize)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
}

class InvalidationTest : BaseInvalidationTest() {
    override fun getRoomDatabase(): SampleDatabase =
        Room.inMemoryDatabaseBuilder<SampleDatabase>(SampleDatabaseConstructor::initialize)
            .setDriver(BundledSQLiteDriver())
            .build()
}

class TypeConverterTest : BaseTypeConverterTest() {
    override fun getDatabaseBuilder(): RoomDatabase.Builder<TestDatabase> =
        Room.inMemoryDatabaseBuilder<TestDatabase>(BaseTypeConverterTest_TestDatabaseConstructor::initialize)
            .setDriver(BundledSQLiteDriver())
}

class PagingTest : BasePagingTest() {
    private val filename = file("paging")

    override fun getRoomDatabase(): PagingDatabase =
        Room.databaseBuilder<PagingDatabase>(filename, PagingDatabaseConstructor::initialize)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()

    @AfterTest fun deleteFile() = delete(filename)
}

class CoroutineTest : BaseNonWebCoroutineTest() {
    private val filename = file("coroutine")

    override val databasePath: String
        get() = filename

    override fun getRoomDatabaseBuilder(): RoomDatabase.Builder<SampleDatabase> =
        Room.databaseBuilder<SampleDatabase>(filename, SampleDatabaseConstructor::initialize)

    override fun getDriver(): SQLiteDriver = BundledSQLiteDriver()

    override fun fileExists(path: String): Boolean = System.IO.File.Exists(path)

    @BeforeTest
    override fun before() {
        super.before()
    }

    @AfterTest
    override fun after() {
        super.after()
        delete(filename)
    }
}

class BuilderTest : BaseNonWebBuilderTest() {
    private val filename = file("builder")

    override fun getRoomDatabaseBuilder(): RoomDatabase.Builder<SampleDatabase> = getRoomDatabaseBuilder(filename)

    override fun getRoomDatabaseBuilder(fileName: String): RoomDatabase.Builder<SampleDatabase> =
        Room.databaseBuilder<SampleDatabase>(fileName, SampleDatabaseConstructor::initialize)
            .setDriver(BundledSQLiteDriver())

    override fun getInMemoryDatabaseBuilder(): RoomDatabase.Builder<SampleDatabase> =
        Room.inMemoryDatabaseBuilder<SampleDatabase>(SampleDatabaseConstructor::initialize)
            .setDriver(BundledSQLiteDriver())

    override fun getDatabasePath(name: String): String = file(name)

    override fun createCorruptedFile(path: String) = System.IO.File.WriteAllText(path, "corrupted sqlite header")

    override fun deleteFile(path: String) = delete(path)

    override fun fileExists(path: String): Boolean = System.IO.File.Exists(path)

    override fun readFileContent(path: String): String {
        val text: String = System.IO.File.ReadAllText(path, System.Text.Encoding.Latin1)
        return text
    }

    @AfterTest fun after() = delete(filename)
}

class MigrationTest : BaseNonWebMigrationTest() {
    private val filename = file("migration")
    private val driver: SQLiteDriver = BundledSQLiteDriver()
    private val helper =
        MigrationTestHelper(
            schemaDirectoryPath = schemas,
            fileName = filename,
            driver = driver,
            databaseClass = MigrationDatabase::class,
            databaseFactory = BaseMigrationTest_MigrationDatabaseConstructor::initialize,
        )

    override fun getTestHelper() = helper

    override fun getDatabaseBuilder(): RoomDatabase.Builder<MigrationDatabase> =
        Room.databaseBuilder<MigrationDatabase>(filename, BaseMigrationTest_MigrationDatabaseConstructor::initialize)
            .setDriver(driver)

    @AfterTest
    fun after() {
        helper.finished()
        deleteDatabaseFile()
    }

    override fun deleteDatabaseFile() = delete(filename)
}

class AutoMigrationTest : BaseAutoMigrationTest() {
    private val filename = file("automigration")
    private val driver: SQLiteDriver = BundledSQLiteDriver()
    private val helper =
        MigrationTestHelper(
            schemaDirectoryPath = schemas,
            fileName = filename,
            driver = driver,
            databaseClass = AutoMigrationDatabase::class,
            databaseFactory = BaseAutoMigrationTest_AutoMigrationDatabaseConstructor::initialize,
            autoMigrationSpecs = listOf(ProvidedSpecFrom2To3()),
        )

    override fun getTestHelper() = helper

    override fun getDatabaseBuilder(): RoomDatabase.Builder<AutoMigrationDatabase> =
        Room.databaseBuilder<AutoMigrationDatabase>(filename, BaseAutoMigrationTest_AutoMigrationDatabaseConstructor::initialize)
            .setDriver(driver)

    @AfterTest
    fun after() {
        helper.finished()
        delete(filename)
    }
}
