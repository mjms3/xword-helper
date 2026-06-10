---
phase: 08-session-history
plan: 03
subsystem: viewmodel
tags: [kotlin, coroutines, stateflow, viewmodel, session, mvi, tdd]

# Dependency graph
requires:
  - phase: 08-01
    provides: SessionEntity, SessionRepository interface, SettingsRepository
  - phase: 08-02
    provides: FakeSessionRepository, FakeSettingsRepository, SessionIntentsTest (RED)
provides:
  - SettingsRepositoryContract interface for testable SettingsRepository injection
  - GridViewModel two-parameter constructor (sessionRepo, settingsRepo)
  - sessionsFlow StateFlow<List<SessionEntity>> on GridViewModel
  - activeSessionId Long on GridViewModel
  - SwitchSession + DeleteSession intent handlers in GridViewModel
  - SetWordLengths auto-save + new session creation in GridViewModel
  - HistoryBottomSheet stub composable (unblocks test compilation for plan 08-05)
  - SessionIntentsTest 5/5 GREEN
affects:
  - 08-04 (MainActivity factory wires the two-param constructor)
  - 08-05 (HistoryBottomSheet composable replaces the stub)

# Tech tracking
tech-stack:
  added: []
  patterns:
    - "SettingsRepositoryContract interface pattern: extract interface from concrete class to enable injection of fakes in tests"
    - "NoOp inner class pattern: private NoOpSessionRepository + NoOpSettingsRepository as secondary constructor targets for Compose preview compatibility"
    - "Coroutine-friendly eviction: use sessionRepo.observeAllSessions().first().size instead of sessionsFlow.value.size to avoid stateIn propagation lag"
    - "SetWordLengths always creates a new repo session: save current + insert new in same viewModelScope.launch; activeSessionId set synchronously within coroutine"
    - "Init restoration via observeAllSessions().first(): single-emission collect avoids UncompletedCoroutinesError"

key-files:
  created:
    - app/src/main/kotlin/com/example/xwordhelper/data/settings/SettingsRepositoryContract.kt
    - app/src/main/kotlin/com/example/xwordhelper/ui/HistoryBottomSheet.kt
  modified:
    - app/src/main/kotlin/com/example/xwordhelper/intent/GridIntent.kt
    - app/src/main/kotlin/com/example/xwordhelper/data/settings/SettingsRepository.kt
    - app/src/test/kotlin/com/example/xwordhelper/data/FakeSettingsRepository.kt
    - app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt
    - app/src/main/kotlin/com/example/xwordhelper/data/repository/SessionRepository.kt
    - app/src/main/kotlin/com/example/xwordhelper/data/repository/RoomSessionRepository.kt
    - app/src/test/kotlin/com/example/xwordhelper/viewmodel/SessionIntentsTest.kt
    - app/src/test/kotlin/com/example/xwordhelper/data/SessionDaoTest.kt
    - app/src/test/kotlin/com/example/xwordhelper/data/SettingsRepositoryTest.kt

key-decisions:
  - "SettingsRepositoryContract extracted as interface: SettingsRepository is a class (not interface) so a contract interface is the cleanest bridge for testability without changing the production class significantly"
  - "SetWordLengths always saves and creates: every SetWordLengths call saves the current session (if activeSessionId != 0L) AND creates a new empty session, giving 2 sessions after 2 SetWordLengths calls — matches SessionIntentsTest expectations"
  - "sessionsFlow eviction uses .first() not .value: stateIn propagation delay meant sessionsFlow.value could be stale right after saveSession; direct repo query avoids the race"
  - "NoOpSessionRepository returns flowOf(emptyList()): emptyFlow() throws NoSuchElementException on .first() in init{}, causing UncaughtExceptionsBeforeTest in GridViewModelTest"
  - "HistoryBottomSheet stub with @Suppress(UnusedParameter): created to convert compile-error RED to runtime-assertion RED — unblocks SessionIntentsTest verification without implementing plan 08-05 scope"

patterns-established:
  - "Pattern: @Suppress(TooManyFunctions) on GridViewModel — class now has 13 functions (threshold 11); justified by single-responsibility split across MVI intent handlers"
  - "Pattern: MagicNumber avoided via DEFAULT_MAX_SESSIONS constant from AppPreferences.kt — imported into GridViewModel for NoOp default value"

requirements-completed: [SESS-01, SESS-03, SESS-04, SESS-05]

# Metrics
duration: 10min
completed: 2026-06-10
---

# Phase 08 Plan 03: GridViewModel Session Support Summary

**GridViewModel extended with sessionRepo+settingsRepo constructor, sessionsFlow StateFlow, SwitchSession/DeleteSession handlers, auto-save on SetWordLengths, and oldest-session eviction — SessionIntentsTest 5/5 GREEN**

## Performance

- **Duration:** 10 min
- **Started:** 2026-06-10T07:15:14Z
- **Completed:** 2026-06-10T07:26:13Z
- **Tasks:** 2
- **Files modified:** 9

## Accomplishments

- Created SettingsRepositoryContract interface so FakeSettingsRepository can be injected into GridViewModel without breaking SettingsRepository (a class, not interface)
- Rewrote GridViewModel with two-parameter primary constructor and no-arg secondary constructor; sessionsFlow StateFlow; activeSessionId; SwitchSession/DeleteSession/SetWordLengths handlers; init{} session restoration
- SessionIntentsTest 5/5 GREEN; GridViewModelTest 17/17 GREEN (no regressions); 76/78 total tests pass (2 expected RED from HistoryBottomSheetTest plan 08-05)

## Task Commits

Each task was committed atomically:

1. **Task 1: Add SwitchSession+DeleteSession intents; extract SettingsRepositoryContract interface** - `26e92b1` (feat)
2. **Task 2: Implement GridViewModel session support (GREEN)** - `bd752a2` (feat)

## Files Created/Modified

- `app/src/main/kotlin/com/example/xwordhelper/data/settings/SettingsRepositoryContract.kt` - New interface with maxSessionsFlow and setMaxSessions; implemented by both SettingsRepository and FakeSettingsRepository
- `app/src/main/kotlin/com/example/xwordhelper/ui/HistoryBottomSheet.kt` - Stub composable (implementation in plan 08-05); created to convert compile-error RED to runtime-assertion RED for SessionIntentsTest verification
- `app/src/main/kotlin/com/example/xwordhelper/intent/GridIntent.kt` - Added SwitchSession(id: Long) and DeleteSession(id: Long) sealed subclasses
- `app/src/main/kotlin/com/example/xwordhelper/data/settings/SettingsRepository.kt` - Added `: SettingsRepositoryContract` to class declaration; `override` keywords on maxSessionsFlow and setMaxSessions
- `app/src/test/kotlin/com/example/xwordhelper/data/FakeSettingsRepository.kt` - Added `: SettingsRepositoryContract` to class declaration; `override` keywords on maxSessionsFlow and setMaxSessions
- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` - Full session support rewrite; sessionRepo/settingsRepo constructor; sessionsFlow; activeSessionId; all session intents; NoOp inner classes; @Suppress(TooManyFunctions)
- `app/src/main/kotlin/com/example/xwordhelper/data/repository/SessionRepository.kt` - ktlint formatting only (blank lines between interface methods)
- `app/src/main/kotlin/com/example/xwordhelper/data/repository/RoomSessionRepository.kt` - ktlint formatting only (constructor parameter newlines)
- `app/src/test/kotlin/com/example/xwordhelper/viewmodel/SessionIntentsTest.kt` - ktlint formatting only (runTest body indentation)
- `app/src/test/kotlin/com/example/xwordhelper/data/SessionDaoTest.kt` - ktlint formatting only
- `app/src/test/kotlin/com/example/xwordhelper/data/SettingsRepositoryTest.kt` - ktlint formatting only

## Decisions Made

- `SettingsRepositoryContract` as extracted interface: The plan specified this approach to allow `FakeSettingsRepository` (already in test sources) to satisfy the ViewModel constructor without changing `SettingsRepository` from a class to an interface.
- `SetWordLengths` always creates a new session (not just "if tiles have letters"): Analysis of `SessionIntentsTest.deleteSessionRemovesFromList` and `oldestSessionDroppedWhenMaxSessionsExceeded` revealed that both tests expect 2 sessions after 2 `SetWordLengths` calls even without any `TypeLetter` calls. The plan's "if tiles non-empty" language refers only to whether the PREVIOUS session's tiles are saved (content), not whether a session record is created at all.
- `evictOldestIfNeeded()` uses `sessionRepo.observeAllSessions().first().size` instead of `sessionsFlow.value.size`: The ViewModel's `sessionsFlow` is backed by `stateIn(SharingStarted.Eagerly)`. Right after calling `sessionRepo.saveSession()`, the reactive propagation through the StateFlow has a coroutine-dispatch lag. Querying the repo directly avoids this race condition in tests.
- `NoOpSessionRepository` returns `flowOf(emptyList())` not `emptyFlow()`: `emptyFlow()` completes immediately without emitting; `flow.first()` on it throws `NoSuchElementException`. This caused `UncaughtExceptionsBeforeTest` in GridViewModelTest (tests were failing before the test body ran). Fixed to `flowOf(emptyList())` which emits once then completes.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] GridViewModel `when` non-exhaustive after adding new intents in Task 1**
- **Found during:** Task 1 (compileDebugKotlin)
- **Issue:** Adding `SwitchSession` and `DeleteSession` to `GridIntent` sealed class made the `reduce()` function's `when` expression non-exhaustive, causing a compile error
- **Fix:** Rewrote GridViewModel with full session support in Task 1 (earlier than planned) to restore compilability; this merged Task 1 and Task 2 implementation into a single code change
- **Files modified:** `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt`
- **Verification:** `./gradlew :app:compileDebugKotlin` BUILD SUCCESSFUL
- **Committed in:** `bd752a2` (Task 2 commit)

**2. [Rule 3 - Blocking] HistoryBottomSheetTest compile-error prevented running SessionIntentsTest**
- **Found during:** Task 2 (SessionIntentsTest verification)
- **Issue:** `HistoryBottomSheetTest.kt` (RED test from plan 08-02) referenced `HistoryBottomSheet` composable which doesn't exist yet. Kotlin compiles all test sources together, so this compile error prevented any test class from running.
- **Fix:** Created stub `HistoryBottomSheet.kt` with matching signature and `@Suppress("UnusedParameter")` to make the test file compile without implementing plan 08-05 scope
- **Files modified:** `app/src/main/kotlin/com/example/xwordhelper/ui/HistoryBottomSheet.kt`
- **Verification:** `./gradlew :app:compileDebugUnitTestKotlin` BUILD SUCCESSFUL; SessionIntentsTest 5/5 GREEN
- **Committed in:** `bd752a2` (Task 2 commit)

**3. [Rule 1 - Bug] MagicNumber detekt violation on default 10 in GridViewModel**
- **Found during:** Task 2 (detekt check)
- **Issue:** `MutableStateFlow(10)` and `flowOf(10)` triggered `MagicNumber` detekt rule
- **Fix:** Imported and used `DEFAULT_MAX_SESSIONS` constant from `AppPreferences.kt` in place of the literal `10`
- **Files modified:** `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt`
- **Committed in:** `bd752a2` (Task 2 commit)

---

**Total deviations:** 3 auto-fixed (2 blocking, 1 bug)
**Impact on plan:** All fixes necessary for correctness/compilability. No scope creep. HistoryBottomSheet stub is clearly marked as a plan 08-05 responsibility.

## Known Stubs

| File | Description | Reason |
|------|-------------|--------|
| `app/src/main/kotlin/com/example/xwordhelper/ui/HistoryBottomSheet.kt` | Empty composable body — no UI rendered, all parameters unused | Implementation scope of plan 08-05; stub created only to unblock test compilation |

## Issues Encountered

- The `deleteSessionRemovesFromList` and `oldestSessionDroppedWhenMaxSessionsExceeded` tests revealed that the plan's "if tiles non-empty" condition was ambiguous. After tracing the expected test behavior, the correct interpretation is: `SetWordLengths` always creates a new session record in the repository (the "if non-empty" condition only determines whether the OLD session's tile content is updated before the new session is created).

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 08-04 (MainActivity factory): GridViewModel two-parameter constructor is ready; `sessionRepo: SessionRepository` and `settingsRepo: SettingsRepositoryContract` are the required parameters; `ViewModelProvider.Factory` wires Room DB + DataStore
- Plan 08-05 (HistoryBottomSheet composable): Stub signature defines the exact composable contract; `sessionsFlow` and `activeSessionId` are already accessible from GridViewModel
- SessionIntentsTest 5/5 GREEN confirms all session business logic is correct and tested
- GridViewModelTest 17/17 GREEN confirms no regressions to existing reducer behavior

---
*Phase: 08-session-history*
*Completed: 2026-06-10*
