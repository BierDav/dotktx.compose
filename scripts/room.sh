#!/usr/bin/env bash
# Build the ports with the version in global.json and the corresponding Compose packages.
set -euo pipefail
cd "$(dirname "$0")/.."
case "${1:-}" in
  fetch)
    scripts/use-dotkt.sh
    for name in Annotation Collection Compose.Runtime Compose.Runtime.Annotation; do
      gh release download trial-4b9d5b8e0 -R BierDav/dotktx.compose -D patched-feed \
        -p "DotKtX.AndroidX.$name.0.2.0-main.4b9d5b8e0.@compose@.nupkg" --clobber
    done ;;
  build)
    (cd tests/room-tests && ./gradlew kspKotlinLinuxX64)
    for suite in room-tests paging-tests; do
      dotnet build "tests/$suite/$suite.ktproj" -c Release -m:3
    done ;;
  quay)
    # Quay's database and its tests: core/data of $QUAY_DATA, and the PowerSync port of the TV app, both in artifacts/.
    python3 -I artifacts/quay/client/app/tizen/eng/fetch-ports.py
    cp artifacts/quay/client/app/tizen/artifacts/feed/DotKtX.{Io.Ktor,Kotlinx.Io}*.nupkg patched-feed/
    (cd tests/quay-data/ksp && ./gradlew kspKotlinLinuxX64)
    mkdir -p artifacts/snapshot/wasm-generated
    cp -R artifacts/quay-ksp/generated/ksp/linuxX64/linuxX64Main/kotlin/. artifacts/snapshot/wasm-generated/
    python3 -I scripts/prepare-quay-room.py
    python3 -I scripts/prepare-quay-data-tests.py
    dotnet build tests/quay-data/quay-data.ktproj -c Release -m:3
    timeout 600 dotnet artifacts/bin/quay-data/Release/net10.0/quay-data.dll ;;
  test)
    for suite in room-tests paging-tests; do
      timeout 600 dotnet "artifacts/bin/$suite/Release/net10.0/$suite.dll"
    done ;;
  pack)
    suffix="${2:?package suffix}"
    modules=(Sqlite SqliteAsync SqliteBundled Room3Common Room3Runtime Room3Paging PagingCommon PagingCompose PagingTesting)
    list=$(printf '%%3B%s' "${modules[@]}")
    dotnet restore scripts/modules.proj -p:Modules="${list#%3B}" -p:Configuration=Release -p:DotKtXVersionSuffix="$suffix"
    for name in "${modules[@]}"; do
      dotnet pack "src/$name/$name.ktproj" -c Release --no-build -p:DotKtXVersionSuffix="$suffix"
    done
    python3 -I - "$suffix" <<'PY'
from pathlib import Path
import sys, zipfile, xml.etree.ElementTree as ET
files = list(Path("artifacts/packages").glob(f"DotKtX.AndroidX.*-{sys.argv[1]}.nupkg"))
assert len(files) == 9, files
for path in files:
    with zipfile.ZipFile(path) as archive:
        manifest = ET.fromstring(archive.read(next(n for n in archive.namelist() if n.endswith(".nuspec"))))
        assert any(n.startswith("lib/net10.0/") and n.endswith(".dll") for n in archive.namelist()), path
        for dep in manifest.findall(".//{*}dependency"):
            if dep.attrib["id"].startswith(("DotKtX.AndroidX.Room3", "DotKtX.AndroidX.Paging", "DotKtX.AndroidX.Sqlite")):
                assert sys.argv[1] in dep.attrib["version"], (path, dep.attrib)
        print(path.name)
PY
    ;;
  *) echo "usage: $0 fetch|build|quay|test|pack <suffix>" >&2; exit 2 ;;
esac
