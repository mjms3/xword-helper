---
phase: 02-state-model
plan: 01
subsystem: testing
tags: [kotlin, junit4, coroutines, viewmodel, turbine, parameterized-tests, tdd]

# Dependency graph
requires:
  - phase: 01-project-setup
    provides: JUnit4, MockK, Turbine, kotlinx-coroutines-test already wired in testImplementation
provides:
  - lifecycle-viewmodel-ktx 2.10.0 on debugRuntimeClasspath
  - MainDispatcherRule JUnit Rule for JVM ViewModel testing (sets/resets Dispatchers.Main)
  - GridViewModelTest with 9 @Test stubs covering SC-1 (all four GridIntent reducers) and SC-2 (swap immutability)
  - WordRangesTest parameterized with 4 cases covering SC-3 (wordRanges derivation)
  - RED state confirmed: compileDebugUnitTestKotlin fails on GridViewModel/GridIntent unresolved references
affects: [02-02, 03-grid-rendering, 04-letter-input, 05-drag-drop, 06-fix-unfix]

# Tech tracking
tech-stack:
  added:
    - "lifecycle-viewmodel-ktx 2.10.0 (androidx.lifecycle)"
  patterns:
    - "MainDispatcherRule: JUnit TestWatcher swapping Dispatchers.Main with UnconfinedTestDispatcher for JVM ViewModel tests"
    - "TDD RED phase: test files compile their own infrastructure but reference production types not yet created"
    - "@Suppress(MagicNumber) on test classes to satisfy detekt without absurd constants for test fixture data"
    - "@RunWith(Parameterized::class) + companion object @JvmStatic for parameterized JUnit4 tests"

key-files:
  created:
    - app/src/test/kotlin/com/example/xwordhelper/util/MainDispatcherRule.kt
    - app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt
    - app/src/test/kotlin/com/example/xwordhelper/model/WordRangesTest.kt
  modified:
    - gradle/libs.versions.toml
    - app/build.gradle.kts

key-decisions:
  - "lifecycle-viewmodel-ktx 2.10.0 added as implementation dependency (not testImplementation) — ViewModel base class needed in production code"
  - "UnconfinedTestDispatcher chosen over StandardTestDispatcher for Phase 2 synchronous reducers — eager execution avoids need for advanceUntilIdle() between intent calls"
  - "@Suppress(MagicNumber) applied at test class level for test fixture data — acceptable per Pitfall 4 from RESEARCH.md; production code must use named constants"

patterns-established:
  - "MainDispatcherRule: use @get:Rule val mainDispatcherRule = MainDispatcherRule() in every JVM ViewModel test class"
  - "TDD RED: write all test stubs before any production code; confirm RED by checking compileDebugUnitTestKotlin fails only on production type references"
  - "Parameterized test structure: @RunWith(Parameterized::class) on class, companion object with @JvmStatic @Parameterized.Parameters(name) and data() returning Collection<Array<Any>>"

requirements-completed: [SC-1, SC-2, SC-3]

# Metrics
duration: 4min
completed: 2026-05-31
---

# Phase 02 Plan 01: State Model Test Scaffold Summary

**TDD RED phase: lifecycle-viewmodel-ktx 2.10.0 added, MainDispatcherRule created, 9 GridViewModelTest stubs and 4-case parameterized WordRangesTest written — all failing on unresolved GridViewModel/GridIntent production references**

## Performance

- **Duration:** 4 min
- **Started:** 2026-05-31T07:34:52Z
- **Completed:** 2026-05-31T07:38:52Z
- **Tasks:** 3
- **Files modified:** 5

## Accomplishments

- Added `lifecycle-viewmodel-ktx 2.10.0` to libs.versions.toml and app/build.gradle.kts; confirmed on `debugRuntimeClasspath`
- Created `MainDispatcherRule` JUnit TestWatcher that swaps `Dispatchers.Main` with `UnconfinedTestDispatcher` before each test and resets it after
- Created `GridViewModelTest` with 9 `@Test` stubs covering all four `GridIntent` reducers (SC-1) and swap list-immutability via `assertNotSame` (SC-2)
- Created `WordRangesTest` as `@RunWith(Parameterized::class)` with 4 cases covering SC-3 wordRanges derivation (single word, two words, three equal words, empty list)
- RED state confirmed: `compileDebugUnitTestKotlin` fails with unresolved references to `GridViewModel` and `GridIntent` — no errors in test infrastructure code itself

## Test Contract for Plan 02 Implementer

Test methods in `GridViewModelTest` that Plan 02 must make pass:

1. `setWordLengthsBuildsFlatTileListWithSequentialIds` — 10 tiles for [7,3], wordRanges = [0..6, 7..9], IDs sequential from 0
2. `setWordLengthsResetsIdsOnRebuild` — after SetWordLengths([5]) then SetWordLengths([3]), IDs are [0,1,2]
3. `typeLetterSetsLetterAtIndex` — TypeLetter(1,'A') on 3-tile grid sets only tiles[1].letter
4. `swapTilesExchangesLettersAtIndices` — SwapTiles(0,2) exchanges letters at those positions
5. `swapTilesProducesNewListInstance` — SwapTiles produces a new List<Tile> object (assertNotSame)
6. `swapTilesIsNoOpWhenSourceIsFixed` — SwapTiles where source is fixed leaves state unchanged
7. `swapTilesIsNoOpWhenTargetIsFixed` — SwapTiles where target is fixed leaves state unchanged
8. `toggleFixedFlipsIsFixedWhenLetterPresent` — ToggleFixed flips isFixed on letter-bearing tile; second toggle flips back
9. `toggleFixedIsNoOpOnEmptySlot` — ToggleFixed on empty tile leaves isFixed=false and letter=null

Test methods in `WordRangesTest` (parameterized — 4 runs × 1 test = 4 test executions):

1. `lengths=[3]` → ranges=[0 until 3]
2. `lengths=[7,3]` → ranges=[0 until 7, 7 until 10]
3. `lengths=[5,5,5]` → ranges=[0 until 5, 5 until 10, 10 until 15]
4. `lengths=[]` → ranges=[]

## Task Commits

Each task was committed atomically:

1. **Task 1: Add lifecycle-viewmodel-ktx dependency and create MainDispatcherRule** - `253f230` (feat)
2. **Task 2: Write failing GridViewModelTest stubs covering SC-1 and SC-2** - `43c8d39` (test)
3. **Task 3: Write failing parameterized WordRangesTest covering SC-3** - `71ad445` (test)

## Files Created/Modified

- `gradle/libs.versions.toml` - Added `lifecycle = "2.10.0"` under [versions] and `lifecycle-viewmodel-ktx` library entry under [libraries]
- `app/build.gradle.kts` - Added `implementation(libs.lifecycle.viewmodel.ktx)` after activity-compose
- `app/src/test/kotlin/com/example/xwordhelper/util/MainDispatcherRule.kt` - JUnit TestWatcher using UnconfinedTestDispatcher
- `app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt` - 9 failing @Test stubs for SC-1 and SC-2
- `app/src/test/kotlin/com/example/xwordhelper/model/WordRangesTest.kt` - 4-case parameterized failing tests for SC-3

## Decisions Made

- `lifecycle-viewmodel-ktx 2.10.0` added as `implementation` (not `testImplementation`) because `ViewModel` is a production dependency; plan specifies this explicitly
- `UnconfinedTestDispatcher` selected (not `StandardTestDispatcher`) because Phase 2 reducers are synchronous — eager execution means `handleIntent` → `uiState.value` assertions work without `advanceUntilIdle()`
- `@Suppress("MagicNumber")` at class level on both test files — test fixture integers (tile indices, word lengths) cannot be meaningfully named; RESEARCH.md Pitfall 4 explicitly calls this out as acceptable

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Created local.properties for worktree with Android SDK path**
- **Found during:** Task 1 (first Gradle task execution)
- **Issue:** The worktree at `.claude/worktrees/agent-a9ea0862e4e0ec88c/` lacked `local.properties` (gitignored); `compileDebugUnitTestKotlin` failed with "SDK location not found"
- **Fix:** Created `local.properties` with `sdk.dir=/home/maxs/Android/Sdk` (same path as main repo's local.properties)
- **Files modified:** `local.properties` (worktree only, gitignored)
- **Verification:** Subsequent Gradle invocations succeeded
- **Committed in:** Not committed (gitignored)

---

**Total deviations:** 1 auto-fixed (1 blocking)
**Impact on plan:** Worktree environment setup — not a plan logic change. No scope creep.

## Issues Encountered

- Worktree environment missing `local.properties` — blocked first Gradle invocation. Resolved by creating the file with the same SDK path as the main repo. This is expected for worktree-based parallel execution.

## Known Stubs

None — this plan creates test stubs intentionally (RED phase). The stubs are the artifact, not a gap. Plan 02 turns them green.

## Next Phase Readiness

- Plan 02 (02-02) can begin immediately — all test contracts are in place
- Plan 02 must create: `Tile.kt`, `GridUiState.kt`, `GridIntent.kt`, `GridViewModel.kt` in the production source tree
- `compileDebugUnitTestKotlin` GREEN is the exit criterion for Plan 02
- `ktlintCheck detekt` already pass on test infrastructure code

---
*Phase: 02-state-model*
*Completed: 2026-05-31*
