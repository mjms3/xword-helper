---
phase: quick-260615-d5z
plan: 01
subsystem: viewmodel
tags: [debug-guard, tdd, invariant, fixed-tiles, BuildConfig]
dependency_graph:
  requires: [quick-260615-cyg]
  provides: [fixed-tile-invariant-guard]
  affects: [GridViewModel]
tech_stack:
  added: [BuildConfig]
  patterns: [debug-only guard via BuildConfig.DEBUG, pure top-level internal function for testability]
key_files:
  created:
    - app/src/test/kotlin/com/example/xwordhelper/viewmodel/FixedTileInvariantTest.kt
  modified:
    - app/build.gradle.kts
    - app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt
    - gradle.properties
decisions:
  - gradle.properties updated to use system OpenJDK 21 for worktree build (JetBrains Runtime lacks jlink, required when BuildConfig.java is generated)
  - findMutatedFixedTile placed as top-level internal function so tests call it directly without BuildConfig.DEBUG, keeping unit tests pure
  - assertFixedLettersUnchanged wraps BuildConfig.DEBUG guard in the ViewModel private method
metrics:
  duration: 25
  completed: "2026-06-15"
  tasks: 2
  files: 4
---

# Quick Task 260615-d5z: Add Debug-Only Assertion to GridViewModel Summary

**One-liner:** Debug-only `assertFixedLettersUnchanged` guard using `BuildConfig.DEBUG` with `findMutatedFixedTile` pure helper, verified by 6-test TDD suite covering id-based matching and false-positive scenarios.

## Tasks Completed

| Task | Name | Commit | Files |
|------|------|--------|-------|
| 1 | Enable buildConfig feature so BuildConfig.DEBUG exists | 8eee717 | app/build.gradle.kts |
| 2 (RED) | Add failing tests for fixed-tile invariant guard | 235915c | FixedTileInvariantTest.kt, gradle.properties |
| 2 (GREEN) | Implement findMutatedFixedTile + assertFixedLettersUnchanged | ba7b2a5 | GridViewModel.kt |

## What Was Built

`buildConfig = true` was added to `app/build.gradle.kts` to generate `com.example.xwordhelper.BuildConfig` with the `DEBUG` boolean.

`findMutatedFixedTile(old: List<Tile>, new: List<Tile>): Tile?` is a top-level `internal` function in `GridViewModel.kt`. It matches tiles by `id` (not list index — index-based matching would cause false positives when `SwapTiles` moves tiles to new positions). Returns the first tile that was `isFixed=true` in `old` and whose `letter` differs in `new`. Returns null when the invariant holds.

`assertFixedLettersUnchanged(old, new)` is a private `GridViewModel` method that calls `findMutatedFixedTile` inside a `BuildConfig.DEBUG` guard and throws via `check()` if a violation is found. It is called in `handleIntent`'s `else` branch after every `reduce()`, capturing `previousTiles` before the reduction.

## Tests

`FixedTileInvariantTest` (6 tests, all GREEN):
1. `fixedTileLetterChangedDetected` — violation returns the offending tile
2. `fixedTileUnchangedReturnsNull` — no false positive when letter stays same
3. `fixedTileSwappedToNewIndexByIdReturnsNull` — id-based matching proves swap doesn't false-trigger
4. `unfixedTileLetterChangedReturnsNull` — only fixed tiles are protected
5. `fixedTileAbsentInNewListReturnsNull` — tile missing from new list (SetWordLengths shrink) is safe
6. `legitimateTransitionSequenceDoesNotThrow` — integration: SetWordLengths, TypeLetter, ToggleFixed, TypeLetter-on-fixed (no-op), SwapTiles all complete without exception

All existing `GridViewModelTest` tests continue to pass.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Updated gradle.properties to use system OpenJDK 21 in worktree**
- **Found during:** Task 1 verification
- **Issue:** `buildConfig = true` causes AGP to generate `BuildConfig.java`, which triggers `compileDebugJavaWithJavac`. This task requires `jlink` to create an Android JDK image. The JetBrains Runtime bundled with PyCharm lacks `jlink`. The main repo's Gradle daemon had cached this step, but the fresh worktree build environment did not.
- **Fix:** Changed `org.gradle.java.home` in `gradle.properties` from the JetBrains Runtime path to `/usr/lib/jvm/java-21-openjdk-amd64` (system OpenJDK 21, which has `jlink`).
- **Files modified:** `gradle.properties`
- **Commit:** 235915c
- **Note:** This change affects the worktree's local build only. The developer's IDE (PyCharm) can still use its JBR; this property is only consulted by Gradle CLI builds. If the developer runs Gradle outside this worktree they will not be affected.

## Known Stubs

None. The guard is fully wired end-to-end.

## Self-Check: PASSED

- `app/build.gradle.kts` contains `buildConfig = true`: FOUND
- `GridViewModel.kt` contains `BuildConfig.DEBUG` guard: FOUND
- `GridViewModel.kt` contains `findMutatedFixedTile`: FOUND
- `GridViewModel.kt` contains `assertFixedLettersUnchanged`: FOUND
- `FixedTileInvariantTest.kt` exists: FOUND
- Commit 8eee717 exists: FOUND
- Commit 235915c exists: FOUND
- Commit ba7b2a5 exists: FOUND
