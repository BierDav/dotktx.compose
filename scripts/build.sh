#!/usr/bin/env bash
# Build every module in src/ in dependency order (scripts/modules.sh). Run from any working directory.
#   build.sh                       all present modules, stop at the first failure
#   build.sh --keep-going          build all, report the failing ones at the end (exit 1 if any failed)
#   build.sh --list                print the present modules in build order
#   build.sh Runtime Ui …          only these modules (their project references are built as needed)
# Other arguments starting with '-' are passed to dotnet build.
set -euo pipefail
REPO="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd -P)"
cd "$REPO"
source "$REPO/scripts/modules.sh"
KEEP_GOING=false
modules=()
args=()
for a in "$@"; do
  case "$a" in
    --keep-going) KEEP_GOING=true ;;
    --list) present_modules "$REPO"; exit 0 ;;
    -*) args+=("$a") ;;
    *) modules+=("$a") ;;
  esac
done
if [ ${#modules[@]} -eq 0 ]; then while IFS= read -r m; do modules+=("$m"); done < <(present_modules "$REPO"); fi
failed=()
for m in "${modules[@]}"; do
  project="$(module_project "$REPO/src/$m")"
  [ -n "$project" ] || { echo "No project in src/$m" >&2; exit 2; }
  echo "::group::build $m"
  if dotnet build "$project" --configuration Release "${args[@]+"${args[@]}"}"; then
    echo "::endgroup::"
  else
    echo "::endgroup::"
    echo "FAILED $m" >&2
    $KEEP_GOING || exit 1
    failed+=("$m")
  fi
done
if [ ${#failed[@]} -gt 0 ]; then echo "Failed modules: ${failed[*]}" >&2; exit 1; fi
