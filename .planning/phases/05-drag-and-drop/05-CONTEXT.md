# Phase 5: Drag and Drop - Context

**Gathered:** 2026-06-07
**Status:** Ready for planning

<domain>
## Phase Boundary

Add free-form tile drag-and-drop to the grid. Users can long-press any tile and drag it to any slot across any word row; releasing over a target slot swaps the two tiles. The `SwapTiles` reducer is already implemented and guarded (fixed tiles reject swaps). This phase wires a gesture layer on top of the existing grid UI.

</domain>

<decisions>
## Implementation Decisions

### Gesture Library
- **D-01:** Start with a `compose-dnd` 0.5.0 spike before committing to the library. The spike must prove both: (a) drag ghost follows the finger, and (b) a tile from one word row can be dropped onto a different word row and the swap fires correctly. If either criterion fails, fall back to raw `detectDragGesturesAfterLongPress`. The spike is the first task in the plan — all subsequent tasks branch on spike outcome.
- **D-02:** If the spike passes, use `compose-dnd` with its `DragAndDropContainer` / `DraggableItem` / `dropTarget` API. If it fails, implement with raw Compose gesture APIs (`Modifier.pointerInput` + `detectDragGesturesAfterLongPress` + `onGloballyPositioned` for hit-testing).

### Drag Initiation
- **D-03:** Drag initiates via **long-press + move** (using `detectDragGesturesAfterLongPress` or the compose-dnd equivalent). This preserves single tap for cursor/letter-entry (Phase 4) and leaves double-tap free for Phase 6's fix/unfix gesture.
- **D-04:** **IMPORTANT — Phase 6 gesture change:** The ROADMAP originally specified long-press for fix/unfix. This is overridden: fix/unfix will use **double-tap** (not long-press) in Phase 6. Single tap = cursor, long-press = drag, double-tap = fix/unfix. Phase 6 planning must follow this gesture model.

### Visual Drag Feedback
- **D-05:** While dragging, a **ghost copy of the tile floats under the finger** (slightly elevated — shadow or scale ~1.1×). The **source slot shows an empty placeholder** (same border, no letter) to indicate where the tile came from.
- **D-06:** The **tile currently under the finger (hover target) gets a highlighted border or tint** to indicate it's the drop target. On release, the ghost disappears and the two tiles swap positions.

### Drop Zone Detection
- **D-07:** Defer the specific hit-testing implementation to spike findings. If `compose-dnd` passes the spike, use its `dropTarget` modifier (library handles hit-testing across all registered zones including cross-word). If falling back to raw gestures, use `onGloballyPositioned` to record each tile's screen bounds and do manual coordinate comparison during drag.

### Claude's Discretion
- Ghost scale factor and shadow elevation values (e.g. 1.1× scale, 4dp elevation).
- Exact highlight colour for the hover target (e.g. `MaterialTheme.colorScheme.secondary` border).
- Placeholder appearance for the empty source slot during drag.
- Animation curve and duration for the swap transition on drop (if any).
- Whether to add haptic feedback on drag start (listed as deferred in REQUIREMENTS.md but a single `performHapticFeedback` is trivial if it fits).

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Requirements
- `.planning/REQUIREMENTS.md` — INTERACT-01 (drag any tile to any slot, swap semantics — not push-shift)

### Architecture / State
- `.planning/phases/02-state-model/02-CONTEXT.md` — D-05 (tile IDs are sequential flat indices, stable — used as drag library keys), D-10 (fixed tile swap is a no-op in reducer)
- `.planning/ROADMAP.md` §Phase 5 — Success Criteria (3 items: swap correctness, cross-word swap, visual elevation during drag)

### Project
- `.planning/PROJECT.md` — Core value (tactile rearrangement), offline constraint

### Library (if spike passes)
- `gradle/libs.versions.toml` — check whether `compose-dnd` is already declared before adding it (it is NOT present as of Phase 4 completion)
- compose-dnd GitHub: `https://github.com/MohamedRejeb/compose-dnd` — README has DragAndDropContainer / DraggableItem / dropTarget API examples

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` — `handleSwapTiles(fromIndex, toIndex)` is fully implemented and tested. Dispatch `GridIntent.SwapTiles(from, to)` on drop.
- `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` — already accepts `onClick` and `isActive` params; Phase 5 adds `isDragging: Boolean` and `isDropTarget: Boolean` params (or equivalent) for visual state.
- `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` — `TileGrid` iterates `wordRanges.forEach { range -> Row { range.forEach { flatIndex -> TileCard(...) } } }`. Phase 5 wraps this structure with the drag container.
- `pointerInput` already imported in `GridScreen.kt` — baseline gesture infrastructure in place.

### Established Patterns
- Flat index model: tiles are addressed by `flatIndex` into `uiState.tiles`. Both source and target of a swap are flat indices — no coordinate conversion needed.
- Immutability: `handleSwapTiles` produces a new `List<Tile>` — Phase 5 gesture layer just calls `viewModel.handleIntent(SwapTiles(from, to))`.
- MVI: no gesture state leaks into `GridUiState`. Drag visual state (is-dragging, hover-target) is local Compose state in the UI layer, not ViewModel state.

### Integration Points
- `TileGrid` in `GridScreen.kt` is the insertion point for the drag container — either wrapping the whole `Column` (compose-dnd approach) or adding `onGloballyPositioned` to each `TileCard` (raw approach).
- `TileCard.kt` will need additional parameters for drag visual states (dragging ghost, drop target highlight, empty placeholder).

</code_context>

<specifics>
## Specific Ideas

- Ghost tile: slight scale-up (~1.1×) + drop shadow — "lifted" feel matches Material Design drag patterns.
- Source slot during drag: same empty tile appearance as an unfilled slot (border, no letter) — familiar from Phase 3 rendering.
- Hover highlight: coloured border (e.g. secondary colour) on the tile under the finger — consistent with the active-cursor border introduced in Phase 4.

</specifics>

<deferred>
## Deferred Ideas

- **Haptic feedback on drag start** — listed as deferred in REQUIREMENTS.md out-of-scope. A single `performHapticFeedback(HapticFeedbackType.LongPress)` could be trivial; left to Claude's discretion if it fits cleanly.
- **Swap animation** — a brief cross-fade or position-swap animation on drop would feel polished. Not required by success criteria; Claude's discretion.
- **Phase 6 gesture override** — fix/unfix gesture changed from long-press to double-tap during this discussion. The ROADMAP.md §Phase 6 still says "Long-pressing" — Phase 6 planning must update this description and implement double-tap instead.

</deferred>

---

*Phase: 05-drag-and-drop*
*Context gathered: 2026-06-07*
