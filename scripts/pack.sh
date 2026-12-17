#!/usr/bin/env bash
# Pack modules into artifacts/packages.
#   pack.sh                  rebuild and pack every present module (stop at the first failure)
#   pack.sh --no-build A B   pack already-built modules A and B without building (CI)
# Other arguments starting with '-' are passed to dotnet build.
set -euo pipefail
REPO="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd -P)"
cd "$REPO"
source "$REPO/scripts/modules.sh"
OUT="$REPO/artifacts/packages"
NO_BUILD=false
modules=()
args=()
for a in "$@"; do
  case "$a" in
    --no-build) NO_BUILD=true ;;
    -*) args+=("$a") ;;
    *) modules+=("$a") ;;
  esac
done
if [ ${#modules[@]} -eq 0 ]; then while IFS= read -r m; do modules+=("$m"); done < <(present_modules "$REPO"); fi
mkdir -p "$OUT"
if ! $NO_BUILD; then
  rm -f "$OUT"/DotKtX.*.nupkg
  # Rebuild so that no package carries a stale assembly.
  for m in "${modules[@]}"; do
    dotnet build "$(module_project "$REPO/src/$m")" --configuration Release -t:Rebuild -m:1 "${args[@]+"${args[@]}"}"
  done
fi
for m in "${modules[@]}"; do
  project="$(module_project "$REPO/src/$m")"
  if [ "$m" = Compiler ]; then
    # A NoTargets project: packing it builds nothing but fetches the plugin JAR.
    dotnet pack "$project" --configuration Release -o "$OUT"
  else
    dotnet pack "$project" --configuration Release --no-build --no-restore -m:1 -o "$OUT"
  fi
done
ls "$OUT"/DotKtX.*.nupkg
