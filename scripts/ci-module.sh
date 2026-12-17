#!/usr/bin/env bash
# CI helper: build one module (or run one smoke test) and record the result in artifacts/ci/results.tsv.
#   ci-module.sh build <Module>        build src/<Module>
#   ci-module.sh smoke <tests dir>     build and run tests/<dir> (diffed against expected.txt if present)
#   ci-module.sh remaining             build present modules that no earlier step built (modules added
#                                      to scripts/modules.sh without a workflow step, or not listed at all)
#   ci-module.sh summary               write the results table (to $GITHUB_STEP_SUMMARY when set)
# Exits non-zero when the build or test fails, after recording it.
set -uo pipefail
REPO="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd -P)"
cd "$REPO"
source "$REPO/scripts/modules.sh"
CI_DIR="$REPO/artifacts/ci"
RESULTS="$CI_DIR/results.tsv"
mkdir -p "$CI_DIR"

record() { # kind name status seconds log
  printf '%s\t%s\t%s\t%s\n' "$1" "$2" "$3" "$4" >>"$RESULTS"
  if [ "$3" != ok ] && [ -f "$5" ]; then
    { echo "### $1 $2: $3"; echo '```'; grep -E ': error |error [A-Z]+[0-9]+|^e: |Exception|FAILED' "$5" | sort -u | head -n 40; echo '```'; } >>"$CI_DIR/errors.md"
  fi
}

build_module() {
  local m="$1" log="$CI_DIR/build-$1.log" start=$SECONDS project
  project="$(module_project "$REPO/src/$m")"
  echo "Building $m ($project)"
  if dotnet build "$project" --configuration Release --nologo 2>&1 | tee "$log"; then
    record build "$m" ok $((SECONDS - start)) "$log"
  else
    record build "$m" failed $((SECONDS - start)) "$log"; return 1
  fi
}

run_smoke() {
  local t="$1" dir="$REPO/tests/$1" log="$CI_DIR/smoke-$1.log" start=$SECONDS project
  project="$(ls "$dir"/*.ktproj "$dir"/*.csproj 2>/dev/null | head -n 1)"
  [ -n "$project" ] || { echo "No project in tests/$t"; return 0; }
  if ! dotnet build "$project" --configuration Release --nologo 2>&1 | tee "$log"; then
    record smoke "$t" "build failed" $((SECONDS - start)) "$log"; return 1
  fi
  local actual="$CI_DIR/smoke-$t.actual.txt"
  if ! dotnet run --project "$project" --configuration Release --no-build --no-restore >"$actual" 2>&1; then
    cat "$actual" >>"$log"; tail -n 40 "$actual"
    record smoke "$t" "run failed" $((SECONDS - start)) "$log"; return 1
  fi
  cat "$actual"
  if [ -f "$dir/expected.txt" ] && ! diff -u "$dir/expected.txt" "$actual" | tee -a "$log"; then
    record smoke "$t" "output differs" $((SECONDS - start)) "$log"; return 1
  fi
  record smoke "$t" ok $((SECONDS - start)) "$log"
}

case "${1:-}" in
  build) build_module "$2" ;;
  smoke) run_smoke "$2" ;;
  remaining)
    listed=" ${MODULE_ORDER[*]} "; rc=0
    while IFS= read -r m; do
      [ -f "$RESULTS" ] && awk -F'\t' -v m="$m" '$1=="build" && $2==m {f=1} END {exit !f}' "$RESULTS" && continue
      case "$listed" in
        *" $m "*) echo "::warning::src/$m has no step in .github/workflows/compose-ui.yml; built here" ;;
        *) echo "::warning::src/$m is not listed in scripts/modules.sh MODULE_ORDER; built last" ;;
      esac
      build_module "$m" || rc=1
    done < <(present_modules "$REPO")
    exit $rc ;;
  summary)
    out="${GITHUB_STEP_SUMMARY:-/dev/stdout}"
    {
      echo "## clr/compose-ui modules"
      echo
      echo "| Kind | Module | Result | Seconds |"
      echo "|---|---|---|---|"
      if [ -f "$RESULTS" ]; then
        while IFS=$'\t' read -r kind name status secs; do
          icon="✅"; [ "$status" = ok ] || icon="❌"
          echo "| $kind | \`$name\` | $icon $status | $secs |"
        done <"$RESULTS"
      fi
      echo
      [ -f "$CI_DIR/errors.md" ] && cat "$CI_DIR/errors.md"
    } >>"$out" ;;
  *) echo "usage: $0 build <Module> | smoke <tests dir> | remaining | summary" >&2; exit 2 ;;
esac
