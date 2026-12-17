# CLR notes: material3 adaptive, navigation suite, Compose resources

Workstream `compose-adaptive-resources` on `clr/compose-ui`. Upstreams:

| Directory | Upstream | Assembly | State |
|---|---|---|---|
| `src/ComponentsResources` | `org.jetbrains.compose.components:components-resources` 1.13.0 (JetBrains/compose-multiplatform `components/resources/library`, tag v1.13.0) | `DotKtX.JetBrains.Compose.Components.Resources` | no-UI stage: CI builds it and runs `tests/resources-smoke` |
| `src/Material3AdaptiveWindowCore` | `androidx.window:window-core` 1.5.0 (`window/window-core` in compose-multiplatform-core v1.13.0), needed by adaptive | `DotKtX.AndroidX.Window.Core` | CI builds it; should move to `src/WindowCore` if another workstream needs it |
| `src/Material3Adaptive` | `material3-adaptive:adaptive` 1.3.0 | `DotKtX.AndroidX.Compose.Material3.Adaptive` | sources + project; waits for ui, foundation |
| `src/Material3AdaptiveLayout` | `adaptive-layout` 1.3.0 | `...Material3.Adaptive.Layout` | sources + project; waits for animation, foundation(-layout), ui |
| `src/Material3AdaptiveNavigation` | `adaptive-navigation` 1.3.0 | `...Material3.Adaptive.Navigation` | sources + project; waits for the above |
| `src/Material3NavigationSuite` | `material3-adaptive-navigation-suite` 1.13.0 | `...Material3.Adaptive.NavigationSuite` | sources + project; waits for material3 |

The adaptive projects reference sibling modules by wildcard (`../Foundation/*.ktproj`, ...), as `src/Ui` does,
so they pick each module up when it lands. CI job `adaptive` tries them with `continue-on-error`.

## Resources on the CLR

`ClrResourceReader` (`clrMain/.../ResourceReader.clr.kt`) resolves a resource path such as
`composeResources/quay.ui.resources/values/strings.commonMain.cvr` in this order:

1. files under each root: `$COMPOSE_RESOURCES_DIR`, `AppContext.BaseDirectory`, and `<base>/../res`
   (a Tizen TPK has `bin/` with the assemblies and `res/` beside it; the reader finds `res/composeResources/...`);
2. a manifest resource whose logical name is the path, in any loaded assembly
   (`<EmbeddedResource Include="..." LogicalName="composeResources/..." />`).

`readPart` seeks for `.cvr` string records. `getUri` returns a `file://` URI, or `res://<path>` for embedded ones.
`getSystemResourceEnvironment()` uses `CultureInfo.CurrentUICulture` (language, script, region), light theme
and MDPI; a host overrides the composable environment through the composition locals.

### Two build stages

`ComponentsResources.ktproj` has `DotKtXResourcesWithUi` (default `false`):

- `false`: commonMain without `FontResources.kt`, `ImageResources.kt`, `ImageDecoders.kt`, `vector/*Parser.kt`
  (they need compose.ui graphics/text and skia), plus `noUiShims/`: `DrawableResource`/`FontResource` with
  `get*ResourceBytes` (generated `Res` code references these classes), and minimal stand-ins for
  `androidx.compose.ui.text.intl.Locale`, `androidx.compose.ui.unit.Density`, `androidx.compose.ui.platform.LocalDensity`,
  `androidx.compose.foundation.isSystemInDarkTheme`. Works: `getString`, `getPluralString`, `getStringArray`,
  `readResourceBytes`, qualifier selection (run in CI). `stringResource`/`pluralStringResource` compile against the
  shims but are not run yet (needs a composition test).
- `true`: full commonMain + `skikoMain` (painterResource, imageResource, vectorResource, `Font(...)`, SVG).
  TODO once ui/foundation/skiko build: add their project references there and drop the shims. Also missing for
  that stage: a CLR actual for `ByteArray.toXmlElement()` (upstream nativeMain uses Apple's NSXMLParser; write one
  on `System.Xml.XmlDocument` implementing the `vector/xmldom` interfaces). Quay needs it for
  `drawable/quay_mark.xml` (vector drawable) and `Font` for `font/google_sans.ttf`.

The shim types clash with the real ones if an app references both the no-UI resources assembly and
`DotKtX.AndroidX.Compose.Ui*`; that is why the UI stage must replace, not add to, the shims.

## Quay's generated `Res` code with DotKt

Quay: `client/core/ui/build.gradle.kts` applies the Compose resources plugin with
`compose.resources { publicResClass = true; packageOfResClass = "quay.ui.resources" }`; resources live in
`client/core/ui/src/commonMain/composeResources/{values/strings.xml, drawable/quay_mark.xml, font/google_sans.ttf}`;
`ui/shared` uses `quay.ui.resources.Res` and the generated accessors (`Res.string.nav_home`, ...), mostly through
`quayString(resource, args)` (expect in `core/ui/.../i18n/QuayLocalization.kt`; the CLR actual can be the
wasmJs one, `stringResource(resource, *args)`).

DotKt has no Gradle, so reuse Gradle's generator and feed its output to DotKt (plugin source:
`gradle-plugins/compose/src/main/kotlin/org/jetbrains/compose/resources/ComposeResourcesGeneration.kt`,
`RES_GEN_DIR = generated/compose/resourceGenerator`):

1. In Quay's `client/`: `./gradlew :core:ui:generateComposeResClass :core:ui:generateResourceAccessorsForCommonMain
   :core:ui:generateExpectResourceCollectorsForCommonMain :core:ui:generateActualResourceCollectorsForJvmMain
   :core:ui:prepareComposeResourcesTaskForCommonMain` (the last runs `convertXmlValueResourcesForCommonMain`, which
   turns `strings.xml` into `strings.commonMain.cvr` with base64 records, and `copyNonXmlValueResourcesForCommonMain`).
2. Kotlin output under `core/ui/build/generated/compose/resourceGenerator/kotlin/`:
   - `commonResClass/` — `object Res` (`readBytes`, `getUri`) → DotKt **common** sources (`DotKtCommon`);
   - `commonMainResourceAccessors/` — `Res.string.*`, `Res.drawable.*`, `Res.font.*` → common sources;
   - `commonMainResourceCollectors/` — `expect val Res.allStringResources` etc. → common sources;
   - `jvmMainResourceCollectors/` — the `actual` maps; JVM-specific only by name, plain Kotlin → compile as the
     CLR fragment (or regenerate for a `clr` source set; the CLR has no Kotlin target in Gradle).
3. Prepared files under `core/ui/build/generated/compose/resourceGenerator/preparedResources/commonMain/composeResources/`
   → ship as `composeResources/quay.ui.resources/...` next to the app (`<Content ... CopyToOutputDirectory>`,
   or the TPK's `res/`), or embed with `LogicalName="composeResources/quay.ui.resources/%(RecursiveDir)%(Filename)%(Extension)"`.
4. Check the generated sources into the DotKt app project (or a CI step runs step 1 and copies them) whenever
   `composeResources/` changes; the accessor file names are stable.

`tests/resources-smoke/Res.kt` is a hand-written file of the same shape (`StringResource(id, key, setOf(ResourceItem(...)))`
with byte offsets into `.cvr` files) and checks the whole chain: on-disk `.cvr` next to the assembly, a `values-de`
qualifier chosen from `CultureInfo.CurrentUICulture`, plurals (CLDR rules), string arrays, an embedded resource, and
`MissingResourceException`.

Schmäh (Quay's runtime translation SDK, `ProvideTranslations`) has no CLR variant; the CLR actual can be a
pass-through like wasmJs.

## DotKt observations / unverified

- Kotlin `ByteArray` vs CLR `byte[]`: not checked whether `Stream.Read(ByteArray, ...)` type-checks
  (Kotlin `Byte` is signed). The reader copies with `ReadByte()`; replace with a bulk read once confirmed.
- Adaptive layout's CLR `isGraphicsLayerElement()` copies Native's `this::class.qualifiedName == "...GraphicsLayerElement"`;
  unverified that DotKt's `KClass.qualifiedName` returns the Kotlin name (not a mangled CLR name).
- `identityHashCode` for adaptive-layout uses `RuntimeHelpers.GetHashCode` (same as the runtime port).
- `PaneExpansionDragHandle.skiko.kt` / `Strings.skiko.kt` / `l10n/*` compile as part of the common fragment
  (skikoMain); unverified until ui/foundation build.
- DotKt.Sdk.Mpp: declarations used by `DotKtCommon` sources must themselves be in the common fragment; a stub placed
  only in the CLR fragment is invisible to common code (first CI failure here). Stubs that need CLR APIs therefore
  split into a pure-Kotlin common part with an `expect` and a CLR `actual` (`noUiShims/` + `noUiShimsClr/`).
- CI logs: with ~25 agents on one account the REST Actions API (run view, job logs) hits secondary rate limits.
  GraphQL (`checkSuites`/`checkRuns` with `steps` and `annotations`) still works, so `tests/resources-smoke/ci-build.sh`
  turns compiler errors into a GitHub annotation.
- DotKt has two fragments (common + CLR). An upstream intermediate source set that declares an `expect`
  (resources' `blockingMain`: `expect fun runResourceBlocking`) fails with "'expect' and corresponding 'actual' are
  declared in the same module"; the file is folded into `clrMain/ResourceState.clr.kt` with the function implemented.
- CI state at 14:45: window-core builds (run 50063698731). Resources failed on that run only for the blockingMain
  expect above, fixed in 3d4af9c (unverified). Adaptive modules fail in AnimationCore (`computeCubicVerticalBounds`)
  and Skiko (`synchronized`), both other workstreams' modules.
