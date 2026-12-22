# DotKt bugs this branch works around

The goal is to build on plain upstream DotKt. Each workaround is small and marked `DOTKT-BUG(<id>)` in the source:
`grep -rn 'DOTKT-BUG' src scripts`. When a DotKt release fixes one, restore the upstream code at its markers.

| Id | Symptom (DotKt 0.9.41) | Workaround | Repro |
|---|---|---|---|
| `charsequence-property` | Extension property on `CharSequence`: garbage or `AccessViolationException` at run time | Extension function | retest 03 |
| `expect-abstract-member` | `expect` subclass is checked against abstract members that only the `actual` superclass has: compile error | Open member with a throwing default | `docs/repros/expect-actual-abstract-member` |
| `sam-reference` | Function reference converted to a fun interface of another assembly: "SAM conversion has no projected CLR delegate target" | Lambda | - |
| `private-constructor-reference` | Reference to a private nested class's constructor: `MethodAccessException` at run time | Lambda | retest 09c |
| `covariant-generic-override` | Generic method overridden with a narrower return type: `TypeLoadException` when the class loads | Same return type everywhere, casts at the callers | retest 02 |
| `suspend-inline-local` | ilemit "load unknown var" for nested inline lambdas in a suspend function | Non-suspend helper function | `docs/repros/suspend-inline-lambda-local` |

"retest" is `tests/retest` in BierDav/dotkt, branch `clr/retest-0.9.41`.

Not DotKt bugs, but CLR differences: constructors that differ only in nullability of value-class parameters have one CLR
signature, so ui-text leaves out the HIDDEN ones (`ParagraphStyle`, `TextStyle`).

## Compiled without an error, wrong at run time

`scripts/find-dotkt-bugs.py` lists the sites (CI puts the counts in its summary): mixed-width comparisons, suspend calls
in `try` in a loop, `?:` on nullable primitives, `substring(n)` as a `CharSequence`. Policy: record them, and patch only
those that a test hits. `x ?: error(…)` is fine (measured), so the script does not count it.
