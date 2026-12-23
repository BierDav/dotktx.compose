#!/usr/bin/env bash
# The same assemblies as the managed job, with Quay's NativeAOT compiler, AotRoots and SQLite.
set -euo pipefail
cd "$(dirname "$0")/.."
tv="$PWD/artifacts/quay/client/app/tizen"
host="$tv/artifacts/tizen-host"
rid="$1"
options=(-r linux-x64)
if [[ "$rid" == linux-armel ]]; then
  mkdir -p artifacts/pack
  gh release download ci-nativeaot-armel -R BierDav/dotktx.compose.tizen -p nativeaot-linux-armel-11.0.1.tar.gz -O - | tar -xz -C artifacts/pack
  options=(-r linux-arm -p:Armel=true -p:ArmelPackDir="$PWD/artifacts/pack" -p:SysRoot="$PWD/artifacts/sysroot")
  chmod +x artifacts/qemu-arm
  "$host/tools/tizen9-armel/fetch.sh" /tmp/tizen9
  python3 "$host/eng/tizen-rootfs.py" 9.0 /tmp/tizen9 libopenssl3 # The TV app brings its own.
fi
status=0
for suite in ${2:-room-tests paging-tests}; do
  d="$PWD/artifacts/bin/$suite/Release/net10.0"
  out="$PWD/artifacts/native/$suite"
  names=("$suite")
  pattern="$d/DotKtX.AndroidX.*.dll"
  # Only what the TV app names (Quay's eng/AotRoots.targets), so that these tests find what else Room needs there.
  if [[ "$suite" == quay-data ]]; then pattern="$d/{Quay.*,DotKtX.Serialization.*}.dll"; fi
  for dll in $(eval echo "$pattern"); do
    names+=("$(basename "$dll" .dll)")
  done
  dotnet run --project "$tv/artifacts/aot-roots/samples/kotlin-hello/AotRoots" -- "$d" "$d/roots.rd.xml" "${names[@]}" | tail -3
  dotnet publish tests/room-aot -c Release -o "$out" "${options[@]}" -p:KotlinDir="$d" \
      -p:BaseIntermediateOutputPath="$PWD/artifacts/obj/room-aot/$suite/" > "artifacts/$suite.log" 2>&1 || {
    grep -v 'warning IL' "artifacts/$suite.log" | tail -60
    exit 1
  }
  if [[ -d "$d/schemas" ]]; then cp -R "$d/schemas" "$out/"; fi
  if compgen -G "$d/*.zip" > /dev/null; then cp "$d"/*.zip "$out/"; fi
  ls -l "$out"
  if [[ "$rid" == linux-armel ]]; then
    bash "$host/eng/check-armel.sh" "$out/room-aot" 2.30
    timeout 2400 artifacts/qemu-arm -L /tmp/tizen9 "$out/room-aot" --timeout 120 || status=1
    # QEMU's times are not a TV's; they only compare programs with each other.
    if [[ "$suite" == quay-data ]]; then timeout 1500 artifacts/qemu-arm -L /tmp/tizen9 "$out/room-aot" --bench 300 20000 || status=1; fi
  else
    timeout 600 "$out/room-aot" || status=1
    if [[ "$suite" == quay-data ]]; then timeout 300 "$out/room-aot" --bench 300 20000 || status=1; fi
  fi
done
exit $status
