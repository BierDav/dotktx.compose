#!/usr/bin/env bash
# Usage: run-on-target.sh <dir with compose-smoke/ and compose-bench/> <label>
# Runs the prebuilt (framework-dependent, AnyCPU) smoke test and benchmark with the `dotnet` host
# on PATH. FORCE_RUNTIME=8.0 rewrites runtimeconfig.json to request that runtime instead of net10.0.
set -uo pipefail
dir="$1"; label="$2"
status=0
echo "## $label"
echo '```'
uname -m
dotnet --list-runtimes || true
if [ -n "${FORCE_RUNTIME:-}" ] && [ "${FORCE_RUNTIME}" != "10.0" ]; then
  for f in "$dir"/compose-*/*.runtimeconfig.json; do
    sed -i -E "s/\"version\": \"[0-9]+\.[0-9.]+\"/\"version\": \"${FORCE_RUNTIME}.0\"/" "$f"
    echo "rewrote $f:"; cat "$f"
  done
fi
now_ms() { echo $(( $(date +%s%N) / 1000000 )); }

# Smoke: cold start (first run) and warm start (second run, page cache warm).
for run in cold warm; do
  t0=$(now_ms)
  dotnet "$dir/compose-smoke/compose-smoke.dll" >/tmp/smoke.txt 2>&1; rc=$?
  t1=$(now_ms)
  echo "SMOKE $run rc=$rc wallMs=$((t1 - t0))"
done
if [ $rc -ne 0 ]; then
  tail -n 40 /tmp/smoke.txt; status=1
elif diff -u "$dir/compose-smoke.expected.txt" /tmp/smoke.txt; then
  echo "SMOKE PASS"
else
  echo "SMOKE FAIL (output differs)"; status=1
fi

# Bench, plus a second pass with tiered compilation off (fully optimized JIT up front).
for mode in default tc0; do
  if [ $mode = tc0 ]; then export DOTNET_TieredCompilation=0; fi
  t0=$(now_ms)
  dotnet "$dir/compose-bench/compose-bench.dll" >/tmp/bench.txt 2>&1; rc=$?
  t1=$(now_ms)
  unset DOTNET_TieredCompilation
  echo "BENCH mode=$mode rc=$rc wallMs=$((t1 - t0))"
  if [ $rc -ne 0 ]; then tail -n 40 /tmp/bench.txt; status=1; else grep '^BENCH' /tmp/bench.txt; fi
done
echo '```'
exit $status
