# CLR notes: androidx.savedstate (workstream w2-savedstate)

`src/SavedState` ports `androidx.savedstate:savedstate` from compose-multiplatform-core tag v1.13.0
(`savedstate/savedstate/src`), following `src/LifecycleCommon`:

- `commonMain/` is upstream commonMain unchanged.
- `clrMain/` is upstream `nonAndroidMain` unchanged (the map-backed `SavedState`, reader/writer,
  encoder/decoder, registry controller), plus two CLR actuals copied from `nativeMain`:
  `SynchronizedObject.clr.kt` (atomicfu locks) and `CanonicalName.clr.kt` (`KClass.qualifiedName`).
- Assembly/package `DotKtX.AndroidX.SavedState`; references Annotation, Collection, LifecycleCommon,
  DotKtX.Coroutines, DotKtX.AtomicFU.

## kotlinx.serialization

`SavedState.kt` and the `serialization/` package use kotlinx.serialization. The CLR packages come from the
BierDav/kotlinx.serialization release `ci-clr-dotkt` (no API needed):

```sh
mkdir -p local-feed && cd local-feed
for f in DotKtX.Kotlinx.Serialization.Core.1.13.0-bierdav.4.nupkg \
         DotKtX.Kotlinx.Serialization.Json.1.13.0-bierdav.4.nupkg \
         DotKtX.Kotlinx.Serialization.Compiler.2.4.21-bierdav.4.nupkg; do
  curl -fL -o "$f" "https://github.com/BierDav/kotlinx.serialization/releases/download/ci-clr-dotkt/$f"
done
```

`NuGet.config` lists `local-feed/` first; the `.nupkg` files are git-ignored. The Compiler package registers
`kotlin-serialization-compiler-plugin-embeddable-2.4.21.jar` as a `DotKtCompilerPlugin` through its
`buildTransitive` targets (and checks it against the SDK's Kotlin version), so the ktproj needs only the
`PackageReference` (`PrivateAssets="all"`).

## Status

- **Builds locally** (14:56, DotKt SDK 0.9.37, net10.0):
  `nix shell nixpkgs#dotnet-sdk_10 nixpkgs#jdk21 -c dotnet build src/SavedState/SavedState.ktproj` →
  `DotKtX.AndroidX.SavedState.dll`, 0 errors, no source changes to upstream needed. The serialization
  plugin ran in kotc (29 .kt files → 25 BIR files lowered). About 65 s including Annotation, Collection,
  LifecycleCommon.
- Not done: no CI workflow (the Actions API was exhausted in wave 2), no smoke test, no runtime check of
  the plugin-generated serializers (`SavedStateSerializer`, `MutableStateFlowSerializer`, `encodeToSavedState`),
  no `DotKtX.Kotlinx.Serialization.Json` reference (savedstate itself does not need it).
- Next: add `tests/savedstate-smoke` (register a provider, `encodeToSavedState`/`decodeFromSavedState` of a
  `@Serializable` data class, round-trip through `SavedStateRegistryController`) and a
  `.github/workflows/w2-savedstate.yml` that downloads the three packages into `local-feed/` first.
  Lifecycle ViewModel's `SavedStateHandle` and navigation3/navigationevent savedstate users can now
  reference `src/SavedState`.
