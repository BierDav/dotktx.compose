#!/usr/bin/env bash
# quay-bench.sh <Quay checkout> <room|sqldelight> <rid>: Quay's local database as a native program, a first sync and what the pages read.
# For linux-armel it needs artifacts/{qemu-arm,sysroot} (room-armel.sh). QEMU's times are not a TV's; they only compare the two.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
tv="$(cd "$1/client/app/tizen" && pwd)"; variant="$2"; rid="$3"
mkdir -p "$tv/tests/Bench"
cp -R "$root"/tests/quay-bench/{Bench.ktproj,Bench.kt,Aot} "$root/tests/quay-bench/$variant/Home.kt" "$tv/tests/Bench/"
cd "$tv"
eng/fetch-ports.py > ports.md
eng/fetch-ports.py --tizen-host
eng/generate-sources.sh data > generate.log 2>&1 || { tail -40 generate.log; exit 1; }
options=(-p:QuayModules=data -p:QuayOnlyAvailablePackages=true)
run=()
if [[ "$rid" == linux-armel ]]; then
  mkdir -p pack
  gh release download ci-nativeaot-armel -R BierDav/dotktx.compose.tizen -p nativeaot-linux-armel-11.0.1.tar.gz -O - | tar -xz -C pack
  options+=(-r linux-arm -p:Armel=true -p:ArmelPackDir="$PWD/pack" -p:SysRoot="$root/artifacts/sysroot")
  chmod +x "$root/artifacts/qemu-arm"
  artifacts/tizen-host/tools/tizen9-armel/fetch.sh /tmp/tizen9
  python3 artifacts/tizen-host/eng/tizen-rootfs.py 9.0 /tmp/tizen9 libopenssl3
  run=("$root/artifacts/qemu-arm" -L /tmp/tizen9)
else
  options+=(-r "$rid")
fi
dotnet publish tests/Bench/Aot -c Release -o bench "${options[@]}" > build.log 2>&1 || { grep -E 'error|undefined' build.log | sort -u | cut -c1-600 | head -30; exit 1; }
ls -l bench/BenchAot
for size in 300 20000; do
  for round in 1 2 3; do BENCH_SIZE=$size timeout 1200 ${run[@]+"${run[@]}"} bench/BenchAot; done
done
