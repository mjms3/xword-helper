# Phase 6: Fix / Unfix - Context

**Gathered:** 2026-06-08
**Status:** Ready for planning

<domain>
## Phase Boundary

Add double-tap to toggle a letter tile between normal (draggable) and fixed (light green, undraggable) states. Implements INTERACT-02 and INTERACT-03.

This phase does NOT add new gestures beyond double-tap, does NOT change tile visual design beyond the already-decided green fill, and does NOT touch the ViewModel reducer (already implemented in Phase 2).

</domain>

<decisions>
## Implementation Decisions

### Gesture
- **D-01:** Fix/unfix gesture is **double-tap** — not long-press. Long-press is already taken by drag (Phase 5 D-03). Gesture map: single tap = cursor placement, long-press = drag, double-tap = fix/unfix. This overrides the ROADMAP's "long-press" wording in Phase 6 success criteria.
- **D-02:** Keep single-tap **instant** — use `.clickable` for cursor placement (fires immediately on release) alongside a separate `pointerInput` double-tap detector. The two coexist on the same tile: first tap of a double-tap moves cursor immediately; second tap (within ~300ms) fires `ToggleFixed`. No 300ms single-tap delay.

### Fixed Tile Drag Behavior
- **D-03:** Fixed tiles have drag **completely disabled** — pass `enabled = !tile.isFixed` to `DraggableItem`. Long-pressing a fixed tile does nothing: no ghost, no animation. Green tile = immovable, unambiguously.

### Empty Tile Double-Tap
- **D-04:** Double-tapping an empty tile (no letter) is a **silent no-op** — consistent with Phase 3 D-07 (invalid input silently ignored). The ViewModel's `ToggleFixed` guard (`letter == null → return state`) handles this; no UI feedback needed.

### Claude's Discretion
- Double-tap time window (default ~300ms is fine; adjust only if device testing reveals issues).
- Whether to use `detectTapGestures(onDoubleTap = ...)` inside the separate `pointerInput`, or implement a manual two-tap timer.
- Whether the `enabled` flag on `DraggableItem` also suppresses the long-press-start visual (it should, since compose-dnd 0.4.0 respects `enabled = false`).

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Requirements
- `.planning/REQUIREMENTS.md` — INTERACT-02 (long-press unfixed tile → fixes it, turns light green, blocks drag), INTERACT-03 (long-press fixed tile → unfixes it, restores appearance, re-enables drag)
  - Note: "long-press" in REQUIREMENTS.md is the original spec; D-01 above overrides this to double-tap.

### Architecture / State
- `.planning/phases/02-state-model/02-CONTEXT.md` — D-10 (`SwapTiles` involving fixed tile is a no-op), D-11 (`ToggleFixed` on empty slot is a no-op)
- `.planning/phases/03-grid-rendering/03-CONTEXT.md` — D-04 (fixed tiles = light green background fill, keep border, no lock icon)
- `.planning/phases/05-drag-and-drop/05-CONTEXT.md` — D-03 (drag = long-press + move), D-04 (double-tap chosen for fix/unfix)

### Existing Code (read before modifying)
- `app/src/main/kotlin/com/example/xwordhelper/intent/GridIntent.kt` — `ToggleFixed(index: Int)` already exists
- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` — `handleToggleFixed` already implemented and tested
- `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` — already renders `FixedTileGreen` when `tile.isFixed`; needs `onDoubleTap` callback param added
- `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` — `DraggableTile` composable; needs `enabled = !tile.isFixed` on `DraggableItem` and double-tap wired through

### Project
- `.planning/PROJECT.md` — Core value (fast, tactile), offline constraint

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `GridIntent.ToggleFixed(index)`: already wired into the ViewModel reducer — Phase 6 only needs to dispatch it from the UI
- `TileCard.isFixed` → `FixedTileGreen` background: visual already renders correctly; no change to green color logic
- `DraggableItem(enabled = ...)`: compose-dnd 0.4.0 supports disabling drag per-item — just pass `enabled = !tile.isFixed`
- `detectTapGestures` is already imported in `GridScreen.kt` (used on the background dismiss handler)

### Established Patterns
- Phase 4 D-02: `LaunchedEffect` + `FocusRequester` for gesture side effects — same pattern applies if any LaunchedEffect is needed
- Phase 3 D-07: silent ignore for invalid gestures — applies to empty-tile double-tap (D-04)
- Phase 5: `DraggableTile` private composable in `GridScreen.kt` is the integration point for both `DraggableItem(enabled)` and the double-tap detector

### Integration Points
- `DraggableTile` composable in `GridScreen.kt` — add `enabled = !tile.isFixed` to `DraggableItem`, add double-tap `pointerInput` to the inner `Box`
- `TileCard` — add `onDoubleTap: () -> Unit = {}` callback parameter alongside existing `onClick`
- `GridScreen` — wire `onDoubleTap = { viewModel.handleIntent(GridIntent.ToggleFixed(flatIndex)) }` through the call chain

</code_context>

<specifics>
## Specific Ideas

- Double-tap must not introduce any delay on single-tap. Implement as parallel gesture detectors: `.clickable` (fast) + `Modifier.pointerInput` with `detectTapGestures(onDoubleTap = ...)` (parallel, does not block clickable).
- `DraggableItem(enabled = !tile.isFixed)` is the clean compose-dnd API for disabling drag — no custom gesture suppression needed.

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 06-fix-unfix*
*Context gathered: 2026-06-08*
