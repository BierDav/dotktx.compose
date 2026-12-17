#!/usr/bin/env bash
# Module build order for src/<Module>, sourced by build.sh, pack.sh and CI.
#
# Every workstream on clr/compose-ui owns one src/<Module> directory with exactly one
# src/<Module>/<Module>.ktproj (or .csproj/.proj). Add your module to MODULE_ORDER after everything it
# references; modules that are listed but not present yet are skipped, and modules that are present
# but not listed are built last, in alphabetical order. After changing the list, run
# scripts/gen-workflow-steps.sh to regenerate the module steps of .github/workflows/compose-ui.yml (CI still
# builds a module without a step, in its catch-all "Remaining modules" step).
MODULE_ORDER=(
  # Compose runtime (compose-runtime-bump)
  Compiler Annotation RuntimeAnnotation Collection Runtime
  # lifecycle / savedstate / navigationevent: compose ui depends on them (androidx-lifecycle, androidx-navigation)
  LifecycleCommon LifecycleRuntime LifecycleViewModel SavedState LifecycleViewModelSavedState
  LifecycleRuntimeCompose SavedStateCompose
  # runtime-saveable needs savedstate-compose and lifecycle-runtime-compose; ui needs runtime-saveable
  RuntimeRetain RuntimeSaveable
  NavigationEvent NavigationEventCompose
  # Skia bindings (skiko-kotlin)
  Skiko
  # androidx.compose.ui (compose-ui*)
  UiUtil UiGeometry UiUnit AnimationCore UiGraphics UiText UiSkiko UiBackhandler Ui
  LifecycleViewModelCompose
  # foundation / material (compose-foundation*, compose-material3)
  GraphicsShapes FoundationLayout Animation Foundation MaterialRipple Material3Ripple MaterialIconsCore MaterialIconsExtended Material3
  Navigation3Runtime Navigation3Ui Material3AdaptiveWindowCore Material3AdaptiveCore Material3Adaptive Material3AdaptiveLayout
  Material3AdaptiveNavigation Material3AdaptiveNavigation3 Material3NavigationSuite
  ComponentsResources
)

# Built by CI's first step, which must pass; every other module is a continue-on-error step.
RUNTIME_MODULES="Compiler Annotation RuntimeAnnotation Collection Runtime"

# Prints the project file of a module directory, or nothing.
module_project() {
  local dir="$1" name
  name="$(basename "$dir")"
  for ext in ktproj csproj proj; do
    [ -f "$dir/$name.$ext" ] && { echo "$dir/$name.$ext"; return; }
  done
  ls "$dir"/*.ktproj "$dir"/*.csproj "$dir"/*.proj 2>/dev/null | head -n 1 || true
}

# Prints the present modules (names of src/ directories with a project) in build order.
present_modules() {
  local repo="$1" m listed=" ${MODULE_ORDER[*]} "
  for m in "${MODULE_ORDER[@]}"; do
    [ -d "$repo/src/$m" ] && [ -n "$(module_project "$repo/src/$m")" ] && echo "$m"
  done
  for dir in "$repo"/src/*/; do
    m="$(basename "$dir")"
    case "$listed" in *" $m "*) continue ;; esac
    [ -n "$(module_project "$repo/src/$m")" ] && echo "$m"
  done
  return 0
}
