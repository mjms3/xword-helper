# Requirements: Xword Helper v1.1

**Defined:** 2026-06-10
**Core Value:** Fast, tactile rearrangement of letters within a correctly-sized grid — no paper, no mental juggling.

## v1.1 Requirements

### Smart Input Parsing

- [x] **INPUT-01**: User can type a letter string (e.g. "decanters") to create a single-word grid with tiles pre-filled
- ~~**INPUT-02**~~ *(out of scope — grammar simplified; comma-separated letter groups removed per Phase 9 discussion)*
- ~~**INPUT-03**~~ *(out of scope — spaces are stripped before parsing; "dec anter" becomes "decanter", one word)*
- [x] **INPUT-04**: User can type letters with a numeric suffix (e.g. "decanters4,3") to set explicit word lengths with tiles pre-filled
- ~~**INPUT-05**~~ *(out of scope — numeric prefix format removed per Phase 9 discussion)*
- ~~**INPUT-06**~~ *(out of scope — underscore blank placeholder removed per Phase 9 discussion)*
- [x] **INPUT-07**: Surplus letters beyond grid capacity are discarded silently; deficit leaves trailing tiles empty
- [x] **INPUT-08**: Existing numeric-only input (e.g. "4,3") continues to work unchanged
- [x] **INPUT-09**: Pre-filled tiles start unfixed (draggable, not fixed-green)
- [x] **INPUT-10**: Parsing from the input field does not activate the software keyboard

### Word Wrap

- [x] **WRAP-01**: A word with more tiles than fit in one screen row wraps onto continuation row(s) within the same logical word
- [x] **WRAP-02**: Tile sizing and gap formula is consistent across main and continuation rows of the same word
- [x] **WRAP-03**: Visual gap between same-word continuation rows is tighter than the gap between distinct words
- [x] **WRAP-04**: Drag-and-drop across wrapped rows functions correctly (tile index scheme unchanged; compose-dnd indices remain flat)
- [x] **WRAP-05**: Wrap recomputes on device orientation change without resetting session state

### Input Help

- [x] **HELP-01**: An ⓘ icon or placeholder hint is visible on/near the word-length input field
- [x] **HELP-02**: The hint surface (placeholder text, tooltip, or icon label) shows at least one concrete example of a letter-entry format (e.g. "decanters4,3")
- [x] **HELP-03**: ~~Input field placeholder text is concise (formats documented in dialog, not inline)~~ *(scope reduced — no separate dialog; hint is inline placeholder or small tooltip)*

## Future Requirements

Tracked for later milestones; not in v1.1 roadmap.

### Interaction Enhancements

- **INTERACT-V2-01**: User can undo the last tile drag (single-level undo)
- **INTERACT-V2-02**: User can clear all unfixed tiles in one tap (reset guesses, keep fixed letters)

### Entry Enhancements

- **ENTRY-V2-01**: User can import letters by photographing a crossword puzzle (OCR via ML Kit)

### UX Polish

- **UX-01**: Fixed-letter highlighting in history bottom sheet is more prominent (badge, underline, or coloured chip — currently subtle dark green text)

## Out of Scope

| Feature | Reason |
|---------|--------|
| Horizontal scroll for long words | Destroys spatial overview — core value proposition of the app |
| Error UI for letter/grid-size mismatch | Adds friction in a scratchpad tool; silent discard/pad is correct |
| Auto-launch keyboard on pre-fill | Pre-fill is a committed parse action, not a type-to-fill session |
| `FlowRow` for word wrap layout | Creates circular tile-size/wrap-width dependency; manual chunking preferred |
| `TooltipBox` / `PlainTooltip` for input help | `@ExperimentalMaterial3Api` and 200dp width limit; `AlertDialog` is stable and unconstrained |
| Automatic tooltip on app launch | Input placeholder already provides minimal cue; tooltip is on-demand |

## Traceability

| Requirement | Phase | Status |
|-------------|-------|--------|
| INPUT-01 | Phase 10 | Complete |
| INPUT-02 | Phase 10 | Out of scope |
| INPUT-03 | Phase 10 | Out of scope |
| INPUT-04 | Phase 10 | Complete |
| INPUT-05 | Phase 10 | Out of scope |
| INPUT-06 | Phase 10 | Out of scope |
| INPUT-07 | Phase 10 | Complete |
| INPUT-08 | Phase 10 | Complete |
| INPUT-09 | Phase 10 | Complete |
| INPUT-10 | Phase 10 | Complete |
| WRAP-01 | Phase 11 | Complete |
| WRAP-02 | Phase 11 | Complete |
| WRAP-03 | Phase 11 | Complete |
| WRAP-04 | Phase 11 | Complete |
| WRAP-05 | Phase 11 | Complete |
| HELP-01 | Phase 10 | Complete |
| HELP-02 | Phase 10 | Complete |
| HELP-03 | Phase 10 | Complete |

**Coverage:**
- v1.1 requirements: 14 total
- Mapped to phases: 14 ✓
- Unmapped: 0

---
*Requirements defined: 2026-06-10*
*Last updated: 2026-06-10 — traceability populated by gsd-roadmapper*
