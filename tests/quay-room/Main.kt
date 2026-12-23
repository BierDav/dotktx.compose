import Quay.FakeSync.FakeSync
import androidx.paging.testing.asSnapshot
import androidx.room3.useReaderConnection
import com.powersync.DatabaseDriverFactory
import com.powersync.PowerSyncDatabase
import com.powersync.connectors.PowerSyncBackendConnector
import com.powersync.connectors.PowerSyncCredentials
import com.powersync.sync.SyncOptions
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import quay.data.db.*
import quay.data.model.*
import quay.data.sync.openDatabase
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

private class Backend(private val service: FakeSync) : PowerSyncBackendConnector() {
    val uploaded = CompletableDeferred<String>()

    override suspend fun fetchCredentials() = PowerSyncCredentials(service.Url, "test-1")

    override suspend fun uploadData(database: PowerSyncDatabase) {
        while (true) {
            val tx = database.getNextCrudTransaction() ?: return
            val change = tx.crud.single()
            service.Put("profile:test", change.table, change.id, checkNotNull(change.opData).jsonValues.toString())
            tx.complete(null)
            uploaded.complete(change.table + "/" + change.id)
        }
    }
}

private suspend fun withStore(
    dir: String, name: String,
    body: suspend (QuayDatabase, PowerSyncDatabase, LocalDatabase) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val db = openDatabase(DatabaseDriverFactory(dir), QuayPowerSyncSchema, name, dir, scope)
    val local = LocalDatabase(db.room, db.powerSync)
    try {
        db.room.useReaderConnection {}
        QuayLocalTables.follow(db.powerSync)
        body(db.room, db.powerSync, local)
    } finally {
        try { local.close() } finally { scope.cancel() }
    }
}

private suspend fun verifyOldFile(dir: String, name: String) {
    val profile = ProfileId(name.removePrefix("quay_").removeSuffix(".db"))
    // Reopen to cover the existing-trigger path and WAL recovery.
    repeat(2) {
        withStore(dir, name) { room, power, local ->
            val film = TitleId("film-0")
            val title = checkNotNull(room.titles().detail(film).first())
            check(title.summary.kind == TitleKind.MOVIE)
            check(title.summary.name.en == "Film Number 0")
            check(room.titles().episodes(TitleId("show-0")).isNotEmpty())
            check(room.titles().started(profile).first().isNotEmpty())
            check(local.searchTitles("Film Num", 20).any { it.summary.id == film })
            check(local.pages { titles().library() }.asSnapshot().size == 8)
            check(room.progress().slot(profile, film, null)?.positionSeconds == 1830.5)
            check(power.getAll("SELECT id FROM ps_crud") { checkNotNull(it.getLong(0)) }.size == 3)
            room.preferences().ofProfile(profile).first()
            room.profiles().get(profile)
            room.markers().marker(VideoId("none"), MarkerKind.INTRO).first()
            room.artwork().placeholder("none").first()
        }
    }
    println("PASS  legacy WAL, queue, relationships, converters, FTS, paging and reopen")
}

private suspend fun sync(dir: String) {
    val service = FakeSync()
    try {
        val backend = Backend(service)
        val item = TitleId("film")
        fun put(title: String) {
            service.Put("library", "titles", item.value,
                """{"kind":"movie","original_title":"$title","name":"{\"en\":\"$title\"}","year":2024}""")
        }
        put("Café")
        withStore(dir, "sync.db") { room, power, local ->
            power.connect(backend, SyncOptions(crudThrottle = 20.milliseconds, retryDelay = 100.milliseconds))
            power.waitForFirstSync()
            val titles = room.titles()
            check(titles.detail(item).first()?.summary?.name?.en == "Café")
            check(local.searchTitles("cafe", 5).single().summary.id == item)
            check(local.pages { titles().library() }.asSnapshot().single().year == 2024)
            println("PASS  first sync, search and paged library")
            coroutineScope {
                val update = async(start = CoroutineStart.UNDISPATCHED) {
                    titles.detail(item).first { it?.summary?.originalTitle == "Second" }
                }
                put("Second")
                update.await()
            }
            val profile = ProfileId("viewer")
            val now = Instant.parse("2026-01-02T03:04:05.123Z")
            local.saveProgress("slot", profile, item, null, 12.5, 120.0, false, now)
            val progress = checkNotNull(room.progress().slot(profile, item, null))
            check(progress.positionSeconds == 12.5 && progress.updatedAt == now)
            check(backend.uploaded.await() == "progress/slot")
            check(power.getNextCrudTransaction() == null)
            service.Remove("library", "titles", item.value)
            titles.detail(item).first { it == null }
            check(local.searchTitles("Second", 5).isEmpty())
            println("PASS  live changes, progress upload through the view, queue drain and delete")
        }
    } finally {
        service.Dispose()
    }
}

fun main(args: Array<String>) = runBlocking {
    val dir = System.IO.Directory.CreateTempSubdirectory("room-sync-").FullName
    try {
        withTimeout(60_000L) {
            if (args.isNotEmpty()) {
                System.IO.Compression.ZipFile.ExtractToDirectory(args[0], dir)
                val path = System.IO.Directory.GetFiles(dir, "*.db").single()
                verifyOldFile(dir, checkNotNull(System.IO.Path.GetFileName(path)))
            }
            sync(dir)
        }
    } finally {
        System.IO.Directory.Delete(dir, true)
    }
}
