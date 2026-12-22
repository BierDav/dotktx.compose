# CLR notes: compose-ui-base (ui-util, ui-geometry, ui-unit, animation-core)

Sources: compose-multiplatform-core tag v1.13.0. Each `src/<Module>/commonMain` is the upstream
`commonMain` unchanged; `clrMain` holds the actuals.

| Module | Upstream | clrMain |
|---|---|---|
| `src/UiUtil` | `compose/ui/ui-util` | `InlineClassHelper.nonJvm.kt` (copied), `Trace.clr.kt` (no-op, as desktop/web/macos) |
| `src/UiGeometry` | `compose/ui/ui-geometry` | none (common only) |
| `src/UiUnit` | `compose/ui/ui-unit` | `nonAndroidMain` (`FontScaling` = `FontScalingLinear`, `DpInsets`) and `nonJvmMain` (`JvmDefaultWithCompatibility`), copied |
| `src/AnimationCore` | `compose/animation/animation-core` | `nonJvmMain` copied (atomicfu `AtomicReference`, `binarySearch`, `PlatformOptimizedCancellationException`, `JvmDefaultWithCompatibility`); `Expect.clr.kt`: `getCurrentThread()` = `System.Threading.Thread.CurrentThread` |

The Compose compiler plugin runs only for AnimationCore (the others declare no `@Composable` code).

## animation-core's ui / ui-graphics bridge (temporary)

Upstream animation-core depends on `compose:ui` (`MotionDurationScale`, `InfiniteAnimationPolicy`) and
`compose:ui-graphics` (Bezier math for `CubicBezierEasing`, `Path`/`PathIterator`/`IntervalTree` for
`PathEasing`). Neither builds on CLR yet (ui-graphics needs Skiko, ui needs most of the branch), so
`AnimationCore.ktproj` defaults to `AnimationCoreUiBridge=true`:

- compiles `uiBridge/` as common sources (`DotKtCommon`: commonMain code cannot see CLR-only declarations): copies of ui's `MotionDurationScale.kt`, `platform/InfiniteAnimationPolicy.kt` and
  ui-graphics' `Bezier.kt`, `PathSegment.kt`, `InlineClassHelper.kt` (`requirePrecondition`), with `public` top-level declarations turned `internal`, so the
  assembly exposes no duplicate public ui types; plus a no-op `androidx.compose.ui.internal.JvmDefaultWithCompatibility`;
- leaves out `PathEasing.kt` (public API `PathEasing` is missing in bridge mode).

Consequence: a caller's `MotionDurationScale` / `InfiniteAnimationPolicy` from the real ui assembly is a
different type, so animations ignore it in bridge mode (scale is always 1). **Next step:** once
`src/Ui` and `src/UiGraphics` build, flip the default to `false` (references them, drops `uiBridge/`,
restores `PathEasing.kt`), and delete `uiBridge/`.

## Smoke tests

- `tests/ui-base-smoke`: Dp/DpSize/Offset/Size/Rect/Density/Constraints/IntOffset math and the
  packFloats/lerp/fastRoundToInt helpers against the three separately built assemblies.
- `tests/ui-base-smoke/animation`: `Animatable` spring/tween/bouncy spring/decay, `Offset` and `Dp`
  `VectorConverter`s and `FastOutSlowInEasing` on a `MonotonicFrameClock` that advances 16 ms per frame.
  Its own project so the ui-base checks stay visible when animation-core breaks; the branch-wide
  `compose-ui.yml` loop only runs `tests/*-smoke`, so `compose-ui-base.yml` runs it.

## DotKt observations

- **Float/Double `toString()` drops `.0` (DotKt 0.9.37).** `3f.toString()` gives `"3"` where Kotlin on
  every other target gives `"3.0"`, so upstream `Offset(3f, 4f).toString()` prints `Offset(3, 4)` instead of
  `Offset(3.0, 4.0)` (`toStringAsFixed` ends in `Float.toString()`). Repro: `fun main() = println(3f)`.
  Likely the stdlib maps `Float.toString()` to CLR `Single.ToString()`; Kotlin semantics need a `.0` suffix
  for finite whole values. Only string output is affected; math is fine. `tests/ui-base-smoke` prints
  this as `KNOWN` instead of failing.
- Locally (macOS arm64, `nix shell nixpkgs#dotnet-sdk_10`, 2026-12-17 14:32), Annotation, RuntimeAnnotation,
  Collection, UiUtil, UiGeometry, UiUnit and `tests/ui-base-smoke` built and ran: all other checks passed
  (inline value classes `Offset`/`Size`/`Dp`/`Constraints` across assemblies, packFloats bit tricks, Density
  sp/dp conversions). CI on the shared branch was queued behind the other workstreams until the deadline.
- Overriding a generic method with a narrower return type twice (`AnimationSpec.vectorize`) gives a type that does not load:
  `generic-override-chain` in clr-notes-dotkt-bugs.md. Worked around in animation-core.
