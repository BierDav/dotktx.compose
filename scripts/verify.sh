#!/usr/bin/env bash
# Build the libraries and the single-assembly Compose smoke test, then run it.
# Pass --build-only to stop after building.
set -euo pipefail
REPO="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd -P)"
cd "$REPO"
BUILD_ONLY=false
args=()
for a in "$@"; do [ "$a" = "--build-only" ] && BUILD_ONLY=true || args+=("$a"); done
bash "$REPO/scripts/build.sh" Annotation RuntimeAnnotation Collection Runtime "${args[@]+"${args[@]}"}"
mkdir -p "$REPO/artifacts/verification"
project="$REPO/tests/compose-smoke/compose-smoke.ktproj"
log="$REPO/artifacts/verification/compose-smoke.build.log"
if ! dotnet build "$project" --configuration Release --nologo "${args[@]}" >"$log" 2>&1; then
  cat "$log"; exit 1
fi
echo "BUILT compose-smoke"
$BUILD_ONLY && exit 0
actual="$REPO/artifacts/verification/compose-smoke.actual.txt"
dotnet run --project "$project" --configuration Release --no-build --no-restore >"$actual" 2>&1 || { tail -n 20 "$actual"; exit 1; }
if [ -f "$REPO/tests/compose-smoke/expected.txt" ]; then diff -u "$REPO/tests/compose-smoke/expected.txt" "$actual"; fi
cat "$actual"
echo "PASS compose-smoke"
