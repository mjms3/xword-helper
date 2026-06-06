# Phase 4: Letter Entry - Context

**Gathered:** 2026-06-06
**Status:** Ready for planning

<domain>
## Phase Boundary

Wire keypresses into tile slots. When the user types, letters appear in tiles left-to-right from the cursor position; the cursor advances after each character; the keyboard auto-dismisses after the last slot is filled. Fixed tiles (Phase 6) are not in scope here — `isFixed` guard is already in the ViewModel but this phase does not expose the fix gesture.

Phase 3 delivered a static tile grid driven by `GridViewModel`. This phase adds the letter-entry interaction layer on top of that grid, with no layout or visual changes other than the cursor highlight on the active tile.

</domain>

<decisions>
## Implementation Decisions

### Typing Mechanism
- **D-01:** A single hidden (zero-size, transparent) `BasicTextField` sits behind/over the tile grid and captures all keypresses. Tiles remain purely visual composables — they do not themselves contain text fields. This keeps Phase 5 drag gesture composition clean: drag modifiers go on TileCard, keyboard capture goes on the hidden field.
- **D-02:** The hidden field auto-focuses when the grid renders (triggered via `LaunchedEffect` + `FocusRequester.requestFocus()` after `SetWordLengths` produces a non-empty grid). Tapping any tile also calls `focusRequester.requestFocus()` to re-acquire focus if the word-length input or another element stole it. Both behaviors are required.
- **D-03:** Only alphabetic characters (A–Z) reach the ViewModel as `TypeLetter` intents. Non-alpha input (digits, punctuation, spaces) is silently dropped before dispatch. Consistent with the D-07 silent-ignore pattern from Phase 3.

### Cursor Position
- **D-04:** Tapping a tile sets the cursor to that tile's index. Typing then fills from that position forward (overwriting existing letters). This lets users correct a specific letter without backspacing through the whole word.
- **D-05:** The tile at the cursor position is visually distinguished by a highlighted border (primary colour, thicker stroke) so the user always knows where the next keypress will land. No other visual change (no background fill, no overlay).

### Backspace Behaviour
- **D-06:** Backspace/delete semantics: if the cursor tile has a letter → clear it and keep cursor in place; if the cursor tile is already empty → clear the previous tile and retreat cursor by one. This matches standard text-input feel. Backspace at index 0 with an empty tile is a no-op.

### Letter Casing
- **D-07:** All letters are coerced to uppercase before being dispatched as `TypeLetter` intents. The ViewModel stores `Char` — the UI layer performs `char.uppercaseChar()` before building the intent. Consistent with crossword convention and avoids mixed-case display.

### Keyboard Dismiss
- **D-08:** The keyboard auto-dismisses when the cursor advances past the last tile slot (i.e. after typing into the final slot, index equals `tiles.lastIndex`). Implements ENTRY-02 without the user tapping Done. Uses `LocalSoftwareKeyboardController.hide()`.

### Claude's Discretion
- Whether cursor index lives in `GridUiState` (ViewModel-managed, survives recomposition and orientation via `SavedStateHandle`) or in composable `remember` state. ViewModel ownership is preferred for testability and to support RELY-01 (orientation retention, Phase 7) — the researcher/planner should evaluate whether adding `cursorIndex: Int` to `GridUiState` now avoids a Phase 7 refactor.
- Whether `GridIntent.TypeLetter` is extended or a new `GridIntent.MoveCursor(index)` intent is added for tap-to-reposition.
- Exact primary-colour token and stroke width for the cursor highlight border.
- Whether the hidden `BasicTextField` uses `KeyboardOptions(keyboardType = KeyboardType.Text)` or `KeyboardType.Ascii` to prefer the letter keyboard.

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Requirements
- `.planning/REQUIREMENTS.md` — ENTRY-01 (type to fill, auto-advance), ENTRY-02 (auto-dismiss after last slot)

### Architecture
- `.planning/ROADMAP.md` §Phase 4 — Goal, Success Criteria (2 items)
- `.planning/phases/02-state-model/02-CONTEXT.md` — State model contract: `GridIntent.TypeLetter(index, char)` already implemented in ViewModel
- `.planning/phases/03-grid-rendering/03-CONTEXT.md` — D-07 (silent ignore), D-09 (all tiles always visible), tile visual contract

### Existing Code
- `app/src/main/kotlin/com/example/xwordhelper/intent/GridIntent.kt` — `TypeLetter` and `SwapTiles` intents (no changes needed for this phase)
- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` — `handleTypeLetter` reducer already correct; cursor state placement decision needed
- `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` — integration point: hidden field and cursor state live here or in a new composable
- `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` — needs `onClick` lambda and cursor-highlight border variant

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `GridViewModel.handleTypeLetter(state, index, char)`: Already implemented and unit-tested. Takes flat tile index and char — Phase 4 UI just needs to supply correct index.
- `TileCard(tile, size, modifier)`: Purely visual — add `onClick: () -> Unit` param and an `isActive: Boolean` param for cursor highlight. No structural changes needed.
- `GridScreen` / `GridScreenContent`: Integration point — hidden `BasicTextField` and `FocusRequester` live here or in a `TileGridWithInput` wrapper composable.
- `GridUiState.tiles`: Flat list — cursor index maps directly to `tiles[cursorIndex]`.

### Established Patterns
- MVI: all state changes via `viewModel.handleIntent(...)` — cursor movement dispatched as intent (or cursor lives in composable state if kept local).
- Silent-ignore: non-alpha keys dropped before dispatch (mirrors `parseWordLengths` null-check pattern).
- `collectAsStateWithLifecycle()`: already in `GridScreen` — no new lifecycle plumbing needed.

### Integration Points
- `TileGrid` composable in `GridScreen.kt`: each tile's `TileCard` gains an `onClick` to set cursor; the hidden field is overlaid on the grid.
- `GridUiState` or composable state: cursor index tracked here; passed down to `GridScreenContent` as a parameter.

</code_context>

<specifics>
## Specific Ideas

- The hidden `BasicTextField` pattern is the standard Compose approach for custom keyboard-input surfaces (used in terminal emulators, code editors, game input). It avoids the complexity of per-tile IME connections.
- Both auto-focus on grid load AND tap-to-refocus are needed: user submits word lengths → keyboard opens automatically; user edits word-length field → keyboard switches to that field; user taps a tile → keyboard switches back to tile entry.

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 04-letter-entry*
*Context gathered: 2026-06-06*
