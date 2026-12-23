package quay.data

import androidx.paging.testing.asSnapshot
import com.powersync.DatabaseDriverFactory
import com.powersync.connectors.PowerSyncCredentials
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import quay.api.QuayApiClient
import quay.data.model.TitleId
import quay.data.repository.OfflineFirstProgressRepository
import quay.data.sync.ProfileSyncStore
import quay.data.sync.ProfileSyncStoreOptions
import kotlin.time.Instant
import kotlin.time.TimeSource

private suspend fun time(name: String, times: Int = 20, block: suspend () -> Unit) {
    val first = TimeSource.Monotonic.markNow()
    block()
    val firstTook = first.elapsedNow().inWholeMicroseconds
    val rest = TimeSource.Monotonic.markNow()
    repeat(times) { block() }
    println("BENCH $name: first ${firstTook / 1000.0} ms, then ${rest.elapsedNow().inWholeMicroseconds / times / 1000.0} ms")
}

private fun memory() = "${System.Environment.WorkingSet / 1048576L} MB resident, ${System.GC.GetTotalMemory(true) / 1048576L} MB managed"

/** The first sync of films with a video each, from the answer of the fake service to the list on the screen, and a screen's queries. */
fun bench(sizes: List<Int>) {
    for (size in sizes) withTempDir { dir ->
        val server = FakeSyncServer()
        repeat(size) { n ->
            server.putTitle("film-$n", "movie", n, "Film Number $n")
            server.put("videos", "film-$n-video", "title_id" to "film-$n", "state" to "ready", "video" to "{}")
        }
        println("BENCH $size titles: ${memory()} before")
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val api = QuayApiClient("https://quay.example.test", { "secret" }, MockEngine { respond("", HttpStatusCode.NoContent) })
        val opening = TimeSource.Monotonic.markNow()
        val store = ProfileSyncStore.open(
            profileId = TEST_PROFILE,
            connectionFactory = DatabaseDriverFactory(),
            apiClient = api,
            syncEndpointProvider = { PowerSyncCredentials("https://sync.example.test", "jwt") },
            scope = scope,
            options = ProfileSyncStoreOptions(dbDirectory = dir.toString()),
        )
        println("BENCH open an empty database: ${opening.elapsedNow().inWholeMilliseconds} ms")
        try {
            store.connect(server.options)
            store.powerSync.waitForFirstSync()
            println("BENCH first sync of $size titles and videos: ${server.answered!!.elapsedNow().inWholeMilliseconds} ms")
            val database = store.session.database
            database.watch { titles().newest(30) }.first { it.size == 30 }
            println("BENCH newest titles on the screen: ${server.answered!!.elapsedNow().inWholeMilliseconds} ms after the answer")
            time("newest 30") { database.read { titles().newest(30) }.first() }
            time("one title") { database.read { titles().detail(TitleId("film-7")) }.first() }
            time("first page of the library") { check(database.pages { titles().library() }.asSnapshot().isNotEmpty()) }
            time("search") { check(database.searchTitles("numb 29", 20).isNotEmpty()) }
            val progress = OfflineFirstProgressRepository(database)
            time("save progress") {
                progress.saveProgress(TEST_PROFILE, TitleId("film-7"), null, 60.0, 6_000.0, false, Instant.fromEpochSeconds(1))
            }
            println("BENCH $size titles: ${memory()} after")
        } finally {
            store.close()
            scope.cancel()
            api.close()
            server.close()
        }
    }
}
