#!/usr/bin/env python3
"""Copies the tests of Quay's local database to artifacts/quay-data, with what the JVM has and .NET doesn't replaced."""
from pathlib import Path
import re, shutil

root = Path(__file__).resolve().parents[1]
source = root / "artifacts/snapshot/client/core/data/src/jvmTest"
target = root / "artifacts/quay-data"
shutil.rmtree(target, ignore_errors=True)
target.mkdir(parents=True)

FILES = ["TestStores", "FakeSyncServer", "db/LocalTablesTest", "db/ConvertersAndModelsTest", "sync/ClosedProfileQueriesTest",
         "sync/ConcurrentQueriesTest", "sync/CarryOverTest", "repository/OfflineFirstRepositoriesTest"]
# Tests that need more than the database: Koin's module, the DAOs' source files, a database of one's own.
DROP = ["quayDataModule isolates", "no query writes to them", "a database of one's own"]

def drop(text, start):
    """Without the test whose name begins like this, from its comment or @Test to its closing brace."""
    at = text.index("fun `" + start)
    begin = text.rindex("\n\n", 0, at)
    end = text.index("\n    }\n", at) + len("\n    }\n")
    return text[:begin] + "\n" + text[end:]

def replace(text, old, new):
    assert text.count(old) == 1, (old, text.count(old))
    return text.replace(old, new)

# Not among Quay's tests: the insert trigger copies nothing during a sync while the table is empty, whichever sync that is.
LATER_ROW = '''    @Test
    fun `a first row in a later sync reaches a table that was empty`() = withSyncedStore { server, store ->
        store.awaitTitles(12)
        assertEquals(emptyList(), store.progress())
        server.put(
            "progress", "slot", "profile_id" to TEST_PROFILE.value, "title_id" to "film-2", "position_seconds" to 60.0,
            "watched" to false, "updated_at" to "2026-12-20 12:00:00+00",
        )
        withTimeout(10.seconds) { store.session.database.watch { progress().ofProfile(TEST_PROFILE) }.first { it.size == 1 } }
        store.assertInStep()
        server.putTitle("film-later", "movie", 900, "Later")
        store.awaitTitles(13)
        store.assertInStep()
    }

'''

for name in FILES:
    text = (source / "kotlin/quay/data" / (name + ".kt")).read_text()
    for start in DROP:
        if "fun `" + start in text: text = drop(text, start)
    if name == "db/LocalTablesTest":
        text = replace(text, "    @Test\n    fun `they follow a sign-out", LATER_ROW + "    @Test\n    fun `they follow a sign-out")
    if name == "sync/CarryOverTest":
        text = replace(text, '''        ZipInputStream(checkNotNull(javaClass.getResourceAsStream("/quay-v0.1.337.zip"))).use { zip ->
            generateSequence { zip.nextEntry }.forEach { Files.copy(zip, dir.resolve(it.name)) }
        }
''', '''        System.IO.Compression.ZipFile.ExtractToDirectory(
            System.IO.Path.Combine(System.AppContext.BaseDirectory, "quay-v0.1.337.zip"), dir.toString())
''')
    if name == "FakeSyncServer":
        # For clr/Bench.kt, when the first answer that holds rows was ready.
        text = replace(text, "    private var writeCheckpoint = 0L\n",
                       "    private var writeCheckpoint = 0L\n    var answered: kotlin.time.TimeSource.Monotonic.ValueTimeMark? = null\n")
        text = replace(text, """            append('\\n')
        }
    }
""", """            append('\\n')
            if (answered == null) answered = kotlin.time.TimeSource.Monotonic.markNow()
        }
    }
""")
    # .NET has no @Synchronized.
    text = re.sub(r"@Synchronized\n(    (?:private )?fun [^\n]*\)) \{", r"\1 = synchronized(this) {", text)
    text = re.sub(r"@Synchronized\n(    private fun checkpoint[^\n]*: String) \{", r"\1 = synchronized(this) {", text)
    text = text.replace("        return buildString {", "        buildString {") if name == "FakeSyncServer" else text
    text = re.sub(r"^import (java\.io|java\.util\.zip|org\.koin|quay\.data\.di)\.[\w.]+\n", "", text, flags=re.M)
    text = text.replace("java.util.concurrent.atomic.AtomicInteger", "java.util.concurrent.AtomicInteger")
    text = re.sub(r"fun `[^`]*`", lambda m: m.group().replace(",", ""), text)  # Not allowed in names here.
    extra = "import java.util.concurrent.synchronized\n" if "synchronized(" in text else ""
    if "Dispatchers.IO" in text: extra += "import kotlinx.coroutines.IO\n"
    text = re.sub(r"^(package [^\n]*\n\n)", lambda m: m.group(1) + extra, text, count=1, flags=re.M)
    assert "@Synchronized" not in text, name
    out = target / (name.replace("/", "_") + ".kt")
    out.write_text(text)
shutil.copy(source / "resources/quay-v0.1.337.zip", target)
