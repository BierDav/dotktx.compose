import kotlinx.coroutines.flow.first
import quay.data.db.QuayDatabase
import quay.data.repository.OfflineFirstLibraryRepository

internal const val DATABASE = "SQLDelight"

/** Home read the whole library. */
internal suspend fun home(database: QuayDatabase): Int = OfflineFirstLibraryRepository(database).watchLibrary().first().size
