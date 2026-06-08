# Phase 6: Fix / Unfix - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-06-08
**Phase:** 06-fix-unfix
**Areas discussed:** Tap experience, Fixed tile drag, Empty tile double-tap

---

## Tap Experience

| Option | Description | Selected |
|--------|-------------|----------|
| Keep single-tap instant | .clickable for cursor (fires immediately) + separate double-tap detector alongside it. First tap of a double-tap moves cursor, second tap fixes. | ✓ |
| Accept the ~300ms delay | Use detectTapGestures(onTap, onDoubleTap) on the tile. Every single-tap pauses briefly before firing. | |

**User's choice:** Keep single-tap instant
**Notes:** User wants the snappy cursor feel preserved. Parallel gesture detectors (.clickable + pointerInput) is the implementation path.

---

## Fixed Tile Drag

| Option | Description | Selected |
|--------|-------------|----------|
| Disable drag entirely on fixed tiles | enabled = !tile.isFixed on DraggableItem. Long-press does nothing — no ghost, no animation. | ✓ |
| Allow drag but silently reject the swap | Ghost appears and follows finger, but swap is no-opped on drop. Ghost snaps back. | |

**User's choice:** Disable drag entirely
**Notes:** Clean and unambiguous. Green tile = immovable, visually and gesturally.

---

## Empty Tile Double-Tap

| Option | Description | Selected |
|--------|-------------|----------|
| Silent no-op | Nothing happens, consistent with Phase 3 D-07 (invalid input silently ignored). | ✓ |
| Brief visual feedback | Tile briefly flashes to indicate "can't fix an empty slot". | |

**User's choice:** Silent no-op
**Notes:** Consistent with established pattern from Phase 3. ViewModel guard handles it (ToggleFixed on empty tile returns state unchanged).

---

## Claude's Discretion

- Double-tap time window value
- Whether to use detectTapGestures(onDoubleTap) or manual two-tap timer inside pointerInput
- Whether compose-dnd 0.4.0 enabled=false also suppresses the long-press-start visual

## Deferred Ideas

None — discussion stayed within phase scope.
