# Phase 11: Word Wrap - Context

**Gathered:** 2026-06-11
**Status:** Ready for planning

<domain>
## Phase Boundary

Add word wrapping to the tile grid. When a word has more tiles than fit in one screen row, it splits across multiple continuation rows — all part of the same logical word. The flat tile list, flat compose-dnd index scheme, and state model are unchanged. Wrapping is computed entirely in the UI layer (`TileGrid` composable) using the `BoxWithConstraints`-provided width. Drag-and-drop across continuation rows works without modification since compose-dnd already uses flat tile indices.

</domain>

<decisions>
## Implementation Decisions

### Tile Size Formula

- **D-01:** Keep the existing formula: `tileSizeDp = ((maxWidth - TILE_HORIZONTAL_GAP * (longestWord - 1)) / longestWord).coerceIn(TILE_MIN_SIZE, TILE_MAX_SIZE)`. This scales tiles to fill the row for short words (unchanged from Phase 3 D-08) and produces small tiles (clamped at 24dp) for very long words.
- **D-02:** Tile size is still determined by the **longest word in the session** so all words share the same tile size (unchanged from Phase 3 D-08). If the session is "20,6", both the 20-letter word and the 6-letter word render at the same tile size.

### Wrap Trigger

- **D-03:** Wrapping kicks in when a word's tiles would overflow the row width. Compute `tilesPerRow = floor((availableWidth + TILE_HORIZONTAL_GAP) / (tileSizeDp + TILE_HORIZONTAL_GAP))`. Any word with more tiles than `tilesPerRow` wraps. Short words (≤ `tilesPerRow` tiles) still render in a single row as before.

### Row Split Strategy

- **D-04:** Natural left-to-right chunking. Fill rows sequentially: first `tilesPerRow` tiles, next `tilesPerRow`, remainder on the last row. e.g., 13 tiles at 5 per row → rows of 5+5+3. Orphan rows (e.g., 3 tiles on the last row) are acceptable. No balancing logic.

### Continuation Row Visual Treatment

- **D-05:** Vertical gap between continuation rows of the same word = `TILE_HORIZONTAL_GAP` (4dp). This is the same as the horizontal tile gap, giving wrapped words a tight, block-like appearance.
- **D-06:** No additional visual indicator beyond the gap difference. The contrast between 4dp (continuation) and 24dp (`WORD_ROW_SPACING`, between distinct words) is the only visual signal that rows belong to the same word.

### State Model & Persistence

- **D-07:** `GridUiState` is unchanged — `wordRanges: List<IntRange>` stays as flat index ranges per word. The wrap computation is purely UI-layer; the state model has no concept of row chunks.
- **D-08:** Orientation change recomputes `tilesPerRow` automatically via `BoxWithConstraints` recomposition. Session state (tiles, wordLengths, fixed state) lives in the ViewModel and is unaffected.

### Claude's Discretion

- Exact `tilesPerRow` formula when `availableWidth` is very narrow (edge case: ensure at least 1 tile per row)
- Whether `tileSizeDp` or `tilesPerRow` computation is extracted to a separate top-level function for testability
- Exact padding/alignment of short rows within the word column (e.g., left-aligned vs centred when row has fewer tiles than `tilesPerRow` — last continuation row)

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Existing Grid Implementation
- `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` — `TileGrid` composable (lines 236–289); `BoxWithConstraints` block; current tile size formula; `TILE_HORIZONTAL_GAP`, `TILE_MIN_SIZE`, `TILE_MAX_SIZE`, `WORD_ROW_SPACING` constants; `DragAndDropContainer` wrapping the `Column`
- `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` — `TileCard` composable; unchanged in this phase but must be read for composable signature
- `app/src/main/kotlin/com/example/xwordhelper/model/GridUiState.kt` — `wordRanges: List<IntRange>`, `wordLengths: List<Int>`; unchanged in this phase

### Architecture / State
- `.planning/phases/03-grid-rendering/03-CONTEXT.md` — D-08 (tile size formula origin), D-09 (all-tiles-visible assumption, now relaxed for long words), D-11 (WORD_ROW_SPACING = 24dp)
- `.planning/phases/05-drag-and-drop/05-CONTEXT.md` — D-07 (flat index hit-testing with compose-dnd); confirms that compose-dnd indices are stable flat integers, no change needed

### Requirements
- `.planning/REQUIREMENTS.md` — WRAP-01 through WRAP-05 (all five are the active requirements for this phase)
- `.planning/ROADMAP.md` §Phase 11 — Success Criteria (5 items; all must be TRUE on completion)

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `BoxWithConstraints` — already in `TileGrid`; `maxWidth` available at the wrap calculation point
- `TILE_HORIZONTAL_GAP = 4.dp`, `TILE_MIN_SIZE = 24.dp`, `TILE_MAX_SIZE = 56.dp`, `WORD_ROW_SPACING = 24.dp` — all defined as private constants at the top of `GridScreen.kt`; continuation gap reuses `TILE_HORIZONTAL_GAP` value
- `DragAndDropContainer` — already wraps the full `Column`; continuation rows fall inside it; no changes to drag behaviour needed
- `DraggableTile` composable — already parameterised by flat `tileSizeDp` and `flatIndex`; continuation rows just pass the same values

### Established Patterns
- MVI: no drag or layout state in ViewModel — all visual state (`draggingFromIndex`, `hoverTargetIndex`) is local Compose state in `TileGrid`
- Flat index model: tiles addressed by `flatIndex` into `uiState.tiles`; word chunking uses `wordRanges[wordIndex].toList()` sliced by `tilesPerRow`
- ktlint + detekt enforced; `@file:Suppress("MagicNumber")` already at top of `GridScreen.kt` for constants

### Integration Points
- `TileGrid` composable is the only change point — modify the inner loop that currently renders `uiState.wordRanges.forEachIndexed { wordIndex, range -> Row { range.forEach { TileCard } } }` to chunk each range into rows
- `CONTINUATION_ROW_SPACING` — add a new private constant to `GridScreen.kt` for the 4dp gap (matches `TILE_HORIZONTAL_GAP` in value)
- No changes needed to: ViewModel, state model, TileCard, compose-dnd setup, gesture handling, session persistence

</code_context>

<specifics>
## Specific Ideas

- Continuation gap: exactly 4dp (same as `TILE_HORIZONTAL_GAP`) — "block-like feel, tight rows"
- No visual hint (no indent, no bracket) beyond the gap difference vs. 24dp word gap
- Natural chunking: `wordTileIndices.chunked(tilesPerRow)` — straightforward Kotlin

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 11-word-wrap*
*Context gathered: 2026-06-11*
