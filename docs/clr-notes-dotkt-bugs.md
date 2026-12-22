# DotKt bugs this branch works around

The goal is to build on plain upstream DotKt. Each workaround is small and marked `DOTKT-BUG(<id>)` in the source:
`grep -rn 'DOTKT-BUG' src scripts`. When a DotKt release fixes one, restore the upstream code at its markers.

| Id | Symptom (DotKt 0.9.41) | Workaround | Repro |
|---|---|---|---|
| `charsequence-property` | Extension property on `CharSequence`: garbage or `AccessViolationException` at run time | Extension function | retest 03 |
| `expect-abstract-member` | `expect` subclass is checked against abstract members that only the `actual` superclass has: compile error | Open member with a throwing default | `docs/repros/expect-actual-abstract-member` |
| `sam-reference` | Function value or reference converted to a fun interface: "SAM conversion has no projected CLR delegate target" if the interface is in another assembly, `InvalidCastException` when called if it is in the same one (`Modifier.focusProperties`, so every clickable). The scanner finds both | Lambda | `docs/repros/sam-function-value` |
| `suspend-reference` | A reference to an ordinary function where a suspend function is expected (`onScrollStopped = ::onMouseWheelScrollStopped`): `NotImplementedError` "the suspend function value is not a coroutine state machine" when it is called. At the end of the first wheel or trackpad scroll that cancelled the UI's coroutines, so no later one worked. References to suspend functions, and function values, are right. Builds 5 and 6 don't fix it | Lambda | retest 55, `tests/gestures-smoke` |
| `generated-serializer-bound` | `@Serializable(with = …) class C<T : Bound>`: the generated `C.serializer(…)` lacks the bound, so calling it throws `TypeLoadException` "violates the constraint of type parameter" | None needed here: `rememberNavBackStack` uses `NavBackStackSerializer(…)` directly. Apps must do that too instead of `NavBackStack.serializer(…)` | `scripts/check-il.py` |
| `atomic-boxed-value` | `compareAndSet` of an atomic *reference* whose value is a simple enum, a number or a Boolean always returns false, because each boxing makes a new object. `PausedComposition.resume` always threw. `atomic(0)` and `atomic(false)` are right, and so are references to objects | The ordinal in an `AtomicInt`. No other such place in these modules | `tests/paused-composition-smoke` |
| `composable-sam` | A lambda converted to a fun interface whose method is `@Composable`: the code casts the `ComposableLambda` to the interface, so `InvalidCastException`. The only such interface in these modules is `TextFieldDecorator`; without the change every `BasicTextField` fails. **Apps that pass a lambda as `decorator` need the same change** | `object : TextFieldDecorator { @Composable override fun Decoration(…) … }` | `docs/repros/composable-sam` |
| `private-constructor-reference` | Reference to a private nested class's constructor: `MethodAccessException` at run time | Lambda | retest 09c |
| `covariant-generic-override` | Generic method overridden with a narrower return type, where the returned class has a `lateinit var` of type `V` or passes its `V` to another generic function: `TypeLoadException` when the overriding class loads | The interface's return type on four `vectorize` overrides (`AnimationSpec.kt`, `FloatAnimationSpec.kt`) | retest 02e-02g |
| `suspend-inline-local` | ilemit "load unknown var" when a suspend function calls an inline function that passes a lambda to another inline function | ui-util's list helpers loop themselves instead of calling `fastForEach`; elsewhere a non-suspend helper function. Also happens for a single `fastForEach` in a nested block | `docs/repros/suspend-inline-lambda-local`, `docs/repros/suspend-inline-nested-block` |
| `closure-generic-member` | A member of a generic class (`MutableState.value`) used in a crossinline lambda of an inline function from another module (`onDispose`): the closure gets a spurious type parameter, ilemit "newBoundDelegate: unresolved CIR type generic parameter" | Move the body to a function | - |
| `interface-equals` | An interface that redeclares `equals`/`hashCode`: kotc "override of … selects no declaration identity" for an implementation in another module (`ripple`) | Not redeclared; implementations still have to provide them | - |
| `default-internal-object` | A default argument that reads an internal object or class (`lightColorScheme()`): `FieldAccessException`/`MethodAccessException` in callers from other modules, which evaluate the default themselves. Internal members of public classes are fine | The object is public | retest 06, `tests/material3-smoke` |
| `private-nested-access` | A generated class outside the enclosing class uses a private nested class: `MethodAccessException`/`FieldAccessException` when it runs (ILVerify: "not visible") | The class is internal | - |
| `generic-override-chain` | `abstract class A<N> { abstract fun update(node: N) }`, `abstract class B<N> : A<N>`, `class C : B<X>` that overrides `update(node: X)`: `TypeLoadException` "is overriding a method that has been overridden", whether or not B overrides it too (material3's wavy progress indicators) | B implements `update` and calls an abstract method of its own, which C overrides | `scripts/load-types.cs` |
| `safe-call-primitive` | `x?.genericCall()` that returns a nullable number or Boolean (`map?.get(k)`, `list?.firstOrNull()`): a garbage value on arm64, invalid code on x64. Nullable value classes are fine. `val r: Long? = m?.get(k); r` is wrong too | `if (x == null) null else x.genericCall()`. No place in these modules (ILVerify) | - |
| `nullable-enum-composable` | A composable with a nullable enum parameter, or one with a default, does not recompose when only the enum changes | None, needs a compiler fix. No restartable composable in these modules has one (ILVerify "Expected numeric type") | - |
| `charsequence-check` | `is CharSequence`, `as? CharSequence` and `as CharSequence` on an `Any` that holds a `String`: false, null and `InvalidCastException`. The same for `Array<CharSequence>` from another module, and `listOf<CharSequence>("a")` throws | Check for `String` first, or cast through `String`/`Array<String>` | `docs/repros/charsequence-check` |
| `loop-jump` | In a suspend function, `for` over a range or array (or `repeat`) without a suspend call, with return, continue, break or throw inside a value (`val x = next() ?: return`, `x!!`): the value is computed once, in front of the loop. The same goes for an inline check with a message lambda (`check(x) { "…" }`, `requirePrecondition(x) { "…" }`), also inside an `if`. `require(x)` without a message, `let`, `run`, `when` and `try` are right. If it uses the loop variable, the build fails; that includes every case inside `fastForEach` and `repeat` | `while`. No place in these modules (`scripts/find-dotkt-bugs.py`) | - |
| `object-init-cycle` | An object or companion whose initializer creates something that reads a property of that same object: `TypeInitializationException` (null instance) on first use. Also through a default argument (`AnimatedContentDefaults`: every `AnimatedContent`). `ci.sh types` finds it. Kotlin sets the instance first. Functions and `const val` are fine | Hold the values in a second object | `docs/repros/object-init-cycle` |
| `cross-module-serializer-call` | bir2cir "frontend declaration identity … selects … but neither its semantic parameter signature" for any call of `rememberSerializable(serializer = …)` from another module; explicit type arguments, inputs or a separate lambda don't help. Calls inside the same module work | The same saver from `encodeToSavedState` and `decodeFromSavedState` (`rememberNavBackStack`) | - |
| `covariant-charsequence` | A class that implements `CharSequence` directly and narrows `subSequence`'s return type: `TypeLoadException` (`AnnotatedString`, so all text). Other interfaces are fine | Abstract base class that redeclares `subSequence` | `docs/repros/covariant-charsequence` |
| `anonymous-generic-member` | Anonymous object that implements or delegates a generic member: bir2cir "Source generic index 0 does not belong to frame of arity 0" or "Invalid representation companion indices" (not in every case) | Named private object | `docs/repros/anonymous-generic-member` |
| `suspend-nullable-generic-try` | Generic suspend member returning `T?` with `try { f(block) } catch { null }`: bir2cir "Unconsumed lowering fact on BirCallInstance" | Call `f<Any?>` and cast to `T?` | `docs/repros/suspend-nullable-generic-try` |
| `elvis-nullable-primitive` | `a?.f() ?: b ?: c` with `Int?` operands: `InvalidProgramException` when the method runs | Early return | `docs/repros/elvis-nullable-primitive` |
| `value-class-inline-bad-image` | `Recomposer.NestedContentMap.usedContainer` (generic inline function of a value class): `BadImageFormatException` when it is compiled at run time. A reduced version works, so there is no small repro yet | `get` and `forEach` instead of `forEachValue` | - |
| `inherited-operator-flag` | An abstract class that inherits an abstract `operator fun` from an interface without redeclaring it: other modules get "'operator' modifier is required" (`Placeable.get`) | Redeclare it with `operator` | - |
| `function-bound` | Type parameter bounded by `Function<R>`: `TypeLoadException`, a delegate violates the constraint (`AccessibilityAction`, so all semantics) | No bound | - |
| `nullable-generic-override` | Generic method that returns `T?`, overridden as returning `T`: `TypeLoadException` | Same return type | - |
| `mixed-width` | `int * long` with the narrower operand on the left, used directly in a comparison: `InvalidCastException` | Swap the operands | retest 01c |
| `generic-value-class-composable` | Composable with a parameter of a generic value class: bir2cir "Source generic index 0 does not belong to frame of arity 0" (the compose compiler unboxes it as `T`) | Non-generic value class | - |
| `inline-nested-lambda` | Inline function that captures a `crossinline` lambda in a lambda it returns, called with a lambda that itself contains one with captures: bir2cir "cannot splice … MC:unmaterializable-nested" | Not inline | - |
| `generic-anonymous-property` | Property of a generic class whose type is an anonymous object that uses `T`: ilemit "unscoped CIR type 'dotkt$obj…' names no TypeDef" | Declare the interface as its type | - |

"retest" is `tests/retest` in BierDav/dotkt, branch `clr/retest-0.9.41`.

### With the patched DotKt SDK, builds 5 and 6 (0.9.42-bierdav.N)

Fixed: `suspend-inline-local`, `try-loop`, `loop-jump`, `elvis-nullable-primitive`, `safe-call-primitive`, `mixed-width`,
`nullable-enum-composable`, and navigation3 pages declared with `entry<T>` (`tests/navigation3-smoke`). The workarounds
for `suspend-inline-local`, `try-loop`, `elvis-nullable-primitive` and `mixed-width` are therefore unnecessary: with
upstream's code at all their markers, every module and test builds, ILVerify finds nothing new, and the UI tests pass
(macOS, JIT). They stay while plain DotKt is the goal and has not released the fixes. When they go,
`scripts/find-dotkt-bugs.py` must stop reporting those patterns.

Not fixed, tried again with small programs: `sam-reference`, `composable-sam`, `object-init-cycle`, `charsequence-check`,
`covariant-charsequence`, `anonymous-generic-member`, `suspend-nullable-generic-try`, `private-constructor-reference`. The
others in the table were not tried again.

Build 6 fixes the same ones. New in it, as in plain 0.9.41: `contains` and `indexOf` don't find a composable lambda in a
`MutableList<@Composable () -> Unit>`. Storing, reading and calling them works, in maps too. No list of composables in
these modules is searched.

### Generic objects created by reflection (NativeAOT)

A constructor of a generic class that gets a value of a star-projected or `out` type (`KClass<out K>`, `Applier<*>`)
becomes a call of `starProjectionConstruct`, which closes the type at run time. NativeAOT then throws
NotSupportedException "'…`1[…]' is missing native code or metadata", unless the roots that AotRoots writes contain the
type. AotRoots finds these calls itself since 9c15b8bb (BierDav/dotktx.compose.tizen#12); an app whose `entry<K>` uses its
own enum or value class as `K` has to name its assembly. In build 91: `EntryClassProvider` (`entry<T>`), `OffsetApplier` (movable content that moves behind other nodes),
`MutableStateFlowSerializer`, and in the libraries `SelectInstanceWithOwner` (`Mutex.onLock`) and `PolymorphicSerializer`.
`tests/navigation3-smoke` and `tests/paused-composition-smoke` cover the first two.

Not DotKt bugs, but CLR differences: `Appendable` is `System.Text.StringBuilder` and can't be implemented (documented
upstream), so `AnnotatedString.Builder` and `TextFieldBuffer` keep their `append` functions without the interface;
constructors that differ only in nullability of value-class parameters have one CLR
signature, so ui-text leaves out the HIDDEN ones (`ParagraphStyle`, `TextStyle`).

## Compiled without an error, wrong at run time

Also known, from the other lanes: on linux-x64 with the JIT, a generic *interface* method with function-typed parameters
and more arguments than fit in registers throws `TypeLoadException: Could not load TypeSpec` (arm64 and NativeAOT are
fine; run such tests there instead of patching). `return` out of `try` in an inline function that is inlined into a
suspend lambda can throw `InvalidCastException`: write `return try { block() } finally { }`.

CI looks for such code in three ways. All of them fail on something new:

- `ci.sh types` (`scripts/load-types.cs`) loads every type, JIT-compiles every non-generic method and runs every static
  initializer of the built modules. It lists methods that don't compile, and fails on a type that doesn't load or
  initialize. NativeAOT gives no warning for any of these.
- `ci.sh il` runs `scripts/find-dotkt-bugs.py`, which knows the patterns in the compiler's input, and
  `scripts/check-il.py` (ILVerify). Findings that do no harm are in `scripts/bugs-baseline.txt` and
  `scripts/il-baseline.txt`, with the reason. Both scripts are copies, the shared ones are in BierDav/ktor, `clr/scripts`.

`try-loop`: a suspend call in `try` in a loop is skipped in later rounds, unless another suspend call comes before the
`try` in each round. `awaitEachGesture` had this: after the first gesture the UI thread never came back
(`tests/gestures-smoke`). Move the `try` into a suspend function.
