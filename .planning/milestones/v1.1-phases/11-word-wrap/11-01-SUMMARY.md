---
phase: 11-word-wrap
plan: 01
subsystem: ui
tags: [kotlin, compose, unit-testing, junit4, word-wrap, arithmetic]

# Dependency graph
requires: []
provides:
  - Pure function computeTilesPerRow(availableWidth, tileSizeDp, gap): Int with floor-division + clamp-to-1
  - Pure function computeRowChunks(wordTileIndices, tilesPerRow): List<List<Int>> for natural left-to-right chunking
  - Full unit test suite (9 JVM tests, no Robolectric, no Compose runtime)
affects: [11-02-TileGrid-wrap-integration]

# Tech tracking
tech-stack:
  added: []
  patterns:
    - Pure Kotlin arithmetic helpers in ui package, internal visibility, no Compose runtime imports
    - @file:Suppress("MagicNumber") at top of both production and test file for dp/numeric literals

key-files:
  created:
    - app/src/main/kotlin/com/example/xwordhelper/ui/WordWrap.kt
    - app/src/test/kotlin/com/example/xwordhelper/ui/WordWrapTest.kt
  modified: []

key-decisions:
  - "computeTilesPerRow uses .value float arithmetic then .toInt() (floor) then coerceAtLeast(1) — matches D-03 formula exactly"
  - "computeRowChunks delegates to Kotlin stdlib chunked() with a coerceAtLeast(1) guard — single expression body avoids detekt ReturnCount"
  - "No Compose runtime import in WordWrap.kt: only androidx.compose.ui.unit.Dp required for type signature"

patterns-established:
  - "TDD RED-GREEN: write failing test first; ktlintFormat before commit to satisfy pre-commit hook"

requirements-completed: [WRAP-01, WRAP-02]

# Metrics
duration: 2min
completed: 2026-06-11
---

# Phase 11 Plan 01: Word Wrap Arithmetic Summary

**Pure computeTilesPerRow and computeRowChunks functions with 9 JVM unit tests, enabling verifiable wrap math without Compose runtime**

## Performance

- **Duration:** 2 min
- **Started:** 2026-06-11T11:36:08Z
- **Completed:** 2026-06-11T11:38:06Z
- **Tasks:** 2 (TDD RED + GREEN)
- **Files modified:** 2

## Accomplishments

- Created `WordWrap.kt` with two pure internal functions covering D-03 (tilesPerRow) and D-04 (row chunking)
- Created `WordWrapTest.kt` with 9 JVM unit tests asserting the full behavior contract
- All 9 tests pass GREEN; ktlint and detekt clean with zero violations

## Task Commits

Each task was committed atomically:

1. **Task 1: RED — write failing WordWrapTest** - `9c7f21a` (test)
2. **Task 2: GREEN — implement WordWrap.kt** - `5950174` (feat)

_TDD: test commit before implementation commit, as required by CLAUDE.md_

## Files Created/Modified

- `app/src/main/kotlin/com/example/xwordhelper/ui/WordWrap.kt` - Pure arithmetic functions: computeTilesPerRow and computeRowChunks
- `app/src/test/kotlin/com/example/xwordhelper/ui/WordWrapTest.kt` - 9 JVM unit tests covering all behavior cases

## Decisions Made

- `computeTilesPerRow` uses `.value` float arithmetic then `.toInt()` (which truncates, giving floor for positive values) followed by `coerceAtLeast(1)` — exactly matches the D-03 formula `floor((width+gap)/(tile+gap))` while handling the narrow-width edge case
- `computeRowChunks` delegates entirely to Kotlin stdlib `chunked()` with a `coerceAtLeast(1)` guard on `tilesPerRow` — the empty list case is handled for free since `emptyList<Int>().chunked(n)` returns `emptyList()`
- Only `Dp` imported in production file (not `dp`) since the functions only accept and process `Dp` type values, not construct literals

## Deviations from Plan

None — plan executed exactly as written.

The only minor handling was ktlintFormat auto-correcting a blank line inside the class body (pre-commit hook caught it on the first attempt); this is the established project pattern from prior phases.

## Issues Encountered

- ktlint pre-commit hook blocked the initial RED commit: "Class body should not start with blank line" in `WordWrapTest.kt`. Resolved by running `./gradlew :app:ktlintFormat` as per the established project pattern. No impact on plan.

## Known Stubs

None — both functions are fully implemented with correct logic wired.

## Next Phase Readiness

- `computeTilesPerRow` and `computeRowChunks` are ready to be imported by Plan 11-02 (`TileGrid` wrap integration)
- Both functions are `internal` visibility — accessible from `TileGrid` in the same package (`com.example.xwordhelper.ui`)
- The flat-index-preservation property verified by `preservesFlatIndicesForSecondWord` test gives confidence for compose-dnd cross-row drag

## Self-Check: PASSED

- FOUND: `app/src/main/kotlin/com/example/xwordhelper/ui/WordWrap.kt`
- FOUND: `app/src/test/kotlin/com/example/xwordhelper/ui/WordWrapTest.kt`
- FOUND: `.planning/phases/11-word-wrap/11-01-SUMMARY.md`
- FOUND commit: `9c7f21a` (RED test)
- FOUND commit: `5950174` (GREEN implementation)

---
*Phase: 11-word-wrap*
*Completed: 2026-06-11*
