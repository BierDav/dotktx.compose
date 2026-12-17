# CLR notes: compose-runtime-bump

- Between compose-multiplatform-core v1.11.1 and v1.13.0 (`81dc2711`), `annotation/annotation`,
  `collection/collection` and `compose/runtime/runtime-annotation` are unchanged. `compose/runtime/runtime`
  changed in 110 files, about 50 of them in `commonMain`. The three new commonMain files are
  `ComposableInferredTargetConstraints.kt`, `ComputedState.kt` and `snapshots/IndirectState.kt`.
- No new `expect` declarations. The only expect change is `@PublishedApi internal expect class
  SynchronizedObject`. The Native actual in `clrMain/.../platform/Synchronization.native.kt` is unchanged;
  web suppresses `ACTUAL_ANNOTATIONS_NOT_MATCH_EXPECT` for it, Native does not.
- Copied actuals updated from v1.13.0: `SnapshotId.native.kt` (`@Suppress("TypealiasDefinition")`),
  `SnapshotStateList/Set.nonAndroid.kt`, `CompositeKeyHashCode.nonJvm.kt`. The CLR rewrites
  (`System.clr.kt`, `WeakReference.clr.kt`, `Thread.clr.kt`) replace Native files that did not change.
- Upgrade recipe for the next tag: diff `commonMain` against the previous tag (ours is identical to
  upstream), copy the new tag's `commonMain`, refresh every `clrMain` file that has an upstream
  counterpart in `nonAndroidMain`/`nonJvmMain`/`nativeMain`, and grep for new `expect` declarations.
- `src/RuntimeRetain` (runtime-retain) and `src/RuntimeSaveable` (runtime-saveable) are new and compile
  upstream `commonMain` unchanged, with `nonJvmMain` as `clrMain`. runtime-saveable's `SaveableStateHolder.kt`,
  `SaveableStateRegistryWrapper.kt` and `RememberSerializable.kt` import androidx.savedstate (including its
  kotlinx.serialization support) and androidx.lifecycle. They compile only once `src/SavedStateCompose` and
  `src/LifecycleRuntime` exist on the branch, and the project then references those modules too. Until
  then, the assembly holds Saver, mapSaver/listSaver, rememberSaveable and SaveableStateRegistry. Those are
  enough for ui-text and ui (`LocalSaveableStateRegistry`).
