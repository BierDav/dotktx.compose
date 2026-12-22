# DotKt repro: comparison with mixed-width arithmetic throws at run time

DotKt 0.9.41. It compiles cleanly. An arithmetic result wider than its left operand, used directly as an operand of
`<`, `<=`, `>`, `>=` or `==`, throws `InvalidCastException` (`Unable to cast object of type 'System.Single' to type 'System.Int32'`).

| Expression | Result |
|---|---|
| `i * f > 1f`, `f == i * g`, `l / f >= 1`, `!(i * f > 1f)`, `i + l > j`, `f * d > 1.0`, `d >= 4 * d2` | throws |
| `f * i > 1f`, `val t = i * f; t > 1f`, `maxOf(0f, i * f)`, `(i * f).coerceIn(…)`, `i + l in range`, `when (i * f) { 3f -> … }` | correct |
| `f.compareTo(g) == 0`, `c - 'a' == i`, `byte + byte == 4` (Int results) | correct |

`scripts/find-dotkt-bugs.py` lists these; CI runs it after each build.
