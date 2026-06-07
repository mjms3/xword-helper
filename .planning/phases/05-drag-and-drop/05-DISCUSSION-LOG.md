# Phase 5: Drag and Drop - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-06-07
**Phase:** 05-drag-and-drop
**Areas discussed:** Gesture library, Drag initiation, Visual drag feedback, Drop zone detection

---

## Gesture Library

| Option | Description | Selected |
|--------|-------------|----------|
| Spike compose-dnd first | Write a proof-of-concept. Pass/fail determines whether to use the library or fall back | ✓ |
| Raw detectDragGestures | Skip spike, go straight to raw Compose gesture APIs | |
| compose-dnd, commit directly | Add library and implement without a spike | |

**User's choice:** Spike compose-dnd first
**Notes:** Spike must prove BOTH: (a) drag ghost follows finger, AND (b) cross-word drop fires swap correctly. Either failure triggers raw-gestures fallback.

---

## Drag Initiation

| Option | Description | Selected |
|--------|-------------|----------|
| Immediate press-and-move | Drag begins on move past slop threshold. Long-press stays free for fix gesture | |
| Long-press then drag | Hold briefly before dragging. Phase 6 fix must use a different gesture | |
| User proposed alternative | Single tap = cursor, long-press = drag, triple-tap = fix/unfix | |

**User's choice:** User proposed: single tap = cursor, long-press + drag = rearrange, triple-tap = fix/unfix
**Follow-up:** Claude suggested double-tap instead of triple-tap (more standard on Android, easier timing window)

| Option | Description | Selected |
|--------|-------------|----------|
| Double-tap to fix/unfix | Standard Android toggle idiom. Single tap = cursor, long-press = drag, double-tap = fix | ✓ |
| Triple-tap to fix/unfix | Original user proposal. Fiddly timing window on mobile | |
| You decide | Leave gesture to Claude during Phase 6 | |

**Final decision:** Gesture model: single tap = cursor, long-press + drag = rearrange, double-tap = fix/unfix.
**Notes:** This overrides the ROADMAP.md Phase 6 description which specified "long-press" for fix/unfix. Phase 6 planning must implement double-tap instead.

---

## Visual Drag Feedback

| Option | Description | Selected |
|--------|-------------|----------|
| Ghost follows finger, source slot empty | Ghost floats at ~1.1× scale with shadow; source shows empty placeholder | ✓ |
| Ghost follows finger, source tile stays | Source looks unchanged; ghost floats. Simpler but less clear | |
| No ghost — tile teleports on release | Minimal implementation; abrupt UX | |

**User's choice:** Ghost follows finger, source slot goes empty

| Option | Description | Selected |
|--------|-------------|----------|
| Target tile highlights | Coloured border or background tint on the tile under the finger | ✓ |
| No hover highlight | No visual change during hover; simpler | |
| You decide | Leave hover style to Claude | |

**User's choice:** Target tile highlights with coloured border or tint

---

## Drop Zone Detection

| Option | Description | Selected |
|--------|-------------|----------|
| Library handles it (compose-dnd dropTarget) | dropTarget modifier registers each tile; library does hit-testing across all zones | |
| Manual coordinate geometry | onGloballyPositioned tracks tile bounds; manual comparison during drag | |
| Defer to spike findings | Spike determines which approach is practical | ✓ |

**User's choice:** Defer to spike findings — planning chooses based on spike outcome.

---

## Claude's Discretion

- Ghost scale factor and shadow elevation
- Exact highlight colour for hover target
- Placeholder appearance for empty source slot
- Swap animation on drop
- Haptic feedback (trivial but deferred per REQUIREMENTS.md)

## Deferred Ideas

- Haptic feedback on drag start (REQUIREMENTS.md out-of-scope; could be trivial)
- Swap animation on drop (polish; not in success criteria)
- Phase 6 ROADMAP update: "long-press" for fix/unfix replaced by "double-tap" per this discussion
