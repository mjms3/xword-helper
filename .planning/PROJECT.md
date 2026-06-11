# Xword Helper

## What This Is

An Android anagram scratch pad for crossword solvers. Users type word lengths (e.g. "7,3") or a letter string (e.g. "decanters4,3") into the input field; tiles appear pre-filled and correctly sized. Letters can be dragged freely between any slot, fixed in place with a double-tap to keep known letters from moving, and long words wrap across continuation rows when they exceed the screen width. Multiple sessions are saved and switch seamlessly, persisting across app restarts.

## Core Value

Fast, tactile rearrangement of letters within a correctly-sized grid — no paper, no mental juggling.

## Current State

**Version:** v1.1 Smart Input & Word Wrap — shipped 2026-06-11
**Platform:** Android (minSdk 24, targetSdk 35)
**Architecture:** Kotlin 2.3.0 + Jetpack Compose (Material 3) + MVI ViewModel + Room + DataStore
**Production Kotlin LOC:** ~1,605 (test: ~2,018)
**Test count:** 133 unit tests (JVM via Robolectric); 0 instrumented tests

## Requirements

### Validated (v1.0)

- ✓ SETUP-01: Buildable Android Kotlin + Jetpack Compose project skeleton (AGP 9.2.0, Gradle 9.4.1, libs.versions.toml) — v1.0
- ✓ SETUP-02: ktlint + detekt enforced as Gradle tasks with zero violations — v1.0
- ✓ SETUP-03: lefthook pre-commit hook blocks ktlint violations — v1.0
- ✓ SETUP-04: JUnit4, MockK, Turbine, Compose UI test rules wired; unit tests passing — v1.0
- ✓ GRID-01: User can specify one or more word lengths (e.g. "7,3") to configure a multi-word grid — v1.0
- ✓ GRID-02: Grid renders a row of empty letter tiles for each specified word length with visible gap — v1.0
- ✓ ENTRY-01: Typing fills tile slots left-to-right with cursor auto-advancing — v1.0
- ✓ ENTRY-02: Virtual keyboard auto-dismisses after the last tile slot is filled — v1.0
- ✓ INTERACT-01: Drag any tile to any slot; tiles swap on drop — v1.0
- ✓ INTERACT-02: Double-tap an unfixed tile to fix it (turns light green, no longer draggable) — v1.0
- ✓ INTERACT-03: Double-tap a fixed tile to unfix it (returns to default, draggable again) — v1.0
- ✓ RELY-01: Tile state retained across device orientation changes — v1.0
- ✓ RELY-02: App functions entirely offline — no INTERNET permission, no network code — v1.0
- ✓ APPEAR-01: App follows system dark/light mode automatically (Material 3 DayNight) — v1.0
- ✓ APPEAR-02: Tile font size auto-scales proportionally, clamped 10sp–22sp — v1.0
- ✓ APPEAR-03: All tile touch targets meet 48dp minimum — v1.0
- ✓ SESS-01: New word lengths creates a new session and auto-saves the previous — v1.0
- ✓ SESS-02: Session list is observable from Room DB with live updates — v1.0
- ✓ SESS-03: Selecting a session in history restores correct tile state — v1.0
- ✓ SESS-04: Deleting a session removes it from the list — v1.0
- ✓ SESS-05: Oldest session auto-evicted when count exceeds configurable limit — v1.0
- ✓ SESS-06: maxSessions setting persisted via DataStore and read back correctly — v1.0
- ✓ SESS-07: History bottom sheet rows show word lengths and letters as AnnotatedString — v1.0
- ✓ SESS-08: Active session row visually distinct in history sheet — v1.0
- ✓ SESS-09: App restart (including force-stop) restores last active session — v1.0

### Validated (v1.1)

- ✓ INPUT-01: Typing a plain letter string (e.g. "decanters") creates a single-word grid with all tiles pre-filled — v1.1
- ✓ INPUT-04: Typing letters with a numeric suffix (e.g. "decanters4,3") creates declared word lengths with tiles pre-filled left-to-right — v1.1
- ✓ INPUT-07: Surplus letters beyond grid capacity are discarded silently; deficit leaves trailing tiles empty — v1.1
- ✓ INPUT-08: Existing numeric-only input (e.g. "4,3") continues to work unchanged — v1.1
- ✓ INPUT-09: Pre-filled tiles start unfixed (draggable, not fixed-green) — v1.1
- ✓ INPUT-10: Letter-based submission does not open the software keyboard; focus moves to first empty tile — v1.1
- ✓ HELP-01/02/03: Input field placeholder shows "New session (e.g. decanters4,3)" inline — v1.1
- ✓ WRAP-01: Long words wrap onto continuation rows with no horizontal scroll and no tile overlap — v1.1
- ✓ WRAP-02: Same `tileSizeDp` formula and gap apply on every row of the same word — v1.1
- ✓ WRAP-03: Continuation rows use 4dp gap; distinct words use 24dp gap — v1.1
- ✓ WRAP-04: Dragging a tile across wrapped rows swaps correctly (flat index scheme unchanged) — v1.1
- ✓ WRAP-05: Orientation change recomputes wrap layout without resetting tile letters or fixed state — v1.1

### Active (v1.2 candidates)

- [ ] INTERACT-V2-01: Undo the last tile drag (single-level undo)
- [ ] INTERACT-V2-02: Clear all unfixed tiles in one tap (reset guesses, keep fixed letters)
- [ ] ENTRY-V2-01: Import letters by photographing a crossword puzzle (OCR via ML Kit)
- [ ] UX-01: Improve fixed-letter highlighting in history bottom sheet (subtle dark green text → badge, underline, or coloured chip)

### Out of Scope

- Dictionary lookup / word validation — v1 is a spatial tool, not a solver
- iOS support — platform decision deferred pending framework research
- Ads (any format) — damages the focused crossword-solving UX
- Account / sign-in — no data to sync; GDPR surface area for zero benefit
- Push notifications — no recurring content or social features
- Analytics SDKs with phone-home — use Android Vitals in Play Console instead
- Onboarding tutorial / walkthrough — interactions are self-evident
- Social sharing of arrangements — outside the solving workflow
- Haptic feedback — deferred to keep v1 scope tight
- `TooltipBox` / `PlainTooltip` for input help — `@ExperimentalMaterial3Api` + 200dp width limit; placeholder is sufficient
- Horizontal scroll for long words — destroys spatial overview; word wrap is the correct solution

## Shipped Milestones

- **v1.0 MVP** — Phases 1–8, shipped 2026-06-10. Full grid scratch pad: word-length input, tile fill, drag swap, fix/unfix, Material 3 polish, Room + DataStore session persistence.
- **v1.1 Smart Input & Word Wrap** — Phases 9–11, shipped 2026-06-11. Smart 3-form grammar parser, tile pre-fill, input placeholder hint, pure word-wrap arithmetic, multi-row TileGrid rendering.

## Context

- Primary use case: crossword puzzle solving (filling a multi-word answer slot)
- The "fix" mechanic distinguishes known letters (from crossing words) from unknowns
- Sessions persist between app closures via Room DB; up to 50 sessions configurable
- Future: OCR from a screenshot of the puzzle may replace manual letter entry
- Future: Play Store release when polished enough to share
- Known technical debt: `fallbackToDestructiveMigration()` in Room — acceptable for scratch-pad sessions; proper migrations needed before Play Store release

## Constraints

- **Platform**: Android (Play Store target, minSdk 24) — iOS not ruled out but not in scope
- **External dependencies**: None — no dictionary API, no network calls
- **Framework**: Native Kotlin + Jetpack Compose (decided after research in Phase 1)

## Key Decisions

| Decision | Rationale | Outcome |
|----------|-----------|---------|
| Framework: Native Kotlin/Jetpack Compose vs Flutter vs React Native | Drag-and-drop complexity, gesture handling quality, OCR future path, Android-first solo dev | Native Kotlin + Jetpack Compose — May 2026 ✓ Good |
| Drag library: compose-dnd 0.4.0 vs raw detectDragGestures | compose-dnd wraps pointer input with ghost + hover state management | compose-dnd spiked and passed on device; raw fallback not needed — May 2026 ✓ Good |
| Fix gesture: double-tap vs long-press | Long-press risked conflict with drag threshold; double-tap is unambiguous | Double-tap (detectTapGestures + PointerEventPass.Final) — June 2026 ✓ Good |
| Session data model: single entity with JSON column vs relational | Tiles always read/written as a unit; no partial-tile queries needed | Single SessionEntity with tilesJson TypeConverter — June 2026 ✓ Good |
| KSP + AGP 9.2.0 compatibility | AGP 9 built-in Kotlin conflicts with standalone KSP 2.3.0 | android.builtInKotlin=false + android.newDsl=false — transitional, removed in AGP 10.0 — ⚠️ Revisit on AGP upgrade |
| Session eviction: on-demand vs immediate | On-demand (per new session) caused stale-limit bug on real device; immediate update needed | setMaxSessions() optimistic update + evictToLimit() on both new session and limit change — June 2026 ✓ Good |
| Smart input grammar: 6 forms vs 3 forms | Comma-separated letter groups, numeric prefix, and `_` wildcard added ambiguity with no user benefit | 3-form grammar (letters-only, letters+suffix, numeric-only) with anchored regex — June 2026 ✓ Good |
| Pre-fill via SetWordLengths vs separate PrefillTiles intent | One user action = one intent; separate intent adds no clarity and risks silent omission in isTileModifyingIntent | initialLetters field on SetWordLengths; reducer handles distribution — June 2026 ✓ Good |
| Word wrap: computeRowChunks vs FlowRow | FlowRow creates circular tile-size/wrap-width dependency; manual chunking is O(n), testable without Compose runtime | Pure computeTilesPerRow + computeRowChunks functions — June 2026 ✓ Good |

## Evolution

This document evolves at phase transitions and milestone boundaries.

**After each milestone** (via `/gsd:complete-milestone`):
1. Full review of all sections
2. Core Value check — still the right priority?
3. Audit Out of Scope — reasons still valid?
4. Update Context with current state

---
*Last updated: 2026-06-11 — v1.1 Smart Input & Word Wrap complete*
