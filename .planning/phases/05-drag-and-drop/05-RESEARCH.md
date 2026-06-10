# Phase 5: Drag and Drop - Research

**Researched:** 2026-06-07
**Domain:** Jetpack Compose drag gesture handling, compose-dnd library, free-form tile swap
**Confidence:** HIGH (core stack), MEDIUM (compose-dnd free-grid fitness — spike required)

---

<user_constraints>
## User Constraints (from CONTEXT.md)

### Locked Decisions

- **D-01:** Start with a `compose-dnd` 0.5.0 spike before committing. The spike must prove: (a) drag ghost follows the finger, and (b) a tile from one word row can be dropped onto a different word row and the swap fires correctly. If either criterion fails, fall back to raw `detectDragGesturesAfterLongPress`. The spike is the first task in the plan — all subsequent tasks branch on spike outcome.
- **D-02:** If spike passes, use `compose-dnd` with its `DragAndDropContainer` / `DraggableItem` / `dropTarget` API. If it fails, implement with raw Compose gesture APIs (`Modifier.pointerInput` + `detectDragGesturesAfterLongPress` + `onGloballyPositioned` for hit-testing).
- **D-03:** Drag initiates via **long-press + move**. Preserves single tap for cursor/letter-entry (Phase 4). Leaves double-tap free for Phase 6's fix/unfix gesture.
- **D-04:** **Phase 6 gesture override:** fix/unfix will use double-tap (not long-press) in Phase 6. Single tap = cursor, long-press = drag, double-tap = fix/unfix. Phase 6 planning must follow this model.
- **D-05:** While dragging, a ghost copy of the tile floats under the finger (scale ~1.1×, 4dp shadow). The source slot shows an empty placeholder (same border, no letter).
- **D-06:** The tile currently under the finger (hover target) gets a highlighted border (`colorScheme.secondary`, 3dp). On release the ghost disappears and tiles swap.
- **D-07:** Defer specific hit-testing implementation to spike findings. If compose-dnd passes, use its `dropTarget` modifier. If falling back to raw gestures, use `onGloballyPositioned` to record each tile's screen bounds and do manual coordinate comparison during drag.

### Claude's Discretion

- Ghost scale factor and shadow elevation values (e.g. 1.1× scale, 4dp elevation — UI-SPEC has pinned these).
- Exact highlight colour for the hover target (pinned to `colorScheme.secondary` in UI-SPEC).
- Placeholder appearance for the empty source slot during drag (pinned in UI-SPEC).
- Animation curve and duration for the swap transition on drop (if any — 150ms fade-out ghost is Claude's call).
- Whether to add haptic feedback on drag start (trivial single line; deferred in REQUIREMENTS.md).

### Deferred Ideas (OUT OF SCOPE)

- Haptic feedback on drag start (listed as deferred in REQUIREMENTS.md — out of scope for v1 but trivial if it fits cleanly).
- Swap animation — not required by success criteria; at Claude's discretion.
- Phase 6 gesture override documentation — Phase 6 planning must update ROADMAP.md §Phase 6 description.
</user_constraints>

---

<phase_requirements>
## Phase Requirements

| ID | Description | Research Support |
|----|-------------|------------------|
| INTERACT-01 | User can drag any tile to any slot across any word; on drop the tile swaps positions with the tile at the target slot (swap semantics, not push-shift) | `handleSwapTiles` reducer is complete and tested. Gesture layer fires `GridIntent.SwapTiles(from, to)`. compose-dnd `dropTarget.onDrop` or raw `onDragEnd` hit-test provides the (from, to) indices. |
</phase_requirements>

---

## Summary

Phase 5 wires a gesture layer onto the existing grid UI. The ViewModel reducer `handleSwapTiles` is already implemented, tested, and handles all edge cases (fixed-tile guard, out-of-bounds, same-index no-op). The entire implementation is a UI concern: detecting a long-press drag, rendering a floating ghost tile, detecting which slot the finger is over (hover highlight), and dispatching `GridIntent.SwapTiles(from, to)` on release.

The locked plan is a **two-path spike**: first validate `compose-dnd` 0.5.0 for free-grid use (not list reordering), then branch. The spike determines the fallback. Both paths converge on the same visual contract (UI-SPEC) and the same MVI dispatch call.

Drag state (which tile is dragging, which index is the hover target) is **local Compose state only** — it never enters `GridUiState`. This preserves the existing clean MVI boundary.

**Primary recommendation:** Implement the spike as a standalone composable against a real device/emulator first (not Robolectric — gesture simulation in Robolectric is unreliable for long-press). Use Robolectric only for logic-level unit tests (visual state param changes, correct intent dispatch via mock). Keep UI verification manual for the spike, then add automated Robolectric tests for the branching logic once the path is chosen.

---

## Standard Stack

### Core

| Library | Version | Purpose | Why Standard |
|---------|---------|---------|--------------|
| `compose-dnd` | `0.5.0` | Higher-level drag-and-drop container + ghost | Wraps boilerplate ghost rendering, hit-testing registration, and drag state bookkeeping; confirmed on Maven Central |
| `androidx.compose.foundation` | `1.11.0` (via BOM `2026.04.01`) | `detectDragGesturesAfterLongPress`, `pointerInput`, `onGloballyPositioned` | Fallback path if spike fails; also needed for raw gesture primitives regardless |
| `androidx.compose.ui` | `1.11.0` (via BOM) | `graphicsLayer` (scale + shadow), `zIndex`, `Modifier.shadow` | Ghost tile rendering — scale 1.1×, 4dp elevation |

### Fallback-Only (if compose-dnd spike fails)

| Library | Version | Purpose | When to Use |
|---------|---------|---------|-------------|
| `Modifier.pointerInput` + `detectDragGesturesAfterLongPress` | BOM-provided | Raw gesture capture | compose-dnd spike fails |
| `onGloballyPositioned` | BOM-provided | Records each tile's screen `Rect` for manual hit-testing | compose-dnd spike fails |

### Alternatives Considered

| Instead of | Could Use | Tradeoff |
|------------|-----------|----------|
| `compose-dnd` | Android's built-in `androidx.compose.foundation.draganddrop` (API 24+) | Built-in API is designed for cross-app data transfer (like web URLs, images), not intra-screen tile swap. Wrong abstraction level. |
| `detectDragGesturesAfterLongPress` | `detectDragGestures` (no long press) | Single tap would be ambiguous with drag at fast speeds; long-press threshold keeps cursor tap clean |
| Ghost rendered in overlay `Box` | Popup/Dialog composable | Popup creates new composition window; z-ordering problems. `Box` with `zIndex` is simpler and correct. |

**Installation (compose-dnd):**
```kotlin
// gradle/libs.versions.toml — add under [versions]:
composeDnd = "0.5.0"

// under [libraries]:
compose-dnd = { group = "com.mohamedrejeb.dnd", name = "compose-dnd", version.ref = "composeDnd" }

// app/build.gradle.kts — add under dependencies:
implementation(libs.compose.dnd)
```

**Version verification:** `compose-dnd` 0.5.0 confirmed present on Maven Central (`central.sonatype.com/artifact/com.mohamedrejeb.dnd/compose-dnd/0.5.0`). GitHub releases page shows 0.4.0 as most recent tagged release; 0.5.0 is confirmed on Maven Central. The library is **not yet declared** in `gradle/libs.versions.toml` — it must be added in Wave 0 / task setup.

---

## Architecture Patterns

### Compose-DND Path (spike passes)

```
TileGrid (existing Column wrapper)
└── DragAndDropContainer(state = dragState)      ← new wrapper
    └── foreach wordRange → Row
        └── foreach flatIndex → DraggableItem(key = flatIndex, data = flatIndex)
            └── dropTarget(key = flatIndex, onDrop = { swap(dragging, flatIndex) })
                └── TileCard(
                      tile, size,
                      isDragging = (dragging == flatIndex),  ← local state
                      isDropTarget = (hover == flatIndex),   ← local state
                    )
```

Ghost rendering: `compose-dnd` handles the floating ghost internally — it renders a copy of the `DraggableItem` content at the cursor position. No explicit `DragGhost` composable needed.

### Raw Gesture Path (spike fails)

```
TileGrid
└── Column
    └── foreach wordRange → Row
        └── foreach flatIndex → Box(
              onGloballyPositioned = { tileBounds[flatIndex] = it.boundsInWindow() }
            )
            └── TileCard(isDragging, isDropTarget)

// Single pointerInput on the Column captures all drag events:
Column(
  modifier = Modifier.pointerInput(Unit) {
    detectDragGesturesAfterLongPress(
      onDragStart = { offset -> draggingFrom = hitTest(offset, tileBounds) },
      onDrag = { _, delta ->
        dragOffset += delta
        hoverTarget = hitTest(currentPosition, tileBounds)
      },
      onDragEnd = {
        if (hoverTarget != null && draggingFrom != null) {
          viewModel.handleIntent(SwapTiles(draggingFrom!!, hoverTarget!!))
        }
        resetDragState()
      },
      onDragCancel = { resetDragState() }
    )
  }
)

// Ghost: separate Box in the parent with zIndex(1f) and graphicsLayer { scaleX=1.1f; scaleY=1.1f }
// Positioned via Modifier.offset { IntOffset(dragOffset.x, dragOffset.y) }
```

### Drag UI State (local — both paths)

```kotlin
// All local to TileGrid composable — never enters GridUiState
var draggingFromIndex by remember { mutableStateOf<Int?>(null) }
var hoverTargetIndex by remember { mutableStateOf<Int?>(null) }
var dragOffset by remember { mutableStateOf(Offset.Zero) }  // raw path only
val tileBounds = remember { mutableStateMapOf<Int, Rect>() }  // raw path only
```

### TileCard Visual State Extension

```kotlin
// New parameters on TileCard (both paths):
fun TileCard(
    tile: Tile,
    size: Dp,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    isDragging: Boolean = false,    // NEW: source tile during drag — show empty placeholder
    isDropTarget: Boolean = false,  // NEW: tile under ghost — show secondary border
    onClick: () -> Unit = {},
)
```

Visual mapping (from UI-SPEC):

| State | Background | Border | Width |
|-------|-----------|--------|-------|
| Normal | fixed/unfixed rule | `outline` | 1.5dp |
| `isActive` | fixed/unfixed rule | `primary` | 3dp |
| `isDragging` | `Transparent` | `primary` | 3dp |
| `isDropTarget` | fixed/unfixed rule | `secondary` | 3dp |

Priority order when flags overlap: `isDragging > isDropTarget > isActive > normal`.

### Ghost Tile (raw path)

```kotlin
if (draggingFromIndex != null) {
    val ghostTile = uiState.tiles[draggingFromIndex!!]
    Box(
        modifier = Modifier
            .offset { IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) }
            .zIndex(1f)
            .graphicsLayer {
                scaleX = 1.1f
                scaleY = 1.1f
                shadowElevation = 4.dp.toPx()
                shape = RoundedCornerShape(6.dp)
                clip = false
            }
    ) {
        TileCard(tile = ghostTile, size = tileSizeDp)
    }
}
```

### Anti-Patterns to Avoid

- **Putting drag state in GridUiState / ViewModel:** Drag is transient UI state, not persistent model state. MVI boundary violation. The UI-SPEC and CONTEXT.md explicitly require local Compose state.
- **Using `pointerInteropFilter` for long-press:** Deprecated in API sense; `detectDragGesturesAfterLongPress` is the correct API.
- **Separate `pointerInput` per tile (raw path):** `pointerInput` is scoped to a single composable and cannot hand off the gesture stream to another composable after it begins. A single parent `pointerInput` that tracks all tile bounds is the correct pattern for cross-tile gestures.
- **Using `ReorderContainer` from compose-dnd:** This is the list-reordering API, not free drag. The correct API is `DragAndDropContainer` + `DraggableItem` + `dropTarget`.
- **Rendering ghost via `Popup` or `Dialog`:** Creates new composition window; z-ordering is broken against the grid. Use a `Box` with `zIndex(1f)` in the same composition tree.
- **Using `boundsInParent()` for hit-testing (raw path):** Returns bounds relative to the parent composable, not the screen. Use `boundsInWindow()` from `LayoutCoordinates` for cross-composable hit-testing.

---

## Don't Hand-Roll

| Problem | Don't Build | Use Instead | Why |
|---------|-------------|-------------|-----|
| Ghost tile elevation + shadow | Custom `Canvas` shadow drawing | `Modifier.graphicsLayer { shadowElevation = 4.dp.toPx() }` | `graphicsLayer` renders native GPU shadow; Canvas shadow is complex and doesn't integrate with Material elevation |
| Drag state management + ghost positioning | Custom state machine | `compose-dnd` `DragAndDropContainer` (or local `mutableStateOf` + `detectDragGesturesAfterLongPress`) | Both solutions handle the gesture lifecycle (onDragStart/onDrag/onDragEnd/onCancel) — no custom state machine needed |
| Swap logic | In-gesture index calculation | `GridIntent.SwapTiles(from, to)` → existing `handleSwapTiles` reducer | Reducer already handles fixed-tile guard, OOB, same-index no-op |
| Hit-testing for drop zones | Pixel-level touch listener | `dropTarget` modifier (compose-dnd) or `onGloballyPositioned` + `boundsInWindow()` comparison | Framework primitives handle layout coordinate transforms; custom touch listeners miss layout changes |

**Key insight:** The entire gesture layer is glue code — the hard parts (swap logic, tile state, immutability) are already done. The implementation is: detect gesture → track position → render ghost → dispatch one intent on drop.

---

## Common Pitfalls

### Pitfall 1: `pointerInput` gesture stream cannot cross composable boundaries

**What goes wrong:** Adding `detectDragGesturesAfterLongPress` to each `TileCard` individually — the gesture starts on tile A but cannot receive move/end events when the finger moves over tile B.
**Why it happens:** `pointerInput` gesture detectors own the event stream for the composable they're attached to; they don't receive events once the pointer moves outside that composable's bounds.
**How to avoid:** Attach the single `detectDragGesturesAfterLongPress` to the parent `Column` that contains all tiles. Track which tile was hit at drag-start by checking `tileBounds` at the initial offset.
**Warning signs:** Drag works fine within a single tile but "drops" when the finger crosses a tile boundary.

### Pitfall 2: `boundsInParent()` vs `boundsInWindow()` coordinate mismatch

**What goes wrong:** Storing tile bounds via `onGloballyPositioned { it.boundsInParent() }` then comparing against the drag offset from `detectDragGesturesAfterLongPress` — coordinates are in different spaces.
**Why it happens:** `boundsInParent()` is relative to the parent composable; drag offsets from `pointerInput` are in the parent's coordinate space but the composables may be nested differently than assumed.
**How to avoid:** Use `boundsInWindow()` for stored tile bounds and convert the drag offset to window coordinates using the parent composable's `LayoutCoordinates.localToWindow()`.
**Warning signs:** Hit-testing is off by a constant offset, or cross-word drops land on the wrong tile.

### Pitfall 3: compose-dnd `ReorderContainer` used instead of `DragAndDropContainer`

**What goes wrong:** The README shows `ReorderContainer` prominently for list reordering — this is the wrong API for free swap. `ReorderContainer` expects items to be adjacent and uses push-shift semantics, not swap semantics.
**Why it happens:** The list-reorder demo is the most visible example.
**How to avoid:** Use `DragAndDropContainer` + `DraggableItem(data = flatIndex)` + `dropTarget(onDrop = { swap(dragging, target) })`. The `data` payload is the source flat index; the `dropTarget`'s `key` is the target flat index.
**Warning signs:** Tiles shift when dropped instead of swapping; intermediate tiles move unexpectedly.

### Pitfall 4: Drag ghost rendering order — `graphicsLayer` size vs visual size

**What goes wrong:** Ghost appears clipped or shadow appears only on one side.
**Why it happens:** `graphicsLayer { scaleX = 1.1f; scaleY = 1.1f }` scales the draw but not the layout bounds. The clip rectangle is the original (unscaled) size.
**How to avoid:** Set `clip = false` on the `graphicsLayer` so the 1.1× scaled tile is not clipped to its layout bounds. The parent `Box` must have enough space or be placed in a `BoxScope` above other tiles (via `zIndex`).
**Warning signs:** Ghost tile shows shadow on two sides only (bottom/right) or letter is cut off at edges.

### Pitfall 5: Single tap triggers drag initiation on slow devices

**What goes wrong:** On slow devices or with small `longPressTimeoutMillis`, a tap is occasionally mis-classified as a long-press drag.
**Why it happens:** The long-press threshold in `detectDragGesturesAfterLongPress` defaults to `ViewConfiguration.getLongPressTimeout()` (~500ms). Touch events on slow devices may be delayed enough to cross this threshold.
**How to avoid:** Don't shorten the long-press threshold. Test on a real device. If false positives occur, check whether `onDragStart` fires before any `onDrag` delta is produced — compose-dnd may provide `minDragDistance` configuration.
**Warning signs:** Tapping a tile sometimes moves the cursor AND initiates a ghost tile briefly.

### Pitfall 6: `libs.versions.toml` — compose-dnd not yet declared

**What goes wrong:** Build fails with "unresolved reference: compose" in `build.gradle.kts`.
**Why it happens:** `compose-dnd` is **not** in `gradle/libs.versions.toml` as of Phase 4 completion. CONTEXT.md `<canonical_refs>` explicitly flags this.
**How to avoid:** Wave 0 / first task must add the version entry and library alias to `libs.versions.toml` before any code that imports compose-dnd.
**Warning signs:** Build error on first compile after adding the `implementation(libs.compose.dnd)` line.

---

## Code Examples

### compose-dnd: Basic Free Grid Swap Pattern

```kotlin
// Source: https://github.com/MohamedRejeb/compose-dnd README
val dragAndDropState = rememberDragAndDropState<Int>()  // Int = flatIndex payload

DragAndDropContainer(state = dragAndDropState) {
    uiState.wordRanges.forEachIndexed { wordIndex, range ->
        Row(...) {
            range.forEach { flatIndex ->
                DraggableItem(
                    state = dragAndDropState,
                    key = flatIndex,       // stable unique key — tile.id == flatIndex
                    data = flatIndex,      // payload: source flat index
                ) { isDragging ->
                    Box(
                        modifier = Modifier.dropTarget(
                            key = flatIndex,
                            state = dragAndDropState,
                            onDrop = { dropState ->
                                val from = dropState.data   // source flatIndex
                                val to = flatIndex          // target flatIndex
                                viewModel.handleIntent(GridIntent.SwapTiles(from, to))
                            },
                        )
                    ) {
                        TileCard(
                            tile = uiState.tiles[flatIndex],
                            size = tileSizeDp,
                            isActive = flatIndex == cursorIndex,
                            isDragging = isDragging,
                            // isDropTarget needs hover state from compose-dnd if available
                        )
                    }
                }
            }
        }
    }
}
```

### Raw Gesture: Parent-Level Drag with Bounds Tracking

```kotlin
// Source: Android Developers Gesture docs + helw.net cross-composable drag pattern
val tileBounds = remember { mutableStateMapOf<Int, Rect>() }
var draggingFrom by remember { mutableStateOf<Int?>(null) }
var dragOffset by remember { mutableStateOf(Offset.Zero) }
var hoverTarget by remember { mutableStateOf<Int?>(null) }
var currentDragPosition by remember { mutableStateOf(Offset.Zero) }

BoxWithConstraints(
    modifier = Modifier.pointerInput(uiState.tiles.size) {
        detectDragGesturesAfterLongPress(
            onDragStart = { offset ->
                draggingFrom = tileBounds.entries
                    .firstOrNull { (_, rect) -> offset in rect }?.key
                dragOffset = offset
                currentDragPosition = offset
            },
            onDrag = { change, delta ->
                change.consume()
                dragOffset += delta
                currentDragPosition += delta
                hoverTarget = tileBounds.entries
                    .firstOrNull { (_, rect) -> currentDragPosition in rect }?.key
                    ?.takeIf { it != draggingFrom }
            },
            onDragEnd = {
                val from = draggingFrom
                val to = hoverTarget
                if (from != null && to != null) {
                    viewModel.handleIntent(GridIntent.SwapTiles(from, to))
                }
                draggingFrom = null; hoverTarget = null; dragOffset = Offset.Zero
            },
            onDragCancel = {
                draggingFrom = null; hoverTarget = null; dragOffset = Offset.Zero
            }
        )
    }
) {
    Column {
        uiState.wordRanges.forEach { range ->
            Row(...) {
                range.forEach { flatIndex ->
                    Box(
                        modifier = Modifier.onGloballyPositioned { coords ->
                            tileBounds[flatIndex] = coords.boundsInWindow()
                        }
                    ) {
                        TileCard(
                            tile = uiState.tiles[flatIndex],
                            isDragging = flatIndex == draggingFrom,
                            isDropTarget = flatIndex == hoverTarget,
                        )
                    }
                }
            }
        }
    }
    // Ghost overlay (raw path only)
    draggingFrom?.let { from ->
        Box(
            modifier = Modifier
                .offset { IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) }
                .zIndex(1f)
                .graphicsLayer {
                    scaleX = 1.1f; scaleY = 1.1f
                    shadowElevation = with(density) { 4.dp.toPx() }
                    clip = false
                }
        ) {
            TileCard(tile = uiState.tiles[from], size = tileSizeDp)
        }
    }
}
```

### TileCard Visual State Priority

```kotlin
// Border selection order: isDragging > isDropTarget > isActive > normal
val (borderColor, borderWidth) = when {
    isDragging   -> Pair(MaterialTheme.colorScheme.primary,   CURSOR_BORDER_WIDTH)   // 3dp
    isDropTarget -> Pair(MaterialTheme.colorScheme.secondary, CURSOR_BORDER_WIDTH)   // 3dp
    isActive     -> Pair(MaterialTheme.colorScheme.primary,   CURSOR_BORDER_WIDTH)   // 3dp
    else         -> Pair(MaterialTheme.colorScheme.outline,   TILE_BORDER_WIDTH)     // 1.5dp
}
val showLetter = !isDragging  // source slot shows no letter during drag
```

---

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|--------------|------------------|--------------|--------|
| `AndroidView` wrapper for drag surfaces | Native Compose `detectDragGestures*` APIs | Compose 1.0+ stable | No interop layer needed |
| Cross-app drag via `View.startDragAndDrop` | `DragAndDrop` for cross-app; `pointerInput` for intra-app | Compose 1.5+ | This phase is intra-app — use gesture APIs not `DragAndDrop` |
| Manual ghost via custom Canvas drawing | `graphicsLayer { scaleX; scaleY; shadowElevation }` | Compose 1.0+ | GPU-accelerated, no Canvas boilerplate |
| Separate `pointerInput` per draggable item | Single parent `pointerInput` + bounds map | Community pattern established ~2024 | Enables cross-composable gesture tracking |

**Deprecated/outdated:**
- `View.setOnLongClickListener` + `startDragAndDrop`: Android View system drag API — completely wrong abstraction for intra-Compose tile grid.
- `pointerInteropFilter`: Low-level interop; use `detectDragGesturesAfterLongPress` instead.

---

## Open Questions

1. **compose-dnd hover target state exposure**
   - What we know: `DraggableItem`'s trailing lambda receives `isDragging: Boolean` for the item being dragged. The `dropTarget` `onDrop` fires on release.
   - What's unclear: Whether compose-dnd exposes an `onDragEnter`/`onDragOver` callback on `dropTarget` (for hover highlight while dragging — D-06 requirement).
   - Recommendation: Spike must check if `dropTarget` has `onDragEnter` or `onDragHover` callbacks. If not, the hover highlight (D-06) needs manual tracking via a shared `hoverTargetKey` state updated during drag callbacks. This is achievable in both paths.

2. **compose-dnd ghost appearance customization**
   - What we know: `DraggableItem` renders the dragging item's content as the ghost.
   - What's unclear: Whether the 1.1× scale and 4dp shadow are applied automatically or must be configured via a `dragShadow` parameter.
   - Recommendation: Spike must check DraggableItem's ghost customization API. If not configurable, apply `graphicsLayer` inside the `DraggableItem` content conditionally on the `isDragging` lambda param.

3. **Robolectric long-press simulation reliability**
   - What we know: Robolectric supports `performTouchInput { longClick() }` via Compose test rules.
   - What's unclear: Whether `detectDragGesturesAfterLongPress` threshold is respected by Robolectric's synthetic gesture injection — some teams report false negatives.
   - Recommendation: Keep gesture-integration tests (swap fires on drag) as **manual verification** in the success criteria. Write Robolectric tests only for: TileCard visual-state rendering (`isDragging=true` shows no letter), `GridViewModel` swap dispatch correctness (already tested), and `TileGrid` wiring (intent dispatch on drop via mock ViewModel).

---

## Environment Availability

Step 2.6: The phase has no new external tool dependencies. compose-dnd is a Gradle library dependency (no CLI tool, no service). All existing build tools (Gradle, AGP, Kotlin, Robolectric) are confirmed functional from prior phases.

| Dependency | Required By | Available | Version | Fallback |
|------------|------------|-----------|---------|----------|
| compose-dnd | Spike path | Must add to build | 0.5.0 (Maven Central) | Raw gesture path |
| Gradle / AGP | Build | Confirmed | 9.2.0 | — |
| Robolectric | Unit tests | Confirmed | 4.16.1 | — |
| Physical device / emulator | Spike validation | Manual step — not automated | — | — |

**Missing dependencies with no fallback:** None that block automated build. Physical device/emulator is required for the spike but is a manual verification step, not an automated dependency.

---

## Validation Architecture

### Test Framework

| Property | Value |
|----------|-------|
| Framework | JUnit4 + Robolectric 4.16.1 + Compose UI Test |
| Config file | `app/build.gradle.kts` — `testOptions { unitTests { isIncludeAndroidResources = true } }` |
| Quick run command | `./gradlew :app:testDebugUnitTest --tests "*.GridScreenTest" --tests "*.GridViewModelTest"` |
| Full suite command | `./gradlew :app:testDebugUnitTest` |

### Phase Requirements → Test Map

| Req ID | Behavior | Test Type | Automated Command | File Exists? |
|--------|----------|-----------|-------------------|-------------|
| INTERACT-01 | `TileCard` shows empty placeholder when `isDragging=true` | unit (Robolectric) | `./gradlew :app:testDebugUnitTest --tests "*.TileCardDragStateTest"` | ❌ Wave 0 |
| INTERACT-01 | `TileCard` shows secondary border when `isDropTarget=true` | unit (Robolectric) | `./gradlew :app:testDebugUnitTest --tests "*.TileCardDragStateTest"` | ❌ Wave 0 |
| INTERACT-01 | `TileGrid` dispatches `SwapTiles(from, to)` on drop (compose-dnd path or raw) | unit (Robolectric + mock VM) | `./gradlew :app:testDebugUnitTest --tests "*.TileGridDragTest"` | ❌ Wave 0 |
| INTERACT-01 | Dragging from word 0 to word 1 swaps tiles (cross-word) | manual / device | N/A — spike validation | manual |
| INTERACT-01 | Ghost follows finger, source slot shows placeholder | manual / device | N/A — visual spike validation | manual |

### Sampling Rate

- **Per task commit:** `./gradlew :app:testDebugUnitTest --tests "*.TileCardDragStateTest" --tests "*.TileGridDragTest"`
- **Per wave merge:** `./gradlew :app:testDebugUnitTest`
- **Phase gate:** Full suite green before `/gsd:verify-work`

### Wave 0 Gaps

- [ ] `app/src/test/kotlin/com/example/xwordhelper/ui/TileCardDragStateTest.kt` — covers `isDragging` and `isDropTarget` visual states (RED tests first per TDD rule)
- [ ] `app/src/test/kotlin/com/example/xwordhelper/ui/TileGridDragTest.kt` — covers `SwapTiles` intent dispatch on drop (RED tests first)

*(Existing `GridViewModelTest.kt` already covers the reducer — no new ViewModel tests needed)*

---

## Project Constraints (from CLAUDE.md)

| Directive | Impact on Phase 5 |
|-----------|-------------------|
| Feature branch before any work | Work on `gsd/phase-5-drag-and-drop` or equivalent |
| TDD: red-green-refactor | Write failing `TileCardDragStateTest` and `TileGridDragTest` before adding `isDragging`/`isDropTarget` params |
| Naming over comments | `draggingFromIndex`, `hoverTargetIndex`, `tileBoundsInWindow` — no abbreviations |
| GSD workflow: use `/gsd:execute-phase` | No direct repo edits outside GSD workflow |
| `@Suppress("MagicNumber")` at file level | Needed in `TileCard.kt` (already present), `GridScreen.kt` (already present) — no new suppressions required |
| detekt `ReturnCount` max 2 | `TileCard` visual state selection: use `when` expression (0 returns) not `if/return` chains |
| detekt `LongParameterList` | If `TileCard` gains 3+ new params, group drag-state params into a data class or use a single sealed `TileVisualState` |
| ktlint pre-commit | `ktlintFormat` runs automatically; no special action needed |

---

## Sources

### Primary (HIGH confidence)

- Maven Central `central.sonatype.com/artifact/com.mohamedrejeb.dnd/compose-dnd/0.5.0` — version confirmed present
- compose-dnd GitHub `github.com/MohamedRejeb/compose-dnd` README — `DragAndDropContainer`/`DraggableItem`/`dropTarget` API surface
- Android Developers `developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures` — `detectDragGesturesAfterLongPress`, `pointerInput`
- Project codebase read — `GridViewModel.handleSwapTiles`, `TileCard`, `GridScreen.kt`, `libs.versions.toml`

### Secondary (MEDIUM confidence)

- helw.net/2024/07/01/single-gesture-interaction-between-multiple-composables — parent-level `pointerInput` + per-item bounds tracking pattern (verified against Android gesture docs)
- composables.com `graphicsLayer` docs — `scaleX`/`scaleY`/`shadowElevation`/`clip` parameters (aligns with official Android docs)

### Tertiary (LOW confidence — flag for spike validation)

- compose-dnd hover state (`onDragEnter` / `onDragHover` on `dropTarget`) — not confirmed in README; spike must verify
- compose-dnd ghost customization (scale/shadow config) — not confirmed in README; spike must verify

---

## Metadata

**Confidence breakdown:**
- Standard stack (BOM, raw gesture APIs): HIGH — verified in project's existing `libs.versions.toml` and official Android docs
- compose-dnd 0.5.0 version existence: HIGH — confirmed on Maven Central
- compose-dnd free-grid fitness (not list): MEDIUM — API surface confirms `DragAndDropContainer` is separate from `ReorderContainer`; spike still required to validate ghost + cross-row drop
- Architecture patterns (raw path): HIGH — well-established community pattern with official API basis
- Pitfalls: HIGH — derived from codebase analysis and confirmed API behaviors

**Research date:** 2026-06-07
**Valid until:** 2026-07-07 (compose-dnd is stable; BOM is pinned; fallback APIs are stable)
