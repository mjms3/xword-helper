# Phase 4: Letter Entry - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-06-06
**Phase:** 04-letter-entry
**Areas discussed:** Typing mechanism, Tap to reposition, Backspace behaviour, Letter casing

---

## Typing Mechanism

| Option | Description | Selected |
|--------|-------------|----------|
| Hidden TextField | Zero-size invisible TextField behind grid; tiles stay purely visual; simpler for Phase 5 drag | ✓ |
| Per-tile TextField | Each TileCard contains its own TextField; focus advances tile-by-tile | |

**User's choice:** Hidden TextField (recommended)

---

## Focus trigger

| Option | Description | Selected |
|--------|-------------|----------|
| Auto-focus on grid load | Keyboard appears automatically when grid renders | ✓ (plus tap-to-refocus) |
| Tap anywhere on grid | User taps to bring keyboard up | |

**User's choice:** Auto-focus on load, but also need tap-to-refocus when word-length field steals focus. Both required.
**Notes:** User spotted that the word-length input can steal keyboard focus, so re-focus on tile tap is also needed alongside auto-focus.

---

## Tap to reposition

| Option | Description | Selected |
|--------|-------------|----------|
| Tap sets cursor | Tapping tile N moves cursor to slot N; type from there | ✓ |
| Always left-to-right from first empty | Cursor always advances from slot 0 | |

**User's choice:** Yes — tap sets cursor (recommended)

---

## Cursor visual indicator

| Option | Description | Selected |
|--------|-------------|----------|
| Highlighted border on active tile | Distinct border (primary colour, thicker) on cursor tile | ✓ |
| No visual indicator | Cursor position implicit | |

**User's choice:** Highlighted border (recommended)

---

## Backspace Behaviour

| Option | Description | Selected |
|--------|-------------|----------|
| Clear current, retreat if empty | If cursor tile has letter → clear & stay; if empty → clear previous & retreat | ✓ |
| Always retreat and clear previous | Always move back one and clear | |
| No backspace — overwrite only | Delete key does nothing | |

**User's choice:** Clear current tile, retreat cursor (recommended)

---

## Letter Casing

| Option | Description | Selected |
|--------|-------------|----------|
| Always uppercase | Coerce to uppercase on input; crossword convention | ✓ |
| Preserve user input | Store as typed; mixed case possible | |

**User's choice:** Always uppercase (recommended)

---

## Claude's Discretion

- Whether cursor index lives in `GridUiState` (ViewModel) or composable `remember` state
- Whether a new `GridIntent.MoveCursor(index)` intent is needed or cursor is UI-only state
- Exact token and stroke width for cursor highlight border
- Keyboard type hint (`KeyboardType.Text` vs `KeyboardType.Ascii`)

## Deferred Ideas

None.
