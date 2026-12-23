import androidx.room3.*
import androidx.room3.integration.multiplatformtestapp.library.*
import androidx.room3.integration.multiplatformtestapp.test.*
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

fun step(name: String, body: suspend () -> Any?) = try { println("ok   $name: ${runBlocking { withTimeout(10000) { body() } }}") } catch (e: Throwable) { println("FAIL $name: ${e.stackTraceToString().lines().take(14).joinToString("\n")}") }

fun main() {
    val file = System.IO.Path.GetTempFileName()
    val db = Room.databaseBuilder<SampleDatabase>(file, factory = SampleDatabaseConstructor::initialize).setDriver(BundledSQLiteDriver()).build()
    val dao = db.dao()
    step("insert") { dao.insertItem(1) }
    step("select") { dao.getSingleItem() }
    step("list") { dao.insert(SampleEntity(2, 20)); dao.getItemList() }
    step("array") { dao.getItemArray().toList() }
    step("upsert") { dao.upsert(SampleEntity(2, 21)); dao.upsert(SampleEntity(3, 30)); dao.getItemList() }
    step("raw") { dao.getSingleItemRaw(RoomRawQuery("SELECT * FROM SampleEntity WHERE pk = ?") { it.bindLong(1, 3) }) }
    step("relation") { dao.insert(SampleEntity2(1, 100)); dao.getSample1To2() }
    step("relation, many") { dao.getSample1ToMany() }
    step("map") { dao.getSimpleMapReturnType() }
    step("map of lists") { dao.getMapReturnTypeWithList() }
    step("many to many") { dao.insertSampleEntity1WithString(listOf(StringSampleEntity1("a", "x"))); dao.insertSampleEntity2WithString(listOf(StringSampleEntity2("b", "y"))); dao.insert(Sample1Sample2XRef("a", "b")); dao.getSampleManyToMany() }
    step("transaction rolls back") { try { dao.deleteList(listOf(1, 2), withError = true) } catch (e: IllegalArgumentException) { }; dao.getItemList().size }
    step("transaction") { dao.runInTransaction { dao.deleteItem(3) }; dao.getItemList().size }
    step("flow") { coroutineScope { val got = async { dao.getItemListFlow().take(2).toList() }; delay(300); dao.insertItem(9); got.await().map { it.size } } }
    step("library dao") { db.libraryDao().toString().isNotEmpty() }
    step("write transaction") { db.withWriteTransaction { usePrepared("SELECT count(*) FROM SampleEntity") { it.step(); it.getLong(0) } } }
    step("close") { db.close() }
    println("done")
}
