#!/usr/bin/env bash
# dotnet build that, on failure, reports compiler errors as one GitHub annotation and in the step summary
# (readable through GraphQL when the REST log endpoints are rate-limited).
set -uo pipefail
log="$(mktemp)"
dotnet build "$@" -c Release --nologo 2>&1 | tee "$log"
rc=${PIPESTATUS[0]}
if [ "$rc" -ne 0 ]; then
  errs="$(grep -E '(: error |^e: |error [A-Z]+[0-9]+)' "$log" | sed -E 's#/home/runner/work/[^/]+/[^/]+/##g' | sort -u | head -60)"
  [ -z "$errs" ] && errs="$(tail -n 40 "$log")"
  { echo '### dotnet build failed:' "$*"; echo '```'; echo "$errs"; echo '```'; } >> "${GITHUB_STEP_SUMMARY:-/dev/null}"
  echo "::error title=build $1::$(printf '%s' "$errs" | cut -c1-400 | sed ':a;N;$!ba;s/%/%25/g;s/\n/%0A/g')"
fi
exit "$rc"
