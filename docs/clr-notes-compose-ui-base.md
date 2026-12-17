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

- compiles `uiBridge/`: copies of ui's `MotionDurationScale.kt`, `platform/InfiniteAnimationPolicy.kt` and
  ui-graphics' `Bezier.kt`, `PathSegment.kt`, with `public` top-level declarations turned `internal`, so the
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
