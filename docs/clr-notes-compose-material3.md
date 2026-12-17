# CLR notes: compose-material3 workstream

Modules (all on `clr/compose-ui`, sources from compose-multiplatform-core **v1.13.0** unless noted):

| Directory | Upstream | Assembly | Source sets |
|---|---|---|---|
| `src/GraphicsShapes` | `graphics/graphics-shapes` (Material 3 depends on it) | `DotKtX.AndroidX.Graphics.Shapes` | commonMain + nonJvmMain |
| `src/MaterialRipple` | `compose/material/material-ripple` | `DotKtX.AndroidX.Compose.Material.Ripple` | commonMain + nonAndroidMain |
| `src/Material3Ripple` | `compose/material3/material3-ripple` (new dependency of material3 in 1.13) | `DotKtX.AndroidX.Compose.Material3.Ripple` | commonMain + nonAndroidMain |
| `src/MaterialIconsCore` | `material-icons-core` **1.7.3** sources JAR (icons left compose-multiplatform-core) | `DotKtX.AndroidX.Compose.Material.Icons.Core` | commonMain |
| `src/MaterialIconsExtended` | `material-icons-extended` **1.7.3**, only the 31 icons Quay imports (see its README) | `DotKtX.AndroidX.Compose.Material.Icons.Extended` | commonMain |
| `src/Material3` | `compose/material3/material3` | `DotKtX.AndroidX.Compose.Material3` | commonMain + skikoMain + nonJvmMain + clrMain |

## Changes from upstream

- No intermediate source sets in DotKt (flat `-Xcommon-sources` split): skikoMain/nonJvmMain/nonAndroidMain are
  compiled as platform sources, so an `expect` declared there cannot stay. Material 3's skikoMain
  `expect class PlatformDateFormat` is dropped and `clrMain/.../PlatformDateFormat.clr.kt` is a plain class.
- `skikoMain/.../internal/CalendarModel.skiko.kt` and `KotlinxDatetimeCalendarModel.kt` are removed: they need
  kotlinx-datetime. `clrMain/.../internal/CalendarModel.clr.kt` implements `CalendarModel` with plain
  proleptic-Gregorian arithmetic in UTC (Hinnant's days_from_civil), `today` from `System.DateTime.Now`.
- `PlatformDateFormat` uses .NET `CultureInfo`/`DateTimeFormatInfo` (day names, first day of week, short date
  pattern for the date input field, 24h detection) and translates the ICU pattern letters Material 3 uses
  (`E`, `L`, `a`) into .NET custom format specifiers. With `InvariantGlobalization` (common on small Linux
  images; check the Tizen host) every locale formats like the invariant culture (English).
- `CalendarLocale` = `androidx.compose.ui.text.intl.Locale` (same as the web/darwin actuals),
  `identityHashCode` = `RuntimeHelpers.GetHashCode`.
- Upstream `*-documentation.md` files inside the source trees are not copied.

## Unverified / risks

- Depends on Ui, UiText, Animation, AnimationCore, FoundationLayout, Foundation, RuntimeSaveable (other
  workstreams). The ktproj files reference them with wildcards so restore works before they land; Material 3
  cannot compile until they do.
- skikoMain imports `kotlin.js.JsName` (an optional-expectation annotation in common stdlib); unknown whether
  DotKt.Stdlib provides it.
- The date picker's localized formatting is approximate (no ICU skeletons on .NET; `YearAbbrMonthDay` is the
  long date pattern without the weekday and with an abbreviated month).

## CI status (run https://github.com/BierDav/dotktx.compose/actions/runs/50063630907, head 7514804)

- `GraphicsShapes` builds (it only needs Annotation + Collection).
- MaterialRipple, Material3Ripple, MaterialIconsCore, MaterialIconsExtended and Material3 did not reach their own
  sources: the dependency `src/AnimationCore` (compose-ui-base workstream) fails in kotc with
  `cannot infer type for type parameter 'E'` at `coroutineContext[InfiniteAnimationPolicy]`
  (InfiniteAnimationPolicy.kt:30) and `this[MotionDurationScale]` (SuspendAnimation.kt:311), i.e.
  `CoroutineContext.get(key: Key<E>)` with a companion-object key, which looks like a DotKt inference bug.
  Re-run this workflow (workflow_dispatch) once AnimationCore builds.
