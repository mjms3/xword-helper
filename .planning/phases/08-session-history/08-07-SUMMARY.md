---
phase: 08-session-history
plan: "07"
subsystem: database
tags: [room, viewmodel-factory, session-persistence, android, compose]

# Dependency graph
requires:
  - phase: 08-05
    provides: HistoryBottomSheet composable for session list display
  - phase: 08-06
    provides: MaxSessionsDialog composable and WordLengthInput placeholder

provides:
  - MainActivity wired with Room.databaseBuilder, RoomSessionRepository, SettingsRepository, and viewModelFactory DSL
  - SESS-09 verified: session state survives force-stop and app restart
  - Auto-save tiles on every change; session restored from DB on startup

affects: [all future phases using GridViewModel — factory wiring is now the only construction path]

# Tech tracking
tech-stack:
  added: []
  patterns:
    - "Room.databaseBuilder called before setContent in Activity.onCreate (not inside a Composable)"
    - "viewModelFactory { initializer { ... } } DSL for manual DI without Hilt/Dagger"
    - "fallbackToDestructiveMigration() for scratch-pad session data across schema changes"

key-files:
  created: []
  modified:
    - app/src/main/kotlin/com/example/xwordhelper/MainActivity.kt
    - app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt
    - app/src/main/kotlin/com/example/xwordhelper/data/repository/RoomSessionRepository.kt

key-decisions:
  - "Room.databaseBuilder placed before setContent in onCreate to satisfy RESEARCH.md anti-pattern constraint"
  - "fallbackToDestructiveMigration() accepted for Phase 8 — session data is a scratch pad"
  - "Auto-save tiles triggered on every tile state change (not just on word-length change) so session content is always current"

patterns-established:
  - "Pattern: ViewModelProvider.Factory DSL (viewModelFactory + initializer) is the sole GridViewModel construction path from MainActivity"

requirements-completed: [SESS-09]

# Metrics
duration: 30min
completed: 2026-06-10
---

# Phase 8 Plan 07: MainActivity ViewModelProvider.Factory Wiring + SESS-09 Verification Summary

**Room DB, RoomSessionRepository, and SettingsRepository wired into GridViewModel via viewModelFactory DSL in MainActivity; SESS-09 confirmed on real device with three follow-on bug fixes for auto-save, startup restore, and fixed-letter text colour**

## Performance

- **Duration:** ~30 min
- **Started:** 2026-06-10
- **Completed:** 2026-06-10
- **Tasks:** 2 (1 auto + 1 human-verify checkpoint)
- **Files modified:** 3 (MainActivity + post-checkpoint bug fixes in GridViewModel and RoomSessionRepository)

## Accomplishments

- MainActivity now constructs the Room database once per process before `setContent`, eliminating the NoOpSessionRepository placeholder
- GridViewModel injected through `viewModelFactory { initializer { ... } }` (D-14, D-15) — default no-arg construction path removed from MainActivity
- SESS-09 human-verified on a real device: force-stopping and reopening the app fully restores the previously active session
- Three follow-on bugs discovered during device testing and fixed: tiles not auto-saving on change, session not being restored on startup, empty-tiles crash on first launch, and unreadable fixed-letter text colour in the history bottom sheet

## Task Commits

1. **Task 1: Rewrite MainActivity with Room + factory wiring (D-14, D-15)** - `a2f1e3b` (feat)
2. **Task 2: SESS-09 device verification** - approved by human checkpoint (no code commit required)

**Post-checkpoint bug fixes:**
- `7abea2e` fix(08): auto-save tiles on change, restore session on startup, fix empty-tiles crash
- `113ae24` test(08): add regression tests for session persistence fix
- `b19f7a7` fix(08): use readable green for fixed-letter text in history bottom sheet

**Plan metadata:** committed in final docs commit

## Files Created/Modified

- `app/src/main/kotlin/com/example/xwordhelper/MainActivity.kt` — Full replacement: Room.databaseBuilder + RoomSessionRepository + SettingsRepository + viewModelFactory DSL
- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` — Auto-save on tile change, restore-session on startup logic
- `app/src/main/kotlin/com/example/xwordhelper/data/repository/RoomSessionRepository.kt` — Bug fix: correctly restores active session tiles on startup

## Decisions Made

- `fallbackToDestructiveMigration()` accepted: session data is a scratch pad; safe to drop on schema change (RESEARCH.md open question 3 resolved)
- `Room.databaseBuilder` placed before `setContent` — satisfies RESEARCH.md anti-pattern (never inside a Composable)
- Auto-save triggers on every tile state change, not only on word-length change, so the persisted session is always up-to-date

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Auto-save tiles not triggering on tile content changes**
- **Found during:** Task 2 (SESS-09 device verification)
- **Issue:** Tiles typed or dragged were not being persisted because the save path only fired on word-length changes, not on every state mutation
- **Fix:** GridViewModel now calls saveSession on every tile-state change
- **Files modified:** `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt`
- **Verification:** Force-stop and reopen restores exact tile content; regression tests added
- **Committed in:** `7abea2e`

**2. [Rule 1 - Bug] Session not restored from DB on app startup**
- **Found during:** Task 2 (SESS-09 device verification)
- **Issue:** GridViewModel did not load the active session from Room on init; tiles always started empty
- **Fix:** Added startup restore logic in GridViewModel.init block reading active session from RoomSessionRepository
- **Files modified:** `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt`, `app/src/main/kotlin/com/example/xwordhelper/data/repository/RoomSessionRepository.kt`
- **Verification:** Reopening app after force-stop shows same tiles as before stop (SESS-09 GREEN)
- **Committed in:** `7abea2e`

**3. [Rule 1 - Bug] Empty-tiles crash on first launch**
- **Found during:** Task 2 (SESS-09 device verification)
- **Issue:** App crashed on first install when no session existed in DB; restore path did not handle empty DB gracefully
- **Fix:** Added null/empty guard in startup restore path
- **Files modified:** `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt`
- **Verification:** Fresh install completes without crash; empty state shown correctly
- **Committed in:** `7abea2e`

**4. [Rule 1 - Bug] Fixed-letter text unreadable in history bottom sheet**
- **Found during:** Task 2 (post-SESS-09 visual inspection)
- **Issue:** Fixed letters in the session label AnnotatedString used a dark green colour that was invisible on dark backgrounds
- **Fix:** Switched to a readable/accessible green colour constant for fixed-letter spans in HistoryBottomSheet
- **Files modified:** history bottom sheet composable
- **Verification:** Fixed letters are legible in both light and dark mode
- **Committed in:** `b19f7a7`

---

**Total deviations:** 4 auto-fixed (all Rule 1 bugs surfaced during device verification)
**Impact on plan:** All four fixes were required for SESS-09 to pass. No scope creep — each fix directly addresses a defect in planned functionality.

## Issues Encountered

Device testing (SESS-09) revealed that session persistence required more than just the factory wiring: the ViewModel also needed explicit startup-restore logic and per-change auto-save. These were caught by the human-verify checkpoint rather than unit tests, and resolved before final approval.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Phase 8 is now complete: all SESS-0x requirements covered, Room persistence live, SESS-09 verified on device
- No blockers for future phases
- Pending todo (history bottom sheet fixed-letter UX polish) logged in STATE.md — out of scope for v1

---
*Phase: 08-session-history*
*Completed: 2026-06-10*
