# Phase 10: Pre-fill - Context

**Gathered:** 2026-06-11
**Status:** Ready for planning

<domain>
## Phase Boundary

Wire `parseSmartInput()` into the submission flow so users see tiles pre-populated immediately when they type a letter-based input. Three valid forms only (from Phase 9 grammar): pure letters (`decanters`), letters+numeric suffix (`decanters4,3`), numeric-only passthrough (`7,3`). Keyboard does not open after letter input. Input field clears on success. Placeholder text updated to hint at the new format.

This phase does NOT change drag-and-drop, fix/unfix, session history, or word wrap. Strictly additive to the submission handler.

</domain>

<decisions>
## Implementation Decisions

### Parser Integration (GridScreen.kt wiring point)

- **D-09:** Replace `parseWordLengths(raw)` at `GridScreen.kt:121` with `parseSmartInput(raw)`. The submission lambda becomes:
  ```kotlin
  onWordLengthsSubmitted = { raw ->
      val parsed = parseSmartInput(raw)
      if (parsed != null) {
          viewModel.handleIntent(GridIntent.SetWordLengths(parsed.wordLengths, parsed.letters))
      }
  }
  ```
  Invalid inputs (returns null) are silently ignored — same as the existing `parseWordLengths` null branch.

### Intent Design

- **D-10:** Extend `GridIntent.SetWordLengths` to carry `initialLetters: List<Char> = emptyList()`:
  ```kotlin
  data class SetWordLengths(
      val lengths: List<Int>,
      val initialLetters: List<Char> = emptyList(),
  ) : GridIntent()
  ```
  One intent for one user action. `handleSetWordLengths` distributes letters left-to-right into tile slots, surplus discarded, deficit leaves trailing tiles empty (`null`). Session is saved once (with pre-filled tiles). No separate `PrefillTiles` intent needed.

### Keyboard Suppression

- **D-11 (from Phase 9 SC-5 + D-08):** `keyboardRequested = initialLetters.isEmpty()`. Keyboard opens only for numeric-only input (existing behavior preserved). Letter input → tiles are already filled, keyboard would be distracting.

### Cursor After Pre-fill (from Phase 9 D-08)

- **D-12:** After pre-fill, `cursorIndex = minOf(initialLetters.size, totalTileCount - 1)`. This positions the cursor at the first empty tile (or the last tile if all filled).

### Input Field Behaviour

- **D-13:** Input field clears on successful submission. `WordLengthInput` passes a `resetTrigger` (or similar mechanism) that resets `textValue` to `""` when the ViewModel accepts the input. Implementation detail: could be a callback from `onSubmit` return value, or a state key the composable observes. Claude's discretion on exact mechanism.

### Placeholder / Label

- **D-14:** Remove the `label` parameter from `OutlinedTextField` in `WordLengthInput.kt`. Placeholder becomes `"New session (e.g. decanters4,3)"`. The floating label is dropped entirely — simpler outline, placeholder carries the full hint.
  - Remove: `private const val INPUT_LABEL = "Word lengths (e.g. 7,3)"`
  - Update: `private const val INPUT_PLACEHOLDER = "New session (e.g. decanters4,3)"`

### Pre-filled Tile State

- **D-15:** Pre-filled tiles are `isFixed = false` (unfixed, draggable). Same as tiles created by numeric-only input. Matches REQUIREMENTS INPUT-09.

### Auto-save

- **D-16:** Pre-filled tiles are saved as part of the session created in `handleSetWordLengths` (the coroutine saves with the distributed letters, not with an empty tile list). `PrefillTiles` intent is NOT needed in `isTileModifyingIntent` because session saving is handled within `handleSetWordLengths` itself.

### Claude's Discretion

- Exact mechanism for clearing the input field on submit (callback, state key, etc.) — choose what's cleanest for the composable boundary
- Letter distribution loop implementation in `handleSetWordLengths`
- Test structure for new ViewModel behaviour (follow existing `GridViewModelTest.kt` patterns)

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Integration Points
- `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` — line 121: the `onWordLengthsSubmitted` lambda; this is the wiring point for `parseSmartInput`
- `app/src/main/kotlin/com/example/xwordhelper/intent/GridIntent.kt` — `SetWordLengths` data class to extend with `initialLetters`
- `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` — `handleSetWordLengths()` and `isTileModifyingIntent()` to modify
- `app/src/main/kotlin/com/example/xwordhelper/ui/WordLengthInput.kt` — label/placeholder strings + field clearing behaviour

### Parser (Phase 9 output)
- `app/src/main/kotlin/com/example/xwordhelper/ui/ParseSmartInput.kt` — `parseSmartInput()` + `ParsedInput(wordLengths, letters)` API
- `app/src/test/kotlin/com/example/xwordhelper/ui/ParseSmartInputTest.kt` — parser contract; regression must stay green
- `.planning/phases/09-parser-foundation/09-CONTEXT.md` — D-01–D-08 all locked; grammar decisions are upstream constraints

### Existing Patterns
- `app/src/main/kotlin/com/example/xwordhelper/model/GridUiState.kt` — `keyboardRequested: Boolean` field; how keyboard suppression is communicated
- `app/src/main/kotlin/com/example/xwordhelper/model/Tile.kt` — `letter: Char?`, `isFixed: Boolean`
- `app/src/test/kotlin/com/example/xwordhelper/viewmodel/` — existing ViewModel test patterns to follow

### Requirements
- `.planning/REQUIREMENTS.md` — INPUT-01, INPUT-04, INPUT-07, INPUT-08, INPUT-09, INPUT-10, HELP-01, HELP-02, HELP-03 are the active requirements for this phase

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `parseSmartInput()` — already implemented in Phase 9; just needs calling at `GridScreen.kt:121`
- `handleSetWordLengths()` in `GridViewModel.kt` — existing session creation and tile building logic; extend rather than replace
- `buildEmptyTiles()` helper — can be adapted to build pre-filled tiles

### Established Patterns
- MVI: intents dispatched via `handleIntent()`; state mutations via `reduce()`
- `keyboardRequested = true/false` in `GridUiState` controls keyboard behaviour via `LaunchedEffect` in `GridScreen.kt:93`
- `isTileModifyingIntent()` controls which intents trigger `saveCurrentSession()`
- `@file:Suppress("MagicNumber")` on test files

### Integration Points
- `GridScreen.kt:121` — single wiring point; change `parseWordLengths` → `parseSmartInput` here
- `GridIntent.SetWordLengths` — extend with optional `initialLetters: List<Char> = emptyList()`
- `handleSetWordLengths` — add letter distribution: `letters.getOrNull(slotIndex)` for each tile slot
- `WordLengthInput.kt` — remove `label` param, update placeholder constant, add clear-on-submit mechanism

</code_context>

<specifics>
## Specific Ideas

- Placeholder: exactly `"New session (e.g. decanters4,3)"` — user confirmed this wording
- Input field clearing: happens on successful submit (when `parseSmartInput` returns non-null and intent is dispatched)
- "decanters4,3" as the example shows the most discoverable new feature (combined format) — pure numeric users already know `7,3` works

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 10-pre-fill*
*Context gathered: 2026-06-11*
