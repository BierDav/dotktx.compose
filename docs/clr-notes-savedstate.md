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

`SavedState.kt` and the `serialization/` package use kotlinx.serialization, from tmyt's package
`DotKtX.Serialization.Core` (`$(DotKtXSerializationVersion)`). Its `buildTransitive` props register the
serialization compiler plugin in this project and in every project that references it, so nothing else is needed.
Until 2026-12-22 this module used our own port (`DotKtX.Kotlinx.Serialization.*` from a `local-feed/`); that is gone.

## Status

- Builds with DotKt SDK 0.9.41 without changes to upstream's sources, and so do `src/SavedStateCompose` and
  `src/LifecycleViewModelSavedState`.
- `tests/savedstate-smoke` checks the reader and writer. `tests/navigation3-smoke` checks `encodeToSavedState`/`decodeFromSavedState` with a back stack.
- `SavedStateReader.nonAndroid.kt` has a workaround for `charsequence-check`, see clr-notes-dotkt-bugs.md.
