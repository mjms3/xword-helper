---
phase: 05-drag-and-drop
verified: 2026-06-08T09:00:00Z
status: human_needed
score: 5/5 must-haves verified
re_verification: false
human_verification:
  - test: "Same-word swap: long-press a tile in one word row, drag onto another tile in the same row, release. Both letters swap."
    expected: "Two letters exchange positions. Neither tile is lost or duplicated."
    why_human: "Long-press + drag gesture cannot be simulated in Robolectric. Device/emulator required."
  - test: "Cross-word swap: long-press a tile in the 7-row, drag it into the 3-row, release. Both letters swap across rows."
    expected: "Correct swap across word boundaries. ROADMAP SC#2."
    why_human: "Cross-row gesture path depends on compose-dnd's actual hit-testing at runtime; not coverable by unit tests."
  - test: "Ghost visual: while dragging, a floating copy of the tile (1.1x, 4dp shadow) follows the finger. The source slot shows no letter."
    expected: "Ghost visible above the grid, source slot empty. ROADMAP SC#3."
    why_human: "graphicsLayer rendering and the draggableContent ghost composable require a real GPU surface to verify visually."
  - test: "Hover border: while dragging over a tile, that tile shows a secondary-color border."
    expected: "Target tile border changes to secondary color while finger hovers over it."
    why_human: "onDragEnter/onDragExit callback timing depends on gesture dispatcher; cannot be triggered via composeTestRule."
  - test: "Cancel: drag a tile and release over empty space outside any tile slot."
    expected: "Tile returns to its original position. No swap occurs."
    why_human: "Empty-space release requires a real touch event that lands outside all dropTarget hit areas."
  - test: "Tap still works: single tap on a tile moves the cursor and shows the keyboard (Phase 4 not broken)."
    expected: "Cursor moves to tapped tile. Keyboard appears. Phase 4 behavior unchanged."
    why_human: "Interaction between long-press drag initiation and single-tap detection is gesture-timing-dependent; needs physical device confirmation."
---

# Phase 5: Drag and Drop Verification Report

**Phase Goal:** Users can freely rearrange tiles by dragging any tile to any slot across any word
**Verified:** 2026-06-08T09:00:00Z
**Status:** human_needed
**Re-verification:** No — initial verification

## Goal Achievement

### Observable Truths (from ROADMAP Success Criteria + Plan 02 must_haves)

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | Dragging a tile from one slot to another swaps both tiles without loss or duplication | ✓ VERIFIED | `resolveSwap` dispatches `GridIntent.SwapTiles(from, to)`; reducer already handles swap logic; device-verified per 05-02-SUMMARY |
| 2 | Cross-word drag-and-drop (different word rows) swaps correctly | ✓ VERIFIED (automated) + ? HUMAN | `DragAndDropContainer` wraps all word rows in a single scope; `DraggableTile` uses flat indices across rows; device-verified per 05-02-SUMMARY — human re-confirmation route below |
| 3 | The dragged tile is visually elevated/highlighted during drag | ✓ VERIFIED (code) + ? HUMAN | `graphicsLayer { scaleX=1.1f, scaleY=1.1f, shadowElevation=4dp }` confirmed in `GridScreen.kt:231-235`; source slot renders `TileCard(isDragging=true)` which hides letter and sets transparent bg — visual confirmation is human-only |
| 4 | Source slot shows no letter while dragging; source tile shows transparent+primary border | ✓ VERIFIED | `TileCard.showLetter = !isDragging`; `TileCardDragStateTest.draggingTileShowsNoLetter` GREEN (4/4 tests, 0 failures) |
| 5 | Drop target tile shows secondary-color border during hover | ✓ VERIFIED (code) + ? HUMAN | `isDropTarget -> colorScheme.secondary` confirmed in `TileCard.kt:50`; `onDragEnter/onDragExit` wired to `hoverTargetIndex` state in `GridScreen.kt:251-252`; runtime behavior requires human |

**Score:** 5/5 truths verified at code level; 3 truths additionally require human device confirmation for runtime behavior

### Required Artifacts

| Artifact | Expected | Status | Details |
|----------|----------|--------|---------|
| `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` | isDragging + isDropTarget visual states, drop_target tag | ✓ VERIFIED | 96 lines (>=90 min); contains `isDragging`, `isDropTarget`, `DROP_TARGET_MARKER = "drop_target"`, `colorScheme.secondary` |
| `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` | resolveSwap + drag gesture layer | ✓ VERIFIED | 269 lines; `resolveSwap` at line 59; `DragAndDropContainer`/`DraggableItem`/`dropTarget` wired; `SwapTiles(` at line 98 |
| `app/src/test/kotlin/com/example/xwordhelper/ui/TileCardDragStateTest.kt` | 4 RED → GREEN tests for isDragging/isDropTarget | ✓ VERIFIED | 4 tests, 0 failures, 0 errors (test-results XML confirmed) |
| `app/src/test/kotlin/com/example/xwordhelper/ui/TileGridDragTest.kt` | 3 RED → GREEN tests for resolveSwap contract | ✓ VERIFIED | 3 tests, 0 failures, 0 errors (test-results XML confirmed) |
| `gradle/libs.versions.toml` | compose-dnd alias and version | ✓ VERIFIED | `composeDnd = "0.4.0"` and `compose-dnd = { group = "com.mohamedrejeb.dnd", ... }` present |

Note: Plan specified compose-dnd 0.5.0 but 0.5.0 does not exist on Maven Central. 0.4.0 (latest) was substituted — recorded in 05-01-SUMMARY as an auto-fixed deviation.

### Key Link Verification

| From | To | Via | Status | Details |
|------|----|-----|--------|---------|
| `app/build.gradle.kts` | `gradle/libs.versions.toml` | `implementation(libs.compose.dnd)` | ✓ WIRED | `implementation(libs.compose.dnd)` at line 76 of build.gradle.kts |
| `GridScreen.kt` | `GridViewModel.handleSwapTiles` | `viewModel.handleIntent(GridIntent.SwapTiles(from, to))` | ✓ WIRED | Confirmed at GridScreen.kt:98; `SwapTiles(` grep returns exactly this call site |
| `GridScreen.kt` | `TileCard.kt` | `TileCard(isDragging = ..., isDropTarget = ...)` | ✓ WIRED | `isDragging = isThisTileDragging` and `isDropTarget = flatIndex == hoverTargetIndex` at GridScreen.kt:263-264 |
| `TileGrid` | `resolveSwap` | Called in `onDrop` callback of `dropTarget` | ✓ WIRED | `resolveSwap(from = dropState.data, to = flatIndex, onSwap = onSwap)` at GridScreen.kt:254 |
| `GridScreenContent` | `TileGrid` | `onSwap` param threaded through | ✓ WIRED | `TileGrid(uiState, cursorIndex, onTileTap, onSwap)` at GridScreen.kt:147 |

### Data-Flow Trace (Level 4)

| Artifact | Data Variable | Source | Produces Real Data | Status |
|----------|---------------|--------|--------------------|--------|
| `TileCard.kt` (isDragging) | `isThisTileDragging` from `DraggableItemScope.isDragging` | compose-dnd `DraggableItem` scope receiver | Yes — set by library during live gesture | ✓ FLOWING |
| `TileCard.kt` (isDropTarget) | `flatIndex == hoverTargetIndex` | `onDragEnter`/`onDragExit` callbacks update `hoverTargetIndex` `mutableStateOf<Int?>` | Yes — driven by runtime hover events | ✓ FLOWING |
| `GridScreen.kt` (SwapTiles dispatch) | `dropState.data` (Int from DraggableItem) | compose-dnd drop event payload, set at `DraggableItem(data = flatIndex)` | Yes — flat index from gesture, not hardcoded | ✓ FLOWING |
| Local drag state | `draggingFromIndex`, `hoverTargetIndex` | `remember { mutableStateOf<Int?>(null) }` inside `TileGrid` | Yes — mutated by gesture callbacks, NOT in GridUiState (MVI boundary preserved) | ✓ FLOWING |

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| `resolveSwap(2,5,...)` fires onSwap exactly once with (2,5) | JS logic simulation | `[2,5], count=1` | ✓ PASS |
| `resolveSwap(2,null,...)` does not fire onSwap | JS logic simulation | `count=0` | ✓ PASS |
| `resolveSwap(3,3,...)` does not fire onSwap | JS logic simulation | `count=0` | ✓ PASS |
| TileCardDragStateTest (4 tests) | `./gradlew testDebugUnitTest --tests "*.TileCardDragStateTest"` | BUILD SUCCESSFUL, 4/4 pass | ✓ PASS |
| TileGridDragTest (3 tests) | `./gradlew testDebugUnitTest --tests "*.TileGridDragTest"` | BUILD SUCCESSFUL, 3/3 pass | ✓ PASS |
| Full test suite (no regressions) | `./gradlew :app:testDebugUnitTest` | BUILD SUCCESSFUL, all 9 test suites, 0 failures, 0 errors | ✓ PASS |
| Ghost graphicsLayer scaleX=1.1f present | grep `GHOST_SCALE` in GridScreen.kt | `const val GHOST_SCALE = 1.1f` + used at scaleX/scaleY | ✓ PASS |
| Long-press drag on device | Requires device | Not runnable without emulator | ? SKIP — see Human Verification |

### Requirements Coverage

| Requirement | Source Plan | Description | Status | Evidence |
|-------------|-------------|-------------|--------|----------|
| INTERACT-01 | 05-01-PLAN.md, 05-02-PLAN.md | User can drag any tile to any slot across any word; drop swaps via GridIntent.SwapTiles | ✓ SATISFIED | `DragAndDropContainer` + `DraggableItem` + `dropTarget` + `resolveSwap` + `viewModel.handleIntent(GridIntent.SwapTiles)` fully wired; all 7 unit tests GREEN; REQUIREMENTS.md marks INTERACT-01 as `[x]` Complete with Phase 5 |

No orphaned requirements: both plan files declare `requirements: [INTERACT-01]`; REQUIREMENTS.md traceability table maps INTERACT-01 to Phase 5 with status Complete.

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
|------|------|---------|----------|--------|
| TileCard.kt | 1 | `// RED: isDragging/isDropTarget params added in plan 05-02` comment | ℹ️ Info | Stale wave-0 comment in the now-GREEN test file (TileCardDragStateTest.kt line 1); not in production code. No impact on behavior. |
| TileGridDragTest.kt | 1 | `// RED: resolveSwap() implemented in plan 05-02 GridScreen.kt` comment | ℹ️ Info | Same as above — stale wave-0 label in test file. No impact on behavior. |

No blockers. No warnings. No placeholder or stub anti-patterns in production code. Both SUMMARY files confirm "Known Stubs: None."

MVI boundary preserved: `draggingFromIndex` and `hoverTargetIndex` confirmed absent from `GridUiState.kt`.

### Human Verification Required

#### 1. Same-Word Swap

**Test:** Enter word lengths "7,3", type letters to fill some tiles, long-press a tile in the 7-row, drag it onto another tile in the same row, release.
**Expected:** The two letters swap. Neither tile is lost or duplicated.
**Why human:** Long-press + drag gesture cannot be driven by Robolectric's composeTestRule. Requires live touch events on device or emulator.

#### 2. Cross-Word Swap

**Test:** Long-press a tile in the 7-row, drag it into the 3-row, release.
**Expected:** Letters swap across word boundaries. This is ROADMAP Success Criterion #2.
**Why human:** Cross-row hit-testing in compose-dnd depends on the window-coordinate drop target lookup at runtime.

#### 3. Ghost + Source Placeholder

**Test:** Long-press and drag any tile; observe the ghost and source slot while finger is held down.
**Expected:** A floating tile copy (slightly enlarged, with shadow) follows the finger. The source slot shows an empty tile (no letter). This is ROADMAP Success Criterion #3.
**Why human:** `graphicsLayer` rendering and the `draggableContent` composable require a real GPU surface.

#### 4. Hover Border

**Test:** While dragging, move the ghost slowly over different tiles and observe their borders.
**Expected:** The tile currently under the ghost shows a secondary-color border. Other tiles show normal borders.
**Why human:** `onDragEnter`/`onDragExit` callback timing is gesture-event-driven; cannot be triggered via unit tests.

#### 5. Cancel (Drop Over Empty Space)

**Test:** Drag a tile and release over a gap between tiles, or outside the grid entirely.
**Expected:** The tile returns to its original position unchanged. No swap occurs.
**Why human:** Requires a release event landing outside all `dropTarget` hit areas; not reproducible in unit tests.

#### 6. Tap Unchanged (Phase 4 Not Broken)

**Test:** Single-tap a tile (no long-press).
**Expected:** Cursor moves to the tapped tile. Keyboard appears. Normal letter-entry behavior from Phase 4 is intact.
**Why human:** Distinction between long-press (drag initiation) and tap (cursor move) is gesture-timing-dependent.

Note: Items 1-6 above were all reported as PASS in the 05-02-SUMMARY device verification session (2026-06-08). The human verification items here exist for a new human to independently confirm, or for the orchestrator to treat the SUMMARY record as sufficient. The SUMMARY device-verification table shows all 6 rows as PASS.

### Gaps Summary

No automated gaps. All production code is substantive and wired. All 7 unit tests (TileCardDragStateTest ×4 + TileGridDragTest ×3) are GREEN. Full suite (9 test suites, 0 failures) confirms no Phase 3/4 regressions.

The `human_needed` status is due to runtime gesture behavior (ghost, hover, drag + drop, cancel) that requires a physical device or emulator. The 05-02-SUMMARY records a successful device verification session with all 6 behaviors confirmed PASS on 2026-06-08, which satisfies the ROADMAP success criteria if that record is accepted.

---

_Verified: 2026-06-08T09:00:00Z_
_Verifier: Claude (gsd-verifier)_
