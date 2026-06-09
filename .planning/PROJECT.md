# Xword Helper

## What This Is

An Android anagram scratch pad for crossword solvers. Users specify word lengths (e.g. "7,3"), type their available letters into the resulting tile grid, and drag tiles freely between any slot to explore arrangements. Known letters can be fixed in place so they don't move while the rest are rearranged.

## Core Value

Fast, tactile rearrangement of letters within a correctly-sized grid — no paper, no mental juggling.

## Requirements

### Validated

- [x] SETUP-01: Buildable Android Kotlin + Jetpack Compose project skeleton (AGP 9.2.0, Gradle 9.4.1, libs.versions.toml) — Validated in Phase 1: project-setup
- [x] SETUP-02: ktlint + detekt enforced as Gradle tasks with zero violations — Validated in Phase 1: project-setup
- [x] SETUP-03: lefthook pre-commit hook blocks ktlint violations — Validated in Phase 1: project-setup
- [x] SETUP-04: JUnit4, MockK, Turbine, Compose UI test rules wired; unit and instrumented tests passing — Validated in Phase 1: project-setup

### Validated (Phase 2)

- [x] `GridViewModel` MVI reducers (InitGrid, TypeLetter, SwapTiles, ToggleFixed) are fully unit-tested — Validated in Phase 2: state-model
- [x] Tile swap produces a new list object (immutability guaranteed by `toMutableList().toList()` pattern) — Validated in Phase 2: state-model
- [x] Word boundary ranges derived correctly from `wordLengths` input via parameterised tests — Validated in Phase 2: state-model
- [x] `GridUiState` carries all fields needed to render and gesture without composables reaching outside state — Validated in Phase 2: state-model

### Validated (Phase 3)

- [x] Grid displays a row of empty letter tiles for each word at the specified length — Validated in Phase 3: grid-rendering
- [x] User can specify one or more word lengths (e.g. "7,3") to create a multi-word grid — Validated in Phase 3: grid-rendering

### Validated (Phase 4)

- [x] User can type a string of letters that fills tile slots left-to-right across the grid — Validated in Phase 4: letter-entry (ENTRY-01)
- [x] Virtual keyboard auto-dismisses after the last tile slot is filled — Validated in Phase 4: letter-entry (ENTRY-02)

### Validated (Phase 5)

- [x] User can drag any tile to any slot across any word; tiles swap positions on drop (INTERACT-01) — Validated in Phase 5: drag-and-drop

### Validated (Phase 6)

- [x] User can fix a tile (double-tap) — tile turns light green and cannot be dragged (INTERACT-02) — Validated in Phase 6: fix-unfix
- [x] User can unfix a tile by double-tapping again — tile returns to default appearance and becomes draggable (INTERACT-03) — Validated in Phase 6: fix-unfix

### Validated (Phase 7)

- [x] App follows system dark/light mode theme automatically — Material 3 DayNight via XwordHelperTheme, dynamic color on API 31+ (APPEAR-01) — Validated in Phase 7: polish
- [x] Tile font size auto-scales proportionally with tile size, clamped 10sp–22sp (APPEAR-02) — Validated in Phase 7: polish
- [x] All tile touch targets meet 48dp minimum via minimumInteractiveComponentSize() (APPEAR-03) — Validated in Phase 7: polish
- [x] Tile state (letters, positions, fixed/unfixed) retained across device orientation changes via ViewModel + rememberSaveable (RELY-01) — Validated in Phase 7: polish
- [x] App functions entirely offline — no INTERNET permission, no network code (RELY-02) — Validated in Phase 7: polish

### Active

*(All v1 requirements validated)*

### Out of Scope

- Dictionary lookup / word validation — v1 is a spatial tool, not a solver
- OCR from screenshots — planned for a later iteration
- iOS support — platform decision deferred pending framework research
- Save/restore sessions — not needed for quick scratch-pad use

## Context

- Primary use case: crossword puzzle solving (filling a multi-word answer slot)
- The "fix" mechanic distinguishes known letters (from crossing words) from unknowns
- Future: OCR from a screenshot of the puzzle may replace manual letter entry
- Future: Play Store release when polished enough to share

## Constraints

- **Platform**: Android (Play Store target) — iOS not ruled out but not in scope for v1
- **External dependencies**: None in v1 — no dictionary API, no network calls
- **Framework**: Native Kotlin + Jetpack Compose (decided after research — see Key Decisions)

## Key Decisions

| Decision | Rationale | Outcome |
|----------|-----------|---------|
| Framework: Native Kotlin/Jetpack Compose vs Flutter vs React Native | Depends on drag-and-drop complexity, gesture handling quality, OCR future support, and cross-platform expansion possibility — cannot decide without research | Native Kotlin + Jetpack Compose (May 2026) |

## Evolution

This document evolves at phase transitions and milestone boundaries.

**After each phase transition** (via `/gsd:transition`):
1. Requirements invalidated? → Move to Out of Scope with reason
2. Requirements validated? → Move to Validated with phase reference
3. New requirements emerged? → Add to Active
4. Decisions to log? → Add to Key Decisions
5. "What This Is" still accurate? → Update if drifted

**After each milestone** (via `/gsd:complete-milestone`):
1. Full review of all sections
2. Core Value check — still the right priority?
3. Audit Out of Scope — reasons still valid?
4. Update Context with current state

---
*Last updated: 2026-06-09 — Phase 7 (polish) complete — all 7 phases of v1.0 milestone validated*
