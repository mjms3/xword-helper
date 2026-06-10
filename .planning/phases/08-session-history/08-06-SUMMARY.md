---
phase: 08-session-history
plan: "06"
subsystem: ui
tags: [dialog, settings, placeholder, compose]
dependency_graph:
  requires: [08-04]
  provides: [MaxSessionsDialog composable, updated WordLengthInput placeholder]
  affects: [GridScreen, WordLengthInput]
tech_stack:
  added: []
  patterns: [AlertDialog with Slider, StateFlow.collectAsStateWithLifecycle]
key_files:
  created:
    - app/src/main/kotlin/com/example/xwordhelper/ui/MaxSessionsDialog.kt
  modified:
    - app/src/main/kotlin/com/example/xwordhelper/ui/WordLengthInput.kt
    - app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt
decisions:
  - D-07 implemented: AlertDialog with Slider range 3-50 for max session count
  - D-10 implemented: WordLengthInput placeholder updated to "New session (e.g. 7,3)"
metrics:
  duration_minutes: 2
  completed_date: "2026-06-10"
  tasks_completed: 2
  files_changed: 3
---

# Phase 8 Plan 06: MaxSessionsDialog and Placeholder Update Summary

MaxSessionsDialog composable with 3-50 slider and WordLengthInput "New session" placeholder; stub removed from GridScreen.

## Tasks Completed

| Task | Name | Commit | Files |
|------|------|--------|-------|
| 1 | Create MaxSessionsDialog.kt; update WordLengthInput placeholder (D-07, D-10) | a39d7ac | MaxSessionsDialog.kt (created), WordLengthInput.kt (placeholder updated) |
| 2 | Update GridScreen — replace MaxSessionsDialogStub; collect maxSessions from ViewModel | f66b168 | GridScreen.kt (stub removed, real dialog wired) |

## What Was Built

### MaxSessionsDialog.kt (new)

An `AlertDialog` composable with a `Slider` control (range 3-50, 46 discrete steps). Shows live count text ("Store up to N sessions"), OK and Cancel buttons. OK button calls `onMaxSessionsChanged` with the rounded slider value then calls `onDismiss`. Cancel calls `onDismiss` only. Local `mutableFloatStateOf` tracks slider position so changes are visible before confirmation.

### WordLengthInput.kt (updated)

Changed `INPUT_PLACEHOLDER` from `"e.g. 7,3"` to `"New session (e.g. 7,3)"` — one constant, no other changes.

### GridScreen.kt (updated)

- Replaced `MaxSessionsDialogStub(...)` call with `MaxSessionsDialog(...)`
- Removed the `MaxSessionsDialogStub` private function (14 lines)
- Removed now-unused `AlertDialog` and `TextButton` imports
- `maxSessions` was already collected from `viewModel.maxSessionsFlow` in plan 08-04; no ViewModel changes needed

## Deviations from Plan

None — plan executed exactly as written.

Note: GridViewModel already exposed `maxSessionsFlow: StateFlow<Int>` and `setMaxSessions(n: Int)` from plan 08-03/08-04. No ViewModel changes were required in Task 2 (plan anticipated this possibility under "if not already present").

## Known Stubs

None. All plan deliverables are fully wired.

## Pre-existing Test Failures (out of scope)

`HistoryBottomSheetTest` has 2 pre-existing failures (`activeSessionRowHasDistinctTestTag`, `sessionRowDisplaysWordLengthsLabel`) that existed before this plan's changes. Verified by stashing Task 2 changes — same failures present. These are tracked for the plan that implements `HistoryBottomSheet`.

## Self-Check

Files created/modified:
- [x] app/src/main/kotlin/com/example/xwordhelper/ui/MaxSessionsDialog.kt — FOUND
- [x] app/src/main/kotlin/com/example/xwordhelper/ui/WordLengthInput.kt — FOUND (placeholder updated)
- [x] app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt — FOUND (stub removed)

Commits:
- [x] a39d7ac — feat(08-06): create MaxSessionsDialog and update WordLengthInput placeholder
- [x] f66b168 — feat(08-06): replace MaxSessionsDialogStub with real MaxSessionsDialog in GridScreen
