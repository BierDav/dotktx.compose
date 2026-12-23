#!/usr/bin/env python3
"""Adapt the disposable copies of Quay in artifacts/ (snapshot: core/data, quay: the TV app) to these projects."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
tv = root / 'artifacts/quay/client/app/tizen'
db = root / 'artifacts/snapshot/client/core/data/src'

def replace(file, before, after):
    text = file.read_text()
    if after in text: return
    assert text.count(before) == 1, (file, before)
    file.write_text(text.replace(before, after))

# One copy of the SQLite interfaces for both the TV driver and Room.
sqlite = tv / 'clrLib/Sqlite/Sqlite.ktproj'
s = sqlite.read_text()
if '<QuayMavenSources ' in s:
    sqlite.write_text(s[:s.index('  <ItemGroup>')] + '''  <ItemGroup>
    <KotlinCompile Remove="clrMain/androidx/**/*.kt" />
    <ProjectReference Include="../../../../../../../src/Sqlite/Sqlite.ktproj" />
    <ProjectReference Include="../../../../../../../src/SqliteAsync/SqliteAsync.ktproj" />
    <PackageReference Include="SQLitePCLRaw.bundle_e_sqlite3" Version="$(QuaySqliteVersion)" />
  </ItemGroup>
</Project>
''')
# A suspend override with a type parameter of its own can't drop a generic result (tmyt/dotkt#2678).
replace(db / 'nonWebMain/kotlin/quay/data/sync/QuayConnectionFactory.nonWeb.kt',
        """        action: suspend (writer: SQLiteConnectionLease, readers: List<SQLiteConnectionLease>) -> R,
    ) {
        write { action(it, emptyList()) }
    }""",
        """        action: suspend (writer: SQLiteConnectionLease, readers: List<SQLiteConnectionLease>) -> R,
    ) {
        withWriter(action)
    }

    private suspend fun withWriter(action: suspend (SQLiteConnectionLease, List<SQLiteConnectionLease>) -> Any?) {
        write { action(it, emptyList()) }
    }""")
