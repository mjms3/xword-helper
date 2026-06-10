# Architecture Research: v1.1 — Smart Input & Word Wrap

**Project:** xword-helper
**Researched:** 2026-06-10
**Confidence:** HIGH (all analysis grounded in direct codebase inspection + official Compose APIs)

---

## Input Parser

### Location: Pure utility function in `ui/` package (not ViewModel, not composable)

The existing `parseWordLengths(input: String): List<Int>?` lives in `ui/ParseWordLengths.kt` and is already a pure `internal` function with its own test file. The smart parser is a natural extension of this pattern, not a new architectural layer.

**Do not move parsing into the ViewModel.** The ViewModel's `handleSetWordLengths` already receives a `List<Int>` — it knows nothing about raw strings. Parsing is UI-layer responsibility: the composable interprets the user's raw text into a typed value and dispatches the typed intent. This boundary is clean and already tested.

**The new parser returns a richer result type** because smart input now carries both lengths *and* optional initial letters:

```kotlin
// ui/ParseSmartInput.kt
data class ParsedInput(
    val wordLengths: List<Int>,
    val initialLetters: List<List<Char?>>   // outer = word, inner = slot (null = empty)
)

internal fun parseSmartInput(input: String): ParsedInput?
```

The `ParsedInput.initialLetters` is a jagged list: `initialLetters[wordIndex][slotIndex]` gives the pre-filled `Char?` for that slot. An empty inner list or all-nulls means no pre-fill for that word.

### Data Flow

```
User types "CATS 3"
        │
        ▼
WordLengthInput.onSubmit(rawText)
        │
        ▼
parseSmartInput(rawText)         ← pure function in ui/ package
        │
        ├─ null  → no-op (invalid input, show error or ignore)
        │
        └─ ParsedInput(wordLengths=[4,3], initialLetters=[['C','A','T','S'],[null,null,null]])
                │
                ▼
        GridScreen calls:
          viewModel.handleIntent(SetWordLengths(parsedInput.wordLengths))
          // then pre-fill letters if any (see Tile Pre-fill section)
```

### New / Modified Components

| Component | Status | Change |
|-----------|--------|--------|
| `ui/ParseSmartInput.kt` | NEW | Replaces `ParseWordLengths.kt` or adds alongside it |
| `ui/ParseWordLengthsTest.kt` → `ui/ParseSmartInputTest.kt` | NEW/EXTENDED | Full test coverage for new formats |
| `ui/WordLengthInput.kt` | MODIFIED | Wire `parseSmartInput` instead of `parseWordLengths`; update label/placeholder text |
| `ui/GridScreen.kt` | MODIFIED | Call pattern changes (see Tile Pre-fill section) |

**Recommendation: add `ParseSmartInput.kt` as a new file** rather than modifying `ParseWordLengths.kt`. This keeps the old parser available for tests during transition and makes the new parser's scope explicit. Remove `ParseWordLengths.kt` once all call sites are migrated.

### Supported Input Formats

Research-driven inference from the milestone description ("letters, comma/space-separated words, mixed letter+number formats"):

| Input | Result |
|-------|--------|
| `"7,3"` | lengths=[7,3], no pre-fill (backward compat) |
| `"cats,dog"` | lengths=[4,3], pre-fill=CATS/DOG |
| `"CATS 3"` | lengths=[4,3], pre-fill=CATS/none |
| `"C_TS 3"` | lengths=[4,3], pre-fill=C_TS with blank at index 1 |
| `"7"` | lengths=[7], no pre-fill |
| `"cats"` | lengths=[4], pre-fill=CATS |

The parsing strategy: split on comma or whitespace (respecting the grouping intent), then for each token determine if it is: (a) a pure integer → word-length-only, (b) a pure letter string → word-length = string.length, pre-fill = chars, (c) a letter string with `_` → word-length = string.length, blanks at `_` positions.

Edge cases to handle in tests: mixed case (coerce to uppercase), numbers mixed into letter strings (ambiguous — treat entire token as letter-count), empty tokens.

---

## Tile Pre-fill

### MVI Integration: New intent `PrefillTiles`, dispatched immediately after `SetWordLengths`

The cleanest MVI approach is a **second intent** dispatched synchronously after `SetWordLengths` when parsed letters are present. This preserves the single-responsibility of each intent.

**Do not extend `SetWordLengths` to carry letters.** The `handleSetWordLengths` handler already has a coroutine launch for session persistence. Tacking letter data onto the same intent merges two distinct concerns (grid structure vs. initial content) and makes the handler harder to unit-test independently.

**Call site in `GridScreen`:**

```kotlin
onWordLengthsSubmitted = { raw ->
    val parsed = parseSmartInput(raw)
    if (parsed != null) {
        viewModel.handleIntent(GridIntent.SetWordLengths(parsed.wordLengths))
        if (parsed.hasInitialLetters()) {
            viewModel.handleIntent(GridIntent.PrefillTiles(parsed.initialLetters))
        }
    }
}
```

Because `SetWordLengths` produces its new `GridUiState` synchronously (the coroutine only handles session persistence, not the state update — confirmed by reading `handleSetWordLengths`), the `PrefillTiles` intent dispatched on the very next line sees the freshly-built empty tile list. No race condition.

### New Intent

```kotlin
// GridIntent.kt — add one variant
data class PrefillTiles(
    val letters: List<List<Char?>>  // letters[wordIndex][slotIndex]
) : GridIntent()
```

### ViewModel Reducer

```kotlin
is GridIntent.PrefillTiles -> handlePrefillTiles(state, intent.letters)
```

```kotlin
private fun handlePrefillTiles(
    state: GridUiState,
    letters: List<List<Char?>>,
): GridUiState {
    if (letters.isEmpty() || state.wordRanges.isEmpty()) return state
    val updatedTiles = state.tiles.toMutableList()
    letters.forEachIndexed { wordIndex, wordLetters ->
        val range = state.wordRanges.getOrNull(wordIndex) ?: return@forEachIndexed
        wordLetters.forEachIndexed { slotOffset, char ->
            val flatIndex = range.first + slotOffset
            if (flatIndex in updatedTiles.indices && char != null) {
                updatedTiles[flatIndex] = updatedTiles[flatIndex].copy(letter = char)
            }
        }
    }
    return state.copy(tiles = updatedTiles.toList())
}
```

### State Changes

| Field | Change |
|-------|--------|
| `GridUiState` | No new fields. `PrefillTiles` only mutates `tiles`. |
| `GridIntent` | Add `PrefillTiles(letters: List<List<Char?>>)` |

### Session Persistence Trigger

`PrefillTiles` must be added to `isTileModifyingIntent()` in `GridViewModel` so that pre-filled tiles are auto-saved to the session. Without this, a session created from a smart input string would persist as empty tiles.

```kotlin
private fun isTileModifyingIntent(intent: GridIntent): Boolean =
    intent is GridIntent.TypeLetter ||
        intent is GridIntent.Backspace ||
        intent is GridIntent.SwapTiles ||
        intent is GridIntent.ToggleFixed ||
        intent is GridIntent.PrefillTiles   // ← add this
```

### Cursor Placement After Pre-fill

After `PrefillTiles`, the cursor should advance to the first empty slot (first tile where `letter == null`). This can be done in the `PrefillTiles` reducer by computing the new `cursorIndex`:

```kotlin
val firstEmpty = updatedTiles.indexOfFirst { it.letter == null }.takeIf { it >= 0 } ?: 0
return state.copy(tiles = updatedTiles.toList(), cursorIndex = firstEmpty)
```

---

## Word Wrap

### Compose Layout Approach: Evaluated

Three candidates were evaluated:

#### Option A: `FlowRow` (stable in Compose Foundation 1.8+ / BOM 2025.04.01+)

`FlowRow` (no `@ExperimentalLayoutApi` annotation on the non-overflow overload — confirmed stable as of BOM 2025.04.01, and the project uses BOM 2026.04.01) automatically wraps children when they overflow the available width.

**Problem with FlowRow for this use case:** `FlowRow` wraps *items* individually. In this grid, each item is a tile (say 48dp wide). A 15-letter word with 4dp gaps = 15 × 48 + 14 × 4 = 776dp — much wider than a typical phone (360–430dp). FlowRow would wrap individual tiles onto new lines, which is exactly the visual goal.

**However, there is a critical drag-and-drop complication.** The `compose-dnd` library (currently at version 0.4.0 in the project — note `libs.versions.toml` shows `composeDnd = "0.4.0"`, not 0.5.0 as the CLAUDE.md mentions) draws its drag ghost in an overlay above the `DragAndDropContainer`. It uses each `DraggableItem`'s screen-relative position to anchor the ghost. This calculation does not depend on the parent layout being a single `Row`. FlowRow's multi-row wrapping is transparent to compose-dnd because the library reads composable positions after layout, not during it.

**The real FlowRow problem is tile-size calculation.** The current `TileGrid` uses `BoxWithConstraints` to compute `tileSizeDp` based on the *longest word*:
```kotlin
val longestWord = uiState.wordLengths.maxOrNull() ?: 1
val rawTileSize = (maxWidth - TILE_HORIZONTAL_GAP * (longestWord - 1)) / longestWord
```
This assumes all tiles in a word fit on a single row. With FlowRow, the actual row length depends on how many tiles fit before wrapping, which itself depends on `tileSizeDp` — a circular dependency.

#### Option B: `LazyVerticalGrid`

`LazyVerticalGrid` is designed for equal-cell grids with a fixed number of columns or a fixed cell size. It does not naturally model "7 tiles, then gap, then 3 tiles" — word boundaries become invisible. Drag-and-drop with `LazyVerticalGrid` is also known to have coordinate offset issues because lazy items are laid out in a scrolling viewport, and ghost positions must account for scroll offset. **Ruled out.** This would require a full architecture change for a layout that provides no benefit over the manual approach.

#### Option C: Manual Row Chunking (Recommended)

Pre-compute wrap breakpoints in a pure function. For each word, calculate how many tiles fit per row given the target tile size, then render each chunk as a separate `Row` (the existing layout primitive).

```kotlin
// Pure function — no Compose dependency
fun computeRowChunks(
    wordLength: Int,
    tileSizeDp: Float,
    tileGapDp: Float,
    availableWidthDp: Float,
): List<Int> {
    val tilesPerRow = maxOf(1, ((availableWidthDp + tileGapDp) / (tileSizeDp + tileGapDp)).toInt())
    return buildList {
        var remaining = wordLength
        while (remaining > 0) {
            val chunk = minOf(remaining, tilesPerRow)
            add(chunk)
            remaining -= chunk
        }
    }
}
```

Then in the composable:

```kotlin
val chunks = computeRowChunks(wordLength, tileSizeDp.value, TILE_HORIZONTAL_GAP.value, maxWidth.value)
var tileOffset = wordRange.first
chunks.forEach { chunkSize ->
    Row(horizontalArrangement = Arrangement.spacedBy(TILE_HORIZONTAL_GAP)) {
        repeat(chunkSize) { _ ->
            DraggableTile(flatIndex = tileOffset, ...)
            tileOffset++
        }
    }
    Spacer(modifier = Modifier.height(TILE_HORIZONTAL_GAP)) // continuation row gap
}
```

### Recommended Approach: Manual Row Chunking (Option C)

**Rationale:**

1. **Tile size calculation remains deterministic.** The circular dependency problem of FlowRow (tile size depends on row length, row length depends on tile size) is avoided because chunking is computed *after* `tileSizeDp` is determined by `BoxWithConstraints`.

2. **Composition with compose-dnd remains identical.** Each `DraggableTile` is still a `DraggableItem` + `dropTarget` composable inside the same `DragAndDropContainer`. The drag ghost positioning is unaffected because compose-dnd reads screen-relative positions post-layout.

3. **`computeRowChunks` is a pure function** — fully unit-testable without Compose test rules. FlowRow wrapping is an implicit runtime behavior that is harder to assert in tests.

4. **The existing tile size logic is preserved.** `BoxWithConstraints` still computes `tileSizeDp` from the longest word. For a wrapped word, `longestWord` should be interpreted as "the number of tiles that fit on one row when tiling at TILE_MIN_SIZE" — which is naturally what `coerceIn(TILE_MIN_SIZE, TILE_MAX_SIZE)` enforces.

5. **Visual continuity cue.** Wrapped rows should be indented slightly (e.g., `Modifier.padding(start = tileSizeDp / 2)`) to signal they are a continuation of the same word, not a separate word. This indent is trivially added to continuation rows in the manual approach. With FlowRow, expressing "first row has no indent but subsequent rows do" requires custom `FlowRowScope` logic.

### Impact on Existing TileGrid / TileRow

The current `TileGrid` private composable (in `GridScreen.kt`) has this structure:
```
BoxWithConstraints {
    DragAndDropContainer {
        Column {
            uiState.wordRanges.forEachIndexed { wordIndex, range ->
                Row { range.forEach { DraggableTile(...) } }
            }
        }
    }
}
```

Changes required:

1. **Replace the inner `Row` per word with a `Column` of chunked `Row`s** per word. The outer `Column` per word stays; each word now renders one or more `Row`s.

2. **`tileSizeDp` calculation stays the same** (`BoxWithConstraints` + coerce). No change needed here — the tile-size logic already handles "tiles are at minimum size" naturally.

3. **Word gap (`WORD_ROW_SPACING`)** still separates *words*. Continuation row gap (smaller, e.g. `TILE_HORIZONTAL_GAP`) separates continuation rows within the same word. Introduce a new constant: `private val CONTINUATION_ROW_SPACING = 4.dp`.

4. **The `DraggableTile` composable itself is unchanged.** It still takes `flatIndex`, `tileSizeDp`, etc.

5. **`TileRow` as a separate composable** — the codebase does not currently have an explicit `TileRow` composable (the row rendering is inlined in `TileGrid`). No refactor needed; the chunking logic is added inline.

### Tile Size for Wrapped Words

Current formula: `(maxWidth - gap × (longestWord - 1)) / longestWord`

For wrapped words, the *visual* longest row is `tilesPerRow` (the chunk size), not `longestWord`. Tiles should be sized to fill the row when there are `tilesPerRow` tiles on it, not when all tiles are on one row.

The updated formula after introducing wrap:
```kotlin
val longestWord = uiState.wordLengths.maxOrNull() ?: 1
val rawTileSize = (maxWidth - TILE_HORIZONTAL_GAP * (longestWord - 1)) / longestWord
val tileSizeDp = rawTileSize.coerceIn(TILE_MIN_SIZE, TILE_MAX_SIZE)
// If tileSizeDp == TILE_MIN_SIZE, word will wrap — that's correct behavior
// If tileSizeDp > TILE_MIN_SIZE, word fits on one row — no wrap needed
```

This is unchanged from v1.0. The `coerceIn` already handles the "too many tiles" case: if `rawTileSize < TILE_MIN_SIZE`, tiles are clamped to `TILE_MIN_SIZE` and the word wraps. The chunking function reads `tileSizeDp` after clamping to compute how many tiles fit per row.

---

## Input Tooltip

### Component Approach: `Box` with `IconButton` + `AlertDialog` or `Popup`

The ⓘ icon lives in `WordLengthInput.kt` (or immediately adjacent to it in `GridScreen.kt`). Two approaches:

#### Option A: Trailing Icon in `OutlinedTextField`

`OutlinedTextField` accepts a `trailingIcon` parameter. An `IconButton` + `Icons.Default.Info` (or `Icons.Outlined.Info`) icon here is the most compact placement and requires zero layout changes.

```kotlin
OutlinedTextField(
    ...
    trailingIcon = {
        IconButton(onClick = { tooltipVisible = true }) {
            Icon(Icons.Outlined.Info, contentDescription = "Input format help")
        }
    },
)
```

State: `var tooltipVisible by remember { mutableStateOf(false) }` lives in `WordLengthInput` composable (or hoisted to `GridScreen` if the dialog needs access to it from tests).

#### Option B: `TooltipBox` (Material3 Compose)

`TooltipBox` from Material3 (`androidx.compose.material3`) is available in the current BOM. It renders a persistent or long-press tooltip. However, `TooltipBox` is annotated `@ExperimentalMaterial3Api` as of Material3 1.4.0 (the current BOM version). For a format guide (multiple lines of text), a plain `AlertDialog` or `ModalBottomSheet` is more appropriate than a tooltip.

### Recommended: Trailing icon in `OutlinedTextField` + `AlertDialog` for the format guide

The format guide has multiple lines of examples and benefits from a dialog's dismiss-on-tap-outside behavior. A tooltip is too small.

```kotlin
// In WordLengthInput or extracted FormatGuideDialog composable
if (tooltipVisible) {
    AlertDialog(
        onDismissRequest = { tooltipVisible = false },
        title = { Text("Accepted formats") },
        text = {
            Text(
                "7,3        — two empty words\n" +
                "cats,dog   — pre-fill letters\n" +
                "CATS 3     — one pre-filled, one empty\n" +
                "C_TS 3     — blank at _ position"
            )
        },
        confirmButton = {
            TextButton(onClick = { tooltipVisible = false }) { Text("Got it") }
        },
    )
}
```

New component: `ui/FormatGuideDialog.kt` (optional extraction). Can be inlined in `WordLengthInput.kt` if brevity is preferred.

`tooltipVisible` state lives in `WordLengthInput` — no need to hoist it to the ViewModel (it is pure UI state with no persistence requirement).

---

## Suggested Build Order

Dependencies between the four features determine the order. The parser is a prerequisite for pre-fill; pre-fill does not block word wrap; word wrap does not block the tooltip. This enables partial parallelism.

### Phase 1 (Parser foundation)

**Build: `ParseSmartInput` + tests**

- Create `ui/ParseSmartInput.kt` with `ParsedInput` data class and `parseSmartInput()` function
- Full unit-test coverage: all supported formats, edge cases, invalid input
- No ViewModel or composable changes yet

**Why first:** Everything else depends on correct parsing. Isolating this as pure unit-testable Kotlin is the fastest way to verify correctness before any UI is involved. The parser is the most combinatorially complex piece — test it in isolation.

### Phase 2 (Pre-fill plumbing)

**Build: `GridIntent.PrefillTiles` + ViewModel reducer + `GridScreen` wiring**

- Add `PrefillTiles` to `GridIntent.kt`
- Add `handlePrefillTiles` reducer to `GridViewModel.kt`
- Add `PrefillTiles` to `isTileModifyingIntent()`
- Update `GridScreen.kt` to call `parseSmartInput` and dispatch both intents
- Unit tests: `PrefillTilesTest` in `GridViewModelTest` (or sibling file)

**Why second:** Pre-fill requires the parser (Phase 1) and the ViewModel change is isolated to a new reducer branch. Word wrap can be built in parallel or after this — it does not depend on pre-fill.

### Phase 3 (Word wrap layout)

**Build: `computeRowChunks` utility + modified `TileGrid` in `GridScreen.kt`**

- Create `computeRowChunks()` as a pure function (can live in `ui/TileGridLayout.kt` or inline)
- Unit tests for `computeRowChunks`: various word lengths, tile sizes, screen widths
- Modify `TileGrid` composable: replace single `Row` per word with chunked `Column` of `Row`s
- Add `CONTINUATION_ROW_SPACING` constant
- Manual device test: long word (e.g. 15 letters) wraps correctly; drag-and-drop still works across wrapped rows

**Why third:** Can be built after or in parallel with Phase 2. The layout change is self-contained in `TileGrid`. The only coupling with pre-fill is that both touch `GridScreen` — sequence them to avoid merge conflicts if building solo.

### Phase 4 (Tooltip)

**Build: ⓘ icon in `WordLengthInput` + `FormatGuideDialog`**

- Add `trailingIcon` to `OutlinedTextField` in `WordLengthInput.kt`
- Add `FormatGuideDialog` (inline or extracted)
- Update label/placeholder text to hint at new smart input formats

**Why last:** Pure UI addition with no ViewModel dependency. Can be built any time after Phase 1 (since the format guide content depends on knowing what formats are supported). Low risk, low effort.

### Summary Table

| Phase | Deliverable | Depends On | Unblocks |
|-------|-------------|------------|----------|
| 1 | `ParseSmartInput` + tests | Nothing | 2, 3, 4 |
| 2 | `PrefillTiles` intent + reducer + `GridScreen` wiring | Phase 1 | — |
| 3 | `computeRowChunks` + wrapped `TileGrid` | Phase 1 (for label text only), independent otherwise | — |
| 4 | Tooltip + `FormatGuideDialog` | Phase 1 (for format list) | — |

Phases 2, 3, and 4 can be built in any order after Phase 1.

---

## Integration Map: What Changes vs What is New

### New Files

| File | Purpose |
|------|---------|
| `ui/ParseSmartInput.kt` | Smart input parser returning `ParsedInput` |
| `ui/ParseSmartInputTest.kt` | Unit tests for parser |

### Modified Files

| File | Change |
|------|--------|
| `intent/GridIntent.kt` | Add `PrefillTiles(letters: List<List<Char?>>)` variant |
| `viewmodel/GridViewModel.kt` | Add `handlePrefillTiles` reducer; add `PrefillTiles` to `isTileModifyingIntent()` |
| `viewmodel/GridViewModelTest.kt` | Add pre-fill reducer tests |
| `ui/GridScreen.kt` | Update `onWordLengthsSubmitted` lambda to use `parseSmartInput`; dispatch `PrefillTiles` if letters present; update `TileGrid` to use chunked rows |
| `ui/WordLengthInput.kt` | Add `trailingIcon` (ⓘ button); update label/placeholder; add `tooltipVisible` state + `FormatGuideDialog` |

### Unchanged Files

| File | Reason |
|------|--------|
| `model/GridUiState.kt` | No new state fields needed |
| `model/Tile.kt` | No change to tile data model |
| `ui/TileCard.kt` | No change to individual tile rendering |
| `ui/TileGridInput.kt` | No change to keyboard capture |
| `data/` (all) | No persistence changes |

---

## Confidence Assessment

| Area | Confidence | Basis |
|------|------------|-------|
| Parser location and return type | HIGH | Direct inspection of existing `ParseWordLengths.kt` pattern; pure function in `ui/` is established project precedent |
| `PrefillTiles` as separate intent | HIGH | `handleSetWordLengths` source read — state update is synchronous; session persistence is async coroutine; dispatching two intents sequentially is safe |
| Manual row chunking over FlowRow | HIGH | Circular tile-size dependency with FlowRow confirmed by analysis; compose-dnd ghost positioning confirmed layout-agnostic (reads screen-relative positions post-layout) |
| compose-dnd drag ghost behavior with multi-row layout | MEDIUM | Inferred from library architecture (DragAndDropContainer overlay + onGloballyPositioned); no direct test of FlowRow + compose-dnd in the existing codebase |
| Tooltip as AlertDialog | HIGH | Material3 `TooltipBox` is `@ExperimentalMaterial3Api`; `AlertDialog` is stable and well-suited to multi-line format guide content |
| `FlowRow` stability | HIGH | Confirmed stable (non-overflow overload) in BOM 2025.04.01+; project uses 2026.04.01 |

---

## Sources

- Project codebase direct inspection: `GridIntent.kt`, `GridViewModel.kt`, `GridScreen.kt`, `ParseWordLengths.kt`, `TileCard.kt`, `TileGridInput.kt`, `GridUiState.kt`, `libs.versions.toml` — HIGH confidence
- [FlowRow API Reference — composables.com](https://composables.com/jetpack-compose/androidx.compose.foundation/foundation-layout/composable-functions/FlowRow/api) — FlowRow stable overload signature confirmed, updated 2026-06-04 — HIGH confidence
- [What's new in Jetpack Compose April '25 release](https://android-developers.googleblog.com/2025/04/whats-new-in-jetpack-compose-april-25.html) — FlowRow stable in BOM 2025.04.01 — HIGH confidence
- [compose-dnd GitHub repository](https://github.com/MohamedRejeb/compose-dnd) — Library architecture reference — MEDIUM confidence
- [Android Compose MVI Architecture — official docs](https://developer.android.com/develop/ui/compose/architecture) — Unidirectional data flow pattern — HIGH confidence
