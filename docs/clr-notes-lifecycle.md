# androidx.lifecycle on the CLR (workstream androidx-lifecycle)

Sources: `JetBrains/compose-multiplatform-core` tag **v1.13.0** (`libraryversions.toml`: `LIFECYCLE = "2.11.0"`,
`SAVEDSTATE = "1.5.0-alpha01"`). `commonMain` is copied unchanged; `clrMain` holds the actuals.

| Directory | Upstream module | Assembly / package | CLR actuals |
|---|---|---|---|
| `src/LifecycleCommon` | `lifecycle-common` | `DotKtX.AndroidX.Lifecycle.Common` | `nonJvmMain` (AtomicFU `AtomicReference`, `Lifecycling`) + `ClrMainDispatcher` |
| `src/LifecycleRuntime` | `lifecycle-runtime` | `DotKtX.AndroidX.Lifecycle.Runtime` | `isMainThread()` → `ClrMainDispatcher`, `WeakReference` → `System.WeakReference` |
| `src/LifecycleViewModel` | `lifecycle-viewmodel` | `DotKtX.AndroidX.Lifecycle.ViewModel` | `nonJvmMain` + Native `SynchronizedObject` (AtomicFU) and `canonicalName` (`qualifiedName`) |
| `src/LifecycleRuntimeCompose` | `lifecycle-runtime-compose` | `DotKtX.AndroidX.Lifecycle.Runtime.Compose` | none (common only, Compose compiler plugin). **Only on branch `wip/androidx-lifecycle`** until CI has built it: `src/Ui` picks up `../LifecycleRuntimeCompose/*.ktproj` by wildcard. |

Not ported yet: `lifecycle-viewmodel-compose`, `lifecycle-viewmodel-savedstate`, `savedstate`, `savedstate-compose`.
All of them need `kotlinx.serialization` on the CLR (savedstate's `serialization/` encoders, `@Serializable` in
viewmodel-compose), and viewmodel-compose also needs `compose.runtime:runtime-saveable`.

## `Dispatchers.Main` on the CLR: `androidx.lifecycle.ClrMainDispatcher`

Lifecycle's common code runs on `Dispatchers.Main.immediate` (`lifecycleScope`, `Lifecycle.coroutineScope`,
`repeatOnLifecycle`, `withStateAtLeast`/`withStarted`, `viewModelScope`, `flowWithLifecycle`). The CLR has
no UI thread of its own, so the **host** installs one. DotKtX.Coroutines (0.9.16) exposes a public
`fun Dispatchers.setMain(dispatcher)` (in `kotlinx.coroutines`, file `Dispatch.clr.kt`) that replaces
`Dispatchers.Main`; `ClrMainDispatcher` builds a proper `MainCoroutineDispatcher` (with a working
`.immediate`) on top of it and remembers which thread is "main" for `LifecycleRegistry`'s thread check.

```kotlin
package androidx.lifecycle

public object ClrMainDispatcher {
    /** Installs Dispatchers.Main. `post` queues a block on the UI loop (never runs it inline);
     *  `isMainThread` tells whether the caller is on the UI thread (used by Main.immediate
     *  and by LifecycleRegistry's main-thread enforcement). */
    fun install(post: (block: () -> Unit) -> Unit, isMainThread: () -> Boolean): MainCoroutineDispatcher

    /** Same, on top of a .NET SynchronizationContext. Call it ON the UI thread: the calling
     *  thread's managed ID becomes the main thread. */
    fun install(context: System.Threading.SynchronizationContext): MainCoroutineDispatcher

    val dispatcher: MainCoroutineDispatcher?   // what was installed, or null
    fun isMainThread(): Boolean                // true when nothing is installed
}
```

### Tizen host

Call this once, on the UI thread, before the first composition / `LifecycleRegistry` / `ViewModel`:

```kotlin
// In the NUI/ElmSharp application's OnCreate (runs on the UI loop):
ClrMainDispatcher.install(System.Threading.SynchronizationContext.Current!!)
```

TizenFX application classes install a `SynchronizationContext` on the main loop thread (posting to the Ecore
main loop); check that `SynchronizationContext.Current` is non-null in the host before relying on it.
A host that drives its own loop without a `SynchronizationContext` passes `post` and `isMainThread` directly, e.g.
`ClrMainDispatcher.install(post = { uiQueue.enqueue(it) }, isMainThread = { Environment.CurrentManagedThreadId == uiThreadId })`.

### Without a host dispatcher

Behaves like upstream on Kotlin/Native targets that lack `Dispatchers.Main` (Linux): `isMainThread()` is `true`
(so `LifecycleRegistry` never complains), and `viewModelScope` falls back to `EmptyCoroutineContext` if
`Dispatchers.Main.immediate` throws `IllegalStateException`/`NotImplementedError`. `lifecycleScope` and
`repeatOnLifecycle` do need `Dispatchers.Main`: install one.

## Verification

`tests/lifecycle-smoke` (CI: `.github/workflows/androidx-lifecycle.yml`) drives a single-threaded loop as the
host: `LifecycleRegistry` transitions with a `LifecycleEventObserver`, a `ViewModel` created via
`ViewModelProvider.create(owner, viewModelFactory { initializer { … } })[VM::class]` whose `viewModelScope`
runs immediately on the main thread, resumes after `yield()` through the host's `post`, and is cancelled by
`ViewModelStore.clear()`; and `repeatOnLifecycle(STARTED)` starting/stopping with state changes.

## Status / DotKt notes

- CI run https://github.com/BierDav/dotktx.compose/actions/runs/50061013800 (branch `wip/androidx-lifecycle`, f147694):
  lifecycle-common, lifecycle-runtime and lifecycle-viewmodel **compile** with DotKt 0.9.37 with no source changes
  beyond the `clrMain` actuals above. No DotKt compiler bug hit so far.
- The first smoke project (`DotKt.Sdk.Mpp` without `KotlinCompile`/`DotKtCommon` items) failed to build; switched to
  plain `DotKt.Sdk` with `<KotlinCompile Include="Main.kt" />` like `tests/navigation-smoke`. Not yet verified.
- Run https://github.com/BierDav/dotktx.compose/actions/runs/50065724634 (`wip/androidx-lifecycle`, ddee84a): the three
  libraries build again, but **`lifecycle-smoke` still fails to build** and **`LifecycleRuntimeCompose` fails to build**.
  The cause is unknown: the job logs were unreadable (API rate limit). Read those two job logs first.
- GitHub's Actions API was rate-limited (secondary limit shared by all agents), so job logs could not be read;
  the public run page still shows per-step status.
