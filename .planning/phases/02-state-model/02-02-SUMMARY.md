---
phase: 02-state-model
plan: 02
subsystem: state-model
tags: [kotlin, viewmodel, mvi, stateflow, tdd-green, reducer]

# Dependency graph
requires:
  - phase: 02-01
    provides: failing test stubs for GridViewModelTest (9 tests) and WordRangesTest (4 parameterized tests)
provides:
  - Tile(id, letter, isFixed) data class — D-04
  - GridUiState(tiles, wordRanges, wordLengths) data class — D-01, D-02
  - GridIntent sealed class with 4 subtypes — D-07, D-08
  - GridViewModel MVI ViewModel with handleIntent + uiState StateFlow — D-06
  - All 14 unit tests GREEN (9 GridViewModelTest + 4 WordRangesTest + 1 ExampleViewModelTest)
affects: [03-grid-rendering, 04-letter-input, 05-drag-drop, 06-fix-unfix]

# Tech tracking
tech-stack:
  added: []
  patterns:
    - "MVI reducer: handleIntent(intent) → mutableUiState.value = reduce(state, intent)"
    - "Immutable list mutation: toMutableList().also { it[idx] = ... }.toList()"
    - "detekt ReturnCount compliance: combine multiple guard conditions into single swapBlocked boolean"
    - "getOrNull(index) for combined OOB + null guard in handleToggleFixed"

key-files:
  created:
    - app/src/main/kotlin/com/example/xwordhelper/model/Tile.kt
    - app/src/main/kotlin/com/example/xwordhelper/model/GridUiState.kt
    - app/src/main/kotlin/com/example/xwordhelper/intent/GridIntent.kt
    - app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt
  modified: []

key-decisions:
  - "detekt ReturnCount (limit 2): handleSwapTiles combined 3 early returns into single swapBlocked boolean; handleToggleFixed used getOrNull to merge OOB + letter==null guard into single return"
  - "SwapTiles immutability: toMutableList().also{}.toList() always produces new List<Tile> instance — assertNotSame passes (D-09)"
  - "computeWordRanges is private to ViewModel — WordRangesTest exercises it indirectly through handleIntent(SetWordLengths) which is the correct MVI contract"

# Metrics
duration: 4min
completed: 2026-05-31
---

# Phase 02 Plan 02: State Model Implementation Summary

**TDD GREEN phase: Tile, GridUiState, GridIntent, GridViewModel implemented — all 14 unit tests pass (9 GridViewModelTest + 4 WordRangesTest + 1 ExampleViewModelTest); ktlintCheck and detekt clean; BUILD SUCCESSFUL**

## Performance

- **Duration:** 4 min
- **Started:** 2026-05-31T07:43:10Z
- **Completed:** 2026-05-31T07:47:21Z
- **Tasks:** 2
- **Files modified:** 4

## Accomplishments

- Created `Tile.kt` — data class with `id: Int`, `letter: Char?`, `isFixed: Boolean` satisfying D-04
- Created `GridUiState.kt` — data class with default-empty `tiles`, `wordRanges`, `wordLengths` satisfying D-01, D-02; `GridUiState()` constructs valid empty state
- Created `GridIntent.kt` — sealed class with exactly 4 nested data classes: `SetWordLengths`, `TypeLetter`, `SwapTiles`, `ToggleFixed` satisfying D-07, D-08
- Created `GridViewModel.kt` — MVI ViewModel with `MutableStateFlow<GridUiState>` backing field, `StateFlow<GridUiState>` public surface, and `handleIntent()` dispatching to `reduce()`
- All four reducers implemented with correct invariants:
  - `handleSetWordLengths`: rebuilds flat tile list with sequential IDs from 0, computes wordRanges (D-05)
  - `handleTypeLetter`: copies tile at index with new letter; silent no-op on OOB
  - `handleSwapTiles`: combined guard (same-index, OOB, either fixed → no-op); immutable reconstruction via toMutableList().also{}.toList() (D-09, D-10)
  - `handleToggleFixed`: getOrNull + letter==null guard → no-op on empty slot (D-11); flips isFixed otherwise
- ktlintFormat applied, ktlintCheck clean, detekt clean (including ReturnCount compliance)

## Test Results

```
ExampleViewModelTest  — 1 test,  0 failures
GridViewModelTest     — 9 tests, 0 failures
WordRangesTest        — 4 tests, 0 failures (parameterized, 4 cases)

Total: 14 tests, 0 failures — BUILD SUCCESSFUL
```

## Success Criteria Verification

- **SC-1:** All four GridIntent reducer behaviors covered by passing tests — TypeLetter, SwapTiles, SwapTiles-fixed-no-op, ToggleFixed: PASS
- **SC-2:** `swapTilesProducesNewListInstance` (assertNotSame) — PASS; toMutableList().also{}.toList() always produces new object
- **SC-3:** WordRangesTest 4 parameterized cases ([3], [7,3], [5,5,5], []) — PASS
- **SC-4:** GridUiState carries `tiles + wordRanges + wordLengths`; any Phase 3 composable can render and gesture using only these fields — verified by code review

## File Tree

```
app/src/main/kotlin/com/example/xwordhelper/
├── MainActivity.kt               (existing)
├── intent/
│   └── GridIntent.kt             (new — sealed class, 4 subtypes)
├── model/
│   ├── GridUiState.kt            (new — data class with 3 fields)
│   └── Tile.kt                   (new — data class with 3 fields)
└── viewmodel/
    └── GridViewModel.kt          (new — MVI ViewModel, 110 lines)
```

## Task Commits

1. **Task 1: Implement Tile, GridUiState, GridIntent** — `0692b9c` (feat)
2. **Task 2: Implement GridViewModel — turn tests GREEN** — `c216587` (feat)

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Refactored reducers to satisfy detekt ReturnCount limit of 2**
- **Found during:** Task 2 (detekt run after initial implementation)
- **Issue:** `handleSwapTiles` had 4 return statements; `handleToggleFixed` had 3 return statements. Default detekt `ReturnCount` rule allows max 2.
- **Fix:** Combined `handleSwapTiles` guards into single `swapBlocked` boolean (OOB, same-index, either-fixed); refactored `handleToggleFixed` to use `getOrNull(index)` which merges OOB and empty-slot guard into one conditional
- **Tests verified still passing:** Yes — all 14 tests GREEN after refactor
- **Files modified:** `GridViewModel.kt`
- **Committed in:** `c216587`

---

**2. [Rule 3 - Blocking] Created local.properties for worktree**
- **Found during:** Pre-task environment setup
- **Issue:** Worktree lacked `local.properties` (gitignored); Android SDK location unavailable to Gradle
- **Fix:** Created `local.properties` with `sdk.dir=/home/maxs/Android/Sdk` matching main repo
- **Files modified:** `local.properties` (gitignored, not committed)

---

**Total deviations:** 2 auto-fixed (1 correctness, 1 blocking environment)

## Known Stubs

None — all fields are wired and computed. `wordRanges` is derived from `wordLengths` on every `SetWordLengths` call. No placeholder values or TODO-marked logic.

## Self-Check

## Self-Check: PASSED

- `app/src/main/kotlin/com/example/xwordhelper/model/Tile.kt` — FOUND
- `app/src/main/kotlin/com/example/xwordhelper/model/GridUiState.kt` — FOUND
- `app/src/main/kotlin/com/example/xwordhelper/intent/GridIntent.kt` — FOUND
- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` — FOUND
- Commit `0692b9c` — FOUND
- Commit `c216587` — FOUND
- 14 tests passing, 0 failures — CONFIRMED
- ktlintCheck clean — CONFIRMED
- detekt clean — CONFIRMED
- BUILD SUCCESSFUL — CONFIRMED

---
*Phase: 02-state-model*
*Completed: 2026-05-31*
