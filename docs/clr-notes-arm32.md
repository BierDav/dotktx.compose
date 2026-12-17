# DotKt + Compose runtime on 32-bit ARM (workstream arm32-validation)

Samsung Tizen 9 TVs run armv7l (32-bit ARM) with TizenFX 12 / .NET 8. This note records whether the
DotKt-compiled Compose runtime (this repo) runs there, measured in CI by `.github/workflows/arm32.yml`.

## Method

- `build` (ubuntu-latest, .NET 10 SDK + Java 21): `scripts/verify.sh --build-only` (libraries +
  `tests/compose-smoke`), then `tests/compose-bench`. DotKt emits AnyCPU IL, so the framework-dependent
  output directory is built once and copied to every target.
- Targets, all via `.github/run-on-target.sh` (runs the smoke twice for cold/warm start, then the bench
  with default tiered JIT and with `DOTNET_TieredCompilation=0`):
  - `x64`: ubuntu-latest, .NET 10, native.
  - `arm64`: ubuntu-24.04-arm, .NET 10, native.
  - `arm32-qemu-net10`: `mcr.microsoft.com/dotnet/runtime:10.0` with `--platform linux/arm/v7` under qemu-user.
  - `arm32-qemu-net8` / `x64-docker-net8`: `runtime:8.0` images, `runtimeconfig.json` rewritten to ask for
    8.0.0 (DotKt targets net10.0 only; this checks how far a net10 build gets on the Tizen runtime).
- Benchmark (`tests/compose-bench/Main.kt`): a 200-node tree (1 column + 199 text nodes, each in its own
  restartable `Item` reading one `State<Int>`), 1000 frames, each frame bumps the state so all 199 items
  recompose and all 199 text nodes are updated through the applier. The program checks node count,
  composition count (199 × 1001) and the final text, and prints µs timings, GC heap and working set.

## Results

**No measurements yet (14:50 time box).** Run 50059940535 (commit 9abde52) built the libraries and
`compose-smoke` with `scripts/verify.sh --build-only` on .NET 10 + Java 21. Nothing after that step
could be read: the GitHub API was rate-limited (403) for the shared account for the whole session. Run
for 0c1e734 adds a `report` job that force-pushes every target's output to the branch
`clr/arm32-results` (read it with `git fetch origin clr/arm32-results`). That branch did not appear
within 30 minutes. The run is either still queued or running (the account's runners are shared by
~25 workstreams, and qemu armv7 is slow), or the report push failed.

Open questions this run answers once it finishes:
- Does DotKt IL run on armv7 .NET 10 at all (JIT, `kotlin.time`, coroutines, Compose snapshots)?
- Does a net10.0 DotKt build load on the .NET 8 runtime with the runtimeconfig rewritten to 8.0.0?
  Probably not, because the assemblies reference System.Runtime 10.0.0.0. The x64-docker-net8 job separates
  "net8" failures from "arm32" failures.
- Recomposition cost per frame for 199 restartable groups on x64, arm64 and arm32 (qemu), with
  tiered JIT on and off.
