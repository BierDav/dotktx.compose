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

## DotKt limitations found

(none confirmed yet; see the compose-foundation-layout workflow runs)
