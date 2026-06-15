---
gsd_state_version: 1.0
milestone: v1.1
milestone_name: Smart Input & Word Wrap
status: complete
stopped_at: v1.1 milestone archived — ready for v1.2 planning
last_updated: "2026-06-11T13:00:00.000Z"
last_activity: 2026-06-11
progress:
  total_phases: 3
  completed_phases: 3
  total_plans: 6
  completed_plans: 6
  percent: 100
---

# Project State

## Project Reference

See: .planning/PROJECT.md (updated 2026-06-11)

**Core value:** Fast, tactile rearrangement of letters within a correctly-sized grid — no paper, no mental juggling.
**Current focus:** v1.2 planning — run `/gsd:new-milestone` to define next milestone

## Current Position

Phase: v1.1 complete
Plan: All 6 plans complete
Status: Milestone shipped — v1.2 not yet defined
Last activity: 2026-06-15 - Completed quick task 260615-jqq: hold backspace deletes multiple tiles

Progress: [██████████] 100% (v1.1 complete)

## Performance Metrics

**Velocity:**

- Total plans completed: 0 (v1.1)
- Average duration: —
- Total execution time: 0 hours

**By Phase:**

| Phase | Plans | Total | Avg/Plan |
|-------|-------|-------|----------|
| - | - | - | - |

**Recent Trend:**

- Last 5 plans: —
- Trend: —

| Phase 01-project-setup P01 | 70 min | 3 tasks | 14 files |

*Updated after each plan completion*
| Phase 01-project-setup P02 | 3 | 3 tasks | 7 files |
| Phase 01-project-setup P02 | 30 | 4 tasks | 8 files |
| Phase 01-project-setup P03 | 20 | 3 tasks | 4 files |
| Phase 02-state-model P01 | 4 | 3 tasks | 5 files |
| Phase 02-state-model P02 | 5 | 2 tasks | 4 files |
| Phase 03-grid-rendering P01 | 3 | 3 tasks | 5 files |
| Phase 03-grid-rendering P02 | 3 | 3 tasks | 3 files |
| Phase 04-letter-entry P01 | 3 | 3 tasks | 5 files |
| Phase 04-letter-entry P02 | 2 | 2 tasks | 1 files |
| Phase 04-letter-entry P03 | 60 | 3 tasks | 3 files |
| Phase 05-drag-and-drop P01 | 4 | 2 tasks | 4 files |
| Phase 05-drag-and-drop P01 | 4 | 3 tasks | 4 files |
| Phase 05-drag-and-drop P02 | 90 | 4 tasks | 4 files |
| Phase 06-fix-unfix P01 | 12 | 2 tasks | 3 files |
| Phase 06-fix-unfix P01 | 12 | 3 tasks | 3 files |
| Phase 07-polish P01 | 3 | 3 tasks | 8 files |
| Phase 07-polish P02 | 5 | 2 tasks | 9 files |
| Phase 07-polish P03 | 1 | 1 tasks | 1 files |
| Phase 08-session-history P02 | 9 | 2 tasks | 6 files |
| Phase 08-session-history P03 | 10 | 2 tasks | 9 files |
| Phase 08-session-history P04 | 10 | 2 tasks | 4 files |
| Phase 08-session-history P05 | 3 | 1 tasks | 1 files |
| Phase 08-session-history P06 | 2 | 2 tasks | 3 files |
| Phase 08-session-history P07 | 30 | 2 tasks | 3 files |
| Phase 10-pre-fill P01 | 220 | 3 tasks | 3 files |
| Phase 10-pre-fill P02 | 5 | 2 tasks | 3 files |
| Phase 10-pre-fill P03 | 45 | 2 tasks | 4 files |
| Phase 11-word-wrap P01 | 2 | 2 tasks | 2 files |
| Phase 11-word-wrap P02 | 15 | 3 tasks | 2 files |

## Accumulated Context

### Decisions

Decisions are logged in PROJECT.md Key Decisions table.
Recent decisions affecting current work:

- Roadmap: Native Kotlin + Jetpack Compose chosen; `compose-dnd` 0.5.0 to be spiked in Phase 5 (fallback: raw `detectDragGesturesAfterLongPress`)
- Roadmap: Long-press chosen for fix/unfix gesture (not double-tap) to avoid timing conflict with drag threshold
- [Phase 01-project-setup]: Compose Compiler plugin (org.jetbrains.kotlin.plugin.compose 2.3.0) must be declared explicitly — AGP 9 built-in Kotlin does not auto-wire it for Kotlin 2.0+
- [Phase 01-project-setup]: org.gradle.java.home set to JetBrains Runtime (JBR in PyCharm) because system only has OpenJDK JRE; other devs may need openjdk-21-jdk or JAVA_HOME
- [Phase 01-project-setup]: lefthook pinned to 2.1.8 (plan's 1.13.7 does not exist on npm; 2.x is current stable series)
- [Phase 01-project-setup]: ktlint-gradle 14.2.0 confirmed to create per-source-set tasks on AGP 9 (Pitfall 2 from RESEARCH.md avoided)
- [Phase 01-project-setup]: detekt source.setFrom() + task exclude pattern prevents scanning build/ generated dirs (Pitfall 3 mitigated)
- [Phase 01-project-setup]: lefthook pinned to 2.1.8 (plan's 1.13.7 does not exist on npm; 2.x is current stable series)
- [Phase 01-project-setup]: ktlint-gradle 14.2.0 confirmed to create per-source-set tasks on AGP 9 (Pitfall 2 from RESEARCH.md avoided)
- [Phase 01-project-setup]: detekt source.setFrom() + task exclude pattern prevents scanning build/ generated dirs (Pitfall 3 mitigated)
- [Phase 01-project-setup]: Test source set separation enforced: ViewModel/unit tests in src/test/ (JVM), Compose UI tests in src/androidTest/ (Android runtime) per Pitfall 5
- [Phase 01-project-setup]: ktlintFormat auto-applied at commit: plan's exact file content had style violations; formatter resolves them before pre-commit hook runs
- [Phase 01-project-setup]: connectedAndroidTest runtime deferred: no device/emulator attached; ExampleComposeTest.kt compiles; runtime pass deferred to Task 4 human-verify
- [Phase 02-state-model P01]: lifecycle-viewmodel-ktx 2.10.0 added as implementation dependency (not testImplementation) — ViewModel base class needed in production code
- [Phase 02-state-model P01]: UnconfinedTestDispatcher chosen over StandardTestDispatcher for synchronous reducers — no advanceUntilIdle() needed
- [Phase 02-state-model P01]: @Suppress(MagicNumber) at test class level acceptable for test fixture integers per RESEARCH.md Pitfall 4
- [Phase 02-state-model P02]: detekt ReturnCount (limit 2): combined guard conditions in handleSwapTiles into single swapBlocked boolean; handleToggleFixed used getOrNull to merge OOB + null checks
- [Phase 03-grid-rendering]: Content description marker (fixed/unfixed) chosen over captureToImage() for fixed-tile color testing — lightweight and reliable in CI without connected device
- [Phase 03-grid-rendering]: GridScreenTest uses both testTag(tile) for count assertions and testTag(tile_N) for per-tile access — both tags required on each TileCard
- [Phase 03-grid-rendering]: File-level private const val renamed to SCREAMING_SNAKE_CASE per ktlint property-naming rule — applies to all composable files in this package
- [Phase 04-letter-entry]: data object Backspace used (not bare object) for detekt/ktlint compliance and readable toString
- [Phase 04-letter-entry]: Wave 0 TDD RED: stub reducers return state verbatim — 3 of 5 unit tests fail RED; 2 pass against stubs because no-op/default-value invariants are trivially satisfied
- [Phase 04-letter-entry]: handleMoveCursor uses single if/else expression body — no early returns — keeping ReturnCount at 1 (detekt max 2)
- [Phase 04-letter-entry]: handleBackspace uses getOrNull ?: return guard + return when pattern — exactly 2 returns, within detekt ReturnCount limit
- [Phase 04-letter-entry]: cursorIndex = 0 set explicitly in handleSetWordLengths return to document Pitfall-5 reset invariant
- [Phase 04-letter-entry]: tileInput slot parameter on GridScreenContent: allows tests to bypass real keyboard; zero-size sibling Box for active_tile testTag avoids competing tag and measurement crash
- [Phase 04-letter-entry]: TileInputContext data class groups 6 callback params for handleBufferChange to avoid detekt LongParameterList; autoCorrectEnabled=false used (not deprecated autoCorrect) per BOM 2026.04.01
- [Phase 05-drag-and-drop]: compose-dnd pinned to 0.4.0 (latest on Maven Central — 0.5.0 not yet released); minSdk bumped 23->24 for compose-dnd-android manifest requirement
- [Phase 05-drag-and-drop]: resolveSwap() pure helper isolates swap-dispatch logic from gesture stream for pure JUnit testability (plan 02 implements it in GridScreen.kt)
- [Phase 05-drag-and-drop]: D-01 RESOLVED: compose-dnd PASS on device — ghost follows finger, cross-word drop fires, hover via onDragEnter/onDragExit; plan 02 uses DragAndDropContainer/DraggableItem/dropTarget path
- [Phase 05-drag-and-drop]: compose-dnd API corrections: ghost param is draggableContent; content is trailing lambda with DraggableItemScope (isDragging via this.isDragging); dropTarget uses onDragEnter/onDragExit/onDrop (no onDragHover); data via DraggedItemState.data
- [Phase 05-drag-and-drop]: detekt LongParameterList ignoreAnnotated Composable: Compose functions routinely exceed 6 params; suppression is idiomatic and matches existing FunctionNaming exemption
- [Phase 05-drag-and-drop]: DraggableTile extracted private composable: TileGrid hit detekt LongMethod at 87 lines (threshold 60); extraction to DraggableTile gives clean single responsibility and passes lint
- [Phase 05-drag-and-drop]: dropAnimationSpec = snap() on DraggableItem: default compose-dnd drop animation caused ghost-overlay flicker after swap; snap() eliminates it
- [Phase 05-drag-and-drop]: keyboardController.show() added to LaunchedEffect alongside requestFocus(): keyboard was not opening automatically on grid creation, breaking the fast letter-entry flow
- [Phase 06-fix-unfix]: awaitEachGesture over detectTapGestures/combinedClickable: both alternatives delay single-tap in Robolectric; awaitEachGesture tracks double-tap passively without consuming first tap
- [Phase 06-fix-unfix]: doubleTapDetector extracted as private Modifier extension to satisfy detekt LongMethod(60 line) threshold
- [Phase 06-fix-unfix]: detectTapGestures(onDoubleTap) + PointerEventPass.Final chosen over awaitEachGesture: device testing revealed compose-dnd event interference with awaitEachGesture; PointerEventPass.Final receives events after compose-dnd processes them, resolving interference without blocking .clickable
- [Phase 07-polish]: ManifestPermissionsTest passes immediately (RELY-02 is regression guard); XwordHelperThemeTest and TileCardFontScaleTest are intentionally compile-blocking RED until plans 02/03
- [Phase 07-polish]: ClearKeyboardRequested added as no-op flag reset to keep sealed when exhaustive without implementing show-keyboard behavior (plan 04 adds the true-setting logic in handleSetWordLengths)
- [Phase 07-polish]: AppCompat DayNight fallback: Theme.Material3.DayNight.NoActionBar XML style not available without explicit deps; appcompat:1.7.0 added, Theme.AppCompat.DayNight.NoActionBar used instead
- [Phase 07-polish]: fontSize: TextUnit made required (no default) per D-07; GridScreen computes (tileSizeDp * 0.5f).sp clamped 10sp–22sp and passes down
- [Phase 07-polish]: XwordHelperThemeTest single-setContent toggle pattern: use mutableStateOf + runOnIdle/waitForIdle instead of calling setContent twice (Robolectric throws IllegalStateException on duplicate setContent)
- [Phase 07-polish]: minimumInteractiveComponentSize() placed before .size() in modifier chain per Pitfall 3 — order matters for constraint expansion
- [Phase 08-01]: KSP 2.3.0 + AGP 9.2.0 requires android.builtInKotlin=false and android.newDsl=false; standalone kotlin-android plugin bridges incompatibility (both flags deprecated, removed in AGP 10.0)
- [Phase 08-01]: Single SessionEntity with tilesJson JSON column (not parent/child table); tiles always read/written as a unit
- [Phase 08-01]: SessionRepository has 5 methods including getOldestSession() for drop-oldest-on-cap logic; RoomSessionRepository delegates to SessionDao
- [Phase 08-01]: preferencesDataStore delegate declared at top level in AppPreferences.kt (not inside a class) per Pitfall 4 to avoid multiple DataStore instances
- [Phase 08-session-history]: flow.first() used instead of collect/return@collect for DataStore tests — DataStore flows are infinite; collect pattern causes UncompletedCoroutinesError in runTest
- [Phase 08-session-history]: FakeSessionRepository as complete working in-memory double (not stub) — required so ViewModel tests in 08-04 can verify session behavior without Room
- [Phase 08-03]: SettingsRepositoryContract extracted as interface to enable FakeSettingsRepository injection without changing SettingsRepository from a class to an interface
- [Phase 08-03]: SetWordLengths always creates a new repo session (save current + insert new); the plan's 'if tiles non-empty' condition applies only to the old session content being preserved
- [Phase 08-03]: evictOldestIfNeeded uses observeAllSessions().first().size not sessionsFlow.value.size to avoid stateIn propagation lag after saveSession
- [Phase 08-session-history]: Icons.Default.History is in material-icons-extended (not core) — both added to build.gradle.kts
- [Phase 08-session-history]: GridViewModel.maxSessionsFlow and setMaxSessions(n) exposed publicly for GridScreen Compose consumption
- [Phase 08-session-history]: Scaffold innerPadding forwarded to GridScreenContent via extraTopPadding: Dp = 0.dp parameter (avoids content behind top bar)
- [Phase 08-session-history]: LaunchedEffect(dismissState.currentValue) used for SwipeToDismissBox deletion (avoids deprecated confirmValueChange)
- [Phase 08-session-history]: GridScreen Task 2 was no-op: 08-04 already placed real HistoryBottomSheet call site (no Stub in GridScreen)
- [Phase 08-session-history]: D-07 implemented: MaxSessionsDialog AlertDialog with Slider range 3-50 for max session count
- [Phase 08-session-history]: D-10 implemented: WordLengthInput placeholder updated to 'New session (e.g. 7,3)'
- [Phase 08-07]: Room.databaseBuilder placed before setContent in MainActivity.onCreate; viewModelFactory DSL is the sole GridViewModel construction path
- [Phase 08-07]: fallbackToDestructiveMigration() accepted for Phase 8 — session data is a scratch pad
- [Phase 08-07]: Auto-save triggers on every tile state change (not only word-length change) so persisted session is always current
- [v1.1 Roadmap]: Parser location follows `ui/Parse*.kt` pattern — `ParseSmartInput.kt` is pure Kotlin, no ViewModel/Compose imports
- [v1.1 Roadmap]: `PrefillTiles` must be added to `isTileModifyingIntent()` — omission is silent (no compile error); test-first
- [v1.1 Roadmap]: `wordRanges` must remain one `IntRange` per logical word — wrap is render-only, never encoded in data model
- [v1.1 Roadmap]: detekt `ReturnCount` pitfall for multi-branch parser — use `when` expression + `classifyToken()` named function
- [v1.1 Roadmap]: Word wrap uses manual `computeRowChunks()` not `FlowRow` — circular tile-size dependency confirmed analytically
- [v1.1 Roadmap]: Tooltip approach is `AlertDialog`, not `TooltipBox` — avoids gesture conflict with tile double-tap; stable API
- [Phase 10-pre-fill]: D-10: initialLetters added to SetWordLengths (not a separate PrefillTiles intent) — one user action maps to one intent
- [Phase 10-pre-fill]: D-11/D-12: keyboardRequested = initialLetters.isEmpty(); cursorIndex = minOf(initialLetters.size, tiles.size-1)
- [Phase 10-pre-fill]: D-16: handleSetWordLengths auto-saves new session with pre-filled tiles (not emptyList); tiles computed before coroutine launch for safe capture
- [Phase 10-pre-fill]: onSubmit signature changed from (String)->Unit to (String)->Boolean; true=clear field; false=keep typed text
- [Phase 10-pre-fill]: GridScreen.kt uses temporary bridge lambda returning false until plan 10-03 wires real Boolean onSubmit
- [Phase 10-pre-fill P03]: onWordLengthsSubmitted: (String)->Boolean passed directly to WordLengthInput.onSubmit — bridge lambda removed; types align end-to-end
- [Phase 10-pre-fill P03]: focusTileRequested one-shot flag added to GridUiState; set by handleSetWordLengths when initialLetters non-empty; consumed + reset by GridScreen LaunchedEffect to redirect focus to first tile after letter submission
- [Phase 11-word-wrap]: computeTilesPerRow uses .value float truncation then coerceAtLeast(1); computeRowChunks delegates to stdlib chunked() — both match D-03/D-04 formulas exactly
- [Phase 11-02]: CONTINUATION_ROW_SPACING named distinct from TILE_HORIZONTAL_GAP (same 4.dp value) — naming-over-comments; tilesPerRow inside BoxWithConstraints reacts to orientation changes automatically
- [Phase 11-word-wrap]: WRAP-04 MEDIUM-confidence blocker resolved: compose-dnd drag across wrapped rows confirmed working on device; flat index scheme was sufficient for cross-row drag without any additional wiring

### Roadmap Evolution

- Phase 8 added: session history — multiple saved anagrams, switching between them, persistence across app closures (2026-06-09)
- Phases 9–12 added: v1.1 Smart Input & Word Wrap (2026-06-10)

### Pending Todos

- **Max word length cap for parser:** Research suggests 26 as upper bound; confirm exact cap before Phase 9 test writing
- **`_` wildcard confirmed in scope:** INPUT-06 confirms blank placeholder — include in Phase 9 parser tests
- **compose-dnd multi-row drag smoke test:** MEDIUM confidence on drag-across-wrapped-rows — manual device test required in Phase 11
- **History bottom sheet fixed-letter UX:** Fixed letters shown in dark green text — UX improvement deferred to a future milestone (UX-01)

### Blockers/Concerns

- Phase 11 (Word Wrap): `compose-dnd` drag across wrapped rows is unverified on device — MEDIUM confidence; smoke test mandatory before marking Phase 11 complete
- Phase 10 (Pre-fill): `PrefillTiles` must be added to `isTileModifyingIntent()` — silent omission risk; write test asserting auto-save first

## Session Continuity

Last session: 2026-06-11T11:55:52.215Z
Stopped at: Completed 11-word-wrap-02-PLAN.md — Phase 11 complete
Resume file: None

### Quick Tasks Completed

| # | Description | Date | Commit | Directory |
|---|-------------|------|--------|-----------|
| 260606-egy | Fix tile sizing in GridScreen.kt: gap-aware formula, 56dp max, 24dp min | 2026-06-06 | e42328f | [260606-egy-fix-tile-sizing-in-gridscreen-kt-subtrac](.planning/quick/260606-egy-fix-tile-sizing-in-gridscreen-kt-subtrac/) |
| 260606-en8 | Center tile rows horizontally in TileGrid (fillMaxWidth + CenterHorizontally on Column) | 2026-06-06 | f56f4a0 | [260606-en8-center-tile-rows-horizontally-in-tilegri](.planning/quick/260606-en8-center-tile-rows-horizontally-in-tilegri/) |
| 260607-ri5 | Install Robolectric 4.16.1, migrate GridScreenTest + ExampleComposeTest to src/test JVM unit tests | 2026-06-07 | abee032 | [260607-ri5-install-roboelectric-and-migrate-connect](.planning/quick/260607-ri5-install-roboelectric-and-migrate-connect/) |
| 260615-cyg | Fix fixed-tile bug: guard handleTypeLetter and handleBackspace against isFixed in GridViewModel | 2026-06-15 | 5101453 | [260615-cyg-the-fixed-tile-functionality-has-a-bug-c](.planning/quick/260615-cyg-the-fixed-tile-functionality-has-a-bug-c/) |
| 260615-d5z | Add debug-only assertFixedLettersUnchanged guard to GridViewModel via BuildConfig.DEBUG | 2026-06-15 | ba7b2a5 | [260615-d5z-add-debug-only-assertion-to-gridviewmode](.planning/quick/260615-d5z-add-debug-only-assertion-to-gridviewmode/) |
| 260615-jqq | Hold backspace to delete multiple tiles, skipping fixed tiles | 2026-06-15 | 098244f | [260615-jqq-hold-backspace-to-delete-multiple-tiles-](.planning/quick/260615-jqq-hold-backspace-to-delete-multiple-tiles-/) |
