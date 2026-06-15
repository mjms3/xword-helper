---
phase: quick-260615-cyg
plan: 01
subsystem: viewmodel
tags: [bugfix, tdd, fixed-tiles, reducer]
dependency_graph:
  requires: []
  provides: [fixed-tile protection in handleTypeLetter and handleBackspace]
  affects: [GridViewModel.kt, GridViewModelTest.kt]
tech_stack:
  added: []
  patterns: [takeIf-chain guard matching existing getOrNull pattern, if/else expression body for handleBackspace to stay within detekt ReturnCount=2]
key_files:
  created: []
  modified:
    - app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt
    - app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt
decisions:
  - handleTypeLetter guard: getOrNull?.takeIf { !it.isFixed } ?: return combines OOB and isFixed checks into 1 return, leaving exactly 2 total (within detekt ReturnCount limit)
  - handleBackspace guard: if (currentTile.isFixed) ... else ... expression body avoids a third return statement
metrics:
  duration: 3 minutes
  completed_date: "2026-06-15"
  tasks_completed: 3
  files_modified: 2
---

# Quick 260615-cyg: Fixed-Tile Bug Fix Summary

**One-liner:** `isFixed` guards added to `handleTypeLetter` (via `takeIf` chain) and `handleBackspace` (via `if/else` expression), protecting fixed tiles from overwrite and clearing while preserving cursor retreat.

## Tasks Completed

| Task | Name | Commit | Files |
|------|------|--------|-------|
| 1 | RED — add failing fixed-tile protection tests | 2257da1 | GridViewModelTest.kt |
| 2 | GREEN — guard handleTypeLetter and handleBackspace | deccebb | GridViewModel.kt |
| 3 | Verify lint and full unit-test suite stay green | 5101453 | GridViewModel.kt |

## What Was Built

Fixed two reducers in `GridViewModel.kt` that were missing `isFixed` guards, allowing fixed tiles to be silently overwritten by `TypeLetter` and cleared by `Backspace`.

**`handleTypeLetter`:** Changed `if (index !in state.tiles.indices) return state` to `val target = state.tiles.getOrNull(index)?.takeIf { !it.isFixed } ?: return state`. This merges the out-of-bounds check and the `isFixed` check into a single expression, keeping the return count at exactly 2.

**`handleBackspace`:** Added `if (currentTile.isFixed) { state.copy(cursorIndex = newCursor) } else { ... }` expression. When the current tile is fixed, the cursor still retreats past it but the letter is preserved. This uses an `if/else` expression body (not an early return) so the return count stays at 2.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] detekt ReturnCount violation in initial handleTypeLetter implementation**
- **Found during:** Task 3
- **Issue:** The initial GREEN implementation used `getOrNull ?: return` followed by `if (target.isFixed) return` — 3 return statements, exceeding the detekt limit of 2
- **Fix:** Replaced with `getOrNull?.takeIf { !it.isFixed } ?: return` — collapses both guards into a single return statement, bringing the total to 2
- **Files modified:** `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt`
- **Commit:** 5101453

## Known Stubs

None.

## Self-Check: PASSED

- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` — FOUND
- `app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt` — FOUND
- Commit 2257da1 — FOUND
- Commit deccebb — FOUND
- Commit 5101453 — FOUND
