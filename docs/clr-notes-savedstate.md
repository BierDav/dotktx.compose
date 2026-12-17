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

