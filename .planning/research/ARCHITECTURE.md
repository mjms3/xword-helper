# Architecture Patterns: Letter-Tile Drag-and-Drop Grid

**Domain:** Interactive letter-tile anagram scratch pad (Android)
**Researched:** 2026-05-20
**Confidence:** HIGH (Compose drag-and-drop APIs), MEDIUM (tile state model — derived from established patterns, not a single reference implementation)

---

## Recommended Architecture

MVI (Model–View–Intent) with a single ViewModel exposing an immutable `UiState` snapshot. Unidirectional data flow: events flow up via intent functions, state flows down via `StateFlow`. This is the canonical pattern recommended by the Android Developers documentation and is well-suited to an app where gesture events must deterministically mutate a complex tile graph.

```
User Gesture
     │
     ▼
TileIntent  (sealed class — SwapTiles, ToggleFixed, TypeLetter, …)
     │
     ▼
GridViewModel
  ├─ reduces intent → new GridUiState
  └─ emits via StateFlow<GridUiState>
     │
     ▼
GridScreen  (Composable, collects state)
  └─ TileRow (per word)
       └─ TileSlot (per slot — drag source + drop target + tap handler)
```

---

## Data Model

### Core types

```kotlin
// One slot in the grid. Flat — no nested word objects needed at this level.
data class TileState(
    val index: Int,          // absolute position across all words (0-based)
    val letter: Char?,       // null = empty slot
    val isFixed: Boolean,    // true = light-green, cannot be drag source
)

// The full grid. Words are encoded as a list of lengths; slots are flat.
data class GridUiState(
    val wordLengths: List<Int>,          // e.g. [7, 3]
    val tiles: List<TileState>,          // length == sum(wordLengths)
    val draggingIndex: Int? = null,      // which slot is currently being dragged
)
```

**Why flat tiles list, not nested `Word → List<Tile>`?**

A flat list with absolute indices is the simplest structure for drag-and-drop:
- Swapping two tiles anywhere in the grid is `tiles.swap(i, j)` — one operation, no word-boundary concern.
- Word boundaries for display are derived on-the-fly: `wordLengths.scan(0, Int::plus)` produces start indices; each `TileRow` receives a `tiles.subList(start, end)` slice.
- A nested model forces you to translate between (wordIndex, slotIndex) and absolute index in gesture handlers — adds complexity with no benefit.

**Concrete example for "7,3":**

```kotlin
GridUiState(
    wordLengths = listOf(7, 3),
    tiles = listOf(
        TileState(0, 'C', isFixed = true),
        TileState(1, 'R', isFixed = false),
        TileState(2, 'O', isFixed = false),
        TileState(3, 'S', isFixed = false),
        TileState(4, 'S', isFixed = false),
        TileState(5, null, isFixed = false),
        TileState(6, null, isFixed = false),
        TileState(7, 'W', isFixed = false),
        TileState(8, 'O', isFixed = false),
        TileState(9, 'R', isFixed = false),
    ),
    draggingIndex = null,
)
```

`draggingIndex` is set when a drag begins so every `TileSlot` can render itself as a valid drop target (highlight, scale-up hint).

---

## Component Boundaries

| Component | Responsibility | Communicates With |
|-----------|----------------|-------------------|
| `GridViewModel` | Holds `GridUiState`; reduces all intents; no Compose dependency | Exposed via `StateFlow` to `GridScreen` |
| `GridScreen` | Top-level composable; collects state; owns no logic | Reads `GridUiState`; calls ViewModel intent functions |
| `TileRow` | Renders one word's worth of tiles as a `Row`; clips sublist from flat tiles | Receives `List<TileState>` slice + callbacks |
| `TileSlot` | Individual tile; applies drag source, drop target, and tap modifiers | Fires `onDragStart(index)`, `onDrop(targetIndex)`, `onToggleFixed(index)` |
| `WordLengthInput` | Text field for "7,3" input; parses and validates lengths | Fires `onGridSpecified(wordLengths: List<Int>)` to ViewModel |
| `GestureCoordinator` (optional helper object) | If gesture logic gets complex, encapsulate hit-test math (finding which slot an Offset lands in) | Used by `TileSlot` or `GridScreen`; pure functions, no state |

No component below `GridViewModel` touches business logic. `TileSlot` fires raw events; the ViewModel decides whether a swap is legal (e.g. source tile is fixed → reject).

---

## Data Flow Direction

```
WordLengthInput
    onGridSpecified(List<Int>) ──────────────────────────────► GridViewModel
                                                                    │
TileSlot                                                            │ emits
    onDragStart(sourceIndex) ──────────────────────────────► GridViewModel
    onDrop(targetIndex)      ──────────────────────────────► GridViewModel
    onToggleFixed(index)     ──────────────────────────────► GridViewModel
    onTypeLetter(index, ch)  ──────────────────────────────► GridViewModel
                                                                    │
                                                             StateFlow<GridUiState>
                                                                    │
GridScreen ◄────────────────────────────────────────────────────────┘
    │
    ├─ TileRow (word 0) ◄── tiles[0..6]
    │      └─ TileSlot × 7
    └─ TileRow (word 1) ◄── tiles[7..9]
           └─ TileSlot × 3
```

State only ever flows one direction. There is no direct sibling communication between `TileSlot` instances.

---

## Gesture Handling

### Drag-and-drop (Compose built-in API — HIGH confidence)

Use `Modifier.dragAndDropSource` + `Modifier.dragAndDropTarget` from `androidx.compose.foundation.draganddrop` (stable since Compose 1.6 / API introduced in 1.5).

- `dragAndDropSource`: wraps the tile, encodes `sourceIndex` in `ClipData` as plain text.
- `dragAndDropTarget`: applied to every slot; `shouldStartDragAndDrop` accepts the MIME type; `onDrop` decodes the source index and fires `onDrop(sourceIndex, targetIndex)`.
- `draggingIndex` in `GridUiState` is set in `onDragStart` and cleared in `onDragEnd` / `onDrop`. Every slot recomposes with a highlight while dragging is active.

### Fix / unfix (long press or double tap)

Use `Modifier.combinedClickable(onLongClick = { onToggleFixed(index) }, onDoubleClick = { onToggleFixed(index) })`.

`combinedClickable` is the correct abstraction: it provides haptic feedback, accessibility semantics, and does not conflict with `dragAndDropSource` because they sit on separate modifier nodes. Do NOT nest `detectTapGestures` inside the same `pointerInput` block as a drag detector — that causes the second detector to never execute. The separation is: `dragAndDropSource` handles drag initiation; `combinedClickable` handles tap/long-press.

### Fixed tile guard

`isFixed == true` tiles:
- Do NOT apply `dragAndDropSource` (or conditionally skip it).
- Still apply `dragAndDropTarget` — a fixed tile can receive a dropped letter (it moves out of the way — clarify in requirements, but the ViewModel can enforce this).
- Tap/long-press on a fixed tile unfixes it via the same `combinedClickable`.

### Keyboard / typing input

A separate `TextField` (or `BasicTextField`) at the screen level captures letter input. The ViewModel maps keypresses to slot fills sequentially from the first empty, non-fixed slot.

---

## Multi-Word Grid Derivation

Word boundaries are computed from `wordLengths` — no separate data structures needed:

```kotlin
fun GridUiState.rowRanges(): List<IntRange> {
    var cursor = 0
    return wordLengths.map { len ->
        (cursor until cursor + len).also { cursor += len }
    }
}
```

`GridScreen` calls `rowRanges()` once per recomposition and passes each slice to a `TileRow`. This is a pure derived computation — keep it in a helper, not the ViewModel (it is view logic).

---

## Anti-Patterns to Avoid

### Nested word model in state
**What:** `data class Word(val slots: List<TileState>)` → `GridUiState(val words: List<Word>)`
**Why bad:** Every gesture handler must translate `(wordIdx, slotIdx)` to absolute index. Swap across word boundaries requires mutating two nested lists. Adds 50 lines of index math for zero benefit at this scale.
**Instead:** Flat tile list + derived row ranges.

### Mutable list in state
**What:** `val tiles: MutableList<TileState>` in `GridUiState`
**Why bad:** Compose uses structural equality to detect changes. Mutating in place does not trigger recomposition. This is a silent bug and common trap.
**Instead:** Always produce a new list: `tiles.toMutableList().apply { ... }.toList()`.

### Gesture logic in composables
**What:** Swap decision logic (is source fixed? is target occupied?) inside `TileSlot` or `GridScreen`
**Why bad:** Untestable, hard to reason about, breaks unidirectional flow
**Instead:** Composables fire raw intents with indices. `GridViewModel` decides whether the swap is valid.

### Single pointerInput block for multiple detectors
**What:** `pointerInput(Unit) { detectDragGestures(…); detectTapGestures(…) }`
**Why bad:** Only the first `detect*` coroutine ever runs — second is silently unreachable
**Instead:** Chain separate `pointerInput` modifier instances or use `combinedClickable` alongside `dragAndDropSource` as described above.

### Storing Offset as tile position
**What:** Each tile tracks its screen `Offset` for free positioning
**Why bad:** For a fixed-grid scratch pad, tiles live in defined slots. Free-float position is unnecessary complexity and breaks the slot model. Drag visual feedback (the dragged tile follows the finger) is handled by Compose's built-in drag shadow, not by mutating slot state.
**Instead:** Slots are fixed-grid. Only `draggingIndex` (which slot is being dragged) is transient state.

---

## Suggested Build Order

Dependencies define the order. Nothing can be tested without a compilable state model, and gesture handling cannot be validated without a visible grid.

### Phase 1 — State model and ViewModel (no UI)
Build `TileState`, `GridUiState`, and `GridViewModel` with all intent functions. Write unit tests for every mutation: type letters, swap tiles, toggle fixed, reject swap of fixed tile. This is the fastest feedback loop and catches data model mistakes before they are baked into composables.

**Depends on:** Nothing.
**Unblocks:** Everything.

### Phase 2 — Static grid rendering
Build `GridScreen`, `TileRow`, `TileSlot` displaying tiles from a hardcoded `GridUiState`. No gestures yet. Validate that the flat-list-to-row-slices derivation is correct visually. Validate tile visual states (empty, letter, fixed-green).

**Depends on:** Phase 1 (needs `GridUiState` shape).
**Unblocks:** Phase 3 and 4 can proceed in parallel after this.

### Phase 3 — Word length input
Build `WordLengthInput`, wire `onGridSpecified` to ViewModel, confirm grid resizes correctly. This is a thin slice that validates the input→state→render loop end-to-end.

**Depends on:** Phase 2.

### Phase 4 — Typing input
Wire keyboard input to sequential slot filling. Validates the most common interaction path before introducing gesture complexity.

**Depends on:** Phase 2.

### Phase 5 — Drag and drop
Add `dragAndDropSource` / `dragAndDropTarget` to `TileSlot`. Implement `draggingIndex` highlight. Wire `onDrop` to ViewModel swap. Test cross-word drags.

**Depends on:** Phase 2 (slots must exist). Phase 1 ViewModel must handle `SwapTiles` intent.
**Risk:** Gesture interaction between `dragAndDropSource` and `combinedClickable` — needs manual device testing, not just unit tests.

### Phase 6 — Fix / unfix gesture
Add `combinedClickable` with long-press and double-tap. Wire to `ToggleFixed` intent. Confirm fixed tiles cannot be dragged.

**Depends on:** Phase 5 (drag must be working to validate the guard).

---

## Scalability Considerations

This app has no backend and no multi-screen navigation. Scalability concerns are entirely about grid size.

| Concern | At current scale (≤20 tiles) | If scale grows |
|---------|------------------------------|----------------|
| Recomposition cost | Negligible; Compose skips unchanged `TileSlot` composables if inputs are equal | Add `key(tile.index)` in `LazyRow` / `Row` if profiler flags excessive recomposition |
| State size | Entire `GridUiState` is a few dozen bytes | Not a concern; no database, no persistence |
| Gesture hit testing | Simple bounding-box match by slot index | Still simple; grid is regular |

---

## Sources

- [Drag and drop — Jetpack Compose | Android Developers](https://developer.android.com/develop/ui/compose/touch-input/user-interactions/drag-and-drop) — HIGH confidence, official docs
- [Compose UI Architecture | Android Developers](https://developer.android.com/develop/ui/compose/architecture) — HIGH confidence, official docs
- [Tap and press — Jetpack Compose | Android Developers](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/tap-and-press) — HIGH confidence, official docs
- [Understand gestures — Jetpack Compose | Android Developers](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures) — HIGH confidence, official docs
- [MVI Unidirectional Data Flow with Jetpack Compose (Medium, May 2025)](https://medium.com/@jecky999/unidirectional-data-flow-udf-in-jetpack-compose-with-mvi-architecture-a-complete-guide-with-35efc50e45fb) — MEDIUM confidence, community article
- [MVI vs MVVM in Compose — DZone](https://dzone.com/articles/compose-architecture-mvi-vs-mvvm) — MEDIUM confidence
- [Reordering List via drag-and-drop — Medium](https://medium.com/@artemsi93/reordering-list-via-drag-n-drop-in-jetpack-compose-cfb8c63ccf9b) — MEDIUM confidence, community pattern
- [compose-dnd library (MohamedRejeb)](https://github.com/MohamedRejeb/compose-dnd) — MEDIUM confidence, reference implementation for cross-composable DnD
