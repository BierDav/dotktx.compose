import Quay.FakeSync.FakeSync
import com.powersync.PowerSyncDatabase
import com.powersync.connectors.PowerSyncBackendConnector
import com.powersync.connectors.PowerSyncCredentials
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import quay.data.model.ProfileId
import quay.data.model.TitleId
import quay.data.repository.OfflineFirstLibraryRepository
import quay.data.repository.OfflineFirstProgressRepository
import quay.data.sync.ProfileSyncStore
import quay.data.sync.ProfileSyncStoreOptions
import quay.data.sync.QuayConnectionFactory
import kotlin.time.Instant
import kotlin.time.TimeSource

private const val TIME = "2026-12-13 04:00:00+00"
private const val REPEATS = 20

private class Connector(private val sync: FakeSync) : PowerSyncBackendConnector() {
    override suspend fun fetchCredentials() = PowerSyncCredentials(sync.Url, "bench")
    override suspend fun uploadData(database: PowerSyncDatabase) = Unit
}

private fun FakeSync.film(n: Int) {
    Put(
        "library", "titles", "film-$n",
        """{"kind":"movie","tmdb_id":$n,"original_title":"Film Number $n","original_language":"en",""" +
            """"name":"{\"en\":\"Film Number $n\",\"de\":\"Film Nummer $n\"}","overview":"{\"en\":\"What happens in film number $n, told in a sentence or two.\"}",""" +
            """"tagline":"{}","genres":"[{\"en\":\"Drama\"}]","year":2026,"runtime_minutes":100,"poster":"{\"en\":\"/p$n.jpg\"}","backdrop":"/b$n.jpg","logo":"{}",""" +
            """"fetched_at":"$TIME","added_at":"$TIME","created_at":"$TIME","updated_at":"$TIME"}""",
    )
    Put(
        "library", "videos", "video-$n",
        """{"title_id":"film-$n","episode_id":null,"state":"ready","size_bytes":1,"audio":"[]","subtitles":"[]","created_at":"$TIME","updated_at":"$TIME"}""",
    )
}

private suspend fun time(what: String, block: suspend () -> Unit) {
    val first = TimeSource.Monotonic.markNow()
    block()
    val firstTook = first.elapsedNow().inWholeMicroseconds
    val rest = TimeSource.Monotonic.markNow()
    repeat(REPEATS) { block() }
    println("BENCH $what: first ${firstTook / 1000.0} ms, then ${rest.elapsedNow().inWholeMicroseconds / REPEATS / 1000.0} ms")
}

private fun memory() = "${System.Environment.WorkingSet / 1048576L} MB"

private suspend fun bench(size: Int) {
    val dir = System.IO.Directory.CreateTempSubdirectory("quay-bench-").FullName
    val sync = FakeSync()
    repeat(size) { sync.film(it) }
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    println("BENCH $size titles, $DATABASE, ${memory()} before")
    val opening = TimeSource.Monotonic.markNow()
    val store = ProfileSyncStore.openLocal(ProfileId("p"), QuayConnectionFactory(dir), scope, ProfileSyncStoreOptions(dbDirectory = dir))
    println("BENCH open an empty database: ${opening.elapsedNow().inWholeMilliseconds} ms")
    try {
        val syncing = TimeSource.Monotonic.markNow()
        store.powerSync.connect(Connector(sync))
        store.powerSync.waitForFirstSync()
        println("BENCH first sync: ${syncing.elapsedNow().inWholeMilliseconds} ms")
        val database = store.session.database
        check(home(database) > 0)
        println("BENCH what Home shows is read: ${syncing.elapsedNow().inWholeMilliseconds} ms after connecting")
        println("BENCH ${memory()} then")
        store.powerSync.disconnect()
        time("what Home shows") { home(database) }
        val library = OfflineFirstLibraryRepository(database)
        time("one title") { checkNotNull(library.watchTitle(TitleId("film-7")).first()) }
        val progress = OfflineFirstProgressRepository(database)
        time("save progress") { progress.saveProgress(ProfileId("p"), TitleId("film-7"), null, 60.0, 6_000.0, false, Instant.fromEpochSeconds(1)) }
        println("BENCH ${memory()} at the end")
    } finally {
        store.close()
        scope.cancel()
        sync.Dispose()
        System.IO.Directory.Delete(dir, true)
    }
}

/** One size a run, from BENCH_SIZE, so that no run warms up the next. */
fun main() = runBlocking { bench(checkNotNull(System.Environment.GetEnvironmentVariable("BENCH_SIZE")).toInt()) }
