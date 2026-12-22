# DotKt repro: expect subclass checked against actual-only abstract members

Compile with `DotKt.Sdk.Mpp` 0.9.37, `common/` as `-Xcommon-sources`, `clr/` as the CLR actuals.

Expected (kotlinc JVM/Native/Wasm): compiles; `Leaf` is checked against the *expect* `Base`, which has
no abstract members, and the actual `Leaf` implements the actual `Base`'s abstract `payload`.

Actual (DotKt 0.9.37): `common/Base.kt: class 'Leaf' is not abstract and does not implement abstract
base class member` — the common `expect class Leaf : Base` is checked against the abstract members of
the *actual* `Base`. Seen in androidx.compose.ui.graphics `RenderEffect.kt` (BlurEffect/OffsetEffect vs
`abstract val platformRenderEffect`).

Workaround: make the actual-only member `open` with a default body (see
`src/UiGraphics/clrMain/.../RenderEffect.skiko.kt`).

Not compiled locally yet (wave-2 time box); untested as a standalone project.
