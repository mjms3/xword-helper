---
phase: 08-session-history
plan: 02
subsystem: testing
tags: [room, datastore, kotlin, tdd, robolectric, turbine, coroutines]

# Dependency graph
requires:
  - phase: 08-01
    provides: SessionEntity, SessionDao, AppDatabase, SessionRepository interface, SettingsRepository, DEFAULT_MAX_SESSIONS constant
provides:
  - FakeSessionRepository: complete in-memory test double for all 5 SessionRepository methods
  - FakeSettingsRepository: MutableStateFlow wrapper for maxSessions setting
  - SessionDaoTest: 5 GREEN tests for SESS-02 (DAO insert/observe/delete/getById/getOldest)
  - SettingsRepositoryTest: 2 GREEN tests for SESS-06 (DataStore read/write roundtrip)
  - SessionIntentsTest: 5 RED tests for SESS-01/03/04/05/09 (awaiting 08-04 GridViewModel constructor)
  - HistoryBottomSheetTest: 2 RED tests for SESS-07/08 (awaiting 08-05 HistoryBottomSheet composable)
affects:
  - 08-03 (ViewModel intent implementation will turn SessionIntentsTest GREEN)
  - 08-04 (GridViewModel session constructor required by SessionIntentsTest)
  - 08-05 (HistoryBottomSheet composable required by HistoryBottomSheetTest)

# Tech tracking
tech-stack:
  added: []
  patterns:
    - "FakeRepository pattern: in-memory MutableList + MutableStateFlow for all interface methods"
    - "Room in-memory test: inMemoryDatabaseBuilder + allowMainThreadQueries in @Before setup"
    - "DataStore test: PreferenceDataStoreFactory.create() with TestScope + TemporaryFolder"
    - "flow.first() for single-emission DataStore collection in runTest (avoids UncompletedCoroutinesError)"
    - "RED compile errors as intentional TDD signal: tests referencing non-existent types confirm RED phase"

key-files:
  created:
    - app/src/test/kotlin/com/example/xwordhelper/data/FakeSessionRepository.kt
    - app/src/test/kotlin/com/example/xwordhelper/data/FakeSettingsRepository.kt
    - app/src/test/kotlin/com/example/xwordhelper/data/SessionDaoTest.kt
    - app/src/test/kotlin/com/example/xwordhelper/data/SettingsRepositoryTest.kt
    - app/src/test/kotlin/com/example/xwordhelper/viewmodel/SessionIntentsTest.kt
    - app/src/test/kotlin/com/example/xwordhelper/ui/HistoryBottomSheetTest.kt
  modified: []

key-decisions:
  - "flow.first() used instead of collect { ...; return@collect } for DataStore tests — collect pattern leaves an uncompleted coroutine that causes UncompletedCoroutinesError in runTest"
  - "@file:OptIn(ExperimentalCoroutinesApi::class) added to SettingsRepositoryTest for UnconfinedTestDispatcher"
  - "FakeSessionRepository uses MutableStateFlow.value assignment (not emit) for synchronous state updates — safe because FakeSettingsRepository is test-only and doesn't need backpressure"

patterns-established:
  - "Pattern: FakeSessionRepository as complete working in-memory double (not stub) — required so ViewModel tests in 08-04 can verify session behavior without Room"
  - "Pattern: RED compile errors are intentional TDD artifacts — SessionIntentsTest and HistoryBottomSheetTest reference non-existent types that plans 08-04/08-05 will create"

requirements-completed: [SESS-01, SESS-02, SESS-03, SESS-04, SESS-05, SESS-06, SESS-07, SESS-08]

# Metrics
duration: 9min
completed: 2026-06-09
---

# Phase 08 Plan 02: Wave 0 RED Test Scaffolds Summary

**Five TDD test files with working fakes — SessionDaoTest and SettingsRepositoryTest GREEN; SessionIntentsTest and HistoryBottomSheetTest RED with correct unresolved-reference compile errors confirming TDD scaffold**

## Performance

- **Duration:** 9 min
- **Started:** 2026-06-09T21:03:34Z
- **Completed:** 2026-06-09T21:12:37Z
- **Tasks:** 2
- **Files modified:** 6

## Accomplishments

- Created FakeSessionRepository with complete in-memory implementation (MutableList + MutableStateFlow, auto-incrementing IDs, all 5 interface methods)
- Created FakeSettingsRepository as simple MutableStateFlow wrapper; SessionDaoTest (5 tests) and SettingsRepositoryTest (2 tests) both pass GREEN
- Created SessionIntentsTest (5 tests) and HistoryBottomSheetTest (2 tests) as RED compile-error scaffolds; errors are on GridViewModel constructor params, sessionsFlow, activeSessionId, SwitchSession/DeleteSession intents, and HistoryBottomSheet composable — all correctly unresolved until plans 08-04/08-05

## Task Commits

Each task was committed atomically:

1. **Task 1: FakeSessionRepository + SessionDaoTest + SettingsRepositoryTest (GREEN)** - `d0e5e99` (test)
2. **Task 2: SessionIntentsTest + HistoryBottomSheetTest (RED) + FakeSettingsRepository** - `256e2d6` (test)

## Files Created/Modified

- `app/src/test/kotlin/com/example/xwordhelper/data/FakeSessionRepository.kt` - Complete in-memory SessionRepository double; MutableStateFlow emits sorted list on every mutation
- `app/src/test/kotlin/com/example/xwordhelper/data/FakeSettingsRepository.kt` - Simple MutableStateFlow wrapper for maxSessions; used by SessionIntentsTest
- `app/src/test/kotlin/com/example/xwordhelper/data/SessionDaoTest.kt` - 5 tests for DAO: insert+observe, delete, getById, getOldest, null-for-missing; all GREEN
- `app/src/test/kotlin/com/example/xwordhelper/data/SettingsRepositoryTest.kt` - 2 tests for DataStore: default value, setMaxSessions roundtrip; all GREEN
- `app/src/test/kotlin/com/example/xwordhelper/viewmodel/SessionIntentsTest.kt` - 5 tests for SESS-01/03/04/05/09; RED compile errors on GridViewModel constructor + new members
- `app/src/test/kotlin/com/example/xwordhelper/ui/HistoryBottomSheetTest.kt` - 2 tests for SESS-07/08; RED compile error on HistoryBottomSheet composable

## Decisions Made

- `flow.first()` used instead of `collect { ...; return@collect }` for DataStore tests — the collect pattern leaves an uncompleted coroutine that triggers `UncompletedCoroutinesError` in `runTest` because DataStore flows are infinite
- `@file:OptIn(ExperimentalCoroutinesApi::class)` added to SettingsRepositoryTest to suppress the warning for `UnconfinedTestDispatcher` use in `TestScope`

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Fixed SettingsRepositoryTest UncompletedCoroutinesError**
- **Found during:** Task 1 (SettingsRepositoryTest)
- **Issue:** The plan's provided code used `repo.maxSessionsFlow.collect { emitted = it; return@collect }` which does not terminate the DataStore Flow; `runTest` detected uncompleted coroutines and failed with `UncompletedCoroutinesError`
- **Fix:** Replaced with `repo.maxSessionsFlow.first()` which suspends until the first emission then terminates cleanly
- **Files modified:** `app/src/test/kotlin/com/example/xwordhelper/data/SettingsRepositoryTest.kt`
- **Verification:** Both SettingsRepositoryTest tests pass GREEN (confirmed in XML test results)
- **Committed in:** `d0e5e99` (Task 1 commit)

**2. [Rule 2 - Missing Critical] Added @file:OptIn for ExperimentalCoroutinesApi**
- **Found during:** Task 1 (SettingsRepositoryTest compile)
- **Issue:** `UnconfinedTestDispatcher` in `TestScope` requires opt-in but was missing from SettingsRepositoryTest
- **Fix:** Added `@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)` at top of file
- **Files modified:** `app/src/test/kotlin/com/example/xwordhelper/data/SettingsRepositoryTest.kt`
- **Verification:** Compiles without warning
- **Committed in:** `d0e5e99` (Task 1 commit)

---

**Total deviations:** 2 auto-fixed (1 bug fix, 1 missing annotation)
**Impact on plan:** Both fixes necessary for test correctness. No scope creep.

## Issues Encountered

- The plan's provided SettingsRepositoryTest code used `collect { ...; return@collect }` pattern which doesn't work with DataStore's infinite Flow in `runTest`. Switched to `flow.first()` — a standard Kotlin coroutines idiom for collecting the first emission from an infinite flow.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 08-03 (ViewModel session intents): FakeSessionRepository and FakeSettingsRepository are complete and ready for ViewModel injection
- Plan 08-04 (GridViewModel session constructor): SessionIntentsTest defines the exact constructor signature `GridViewModel(sessionRepo, settingsRepo)` and members `sessionsFlow`, `activeSessionId` that must be added
- Plan 08-05 (HistoryBottomSheet composable): HistoryBottomSheetTest defines the exact composable signature `HistoryBottomSheet(sessions, activeSessionId, onSessionSelected, onSessionDeleted, onDismiss)` and testTags `active_session_{id}`, `session_row_{id}`
- All 30 existing tests still pass (GREEN), confirmed by test XML results

---
*Phase: 08-session-history*
*Completed: 2026-06-09*
