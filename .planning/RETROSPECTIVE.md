# Retrospective: Xword Helper

---

## Milestone: v1.0 MVP

**Shipped:** 2026-06-10
**Phases:** 8 | **Plans:** 24 (+ 3 quick tasks) | **Timeline:** 21 days

### What Was Built

1. Kotlin/Compose Android project with full CI toolchain (ktlint, detekt, lefthook)
2. MVI ViewModel with immutable state, fully tested before any UI existed
3. Interactive tile grid: multi-word layout from "7,3" input, auto-advance cursor, keyboard dismiss
4. Free-form drag-and-drop tile swapping using compose-dnd 0.4.0
5. Double-tap fix/unfix gesture with drag guard on fixed tiles
6. Material 3 dark/light theme, 48dp touch targets, proportional font scaling, orientation retention
7. Room + DataStore session history: create, switch, delete, swipe-to-delete, configurable limit, force-stop restore

### What Worked

- **TDD RED→GREEN discipline** — writing failing tests before implementation caught reducer bugs (cursor reset, swap immutability) before they reached the UI
- **Wave-based parallel execution** — plans within a phase ran in parallel worktrees; wall-clock for multi-plan phases matched a single-plan phase
- **Device verification gates** — mandatory human-device checkpoints at the end of interactive phases caught real bugs (sessions not appearing, force-stop restore, slider eviction) that Robolectric tests couldn't surface
- **Fake repository pattern** — `FakeSessionRepository` and `FakeSettingsRepository` as working in-memory doubles (not stubs) let ViewModel tests run fast with realistic behavior
- **compose-dnd spike in Phase 5** — front-loading the library risk as a mandatory checkpoint prevented committing to an approach that might not work for free-form grid drop zones

### What Was Inefficient

- **REQUIREMENTS.md not updated during execution** — ENTRY-02 and all 9 SESS requirements were implemented but never reflected in the formal requirements doc; required manual correction at milestone close
- **Out of Scope contradiction** — "Session save / restore" was listed as out of scope but Phase 8 shipped it; the requirements doc had drifted from the actual product decisions by Phase 8
- **Three eviction bugs in sequence** — the session eviction logic required two separate bug-fix commits after device testing; the Fake was too synchronous to reveal the DataStore timing issue, and the "only evict on new session creation" design gap wasn't caught by any test

### Patterns Established

- `MainDispatcherRule` with `UnconfinedTestDispatcher` for synchronous ViewModel tests (no `advanceUntilIdle()` needed)
- `@Suppress("MagicNumber")` at test class level acceptable for fixture integers
- `detectTapGestures(onDoubleTap) + PointerEventPass.Final` for gestures that must not interfere with compose-dnd event stream
- Tile sizing formula: `(maxWidth - gap * (longestWord - 1)) / longestWord`, clamped 24dp–56dp
- `preferencesDataStore` delegate at file top-level (not inside a class) to avoid duplicate DataStore instance crashes
- Optimistic-update pattern for `setMaxSessions`: update in-memory state immediately, persist async

### Key Lessons

- **Fake doubles must faithfully model async behavior** — `FakeSettingsRepository.setMaxSessions` was synchronous while the real DataStore is async; tests passed but the feature broke on device. Consider adding delay/suspension to fakes for settings/DB writes.
- **Eviction logic should be state-driven, not event-driven** — "evict on new session" is fragile; "evict whenever session count > limit" (called from both add and setLimit) is correct.
- **Plan 03-03 was completed implicitly** — the ROADMAP tracked it as a separate plan but the work was absorbed into later phases organically. When late phases substantially complete earlier-phase plans, update ROADMAP explicitly rather than leaving a dangling `[ ]`.
- **Device verification gates are worth the friction** — 4 out of 5 bugs found in Phase 8 were device-only; Robolectric with synchronous fakes provided false confidence.

---

---

## Milestone: v1.1 Smart Input & Word Wrap

**Shipped:** 2026-06-11
**Phases:** 3 (9–11) | **Plans:** 6 | **Timeline:** 2 days (2026-06-10 → 2026-06-11)

### What Was Built

1. Pure `parseSmartInput()` with anchored regex; 27-test TDD suite; 3-form grammar (letters-only, letters+suffix, numeric-only passthrough)
2. `SetWordLengths` extended with `initialLetters`; reducer distributes letters left-to-right with surplus discard, deficit null-padding, keyboard suppression
3. Input field placeholder hint ("New session (e.g. decanters4,3)") — inline, no separate dialog
4. End-to-end wiring: `parseSmartInput` in `GridScreen`; `focusTileRequested` flag for post-submit focus redirect
5. Pure `computeTilesPerRow`/`computeRowChunks` functions extracted via TDD — no Compose runtime, 9 JVM unit tests
6. `TileGrid` chunked rendering: 4dp continuation-row gap vs 24dp inter-word gap; Robolectric tile-count assertions; drag-across-rows + orientation verified on device

### What Worked

- **Grammar simplification up front** — dropping comma-separated letter groups, numeric prefix, and `_` wildcard at planning time (Phase 9 context session) eliminated ambiguous edge cases before any tests were written; the final anchored regex is 3 branches instead of 7
- **Pure function extraction for wrap** — isolating `computeTilesPerRow` and `computeRowChunks` into `WordWrap.kt` with no Compose imports made the arithmetic verifiable with fast JVM unit tests; the Robolectric layer only needed to assert that tiles render (not the math itself)
- **MEDIUM-confidence blocker tracked explicitly** — compose-dnd drag-across-wrapped-rows was flagged at planning time as the one unverifiable-until-device risk; having it named made the device checkpoint non-negotiable and it passed cleanly on the first try
- **`focusTileRequested` one-shot flag** — the post-submit focus bug (keyboard re-appearing instead of tile gaining focus) was fixed in Phase 10 by adding a dedicated flag to `GridUiState` rather than hacking the existing `keyboardRequested` logic; single-responsibility flag pattern is reusable

### What Was Inefficient

- **Plan 10-02 SUMMARY.md one-liner was malformed** — the executor agent's SUMMARY.md for plan 10-02 led with a lint-failure note instead of a description of what was built; the `summary-extract` CLI picked it up verbatim and polluted the MILESTONES.md accomplishments list (manually corrected)
- **Wave 1 / Wave 2 worktree merge conflict** — the orchestrator's STATE.md update (from `state begin-phase`) raced with the executor agent's STATE.md update; required a manual conflict resolution after the worktree merge. The root cause is that `state begin-phase` writes to the working tree before the executor reads it from the worktree; consider running `state begin-phase` only after the first wave completes, or use a flag file rather than STATE.md for the status field

### Patterns Established

- `@file:Suppress("MagicNumber")` at file level for pure-function files with dp/constant literals (mirrors `GridScreen.kt` convention)
- `internal fun` visibility for pure utility functions in the UI package — callers in the same package need no import; tests can call directly without reflection
- One-shot flag pattern (`focusTileRequested`, previously `keyboardRequested`) for UI events that must be consumed exactly once by a `LaunchedEffect`
- Robolectric wrap test pattern: assert `assertCountEquals(N)` on `testTag("tile")` to verify no tiles are dropped regardless of row layout

### Key Lessons

- **Pure function extraction is worth the file boundary** — `WordWrap.kt` is only 19 lines, but the test boundary it creates (9 JVM unit tests with zero Compose dependency) paid for itself during plan 11-02's Robolectric step, which needed only a count assertion rather than an arithmetic test
- **State file conflicts are a GSD parallel-execution footgun** — orchestrator-level STATE.md writes (e.g. `state begin-phase`) and executor-level STATE.md writes happen in separate worktrees; they will conflict on merge if both run before the branch is synced. The simplest mitigation is to defer orchestrator state writes until after the executor's worktree is merged
- **v1.1 shipped in 2 days because v1.0 was clean** — the MVI architecture, flat-index tile scheme, and compose-dnd setup from v1.0 required zero modification for word wrap; the flat-index invariant (never renumber, always index into uiState.tiles) was an architectural commitment that paid off across three phases

---

## Cross-Milestone Trends

| Metric | v1.0 | v1.1 |
|--------|------|------|
| Duration | 21 days | 2 days |
| Phases | 8 | 3 |
| Plans | 24 | 6 |
| Unit tests | 84 | 133 (+49) |
| Kotlin LOC | 3,074 | 3,623 (+549) |
| Device bugs found at verification | 5 | 1 (focus redirect) |
| Bugs caught by unit tests first | ~12 | ~8 |
