# Roadmap: Xword Helper

## Overview

Eight phases take the project from an empty repository to a polished, Play-Store-ready anagram scratch pad. Phase 1 lays the tooling foundation. Phase 2 builds the state model in pure Kotlin with no UI, eliminating silent gesture bugs before any composable exists. Phase 3 renders a static grid from that state. Phase 4 adds letter entry. Phase 5 introduces free drag-and-drop (the highest-risk mechanic). Phase 6 adds the fix/unfix long-press gesture, which requires drag to work first so the guard behavior can be validated. Phase 7 finishes polish: font scaling, touch targets, dark mode, and orientation retention. Phase 8 adds session history: multiple saved anagrams with switching and persistence across app closures.

## Phases

**Phase Numbering:**
- Integer phases (1, 2, 3): Planned milestone work
- Decimal phases (2.1, 2.2): Urgent insertions (marked with INSERTED)

Decimal phases appear between their surrounding integers in numeric order.

- [x] **Phase 1: Project Setup** - Gradle/Kotlin DSL, linting, pre-commit hooks, and testing frameworks wired up (completed 2026-05-21)
- [x] **Phase 2: State Model** - ViewModel, tile data model, and MVI architecture — no UI (completed 2026-05-31)
- [ ] **Phase 3: Grid Rendering** - Static Compose grid driven by ViewModel state, including word-length input
- [x] **Phase 4: Letter Entry** - Type-to-fill with auto-advance and keyboard auto-dismiss (completed 2026-06-07)
- [x] **Phase 5: Drag and Drop** - Free tile swapping across any slot with swap semantics (completed 2026-06-08)
- [x] **Phase 6: Fix / Unfix** - Long-press gesture to fix/unfix tiles with fixed-tile drag guard (completed 2026-06-08)
- [x] **Phase 7: Polish** - Font scaling, 48dp touch targets, dark mode, orientation retention (completed 2026-06-09)
- [x] **Phase 8: Session History** - Multiple saved anagrams with switching and persistence across app closures (completed 2026-06-10)

## Phase Details

### Phase 1: Project Setup
**Goal**: The project builds, lints, and tests cleanly from a fresh clone
**Depends on**: Nothing (first phase)
**Requirements**: SETUP-01, SETUP-02, SETUP-03, SETUP-04
**Success Criteria** (what must be TRUE):
  1. Running `./gradlew build` on a clean checkout succeeds without errors
  2. Running `./gradlew ktlintCheck detekt` reports no violations on a correctly formatted file
  3. Attempting to commit a file with a lint violation is blocked by the pre-commit hook
  4. Running `./gradlew test` executes at least one passing example test per layer (ViewModel unit test, Compose UI test)
**Plans**: TBD

### Phase 2: State Model
**Goal**: The complete tile data model and ViewModel exist and are fully unit-tested before any UI is written
**Depends on**: Phase 1
**Requirements**: (no v1 UI requirements — foundational phase enabling Phases 3–6)
**Success Criteria** (what must be TRUE):
  1. `GridViewModel` unit tests pass for all intent reducers: type letter, swap tiles, toggle fixed, reject drag of fixed tile
  2. Swapping two tiles always produces a new list object (no mutate-in-place), confirmed by a dedicated test
  3. Word boundary ranges are derived correctly from any `wordLengths` input, confirmed by parameterised tests
  4. `GridUiState` carries all fields needed to render and gesture without any composable reaching outside the state object
**Plans:** 2/2 plans complete
Plans:
- [x] 02-01-PLAN.md — Wave 0 test scaffold: lifecycle-viewmodel-ktx dependency, MainDispatcherRule, failing GridViewModelTest + WordRangesTest stubs (RED)
- [x] 02-02-PLAN.md — Implement Tile, GridUiState, GridIntent, GridViewModel reducers to turn tests GREEN

### Phase 3: Grid Rendering
**Goal**: Users can enter word lengths and see a correctly structured, visually complete tile grid
**Depends on**: Phase 2
**Requirements**: GRID-01, GRID-02
**Success Criteria** (what must be TRUE):
  1. Typing "7,3" in the length input and confirming produces two rows of tiles: seven tiles then three tiles, with a visible gap between the groups
  2. Each tile displays its letter (or is blank for empty slots), and fixed tiles appear light green
  3. Changing the word-length input rebuilds the grid immediately with the new shape
**Plans:** 1/3 plans executed
Plans:
- [x] 03-01-PLAN.md — Wave 0 RED: add lifecycle Compose deps, FixedTileGreen color, failing ParseWordLengthsTest (10 tests) + GridScreenTest (6 tests)
- [x] 03-02-PLAN.md — GREEN leaf composables: parseWordLengths, TileCard, WordLengthInput
- [ ] 03-03-PLAN.md — GREEN integration: GridScreen + MainActivity wiring + human-verify checkpoint
**UI hint**: yes

### Phase 4: Letter Entry
**Goal**: Users can fill tile slots by typing, with the cursor and keyboard behaving naturally
**Depends on**: Phase 3
**Requirements**: ENTRY-01, ENTRY-02
**Success Criteria** (what must be TRUE):
  1. Typing a sequence of letters fills tile slots left-to-right with each character appearing in its slot and the focus advancing automatically
  2. After the last tile slot is filled, the virtual keyboard dismisses without the user tapping a done button
**Plans:** 3/3 plans complete
Plans:
- [x] 04-01-PLAN.md — Wave 0 RED: add MoveCursor/Backspace intents + cursorIndex stub, failing GridViewModelTest + GridScreenTest
- [x] 04-02-PLAN.md — Wave 1 GREEN: implement handleMoveCursor, handleBackspace, cursorIndex reset
- [x] 04-03-PLAN.md — Wave 2 GREEN: TileCard highlight, TileGridInput hidden field, GridScreen wiring + human-verify
**UI hint**: yes

### Phase 5: Drag and Drop
**Goal**: Users can freely rearrange tiles by dragging any tile to any slot across any word
**Depends on**: Phase 4
**Requirements**: INTERACT-01
**Success Criteria** (what must be TRUE):
  1. Dragging a tile from one slot and dropping it onto another slot swaps the two tiles (neither tile is lost or duplicated)
  2. Dragging a tile from one word's row and dropping it into a different word's row completes successfully with correct swap
  3. The tile being dragged is visually elevated or highlighted during the drag gesture
**Plans:** 2/2 plans complete
Plans:
- [x] 05-01-PLAN.md — Wave 0: add compose-dnd 0.5.0 dependency, write RED TileCardDragStateTest + TileGridDragTest, run compose-dnd spike to decide implementation path (human-verify)
- [x] 05-02-PLAN.md — Wave 1 GREEN: TileCard isDragging/isDropTarget states, resolveSwap dispatch, drag gesture layer (ghost + hover + SwapTiles), device verify
**UI hint**: yes

### Phase 6: Fix / Unfix
**Goal**: Users can lock known letters in place and drag everything else around them
**Depends on**: Phase 5
**Requirements**: INTERACT-02, INTERACT-03
**Success Criteria** (what must be TRUE):
  1. Long-pressing an unfixed tile turns it light green and subsequent drag attempts on that tile have no effect
  2. Long-pressing a fixed (light green) tile returns it to its default appearance and makes it draggable again
  3. Dragging an unfixed tile and dropping it onto a fixed tile leaves the fixed tile in place (the swap is rejected)
**Plans:** 1/1 plans complete
Plans:
- [x] 06-01-PLAN.md — Wave 1: double-tap fix/unfix gesture (onDoubleTap on TileCard + GridScreen wiring), DraggableItem enabled=!isFixed drag guard, TileDoubleTapTest (RED→GREEN), device verify
**UI hint**: yes

### Phase 7: Polish
**Goal**: The app meets visual quality, accessibility, and reliability expectations for Play Store release
**Depends on**: Phase 6
**Requirements**: RELY-01, RELY-02, APPEAR-01, APPEAR-02, APPEAR-03
**Success Criteria** (what must be TRUE):
  1. Rotating the device at any point in a session (with letters placed and tiles fixed) restores the exact same grid state in the new orientation
  2. Installing the app and using it with airplane mode enabled works completely — no error dialogs, no network permission prompts
  3. Switching the system to dark mode causes the app's tiles, background, and chrome to update without restarting the app
  4. On a small-screen device (360dp wide), a ten-letter word renders with all letters legible and all tiles meeting the 48dp minimum touch target
**Plans**: TBD
**UI hint**: yes

## Progress

**Execution Order:**
Phases execute in numeric order: 1 → 2 → 3 → 4 → 5 → 6 → 7

| Phase | Plans Complete | Status | Completed |
|-------|----------------|--------|-----------|
| 1. Project Setup | 3/3 | Complete   | 2026-05-21 |
| 2. State Model | 2/2 | Complete   | 2026-05-31 |
| 3. Grid Rendering | 1/3 | In Progress|  |
| 4. Letter Entry | 3/3 | Complete   | 2026-06-07 |
| 5. Drag and Drop | 2/2 | Complete   | 2026-06-08 |
| 6. Fix / Unfix | 1/1 | Complete   | 2026-06-08 |
| 7. Polish | 3/3 | Complete   | 2026-06-09 |
| 8. Session History | 7/7 | Complete   | 2026-06-10 |

### Phase 8: Session History

**Goal:** Store multiple in-progress (and completed) anagrams, allow switching between them, and persist all session state between app closures.
**Requirements**: SESS-01, SESS-02, SESS-03, SESS-04, SESS-05, SESS-06, SESS-07, SESS-08, SESS-09
**Depends on:** Phase 7
**Plans:** 7/7 plans executed

Plans:
- [x] 08-01-PLAN.md — Wave 1: data layer (KSP + Room + DataStore + kotlinx-serialization, SessionEntity, SessionDao, TileListConverter, AppDatabase, SessionRepository, SettingsRepository)
- [x] 08-02-PLAN.md — Wave 2: RED test scaffolds (FakeSessionRepository, SessionDaoTest, SettingsRepositoryTest, SessionIntentsTest, HistoryBottomSheetTest)
- [x] 08-03-PLAN.md — Wave 3: GREEN ViewModel (SwitchSession + DeleteSession intents, SettingsRepositoryContract, GridViewModel session support)
- [x] 08-04-PLAN.md — Wave 4: GridScreen Scaffold + CenterAlignedTopAppBar + bottom sheet/dialog show-state wiring
- [x] 08-05-PLAN.md — Wave 5: HistoryBottomSheet composable (session rows, AnnotatedString labels, SwipeToDismissBox, active highlight)
- [x] 08-06-PLAN.md — Wave 5: MaxSessionsDialog composable + WordLengthInput placeholder change
- [x] 08-07-PLAN.md — Wave 6: MainActivity ViewModelProvider.Factory wiring + SESS-09 device verification checkpoint
