#!/usr/bin/env bash
# CI driver; also works locally.
#   ci.sh build            build every module and test in one parallel graph (JOBS, default 4), then list the code
#                          DotKt is known to miscompile silently (scripts/find-dotkt-bugs.py)
#   ci.sh smoke            run every built tests/**/*-smoke or render/paragraph program in parallel, diff expected.txt
#   ci.sh types            load every type and JIT every method of the built modules (scripts/load-types.cs)
#   ci.sh summary          results table and error digest, to $GITHUB_STEP_SUMMARY when set
# build and smoke exit 1 if anything failed that is not listed in scripts/known-failures.txt.
set -uo pipefail
REPO="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd -P)"
cd "$REPO"
CI="$REPO/artifacts/ci"; mkdir -p "$CI"
known() { grep -qxF "$1" scripts/known-failures.txt 2>/dev/null; }
name_of() { basename "$1" .ktproj; }

case "${1:-}" in
build)
  dotnet build scripts/modules.proj -c Release --nologo -nodeReuse:false -m:"${JOBS:-4}" -p:Tests=true 2>&1 | tee "$CI/build.log"
  : >"$CI/build.tsv"; rc=0
  for p in src/*/*.ktproj $(find tests -name '*.ktproj' -not -path '*/package-smoke/*'); do
    n="$(name_of "$p")"
    # The SDK prints "  <project> -> <dll>" only when that project built.
    if grep -qE "^ *$n -> .*/net10.0/" "$CI/build.log"; then s=ok
    elif grep -E ': error' "$CI/build.log" | grep -qF "$p"; then s=failed
    else s=blocked; fi
    [ $s = ok ] || known "$n" || rc=1
    printf '%s\t%s\t%s\n' "${p%%/*}" "$n" "$s" >>"$CI/build.tsv"
  done
  grep -E ': error' "$CI/build.log" | sed -E "s#$REPO/##g" | sort -u >"$CI/errors.txt"
  python3 scripts/find-dotkt-bugs.py >"$CI/dotkt-bugs.txt"
  exit $rc ;;
types)
  dotnet run scripts/load-types.cs -- artifacts/bin >"$CI/types.txt"; rc=$?
  cut -c1-400 "$CI/types.txt" | head -300; exit $rc ;;
smoke)
  : >"$CI/smoke.tsv"; rm -rf "$CI/smoke"; mkdir -p "$CI/smoke"
  one() {
    local p="$1" n dir dll s=ok
    n="$(basename "$p" .ktproj)"; dir="$(dirname "$p")"; dll="artifacts/bin/$n/Release/net10.0/$n.dll"
    [ -f "$dll" ] && [ -f "${dll%.dll}.runtimeconfig.json" ] || return 0
    [ -n "${LIBSKIKO:-}" ] && cp "$LIBSKIKO" "$(dirname "$dll")/"
    timeout "${SMOKE_TIMEOUT:-120}" dotnet "$dll" $(cat "$dir/args.txt" 2>/dev/null) >"$CI/smoke/$n.txt" 2>&1 || s="exit $?"
    if [ "$s" = ok ] && [ -f "$dir/expected.txt" ]; then diff -u "$dir/expected.txt" "$CI/smoke/$n.txt" >"$CI/smoke/$n.diff" && rm "$CI/smoke/$n.diff" || s="output differs"; fi
    printf '%s\t%s\n' "$n" "$s" >>"$CI/smoke.tsv"
  }
  export -f one; export CI
  find tests -name '*.ktproj' -not -path '*/package-smoke/*' | xargs -P "${JOBS:-4}" -I{} bash -c 'one {}'
  sort -o "$CI/smoke.tsv" "$CI/smoke.tsv"; rc=0
  while IFS=$'\t' read -r n s; do
    echo "::group::$n: $s"; cat "$CI/smoke/$n.diff" 2>/dev/null; tail -n 60 "$CI/smoke/$n.txt"; echo "::endgroup::"
    [ "$s" = ok ] || known "$n" || rc=1
  done <"$CI/smoke.tsv"
  exit $rc ;;
summary)
  { echo "## Modules"; echo; echo "| Project | Build |"; echo "|---|---|"
    [ -f "$CI/build.tsv" ] && awk -F'\t' '{print "| " $1 "/" $2 " | " ($3=="ok"?"✅":"❌ " $3) " |"}' "$CI/build.tsv"
    echo; echo "## Tests"; echo; echo "| Test | Result |"; echo "|---|---|"
    [ -f "$CI/smoke.tsv" ] && awk -F'\t' '{print "| " $1 " | " ($2=="ok"?"✅":"❌ " $2) " |"}' "$CI/smoke.tsv"
    echo; echo "## Code DotKt miscompiles silently (sites, docs/clr-notes-dotkt-bugs.md)"; echo; grep '^|' "$CI/dotkt-bugs.txt" 2>/dev/null
    echo; echo "## Types that don't load, methods that don't compile (at run time)"; echo; grep -E '^\|' "$CI/types.txt" 2>/dev/null
    echo; echo "## Errors (first 60)"; echo '```'; head -60 "$CI/errors.txt" 2>/dev/null | cut -c1-400; echo '```'
  } >>"${GITHUB_STEP_SUMMARY:-/dev/stdout}" ;;
*) sed -n 2,10p "$0"; exit 2 ;;
esac
