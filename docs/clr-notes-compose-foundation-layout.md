# CLR notes: compose-foundation-layout (src/FoundationLayout, src/Animation)

Sources: compose-multiplatform-core v1.13.0, copied unchanged.

| Module | Upstream | Common sources | Platform sources |
|---|---|---|---|
| FoundationLayout (`DotKtX.AndroidX.Compose.Foundation.Layout`) | compose/foundation/foundation-layout | `commonMain` (30 files) | `nonJvmMain` (JvmDefaultWithCompatibility typealias), `skikoMain` (WindowInsets via `LocalPlatformWindowInsets`) |
| Animation (`DotKtX.AndroidX.Compose.Animation`) | compose/animation/animation | `commonMain` (30 files) | `nonJvmMain` (JvmDefaultWithCompatibility), `nonAndroidMain` (spline decay, default decay spec) |

No `clrMain` was needed so far: every `expect` in these modules already has a skiko/nonJvm/nonAndroid
actual that only uses common Kotlin and androidx.compose.ui APIs.

Dependencies (wildcard `ProjectReference`s, picked up as soon as a module lands on the branch):
Ui, UiUnit, UiGeometry, UiUtil, UiGraphics, UiText (Animation only), AnimationCore, Runtime, Collection,
Annotation. Animation references FoundationLayout (upstream: `api(foundation-layout)`), so
FoundationLayout builds first.

Smoke test: `tests/foundation-layout-smoke` lays out Column/Row/Box (padding, spacedBy, SpaceBetween,
weight, contentAlignment) and an initially visible AnimatedVisibility in a headless `ClrComposeHost`
scene and compares the placed bounds with the values the JVM implementation gives at density 1.

## Status at the 14:50 stop

- CI run 50060792482 (`compose-foundation-layout` workflow, head 9cdb39d) failed. Its error log was not
  read: the GitHub API was rate-limited for the rest of the time box. At that commit AnimationCore was
  not yet on the branch, and Ui itself does not build yet (it is blocked on src/Skiko and src/UiSkiko,
  see clr-notes-compose-ui.md). So a failure is expected even if these two modules have no errors of
  their own.
- Not verified: whether FoundationLayout and Animation compile on DotKt, and whether the smoke test's
  expected bounds hold. The bounds are worked out by hand from the upstream layout code.
- `kotlin.js.JsName` (imported by WindowInsets.kt and SharedTransitionScope.kt) is declared in DotKt's
  common stdlib (`libraries/stdlib/common/src/kotlin/JsAnnotationsH.kt`), so that import should resolve.

## Next steps

1. Re-run `compose-foundation-layout` (workflow_dispatch) once Ui builds. Read the job's "Error summary"
   step and add `clrMain` actuals or workarounds for any errors that come from these modules.
2. Then extend the smoke test: toggle AnimatedVisibility and step frames through `ClrComposeHost.frame()`.

## DotKt limitations found

None confirmed yet. These modules have not been compiled in CI yet.
