# CLR notes: androidx-navigation workstream

Sources: compose-multiplatform-core tag **v1.13.0** (sha 6bc0ecd7). Upstream versions in that tag's
`libraryversions.toml`: NAVIGATIONEVENT 1.1.1, LIFECYCLE 2.11.0, NAVIGATION3 **1.2.0-alpha04** (JetBrains publishes
`org.jetbrains.androidx.navigation3:*:1.2.0` from a later commit; the API Quay uses is the same, diff not checked).

| Module (`src/…`) | Assembly | Upstream source sets used |
|---|---|---|
| NavigationEvent | DotKtX.AndroidX.NavigationEvent | commonMain + nativeMain's `SynchronizedObject` (atomicfu) as clrMain |
| NavigationEventCompose | DotKtX.AndroidX.NavigationEvent.Compose | commonMain + nonAndroidMain (`HostDefaultKey`) as clrMain |
| Navigation3Runtime | DotKtX.AndroidX.Navigation3.Runtime | commonMain + nonAndroidMain (deeplink `Uri`) as clrMain |
| Navigation3Ui | DotKtX.AndroidX.Navigation3.Ui | commonMain + desktopMain (`defaultTransitionSpec`) as clrMain |
| LifecycleViewModelNavigation3 | DotKtX.AndroidX.Lifecycle.ViewModel.Navigation3 | commonMain |

Which modules build is in the summary of each CI run. `tests/navigation-smoke` covers navigationevent and
`tests/host-smoke` Back in dialogs, `tests/navigation3-smoke` `NavDisplay` (push, Back, replace, saved state)
and `rememberNavBackStack` (saved and restored).

`Navigation3Ui`: `NavDisplay`'s `addNewOverlayScenes` is a function of its own (`suspend-inline-local`, see
clr-notes-dotkt-bugs.md).

## Back key from a host (Tizen remote)

A host feeds Back by subclassing `NavigationEventInput` and calling the protected `dispatchOnBackCompleted()`
(Quay's `TvBackInput` in `client/ui/shared/.../tv/TvRemoteScope.kt`), or by using the public
`DirectNavigationEventInput.backCompleted()`. On CLR there is no platform default owner: the host must provide a root
`NavigationEventDispatcherOwner` through `LocalNavigationEventDispatcherOwner` (it is a `compositionLocalWithHostDefaultOf`
with `NavigationEventDispatcherOwnerHostDefaultKey`) before Quay's `rememberNavigationEventDispatcherOwner()` runs.
`tests/navigation-smoke` does exactly that, with `TvBackInput` copied unchanged from Quay.
With `ClrComposeHost`, add the input to the dispatcher of the `PlatformContext` that the host gets, as `tests/host-smoke`
does: `platformContext.architectureComponentsOwner.navigationEventDispatcherOwner.navigationEventDispatcher.addInput(input)`.
Dialogs and popups listen there too, and the innermost one closes. A closed dialog keeps the focus, and gets the keys,
while it fades out (100 ms, as upstream).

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
