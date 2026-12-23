package features

import androidx.kruth.assertThat
import androidx.kruth.assertThrows
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.testing.asSnapshot
import androidx.room3.Room
import androidx.room3.withWriteTransaction
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

/** What Quay may use of Room and upstream's tests don't cover. */
class FeaturesTest {
    private val path = System.IO.Path.Combine(System.IO.Path.GetTempPath(), "features-${Random.nextInt()}.db")
    private val db = Room.databaseBuilder<FeaturesDatabase>(path, FeaturesDatabaseConstructor::initialize)
        .setDriver(BundledSQLiteDriver())
        .build()
    private val dao = db.titles()

    @AfterTest
    fun after() {
        db.close()
        for (suffix in listOf("", "-wal", "-shm", ".lck")) System.IO.File.Delete(path + suffix)
    }

    private fun run(body: suspend CoroutineScope.() -> Unit) = runBlocking { withTimeout(20.seconds) { body() } }

    private fun title(name: String, year: Int? = 2000, kind: Kind = Kind.FILM, studio: String? = null, id: Long = 0) =
        Title(id = id, title = name, year = year, kind = kind, runtime = null, studio = studio, poster = null)

    /** Waits until [this] has a value that fits. */
    private suspend fun <T> Flow<T>.until(fits: (T) -> Boolean): T = first { fits(it) }

    @Test
    fun everyColumnType() = run {
        dao.addStudio(Studio("s", "Studio"))
        val full = Title(
            title = "Grüße 🎬", year = 1999, kind = Kind.SERIES, runtime = Runtime(90), rating = 7.25, score = 0.5f, watched = true,
            thumbnail = byteArrayOf(0, -1, 127), studio = "s", poster = Art("p", 100), logo = Art("l", null),
        )
        val id = dao.add(full)
        val read = dao.byId(id)!!
        assertThat(read.thumbnail!!.toList()).isEqualTo(listOf<Byte>(0, -1, 127))
        assertThat(read.copy(thumbnail = null)).isEqualTo(full.copy(id = id, thumbnail = null))
    }

    @Test
    fun nullsAndDefaults() = run {
        val id = dao.add(title("a", year = null))
        val read = dao.byId(id)!!
        assertThat(read.year).isNull()
        assertThat(read.runtime).isNull()
        assertThat(read.poster).isNull()
        assertThat(read.thumbnail).isNull()
        assertThat(dao.runtime(id)).isNull()
        assertThat(dao.newest()).isNull()
        assertThat(dao.byId(99)).isNull()
    }

    @Test
    fun emptyBlobAndText() = run {
        val id = dao.add(title("").copy(thumbnail = ByteArray(0)))
        assertThat(dao.byId(id)!!.title).isEqualTo("")
        assertThat(dao.byId(id)!!.thumbnail!!.size).isEqualTo(0)
    }

    @Test
    fun insertsReturnIds() = run {
        assertThat(dao.addAll(listOf(title("a"), title("b")))).isEqualTo(listOf(1L, 2L))
        assertThat(dao.addArray(title("c"), title("d")).toList()).isEqualTo(listOf(3L, 4L))
        assertThat(dao.addOrIgnore(listOf(title("a"), title("e"))).toList()).isEqualTo(listOf(-1L, 6L)) // SQLite skips the ignored row's id
        assertThat(dao.count()).isEqualTo(5)
    }

    @Test
    fun uniqueIndexAndReplace() = run {
        dao.add(title("a"))
        assertThrows<SQLiteException> { dao.add(title("a")) }
        val id = dao.replace(title("a").copy(rating = 3.0))
        assertThat(dao.count()).isEqualTo(1)
        assertThat(dao.byId(id)!!.rating).isEqualTo(3.0)
        assertThat(dao.averageRating()).isEqualTo(3.0)
    }

    @Test
    fun upsertUpdateDelete() = run {
        dao.addAll(listOf(title("a"), title("b")))
        assertThat(dao.upsert(listOf(title("a2", id = 1), title("c")))).isEqualTo(listOf(-1L, 3L))
        assertThat(dao.names()).isEqualTo(listOf("a2", "b", "c"))
        assertThat(dao.update(title("b2", id = 2))).isEqualTo(1)
        assertThat(dao.update(title("x", id = 50))).isEqualTo(0)
        assertThat(dao.rename(TitleName(3, "c2"))).isEqualTo(1)
        assertThat(dao.titleNames()).isEqualTo(listOf(TitleName(1, "a2"), TitleName(2, "b2"), TitleName(3, "c2")))
        assertThat(dao.remove(dao.byIds(listOf(1, 2), Kind.FILM))).isEqualTo(2)
        assertThat(dao.setWatched(3, true)).isEqualTo(1)
        assertThat(dao.byId(3)!!.watched).isTrue()
    }

    @Test
    fun listArgumentAndEnum() = run {
        dao.addAll(listOf(title("a"), title("b", kind = Kind.SERIES), title("c")))
        assertThat(dao.byIds(listOf(1, 2, 3), Kind.FILM).map { it.title }).isEqualTo(listOf("a", "c"))
        assertThat(dao.byIds(emptyList(), Kind.FILM)).isEmpty()
    }

    @Test
    fun foreignKeyCascades() = run {
        dao.addStudio(Studio("s", "S"), Studio("t", "T"))
        dao.addAll(listOf(title("a", studio = "s"), title("b", studio = "t")))
        assertThrows<SQLiteException> { dao.add(title("c", studio = "none")) }
        assertThat(dao.removeStudio("s")).isEqualTo(1)
        assertThat(dao.names()).isEqualTo(listOf("b"))
    }

    @Test
    fun relationsAndMaps() = run {
        dao.addStudio(Studio("s", "S"), Studio("t", "T"))
        dao.addAll(listOf(title("a", studio = "s"), title("b", studio = "s"), title("c")))
        assertThat(dao.withStudio().map { it.studio?.name }).isEqualTo(listOf("S", "S", null))
        assertThat(dao.namesByStudio()).isEqualTo(mapOf("S" to listOf("a", "b")))
        assertThat(dao.countByStudio()).isEqualTo(mapOf("S" to 2, "T" to 0))
    }

    @Test
    fun relationOfManyRows() = run {
        // More keys than one statement may bind.
        dao.addStudio(*Array(1500) { Studio("s$it", "S$it") })
        dao.addAll(List(1500) { title("t$it", studio = "s$it") })
        assertThat(dao.withStudio().all { it.studio?.id == it.title.studio }).isTrue()
    }

    @Test
    fun flows() = run {
        assertThat(dao.watch(1).first()).isNull()
        val seen = async { dao.watch(1).until { it?.watched == true } }
        val count = async { dao.watchCount().until { it == 2 } }
        val studios = async { dao.watchStudios().until { it.isNotEmpty() && it[0].titles.size == 2 } }
        val view = async { dao.watchView().until { rows -> rows.size == 2 && rows.all { it.studioName == "New" } } }
        dao.addStudio(Studio("s", "New"))
        dao.add(title("a", studio = "s"))
        dao.setWatched(1, true)
        dao.add(title("b", studio = "s"))
        assertThat(seen.await()!!.title).isEqualTo("a")
        assertThat(count.await()).isEqualTo(2)
        assertThat(studios.await()[0].titles.map { it.title }).isEqualTo(listOf("a", "b"))
        assertThat(view.await()).isEqualTo(listOf(TitleView(1, "a", "New"), TitleView(2, "b", "New")))
    }

    @Test
    fun transactions() = run {
        dao.addAll(listOf(title("a"), title("b")))
        assertThrows<IllegalStateException> { db.withWriteTransaction<Unit> { dao.clear(); error("no") } }
        assertThat(dao.count()).isEqualTo(2)
        assertThrows<SQLiteException> { dao.replaceAll(listOf(title("x"), title("x"))) }
        assertThat(dao.names()).isEqualTo(listOf("a", "b"))
        dao.replaceAll(listOf(title("x")))
        assertThat(dao.names()).isEqualTo(listOf("x"))
        val count: Int = db.withWriteTransaction { dao.add(title("y")); dao.count() }
        assertThat(count).isEqualTo(2)
    }

    @Test
    fun manyWritersAndReaders() = run {
        val writers = List(8) { w -> async(kotlinx.coroutines.Dispatchers.Default) { repeat(50) { dao.add(title("$w-$it")) } } }
        val readers = List(4) { async(kotlinx.coroutines.Dispatchers.Default) { repeat(50) { dao.titleNames() } } }
        writers.awaitAll()
        readers.awaitAll()
        assertThat(dao.count()).isEqualTo(400)
    }

    @Test
    fun fullTextSearch() = run {
        val search = db.search()
        search.add(Note(1, "the quick brown fox"))
        search.add(Note(2, "a lazy dog"))
        assertThat(search.notes("quick")).isEqualTo(listOf(Note(1, "the quick brown fox")))
        assertThat(search.notes("la*").map { it.id }).isEqualTo(listOf(2))

        val ada = Person(search.add(Person(0, "Ada", "wrote programs")), "Ada", "wrote programs")
        search.add(Person(0, "Alan", "broke codes"))
        assertThat(search.people("programs")).isEqualTo(listOf(ada))
        val changed = async { search.watchPeople("poetry").until { it.isNotEmpty() } }
        search.update(ada.copy(bio = "liked poetry"))
        assertThat(changed.await().single().name).isEqualTo("Ada")
        assertThat(search.people("programs")).isEmpty()
        search.remove(ada)
        assertThat(search.people("poetry")).isEmpty()
    }

    @Test
    fun pagesOfAView() = run {
        dao.addAll(List(100) { title("t" + it.toString().padStart(3, '0')) })
        val source = dao.pageView()
        val page = source.load(PagingSource.LoadParams.Refresh(null, 20, true)) as PagingSource.LoadResult.Page
        assertThat(page.data.size).isEqualTo(20)
        assertThat(page.itemsAfter).isEqualTo(80)
        val next = source.load(PagingSource.LoadParams.Append(page.nextKey!!, 10, true)) as PagingSource.LoadResult.Page
        assertThat(next.data.first().title).isEqualTo("t020")
        dao.add(title("new"))
        while (!source.invalid) kotlinx.coroutines.delay(5)
    }

    @Test
    fun pager() = run {
        dao.addAll(List(100) { title("t$it", kind = if (it % 2 == 0) Kind.FILM else Kind.SERIES) })
        val flow = Pager(PagingConfig(pageSize = 10, initialLoadSize = 10)) { dao.page(Kind.FILM) }.flow
        val items = flow.asSnapshot { scrollTo(30) }
        assertThat(items.size >= 31).isTrue()
        assertThat(items.map { it.title }.take(3)).isEqualTo(listOf("t0", "t2", "t4"))
    }
}
