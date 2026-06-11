---
phase: 10-pre-fill
plan: 01
subsystem: viewmodel
tags: [kotlin, mvi, tdd, pre-fill, grid-intent, unit-tests]

requires:
  - phase: 09-parser-foundation
    provides: ParseSmartInput output (ParsedInput with letters and lengths)

provides:
  - SetWordLengths intent extended with initialLetters: List<Char>
  - handleSetWordLengths distributes letters left-to-right into tile slots
  - Surplus letters discarded, deficit slots padded with null
  - keyboardRequested = false when letters provided; true for numeric-only
  - cursorIndex positioned at first empty tile (minOf(letters.size, tiles.size - 1))
  - Auto-save new session persists pre-filled tiles (not empty list)
  - 7 new unit tests covering all pre-fill behaviour (GREEN)

affects: [10-02, 10-03, GridScreen, GridViewModel callers]

tech-stack:
  added: []
  patterns:
    - "TDD red-green: write failing tests before implementation"
    - "initialLetters default emptyList preserves backward compatibility with all existing call sites"
    - "flatMapIndexed with rangeStart + slotIndex as flat index for multi-word left-to-right distribution"
    - "Synchronous tile computation hoisted above viewModelScope.launch to allow capture by coroutine save block"

key-files:
  created: []
  modified:
    - app/src/main/kotlin/com/example/xwordhelper/intent/GridIntent.kt
    - app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt
    - app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt

key-decisions:
  - "D-10: One intent for one user action — initialLetters added to SetWordLengths, no separate PrefillTiles intent"
  - "D-11: keyboardRequested = initialLetters.isEmpty() — keyboard suppressed when letters provided"
  - "D-12: cursorIndex = minOf(initialLetters.size, tiles.size - 1) — cursor at first empty tile or last tile if all filled"
  - "D-15/INPUT-09: Pre-filled tiles have isFixed = false — user can drag/fix freely after pre-fill"
  - "D-16: Auto-save new session uses fromTileList(tiles) not emptyList() — pre-fill is persisted"
  - "Pre-existing detekt LongMethod in GridScreen.kt (87 lines) is out of scope — deferred to deferred-items.md"

patterns-established:
  - "Pattern: tiles computed synchronously before viewModelScope.launch so coroutine capture is safe"
  - "Pattern: initialLetters.getOrNull(flatIndex) handles both surplus (never read) and deficit (null) in one expression"

requirements-completed: [INPUT-01, INPUT-04, INPUT-07, INPUT-08, INPUT-09, INPUT-10]

duration: 3min
completed: 2026-06-11
---

# Phase 10 Plan 01: Pre-fill Intent & ViewModel Summary

**SetWordLengths extended with initialLetters; handleSetWordLengths distributes letters left-to-right across tile slots with surplus discard, deficit null-padding, keyboard suppression, and auto-save of pre-filled session**

## Performance

- **Duration:** 3 min
- **Started:** 2026-06-11T07:27:55Z
- **Completed:** 2026-06-11T07:30:40Z
- **Tasks:** 3 (TDD: intent extension, RED tests, GREEN implementation)
- **Files modified:** 3

## Accomplishments
- Extended `GridIntent.SetWordLengths` with `initialLetters: List<Char> = emptyList()` — all existing call sites compile unchanged
- Implemented letter distribution: `initialLetters.getOrNull(flatIndex)` handles both surplus (skipped) and deficit (null) in a single expression
- 7 new unit tests covering all pre-fill scenarios: fills left-to-right, surplus discard, deficit null-pad, tiles unfixed, keyboard suppressed, numeric regression guard, cursor at first empty tile
- Auto-save new session now persists pre-filled tiles (changed from `fromTileList(emptyList())`)

## Task Commits

1. **Task 1: Extend SetWordLengths intent with initialLetters** - `6eb47bc` (feat)
2. **Task 2: RED — failing pre-fill tests** - `e263214` (test)
3. **Task 3: GREEN — distribute letters in handleSetWordLengths** - `1095c39` (feat)

## Files Created/Modified
- `app/src/main/kotlin/com/example/xwordhelper/intent/GridIntent.kt` — Added `val initialLetters: List<Char> = emptyList()` to SetWordLengths
- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` — Updated handleSetWordLengths: signature, tile-build loop, return statement, auto-save
- `app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt` — 7 new pre-fill tests

## Decisions Made
- D-10: No separate `PrefillTiles` intent — `initialLetters` is an optional field on `SetWordLengths`. Keeps the event model clean (one user action = one intent).
- D-11: `keyboardRequested = initialLetters.isEmpty()` — keyboard opens only for numeric-only input.
- D-12: Cursor sits at `minOf(initialLetters.size, tiles.size - 1)` — points at first empty tile if deficit, last tile if all filled.
- Tiles computation hoisted above `viewModelScope.launch` block so the same `tiles` val is captured by the coroutine save (D-16).

## Deviations from Plan

None - plan executed exactly as written.

Pre-existing detekt `LongMethod` violation in `GridScreen.kt` (87 lines, threshold 60) was discovered during lint run. This is out of scope for this plan (no changes to GridScreen.kt). Logged to `deferred-items.md`.

## Issues Encountered
- detekt reported `LongMethod` on `GridScreen.kt` — confirmed pre-existing by `git diff` showing zero changes to that file. Out of scope, logged as deferred item.

## Known Stubs
None — all pre-fill logic is fully wired in the ViewModel.

## User Setup Required
None - no external service configuration required.

## Next Phase Readiness
- Phase 10 Plan 02 can connect `ParseSmartInput` output to `SetWordLengths(letters, initialLetters)` dispatch in the UI layer
- All ViewModel logic for pre-fill is complete and tested
- No blockers

---
*Phase: 10-pre-fill*
*Completed: 2026-06-11*
