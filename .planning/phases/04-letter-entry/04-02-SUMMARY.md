---
phase: 04-letter-entry
plan: 02
subsystem: viewmodel
tags: [kotlin, jetpack-compose, mvi, viewmodel, unit-testing, tdd]

# Dependency graph
requires:
  - phase: 04-letter-entry/04-01
    provides: "Stub handleMoveCursor + handleBackspace reducers and 5 failing unit tests (Wave 0 RED)"
provides:
  - handleMoveCursor reducer: sets cursorIndex when index in tiles.indices, no-op when out of bounds
  - handleBackspace reducer: D-06 semantics — clears cursor tile letter, retreats cursor, or no-op at index 0
  - handleSetWordLengths cursorIndex reset: explicit cursorIndex = 0 on grid rebuild (Pitfall 5)
  - All 5 Plan 01 unit tests GREEN; full test suite green; ktlint + detekt clean
affects: [04-03, 05-drag-and-drop]

# Tech tracking
tech-stack:
  added: []
  patterns:
    - "handleMoveCursor: single if/else expression body — single effective return path, detekt ReturnCount-safe"
    - "handleBackspace: getOrNull guard (?: return state) + return when — exactly 2 returns, detekt ReturnCount-safe"
    - "handleSetWordLengths: explicit cursorIndex = 0 in returned GridUiState to document reset invariant"

key-files:
  created: []
  modified:
    - app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt

key-decisions:
  - "handleMoveCursor uses if/else expression body (not early return) to satisfy detekt ReturnCount max=2"
  - "handleBackspace uses getOrNull ?: return state guard + return when — keeps return count at exactly 2"
  - "cursorIndex = 0 set explicitly in handleSetWordLengths even though default is 0, to document the Pitfall-5 invariant"

patterns-established:
  - "Wave 1 TDD GREEN: implement reducer bodies to turn RED tests green, verify before committing each task"

requirements-completed: [ENTRY-01]

# Metrics
duration: 2min
completed: 2026-06-07
---

# Phase 4 Plan 02: Letter Entry Cursor Reducers Summary

**handleMoveCursor and handleBackspace reducers implemented GREEN using `when`-expression and if/else bodies, turning all 5 Plan 01 failing unit tests green with detekt ReturnCount compliance**

## Performance

- **Duration:** 2 min
- **Started:** 2026-06-07T15:13:21Z
- **Completed:** 2026-06-07T15:15:00Z
- **Tasks:** 2
- **Files modified:** 1

## Accomplishments

- `handleMoveCursor` replaces stub: guarded `if (index in state.tiles.indices)` expression sets `cursorIndex`, single expression body satisfies detekt ReturnCount (max 2)
- `handleBackspace` replaces stub: D-06 semantics via `getOrNull ?: return` guard + `return when` — clears cursor tile when letter present; retreats cursor and clears previous when cursor empty; no-op at index 0 with empty tile
- `handleSetWordLengths` now explicitly resets `cursorIndex = 0` in returned `GridUiState` — closes Pitfall 5 (cursor survives grid rebuild)
- All 5 previously-RED unit tests now PASS; full test suite (29 tests) green; `./gradlew :app:ktlintCheck :app:detekt` exits 0

## Task Commits

Each task was committed atomically:

1. **Task 1: Implement handleMoveCursor reducer** - `53bc998` (feat)
2. **Task 2: Implement handleBackspace reducer and cursorIndex reset** - `74201a7` (feat)

## Files Created/Modified

- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` - handleMoveCursor body, handleBackspace body, cursorIndex reset in handleSetWordLengths

## Decisions Made

- `handleMoveCursor` uses a single `if/else` expression body — no early `return` statements — so the ReturnCount for the function is 1, within detekt's max of 2
- `handleBackspace` uses `getOrNull(cursor) ?: return state` (guard, count = 1) then `return when { ... }` (count = 2), keeping total returns at the detekt limit
- `cursorIndex = 0` set explicitly in `handleSetWordLengths` even though the `GridUiState` default is 0, making the reset invariant self-documenting and robust against future default changes

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Wave 1 complete: `GridViewModel` cursor/backspace reducers are fully unit-tested and correct
- Plan 03 (UI wiring) can now consume `MoveCursor` and `Backspace` intents from `GridScreen` composable without any business-logic risk
- No blockers

---
*Phase: 04-letter-entry*
*Completed: 2026-06-07*
