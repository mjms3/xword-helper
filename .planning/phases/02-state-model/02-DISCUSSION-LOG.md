# Phase 2: State Model - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-05-21
**Phase:** 02-state-model
**Areas discussed:** Grid state structure, Tile identity, Empty slot representation, Intent model detail

---

## Grid State Structure

| Option | Description | Selected |
|--------|-------------|----------|
| Flat List<Tile> + word boundaries | Single flat list with List<IntRange> boundaries | ✓ |
| List<Word> — word-grouped | Each Word holds its own List<Tile> | |
| Map<TilePosition, Tile> | Position-keyed map with (wordIndex, slotIndex) | |

**User's choice:** Flat List<Tile> + word boundaries

---

### Word Boundary Storage

| Option | Description | Selected |
|--------|-------------|----------|
| Derived field: List<IntRange> pre-computed | GridUiState holds both wordLengths and wordRanges | ✓ |
| Computed on demand | State only stores wordLengths, ranges computed as needed | |
| List<Int> word lengths only — boundaries implicit | Derivation via extension function | |

**User's choice:** Derived field — wordRanges pre-computed and stored in GridUiState

---

## Tile Identity

| Option | Description | Selected |
|--------|-------------|----------|
| Stable id: Int assigned at grid creation | Sequential IDs, travel with tile on swap | ✓ |
| Positional index only — no ID field | Position IS identity, no animation possible | |
| UUID string ID | Universally unique, more overhead | |

**User's choice:** Stable id: Int

### ID Reset Behaviour

| Option | Description | Selected |
|--------|-------------|----------|
| IDs restart from 0 on every new grid | Fresh IDs on SetWordLengths | ✓ |
| IDs keep incrementing across resets | Global counter | |

**User's choice:** IDs restart from 0 on grid rebuild

---

## Empty Slot Representation

| Option | Description | Selected |
|--------|-------------|----------|
| letter: Char? nullable | null = empty, non-null = filled | ✓ |
| Sealed TileContent: Empty \| Filled(char) | Explicit sealed class | |
| Sentinel EMPTY char | Always-filled with special character | |

**User's choice:** letter: Char? nullable

---

## Intent Model Detail

### Position passing

| Option | Description | Selected |
|--------|-------------|----------|
| Flat index into tiles list | SwapTiles(fromIndex, toIndex) | ✓ |
| Word + slot coordinate pair | TileCoord(wordIndex, slotIndex) | |
| Tile ID | SwapTiles(fromId, toId) | |

**User's choice:** Flat index

### Intents included in Phase 2

| Option | Description | Selected |
|--------|-------------|----------|
| SetWordLengths, TypeLetter, SwapTiles, ToggleFixed | Minimal set, toggle covers fix+unfix | ✓ |
| SetWordLengths, TypeLetter, SwapTiles, FixTile, UnfixTile | Separate explicit intents | |

**User's choice:** ToggleFixed (single intent for fix/unfix toggle)

### ViewModel wiring

| Option | Description | Selected |
|--------|-------------|----------|
| StateFlow<GridUiState> + fun handleIntent(GridIntent) | Simple synchronous MVI | ✓ |
| StateFlow<GridUiState> + Channel<GridIntent> | Fully reactive | |
| LiveData + ViewModel functions | Non-reactive | |

**User's choice:** StateFlow + handleIntent()

---

## Claude's Discretion

- Exact field ordering and `data class` design details
- Internal helper function names and test fixtures
- Package structure for ViewModel (alongside MainActivity or in viewmodel/ subpackage)

## Deferred Ideas

None
