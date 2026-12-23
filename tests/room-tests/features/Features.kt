package features

import androidx.paging.PagingSource
import androidx.room3.*
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import kotlinx.coroutines.flow.Flow

enum class Kind { FILM, SERIES }

data class Runtime(val minutes: Int)

/** An embedded value, twice in one entity. */
data class Art(val url: String, val width: Int?)

@Entity(
    foreignKeys = [ForeignKey(entity = Studio::class, parentColumns = ["id"], childColumns = ["studioId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("studioId"), Index(value = ["title", "year"], unique = true)],
)
data class Title(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val year: Int?,
    val kind: Kind,
    val runtime: Runtime?,
    val rating: Double = 0.0,
    val score: Float = 0f,
    val watched: Boolean = false,
    val thumbnail: ByteArray? = null,
    @ColumnInfo(name = "studioId") val studio: String?,
    @Embedded(prefix = "poster_") val poster: Art?,
    @Embedded(prefix = "logo_") val logo: Art? = null,
    @Ignore val note: String = "",
) {
    constructor(
        id: Long, title: String, year: Int?, kind: Kind, runtime: Runtime?, rating: Double, score: Float, watched: Boolean,
        thumbnail: ByteArray?, studio: String?, poster: Art?, logo: Art?,
    ) : this(id, title, year, kind, runtime, rating, score, watched, thumbnail, studio, poster, logo, "")
}

@Entity data class Studio(@PrimaryKey val id: String, val name: String)

/** Text of its own, FTS4. */
@Fts4(contentEntity = Any::class) @Entity data class Note(@PrimaryKey @ColumnInfo(name = "rowid") val id: Int, val body: String)

@Entity data class Person(@PrimaryKey(autoGenerate = true) val id: Long, val name: String, val bio: String)

/** Searches [Person], whose changes triggers bring over. */
@Fts5(contentEntity = Person::class) @Entity data class PersonSearch(val name: String, val bio: String)

@DatabaseView("SELECT Title.id AS id, Title.title AS title, Studio.name AS studioName FROM Title LEFT JOIN Studio ON Studio.id = Title.studioId")
data class TitleView(val id: Long, val title: String, val studioName: String?)

data class StudioWithTitles(
    @Embedded val studio: Studio,
    @Relation(parentColumns = ["id"], entityColumns = ["studioId"]) val titles: List<Title>,
)

data class TitleWithStudio(
    @Embedded val title: Title,
    @Relation(parentColumns = ["studioId"], entityColumns = ["id"]) val studio: Studio?,
)

data class TitleName(val id: Long, val title: String)

class RuntimeConverter {
    @ColumnTypeConverter fun toRuntime(minutes: Int?): Runtime? = minutes?.let { Runtime(it) }

    @ColumnTypeConverter fun fromRuntime(runtime: Runtime?): Int? = runtime?.minutes
}

@Dao
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
interface TitleDao {
    @Insert suspend fun add(title: Title): Long
    @Insert suspend fun addAll(titles: List<Title>): List<Long>
    @Insert suspend fun addArray(vararg titles: Title): LongArray
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun addOrIgnore(titles: List<Title>): Array<Long>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun replace(title: Title): Long
    @Upsert suspend fun upsert(titles: List<Title>): List<Long>
    @Update suspend fun update(title: Title): Int
    @Update(entity = Title::class) suspend fun rename(name: TitleName): Int
    @Delete suspend fun remove(titles: List<Title>): Int
    @Insert suspend fun addStudio(vararg studios: Studio)
    @Query("DELETE FROM Studio WHERE id = :id") suspend fun removeStudio(id: String): Int

    @Query("SELECT * FROM Title WHERE id = :id") suspend fun byId(id: Long): Title?
    @Query("SELECT * FROM Title WHERE id IN (:ids) AND kind = :kind ORDER BY id") suspend fun byIds(ids: List<Long>, kind: Kind): List<Title>
    @Query("SELECT count(*) FROM Title") suspend fun count(): Int
    @Query("SELECT max(year) FROM Title") suspend fun newest(): Int?
    @Query("SELECT avg(rating) FROM Title") suspend fun averageRating(): Double
    @Query("SELECT runtime FROM Title WHERE id = :id") suspend fun runtime(id: Long): Runtime?
    @Query("SELECT title FROM Title ORDER BY title") suspend fun names(): List<String>
    @Query("SELECT id, title FROM Title ORDER BY id") suspend fun titleNames(): List<TitleName>
    @Query("UPDATE Title SET watched = :watched WHERE id = :id") suspend fun setWatched(id: Long, watched: Boolean): Int

    @Query("SELECT * FROM Title WHERE id = :id") fun watch(id: Long): Flow<Title?>
    @Query("SELECT count(*) FROM Title") fun watchCount(): Flow<Int>
    @Transaction @Query("SELECT * FROM Studio ORDER BY id") fun watchStudios(): Flow<List<StudioWithTitles>>
    @Query("SELECT * FROM TitleView ORDER BY id") fun watchView(): Flow<List<TitleView>>

    @Transaction @Query("SELECT * FROM Title ORDER BY id") suspend fun withStudio(): List<TitleWithStudio>
    @Query("SELECT Studio.name AS studio, Title.title AS name FROM Studio JOIN Title ON Title.studioId = Studio.id ORDER BY Title.id")
    suspend fun namesByStudio(): Map<@MapColumn("studio") String, List<@MapColumn("name") String>>
    @Query("SELECT Studio.name AS studio, count(Title.id) AS n FROM Studio LEFT JOIN Title ON Title.studioId = Studio.id GROUP BY Studio.id")
    suspend fun countByStudio(): Map<@MapColumn("studio") String, @MapColumn("n") Int>

    @Query("SELECT * FROM TitleView ORDER BY title") fun pageView(): PagingSource<Int, TitleView>
    @Query("SELECT * FROM Title WHERE kind = :kind ORDER BY id") fun page(kind: Kind): PagingSource<Int, Title>

    @Transaction suspend fun replaceAll(titles: List<Title>) {
        clear()
        addAll(titles)
    }
    @Query("DELETE FROM Title") suspend fun clear()
}

@Dao
interface SearchDao {
    @Insert suspend fun add(note: Note)
    @Query("SELECT rowid, body FROM Note WHERE Note MATCH :query") suspend fun notes(query: String): List<Note>
    @Insert suspend fun add(person: Person): Long
    @Update suspend fun update(person: Person)
    @Delete suspend fun remove(person: Person)
    @Query("SELECT Person.* FROM Person JOIN PersonSearch ON Person.id = PersonSearch.rowid WHERE PersonSearch MATCH :query ORDER BY Person.id")
    suspend fun people(query: String): List<Person>
    @Query("SELECT Person.* FROM Person JOIN PersonSearch ON Person.id = PersonSearch.rowid WHERE PersonSearch MATCH :query ORDER BY Person.id")
    fun watchPeople(query: String): Flow<List<Person>>
}

@Database(
    entities = [Title::class, Studio::class, Note::class, Person::class, PersonSearch::class],
    views = [TitleView::class],
    version = 1,
    exportSchema = false,
)
@ColumnTypeConverters(RuntimeConverter::class)
@ConstructedBy(FeaturesDatabaseConstructor::class)
abstract class FeaturesDatabase : RoomDatabase() {
    abstract fun titles(): TitleDao
    abstract fun search(): SearchDao
}

expect object FeaturesDatabaseConstructor : RoomDatabaseConstructor<FeaturesDatabase> {
    override fun initialize(): FeaturesDatabase
}
