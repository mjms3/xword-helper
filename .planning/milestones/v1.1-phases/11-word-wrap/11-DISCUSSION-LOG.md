# Phase 11: Word Wrap - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-06-11
**Phase:** 11-word-wrap
**Areas discussed:** Tile size formula, Continuation row visual treatment, Row split strategy

---

## Tile size formula

| Option | Description | Selected |
|--------|-------------|----------|
| Always max size (56dp) | Every tile is always 56dp; short words don't fill the row | |
| Scale up for short words, wrap long ones | Keep current formula; wrap when tiles would be below a threshold | ✓ |

**User's choice:** Keep current formula (scale to fill row for short words, clamp 24–56dp). Tile size is consistent across all words in a session (longest word determines size). Wrapping triggers when the row would overflow.

**Notes:** User phrased it as "it's easier mentally if a word is all on one line" — keep existing behavior for words that fit; wrapping only when necessary.

---

## Wrap trigger

| Option | Description | Selected |
|--------|-------------|----------|
| Always wrap when row would overflow | Natural overflow point from the formula | ✓ |
| Wrap at minimum tile size threshold (e.g. 36dp) | Use a larger minimum before wrapping | |

**User's choice:** Wrap when row would overflow — `tilesPerRow = floor(availableWidth / (tileSizeDp + TILE_HORIZONTAL_GAP))`.

---

## Continuation row visual treatment

### Gap

| Option | Description | Selected |
|--------|-------------|----------|
| Match tile horizontal gap (4dp) | Same gap vertically as between tiles horizontally | ✓ |
| Slightly more breathing room (8–12dp) | A bit of vertical space, still tighter than 24dp word gap | |

**User's choice:** 4dp — "block-like feel, tight rows"

### Visual indicator

| Option | Description | Selected |
|--------|-------------|----------|
| Gap difference only — no extra visual | Tight gap is the only signal | ✓ |
| Left indent on continuation rows | ~8–16dp indent | |
| Connecting line or bracket on the left | Subtle vertical line | |

**User's choice:** Gap difference only. No additional chrome.

---

## Row split strategy

| Option | Description | Selected |
|--------|-------------|----------|
| Natural left-to-right chunking | Fill rows sequentially; orphan rows acceptable | ✓ |
| Balanced split (minimise orphans) | Roughly equal rows; more complex | |

**User's choice:** Natural chunking — `wordTileIndices.chunked(tilesPerRow)`.

---

## Claude's Discretion

- Edge case handling when `availableWidth` is very narrow (minimum 1 tile per row)
- Whether wrap formula is extracted to a top-level function for testability
- Alignment of the last (short) continuation row — left-aligned vs. centred

## Deferred Ideas

None — discussion stayed within phase scope.
