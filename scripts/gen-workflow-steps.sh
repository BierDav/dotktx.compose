#!/usr/bin/env bash
# Regenerate the per-module steps of .github/workflows/compose-ui.yml from scripts/modules.sh MODULE_ORDER.
set -euo pipefail
REPO="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd -P)"
source "$REPO/scripts/modules.sh"
WF="$REPO/.github/workflows/compose-ui.yml"
steps="$(mktemp)"
trap 'rm -f "$steps"' EXIT
for m in "${MODULE_ORDER[@]}"; do
  case " $RUNTIME_MODULES " in *" $m "*) continue ;; esac
  cat >>"$steps" <<STEP
      - name: "Module $m"
        if: \${{ !cancelled() && steps.runtime.outcome == 'success' && hashFiles('src/$m/*proj') != '' }}
        continue-on-error: true
        run: bash scripts/ci-module.sh build $m
STEP
done
awk -v steps="$steps" '
  /# BEGIN module steps/ { print; while ((getline line < steps) > 0) print line; skip = 1; next }
  /# END module steps/ { skip = 0 }
  !skip { print }
' "$WF" >"$WF.tmp" && mv "$WF.tmp" "$WF"
