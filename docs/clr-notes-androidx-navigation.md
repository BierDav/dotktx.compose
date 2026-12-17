# CLR notes: androidx-navigation workstream

Sources: compose-multiplatform-core tag **v1.13.0** (sha 6bc0ecd7). Upstream versions in that tag's
`libraryversions.toml`: NAVIGATIONEVENT 1.1.1, LIFECYCLE 2.11.0, NAVIGATION3 **1.2.0-alpha04** (JetBrains publishes
`org.jetbrains.androidx.navigation3:*:1.2.0` from a later commit; the API Quay uses is the same, diff not checked).

| Module (`src/…`) | Assembly | Upstream source sets used | State |
|---|---|---|---|
| NavigationEvent | DotKtX.AndroidX.NavigationEvent | commonMain + nativeMain's `SynchronizedObject` (atomicfu) as clrMain | built + smoke-tested in CI |
| NavigationEventCompose | DotKtX.AndroidX.NavigationEvent.Compose | commonMain + nonAndroidMain (`HostDefaultKey`) as clrMain | built + smoke-tested in CI |
| Navigation3Runtime | DotKtX.AndroidX.Navigation3.Runtime | commonMain + nonAndroidMain (deeplink `Uri`) as clrMain | sources only, blocked on deps |
| Navigation3Ui | DotKtX.AndroidX.Navigation3.Ui | commonMain + desktopMain (`defaultTransitionSpec`) as clrMain | sources only, blocked on deps |
| LifecycleViewModelNavigation3 | DotKtX.AndroidX.Lifecycle.ViewModel.Navigation3 | commonMain | sources only, blocked on deps |

All commonMain sources are unchanged from upstream. Verified: CI run https://github.com/BierDav/dotktx.compose/actions/runs/50061540459
(builds both navigationevent modules, runs tests/navigation-smoke and diffs it against expected.txt; the three navigation3
modules still fail there, as expected).

## Back key from a host (Tizen remote)

A host feeds Back by subclassing `NavigationEventInput` and calling the protected `dispatchOnBackCompleted()`
(Quay's `TvBackInput` in `client/ui/shared/.../tv/TvRemoteScope.kt`), or by using the public
`DirectNavigationEventInput.backCompleted()`. On CLR there is no platform default owner: the host must provide a root
`NavigationEventDispatcherOwner` through `LocalNavigationEventDispatcherOwner` (it is a `compositionLocalWithHostDefaultOf`
with `NavigationEventDispatcherOwnerHostDefaultKey`) before Quay's `rememberNavigationEventDispatcherOwner()` runs.
`tests/navigation-smoke` does exactly that, with `TvBackInput` copied unchanged from Quay.

## Dependencies still missing on clr/compose-ui (navigation3 / lifecycle-viewmodel-navigation3)

The ktprojs reference each sibling project only if it exists (`Condition="Exists(...)"`), with guessed names:
`RuntimeSaveable`, `Ui`, `UiUtil`, `Animation`, `AnimationCore`, `Foundation`, `FoundationLayout`, `LifecycleCommon`,
`LifecycleRuntime`, `LifecycleRuntimeCompose`, `LifecycleViewModel`, `LifecycleViewModelCompose`,
`LifecycleViewModelSavedState`, `SavedState`, `SavedStateCompose`. Rename the references once those workstreams land.

- navigation3-runtime: compose runtime-saveable (`SaveableStateHolder`), savedstate + savedstate-compose
  (`SavedStateConfiguration`, `SnapshotStateListSerializer`, `LocalSavedStateRegistryOwner`), lifecycle-runtime-compose,
  lifecycle-viewmodel-compose, **kotlinx-serialization-core plus the serialization compiler plugin**
  (`NavBackStack` is `@Serializable(with = NavBackStackSerializer::class)`).
- navigation3-ui: everything above plus ui, ui-util, animation, animation-core, foundation-layout (`Box`, `Dialog`).
  Quay itself only uses navigation3-runtime (NavBackStack, NavKey, NavEntry, entryProvider, rememberNavBackStack,
  rememberDecoratedNavEntries, rememberSaveableStateHolderNavEntryDecorator), so navigation3-ui is lower priority.
- lifecycle-viewmodel-navigation3: navigation3-runtime + lifecycle-viewmodel(-compose, -savedstate).

The CI job `androidx-navigation` tries these three with `continue-on-error` and reports a warning per module.

## DotKt limitations found

- **Boolean in a string template prints .NET's `True`/`False`** (DotKt SDK 0.9.37, CI run
  https://github.com/BierDav/dotktx.compose/actions/runs/50060328934). Kotlin prints `true`/`false`. Minimal repro:
  ```kotlin
  fun main() { val b = 1 > 0; println("b=$b") }   // DotKt: "b=True", Kotlin: "b=true"
  ```
  Likely the string-template lowering calls `System.Boolean.ToString()` instead of Kotlin's `Boolean.toString()`.
  Anything that serializes booleans with templates (logs, keys, URLs) differs from the other targets.
  `tests/navigation-smoke` formats booleans explicitly until this is fixed.
- navigationevent's commonMain uses `androidx.compose.runtime.Immutable`, so the non-compose module needs
  `RuntimeAnnotation` (upstream: `compose.runtime:runtime-annotation`).
