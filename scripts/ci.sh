#!/usr/bin/env bash
# CI driver; also works locally.
#   ci.sh build            build every module and test in one parallel graph (JOBS, default 4)
#   ci.sh smoke            run every built tests/**/*-smoke or render/paragraph program in parallel, diff expected.txt
#   ci.sh types            load every type and JIT every method of the built modules (scripts/load-types.cs)
#   ci.sh il               search the built code for what DotKt is known to compile wrongly without an error
#                          (scripts/find-dotkt-bugs.py), and run ILVerify on every module and test (scripts/check-il.py);
#                          fails on a finding that is not in scripts/{bugs,il}-baseline.txt, whose lines were reviewed
#   ci.sh summary          results table and error digest, to $GITHUB_STEP_SUMMARY when set
# build and smoke exit 1 if anything failed. Modules in scripts/not-built.txt are left out.
set -uo pipefail
REPO="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd -P)"
cd "$REPO"
CI="$REPO/artifacts/ci"; mkdir -p "$CI"
name_of() { basename "$1" .ktproj; }

case "${1:-}" in
build)
  dotnet build scripts/modules.proj -c Release --nologo -nodeReuse:false -m:"${JOBS:-4}" -p:Tests=true 2>&1 | tee "$CI/build.log"
  : >"$CI/build.tsv"; rc=0
  for p in src/*/*.ktproj $(find tests -name '*.ktproj' -not -path '*/package-smoke/*'); do
    n="$(name_of "$p")"
    if grep -qxF "$n" scripts/not-built.txt; then rm -rf "artifacts/bin/$n" "artifacts/obj/$n"; continue; fi
    # The SDK prints "  <project> -> <dll>" only when that project built.
    if grep -qE "^ *$n -> .*/net10.0/" "$CI/build.log"; then s=ok
    elif grep -E ': error' "$CI/build.log" | grep -qF "$p"; then s=failed
    else s=blocked; fi
    [ $s = ok ] || rc=1
    # What the cache still has of it must not be packed or tested.
    [ $s = ok ] || rm -rf "artifacts/bin/$n/Release"
    printf '%s\t%s\t%s\n' "${p%%/*}" "$n" "$s" >>"$CI/build.tsv"
  done
  grep -E ': error' "$CI/build.log" | sed -E "s#$REPO/##g" | sort -u >"$CI/errors.txt"
  exit $rc ;;
types)
  dotnet run scripts/load-types.cs -- artifacts/bin >"$CI/types.txt"; rc=$?
  cut -c1-400 "$CI/types.txt" | head -300; exit $rc ;;
il)
  python3 scripts/find-dotkt-bugs.py $(for d in artifacts/obj/*/; do n="$(basename "$d")"; [ -d "src/$n" ] && find "$d" -name '*.bir.*' -print -quit | grep -q . && echo "$d"; done) >"$CI/dotkt-bugs.txt" 2>&1; bugs=$?
  grep -E '^BAD ' "$CI/dotkt-bugs.txt" | sed -E "s#$REPO/##; s/:[0-9]+ / /" | sort -u >"$CI/bugs.txt"
  { comm -23 "$CI/bugs.txt" <(grep '^BAD ' scripts/bugs-baseline.txt | sort -u); grep '^NOT ' "$CI/dotkt-bugs.txt"; } >"$CI/bugs-new.txt"
  echo "New places that DotKt compiles wrongly:"; cat "$CI/bugs-new.txt"
  echo "In the baseline, but gone:"; comm -13 "$CI/bugs.txt" <(grep '^BAD ' scripts/bugs-baseline.txt | sort -u)
  grep -vE '^(BAD|look) ' "$CI/dotkt-bugs.txt"
  python3 scripts/check-il.py artifacts/bin/*/Release/net10.0 >"$CI/il-raw.txt" 2>&1; rc=$?
  # One line per finding, without the numbers and hashes DotKt puts into generated names.
  norm() { sed -E 's/[0-9a-f]{40,}/#/g; s/([$])[0-9]+/\1#/g; s/(Closure|Sam|Ref|lambda|obj|inlmat)[0-9]+/\1#/g; s/ +\([0-9]+ places\)//; s/ +/ /g; s/ $//'; }
  grep -vE '^[0-9]+ assemblies' "$CI/il-raw.txt" | awk '/^NOT CHECKED/ {print; next} /^[A-Z]/ {a=$0; next} {sub(/^ +/, ""); print a " | " $0}' | norm | sort -u >"$CI/il.txt"
  grep -v '^#' scripts/il-baseline.txt | grep . | norm | sort -u >"$CI/il-known.txt"
  echo "New findings of ILVerify:"; comm -23 "$CI/il.txt" "$CI/il-known.txt" | tee "$CI/il-new.txt"
  echo "In the baseline, but gone:"; comm -13 "$CI/il.txt" "$CI/il-known.txt"
  tail -1 "$CI/il-raw.txt"
  [ $rc -le 1 ] && [ ! -s "$CI/il-new.txt" ] && [ $bugs -le 1 ] && [ ! -s "$CI/bugs-new.txt" ] ;;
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
    [ "$s" = ok ] || rc=1
  done <"$CI/smoke.tsv"
  exit $rc ;;
summary)
  { echo "## Modules"; echo; echo "| Project | Build |"; echo "|---|---|"
    [ -f "$CI/build.tsv" ] && awk -F'\t' '{print "| " $1 "/" $2 " | " ($3=="ok"?"✅":"❌ " $3) " |"}' "$CI/build.tsv"
    echo; echo "## Tests"; echo; echo "| Test | Result |"; echo "|---|---|"
    [ -f "$CI/smoke.tsv" ] && awk -F'\t' '{print "| " $1 " | " ($2=="ok"?"✅":"❌ " $2) " |"}' "$CI/smoke.tsv"
    echo; echo "## Places that DotKt compiles wrongly without an error (docs/clr-notes-dotkt-bugs.md)"; echo; echo "| Module | Rule | Places | Kind |"; echo "|---|---|--:|---|"
    sed -nE 's#^(BAD|look) [^ ]*/src/([^/]+)/[^ ]*:[0-9]+ (([a-z-]+).*)#\2 \1 \4#p' "$CI/dotkt-bugs.txt" 2>/dev/null | sort | uniq -c | awk '{print "| " $2 " | " $4 " | " $1 " | " ($3=="BAD"?"wrong":"suspicious") " |"}'
    echo; tail -2 "$CI/dotkt-bugs.txt" 2>/dev/null; echo; echo "New:"; echo '```'; cat "$CI/bugs-new.txt" 2>/dev/null; echo '```'
    echo; echo "## Types that don't load, methods that don't compile (at run time)"; echo; grep -E '^\|' "$CI/types.txt" 2>/dev/null
    echo; echo "## IL findings that are not in the baseline"; echo '```'; head -40 "$CI/il-new.txt" 2>/dev/null | cut -c1-400; echo '```'
    echo; echo "## Errors (first 60)"; echo '```'; head -60 "$CI/errors.txt" 2>/dev/null | cut -c1-400; echo '```'
  } >>"${GITHUB_STEP_SUMMARY:-/dev/stdout}" ;;
*) sed -n 2,10p "$0"; exit 2 ;;
esac
