# Roadmap: Xword Helper

## Milestones

- ✅ **v1.0 MVP** — Phases 1–8 (shipped 2026-06-10) · [Archive](.planning/milestones/v1.0-ROADMAP.md)
- 🚧 **v1.1 Smart Input & Word Wrap** — Phases 9–11 (in progress; Phase 12 merged into 10)

## Phases

<details>
<summary>✅ v1.0 MVP (Phases 1–8) — SHIPPED 2026-06-10</summary>

- [x] **Phase 1: Project Setup** — Gradle/Kotlin DSL, linting, pre-commit hooks, testing frameworks (3/3 plans — completed 2026-05-21)
- [x] **Phase 2: State Model** — ViewModel, tile data model, MVI architecture, no UI (2/2 plans — completed 2026-05-31)
- [x] **Phase 3: Grid Rendering** — Static Compose grid driven by ViewModel state, word-length input (3/3 plans — completed 2026-06-06)
- [x] **Phase 4: Letter Entry** — Type-to-fill with auto-advance and keyboard auto-dismiss (3/3 plans — completed 2026-06-07)
- [x] **Phase 5: Drag and Drop** — Free tile swapping across any slot with swap semantics (2/2 plans — completed 2026-06-08)
- [x] **Phase 6: Fix / Unfix** — Long-press gesture to fix/unfix tiles with fixed-tile drag guard (1/1 plan — completed 2026-06-08)
- [x] **Phase 7: Polish** — Font scaling, 48dp touch targets, dark mode, orientation retention (3/3 plans — completed 2026-06-09)
- [x] **Phase 8: Session History** — Multiple saved anagrams with switching and persistence across app closures (7/7 plans — completed 2026-06-10)

</details>

### 🚧 v1.1 Smart Input & Word Wrap (In Progress)

**Milestone Goal:** Make the app faster to use by accepting letters directly as input (with tile pre-fill) and handling long words gracefully via row wrapping.

- [x] **Phase 9: Parser Foundation** — Pure `ParseSmartInput.kt` + full test suite; unblocks all other v1.1 phases (1/1 plan — completed 2026-06-11)
- [x] **Phase 10: Pre-fill** — `SetWordLengths` intent extended with `initialLetters` + reducer distribution; users see letters appear in tiles on submission; input placeholder hint (was Phase 12)
- [x] **Phase 11: Word Wrap** — Long words wrap onto continuation rows; drag-and-drop works across all rows (completed 2026-06-11)

## Phase Details

### Phase 9: Parser Foundation
**Goal**: The smart input parser correctly classifies and decodes every supported input format, fully covered by unit tests, unblocking all downstream v1.1 work.
**Depends on**: Phase 8
**Requirements**: *(none owned — pure enabler; user-observable delivery in Phase 10)*
**Success Criteria** (what must be TRUE):
  1. `ParseSmartInput.kt` exists as a pure Kotlin file with no ViewModel or Compose imports
  2. All 9 existing `ParseWordLengthsTest` regression cases pass against the new parser
  3. Unit tests cover pure letters, comma-separated, space-separated, letters+numeric suffix, numeric prefix+letters, `_` blank placeholder, surplus discard, deficit padding, and numeric-only passthrough
  4. `./gradlew ktlintCheck detekt` passes with zero violations on the new file (detekt `ReturnCount` satisfied via `when` expression + `classifyToken`)
**Plans**: 1 plan

Plans:
- [x] 09-01-PLAN.md — TDD: ParseSmartInput.kt + full unit test suite (RED then GREEN)

### Phase 10: Pre-fill
**Goal**: Users can type a supported letter/length format into the input field and see tiles pre-populated immediately on submission, with the keyboard not opening. Supported formats: pure letters (`decanters`), letters+numeric suffix (`decanters4,3`), numeric-only passthrough (`7,3`).
**Depends on**: Phase 9
**Requirements**: INPUT-01, INPUT-04, INPUT-07, INPUT-08, INPUT-09, INPUT-10, HELP-01, HELP-02, HELP-03
**Success Criteria** (what must be TRUE):
  1. Typing a plain letter string (e.g. "decanters") and submitting creates a single-word grid with all tiles filled
  2. Typing letters with a numeric suffix (e.g. "decanters4,3") creates the declared word lengths with letters distributed left-to-right; surplus letters discarded, deficit leaves trailing tiles empty
  3. Existing numeric-only input (e.g. "7,3") continues to create an empty grid without regression; pre-filled tiles auto-save (handled inside `handleSetWordLengths`; no separate `PrefillTiles` intent per D-16)
  4. Pre-filled tiles are unfixed (draggable, not fixed-green)
  5. Submitting any letter-containing input does not open the software keyboard
  6. Input field shows a placeholder or inline hint (e.g. "decanters4,3") so users can discover the letter-entry format without a separate help screen
**Plans**: 3 plans
**UI hint**: yes

Plans:
- [x] 10-01-PLAN.md — TDD: extend SetWordLengths with initialLetters + reducer letter distribution (Wave 1)
- [x] 10-02-PLAN.md — WordLengthInput placeholder hint + clear-on-success (Wave 1)
- [x] 10-03-PLAN.md — Wire parseSmartInput into GridScreen submission flow + device verify (Wave 2)

### Phase 11: Word Wrap
**Goal**: Words with more tiles than fit on one screen row wrap onto continuation rows, with drag-and-drop working correctly across all rows on device.
**Depends on**: Phase 8 (independent of Phase 10)
**Requirements**: WRAP-01, WRAP-02, WRAP-03, WRAP-04, WRAP-05
**Success Criteria** (what must be TRUE):
  1. A 15-letter word renders across multiple rows with no horizontal scroll and no tile overlap
  2. Continuation rows of the same word have tighter vertical spacing than the gap between distinct words
  3. Tile size and gap formula is identical across main and continuation rows of the same word
  4. Dragging a tile from one row to another row of the same wrapped word completes the swap correctly
  5. Rotating the device recomputes the wrap layout without resetting any tile letters or fixed state
**Plans**: 2 plans
**UI hint**: yes

Plans:
- [x] 11-01-PLAN.md — TDD: pure WordWrap.kt (computeTilesPerRow + computeRowChunks) + unit suite (Wave 1)
- [x] 11-02-PLAN.md — Wire chunking into TileGrid, Robolectric all-tiles-render test, device drag/orientation verify (Wave 2)

~~**Phase 12: Input Help**~~ — *Merged into Phase 10 as SC-6 (placeholder/hint text). Standalone phase dropped: grammar simplified to 3 forms; a dedicated help dialog is no longer warranted.*

## Progress

| Phase | Milestone | Plans Complete | Status | Completed |
|-------|-----------|----------------|--------|-----------|
| 1. Project Setup | v1.0 | 3/3 | Complete | 2026-05-21 |
| 2. State Model | v1.0 | 2/2 | Complete | 2026-05-31 |
| 3. Grid Rendering | v1.0 | 3/3 | Complete | 2026-06-06 |
| 4. Letter Entry | v1.0 | 3/3 | Complete | 2026-06-07 |
| 5. Drag and Drop | v1.0 | 2/2 | Complete | 2026-06-08 |
| 6. Fix / Unfix | v1.0 | 1/1 | Complete | 2026-06-08 |
| 7. Polish | v1.0 | 3/3 | Complete | 2026-06-09 |
| 8. Session History | v1.0 | 7/7 | Complete | 2026-06-10 |
| 9. Parser Foundation | v1.1 | 1/1 | Complete | 2026-06-11 |
| 10. Pre-fill | v1.1 | 3/3 | Complete    | 2026-06-11 |
| 11. Word Wrap | v1.1 | 2/2 | Complete    | 2026-06-11 |
