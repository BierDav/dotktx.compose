# DotKtX Compose (experimental)

A CLR port of the Compose runtime for DotKt, aiming to make DotKtX.UI a true Compose-based UI library.
Sources come from `JetBrains/compose-multiplatform-core` tag **v1.13.0** (`81dc2711`, the version Quay uses), built with
`DotKt.Sdk.Mpp` **0.9.37**. The stock Kotlin Compose compiler plugin
(`kotlin-compose-compiler-plugin-embeddable` **2.4.21**, matching DotKt.Toolchain's embedded compiler)
runs inside kotc through `DotKtCompilerPlugin`.

Assembly and package names are `DotKtX.` followed by the Kotlin root package in PascalCase,
as Xamarin does for the same libraries (`Xamarin.AndroidX.Collection`). Like `kotlinx` and
`androidx`, the X marks libraries released outside the platform on their own cadence: `DotKt.*`
is reserved for the SDK, while these follow upstream and Kotlin language-version updates. The names
are set in `Directory.Build.props` (`DotKtX*Name`).

| Directory | Upstream module | Assembly / package |
|---|---|---|
| `src/Annotation` | `annotation/annotation` | `DotKtX.AndroidX.Annotation` |
| `src/Collection` | `collection/collection` | `DotKtX.AndroidX.Collection` |
| `src/RuntimeAnnotation` | `compose/runtime/runtime-annotation` | `DotKtX.AndroidX.Compose.Runtime.Annotation` |
| `src/Runtime` | `compose/runtime/runtime` | `DotKtX.AndroidX.Compose.Runtime` |
| `src/Compiler` | Kotlin Compose compiler plugin | `DotKtX.AndroidX.Compose.Compiler` |
| `src/LifecycleCommon` | `lifecycle/lifecycle-common` 2.11.0 | `DotKtX.AndroidX.Lifecycle.Common` |
| `src/LifecycleRuntime` | `lifecycle/lifecycle-runtime` 2.11.0 | `DotKtX.AndroidX.Lifecycle.Runtime` |
| `src/LifecycleViewModel` | `lifecycle/lifecycle-viewmodel` 2.11.0 | `DotKtX.AndroidX.Lifecycle.ViewModel` |
| `src/LifecycleRuntimeCompose` | `lifecycle/lifecycle-runtime-compose` 2.11.0 | `DotKtX.AndroidX.Lifecycle.Runtime.Compose` |

`DotKtX.AndroidX.Compose.Compiler` ships the unmodified plugin JAR with `buildTransitive` targets that
register it with kotc. It is versioned with the plugin, which must match the Kotlin compiler embedded
in DotKt.Toolchain; the targets fail the build when `$(DotKtKotlinVersion)` differs. A change to the
package alone, such as its targets, takes a fourth version component (`2.4.21.1`). The runtime
package depends on it, so referencing `DotKtX.AndroidX.Compose.Runtime` is enough to compile
`@Composable` code.

Every package depends on the exact `DotKt.Stdlib`, `DotKtX.Coroutines` and `DotKtX.AtomicFU`
(**0.9.14**) versions it was built with (DotKt 0.9.x has no stable ABI).

## Status (2026-12-02, DotKt SDK 0.9.37)

| Step | State |
|---|---|
| androidx.annotation, runtime-annotation | build |
| androidx.collection (≈33k lines) | builds |
| Compose runtime (≈55k lines) compiled with the Compose compiler plugin | builds |
| Running compositions (`tests/compose-smoke`) | passes |
| Consumer code against the separately built runtime DLL | works (DotKtX.Compose.UI.WinUI in `../dotktx.compose.ui` references it as a project) |

`tests/compose-smoke` compiles the runtime sources together with the test program into one assembly.
It drives a `Recomposer` with a `BroadcastFrameClock`, a custom `AbstractApplier` over a small node
tree, `remember`, `key`, `mutableStateOf`-triggered recomposition and a local `by` delegate.

## Source sets

`commonMain` is the common fragment. `nonAndroidMain`, `nonJvmMain` (runtime) and `nonJvmMain`,
`jbMain` (collection, annotation) contain only `actual` declarations and form the CLR fragment
together with `clrMain`. The runtime's Native actuals that were not portable are rewritten for the CLR:

| File | CLR implementation |
|---|---|
| `internal/System.clr.kt` | `identityHashCode` via `RuntimeHelpers.GetHashCode` |
| `internal/WeakReference.clr.kt` | `System.WeakReference` |
| `internal/Thread.clr.kt` | managed thread ID / name instead of a Native `@ThreadLocal` counter |

The remaining copied `*.native.kt` files (synchronization via AtomicFU, frame clock, snapshot IDs,
`ComposableLambda`) compile unchanged.

## Compiler plugin

`eng/ComposeCompilerPlugin.targets` downloads the Compose plugin (SHA-256 pinned) into
`artifacts/compiler-plugin/` and registers it with `DotKtCompilerPlugin` for the builds in this
repository and in `../dotktx.compose.ui`. `src/Compiler` packs the same JAR.

Third-party components (ported sources, the vendored kotlinx.collections.immutable, the Compose
compiler JAR) are listed in `THIRD-PARTY-NOTICES.md`, packed into every package with `LICENSE.txt`.
Update it whenever a component, its version, or its bundling changes.

## Source changes from upstream

`commonMain` sources match upstream unchanged.

## Branch `clr/compose-ui`: more modules

On `clr/compose-ui`, workstreams port further androidx and Compose modules from compose-multiplatform-core
**v1.13.0**: skiko, ui, foundation, material3, lifecycle and navigation. They follow the same pattern:
`commonMain` unchanged, `clrMain` actuals. Each module lives in `src/<Module>/<Module>.ktproj`.

- `scripts/modules.sh` declares the build order (`MODULE_ORDER`). Add a new module after everything it
  references. Listed modules that are not present are skipped. Present modules that are not listed build
  last, with a warning in CI.
- Each module sets `<Version>$(DotKtXComposeVersion)+cmp-$(ComposeUpstreamVersion)</Version>` and adds
  its `DotKtX<Module>Name` to `Directory.Build.props`.
- `.github/workflows/compose-ui.yml` builds the runtime, which must pass, and runs `tests/compose-smoke`.
  It then builds every other module as its own `continue-on-error` step and runs the other
  `tests/*-smoke` tests. The job summary lists which modules compile, with their first errors.
- The packages of the modules that built go to the rolling prerelease
  [`ci-clr-compose-ui`](../../releases/tag/ci-clr-compose-ui), with versions
  `$(DotKtXComposeVersionPrefix)-bierdav.<run number>`. To consume them:
  `gh release download ci-clr-compose-ui -R BierDav/dotktx.compose -p 'DotKtX.*.nupkg' -D feed`,
  then add `feed` as a local NuGet source.

## Build and verify

Requires .NET SDK 10 or 11, Java 21+ on `PATH`, and network access to Maven Central
for the first build.

```bash
bash scripts/build.sh                 # every module in src/, in scripts/modules.sh order
bash scripts/build.sh --list          # the present modules, in build order
bash scripts/build.sh --keep-going    # build all; list the failing modules at the end
bash scripts/build.sh Runtime         # one module, with its project references
bash scripts/verify.sh --build-only   # + single-assembly compose-smoke
bash scripts/verify.sh                # + run
bash scripts/pack.sh                  # rebuild and pack every module into artifacts/packages
bash scripts/verify-packages.sh       # compose-smoke against the packages, from a fresh package cache
```

A full runtime build takes 2–3 minutes. `upstream/` is a sparse reference clone and is not needed to
build.
