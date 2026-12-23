package features

import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composition
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.snapshots.Snapshot
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.coroutines.ContinuationInterceptor
import kotlin.test.Test
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield

/** Exercises the public composable with a real recomposer, without an Android view or graphics. */
class PagingComposeTest {
    private class NoNodes : AbstractApplier<Unit>(Unit) {
        override fun insertTopDown(index: Int, instance: Unit) {}
        override fun insertBottomUp(index: Int, instance: Unit) {}
        override fun remove(index: Int, count: Int) {}
        override fun move(from: Int, to: Int, count: Int) {}
        override fun onClear() {}
    }

    private fun <T : Any> display(
        data: Flow<PagingData<T>>,
        checkItems: suspend (LazyPagingItems<T>, suspend () -> Unit) -> Unit,
    ) = runBlocking {
        Dispatchers.setMain(coroutineContext[ContinuationInterceptor] as CoroutineDispatcher)
        val clock = BroadcastFrameClock()
        val recomposer = Recomposer(coroutineContext + clock)
        val runner = launch(clock) { recomposer.runRecomposeAndApplyChanges() }
        val composition = Composition(NoNodes(), recomposer)
        var items: LazyPagingItems<T>? = null
        var renderedCount = -1
        val frame: suspend () -> Unit = {
            Snapshot.sendApplyNotifications()
            yield()
            clock.sendFrame(System.Environment.TickCount64 * 1_000_000L)
            delay(1)
        }
        try {
            composition.setContent {
                val current = data.collectAsLazyPagingItems()
                items = current
                renderedCount = current.itemCount
            }
            withTimeout(15_000L) {
                val current = checkNotNull(items)
                checkItems(current, frame)
                while (renderedCount != current.itemCount) frame()
                check(items === current)
            }
        } finally {
            composition.dispose()
            recomposer.cancel()
            runner.join()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun placeholdersAndKeys() {
        val data = MutableStateFlow(PagingData.from(listOf("one", "two"), placeholdersBefore = 1))
        display(data) { items, frame ->
            while (items.itemCount != 3) frame()
            check(items.peek(0) == null && items[1] == "one")
            check(items.itemSnapshotList.items == listOf("one", "two"))
            val key = items.itemKey { "key-$it" }
            check(key(0) == key(0) && key(1) == "key-one")
            check(items.itemContentType { it.length }(2) == 3)
            check(items.itemContentType()(0) == null)
            data.value = PagingData.empty()
            while (items.itemCount != 0) frame()
        }
    }

    @Test
    fun roomInvalidationAndRefresh() {
        val db = Room.inMemoryDatabaseBuilder<FeaturesDatabase>(FeaturesDatabaseConstructor::initialize)
            .setDriver(BundledSQLiteDriver()).build()
        try {
            val dao = db.titles()
            val pager = Pager(PagingConfig(pageSize = 2, initialLoadSize = 2)) { dao.pageView() }
            display(pager.flow) { items, frame ->
                dao.addAll(List(6) { Title(title = "film$it", year = 2025, kind = Kind.FILM,
                    runtime = null, studio = null, poster = null) })
                while (items.itemCount != 6) frame()
                check(items.peek(0)?.title == "film0")
                check(items.peek(5) == null)
                while (items[5] == null) frame()
                check(items.peek(5)?.title == "film5")
                items.refresh()
                dao.clear()
                while (items.itemCount != 0) frame()
            }
        } finally {
            db.close()
        }
    }
}
