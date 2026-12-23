import androidx.paging.PagingSource
import kotlinx.coroutines.flow.first
import quay.data.db.LocalDatabase

internal const val DATABASE = "Room"

/** The titles added last, and the first page of the library. */
internal suspend fun home(database: LocalDatabase): Int = database.watch { titles().newest(30) }.first().size +
    database.read {
        val page = titles().library().load(PagingSource.LoadParams.Refresh<Int>(null, 60, false))
        (page as PagingSource.LoadResult.Page<*, *>).data.size
    }
