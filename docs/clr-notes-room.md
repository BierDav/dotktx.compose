# Room 3, SQLite and Paging on .NET

Modules: `Sqlite`, `SqliteAsync`, `SqliteBundled` (androidx.sqlite 2.7.1), `Room3Common`, `Room3Runtime`, `Room3Paging`
(androidx.room3 3.0.3), `PagingCommon`, `PagingCompose`, `PagingTesting` (androidx.paging 3.5.3). `commonMain/` is upstream's
published source; every change to it has a comment that starts with `DotKt:`. `clrMain/` has upstream's shared platform files
(`*.jvmNativeWeb.kt`, `*.nonWeb.kt`, `*.nonJvm.kt`, `*.web.kt`), unchanged, and ours (`*.clr.kt`).

## What is different on .NET

- The builder can't find the generated database by itself, because .NET has no associated objects:
  `Room.databaseBuilder<MyDatabase>(path, factory = MyDatabaseConstructor::initialize)`.
- The `expect object` of the constructor must declare `override fun initialize(): MyDatabase`, as Android's documentation shows it.
- `BundledSQLiteDriver` uses SQLitePCLRaw.
- Room's code generator doesn't know .NET. Its output for Kotlin/Native and for wasmJs is the same and has no reflection; compile that.

## Room 3.0.3 itself, on every platform

- `@Fts4` and `@Fts5` without a content table fail in the code generator for Kotlin/Native and wasmJs (`Cannot find external content
  entity class`), only the JVM's works. Write `@Fts4(contentEntity = Any::class)`.
- A `@Relation` whose key column has `COLLATE NOCASE` misses children that differ in case, and a query with `@Relation` and
  `ORDER BY RANDOM() LIMIT n` fails with `Relationship item … was expected to be NON-NULL`. Run on the JVM with the same three errors.
- `@DaoReturnTypeConverters` on a function doesn't win over the DAO's; a query that is cancelled while its connection opens leaves that
  connection open until the process ends. Both are fixed in androidx-main.
- `kotlin.uuid.Uuid` columns, `setOpenFailureHandler` and `allowDataLossOnRecovery` came later.

## Tests

`tests/room-tests`: Room's own common tests (`upstream/`, from androidx-main, without what is newer than 3.0.3) and `features/`, a database
with the rest that apps use: FTS4 and FTS5, a view, embedded values with prefixes, foreign keys, converters, a `PagingSource`, transactions.
`tests/support` has kotlin.test, coroutines-test, room3-testing and a small Kruth for them. Room's generator runs first:
`cd tests/room-tests && ./gradlew kspKotlinLinuxX64`.

`tests/paging-tests` has paging's own tests. As native programs, both suites also run on x64 and, under QEMU, on ARM with soft-float.

`tests/quay-data` and `tests/quay-bench` are for Quay, whose database this port was made for: its data tests, also as native programs, and a
first sync with Room next to the one with SQLDelight (`.github/workflows/quay-bench.yml`). QEMU's times only compare programs with each other.

## DotKt bugs worked around (build 6)

The numbers are those of [the table of DotKt's bugs](https://github.com/BierDav/dotkt/blob/clr/retest-0.9.41/tests/retest/README.md), which has a small program for each.

| # | Code | Error | Instead |
|---|---|---|---|
| 17 | `flow.collect(::send)`, `send` a suspend member of the receiver | `SAM conversion has no projected CLR delegate target or operand` | `collect { send(it) }` |
| 79 | `Array(n) { suspendCall() }`, also `LongArray` | `Unconsumed lowering fact on BirCallStatic` | `List(n) { }.toTypedArray()` |
| 84 | An inline flow operator (`map`, `mapNotNull`) on values with a `T?` in a generic class | `Source generic index 3 does not belong to frame of arity 2` | `flow { source.collect { } }` |
| 80 | `class A<T> : AbstractList<T?>()` | `external base MethodImpl 'kotlin.collections.AbstractList`2.get' disagrees with its selected CLR name 'get_Item'` | a base class `B<E> : AbstractList<E>()` and `A<T> : B<T?>` |
| — | `e.printStackTrace()`, `e` of an exception class of another library | `frontend declaration identity … selects 'kotlin.Throwable …' outside the selected owner` | `(e as Throwable).printStackTrace()` |
| — | `RoomDatabase.internalPerform`, a suspend inline function with a `crossinline` suspend lambda | `ilemit: unresolved CIR type generic parameter at index 3` | not inline |
| 56 | A generic suspend override that builds a `List<R>` | `Unconsumed executable lowering node` | not virtual (`PageEvent.map`) |
| 81 | `object : SQLiteDriver by driver`, with `@get:JvmName` on a property of the interface | `@ClrName on 'dotkt$obj…' cannot be applied independently` | no `@JvmName` in the interface |
| 86 | An anonymous object with a superclass constructor argument in a generic class (`LazyPagingItems`) | `unscoped CIR type 'dotkt$obj…' names no TypeDef` | a named inner class |
| 85 | `Outer.Inner::class.qualifiedName` | gives `Outer+Inner` | `replace('+', '.')` |
| 82 | `ArrayList<ArrayList<Event<T>>>` in a generic class (a test) | `Alias 'kotlin.collections.ArrayList' application has 1 physical arguments` | `MutableList<MutableList<…>>` |
| 83 | `register(::invalidate)`, then `unregister(::invalidate)` (`PageFetcher`) | silent: the two are not equal, so nothing is unregistered | one reference, kept in a `val` |
| 87 | `it is Int && it < 14` on a list of numbers and texts (a test) | silent: always false | `(it as Int) < 14` |
