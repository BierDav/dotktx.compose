# DotKt repro: "load unknown var" for a local of an inlined lambda in a suspend function

`Main.kt` as a `DotKt.Sdk` 0.9.41 program with `DotKtX.Coroutines` 0.9.19. Expected: prints `3`. Actual: the build fails with
`ilemit: MainKt_a$sm.invokeSuspend [local]: load unknown var __inls9$dotkt$local0`.

All of these are needed: a suspend function with a suspension point, an inline function that takes a lambda and calls it
inside another inline lambda (`each { e -> val key = sel(e); … }`), and an `if` that reads or follows that local. Without the
`if`, or without the lambda parameter, it runs. `androidx.compose.ui.util.fastDistinctBy { it }` in a suspend function
has this shape. Workaround: do the inlined work in a non-suspend function (`FontListFontFamilyTypefaceAdapter.preload`).
