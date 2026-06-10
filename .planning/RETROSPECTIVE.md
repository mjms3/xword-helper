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

## Cross-Milestone Trends

| Metric | v1.0 |
|--------|------|
| Duration | 21 days |
| Phases | 8 |
| Plans | 24 |
| Unit tests | 84 |
| Kotlin LOC | 3,074 |
| Device bugs found at verification | 5 |
| Bugs caught by unit tests first | ~12 |
