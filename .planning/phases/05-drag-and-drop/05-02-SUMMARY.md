---
phase: 05-drag-and-drop
plan: 02
subsystem: ui
tags: [compose-dnd, drag-and-drop, tdd, TileCard, GridScreen, gesture-layer, ghost, hover]

requires:
  - phase: 05-drag-and-drop/05-01
    provides: compose-dnd 0.4.0 dependency; TileCardDragStateTest RED tests; TileGridDragTest RED tests; D-01 RESOLVED compose-dnd PASS

provides:
  - TileCard with isDragging (transparent source slot, no letter) and isDropTarget (secondary border) visual states
  - resolveSwap() pure helper in GridScreen.kt: fires onSwap exactly once for valid distinct (from, to)
  - DragAndDropContainer wrapping TileGrid with per-tile DraggableItem, ghost (1.1x + 4dp shadow), hover tracking, SwapTiles dispatch
  - onSwap threaded: GridScreen -> GridScreenContent -> TileGrid -> DraggableTile -> resolveSwap
  - Full drag-and-swap gesture layer: long-press initiates drag, release over slot swaps, release over empty cancels

affects: [06-fix-unfix, future TileCard consumers]

tech-stack:
  added: []
  patterns:
    - "DragAndDropContainer/DraggableItem/dropTarget compose-dnd path confirmed for free-form swap grid"
    - "DraggableTile extracted composable: keeps TileGrid under detekt LongMethod threshold (60 lines)"
    - "Local drag state pattern: draggingFromIndex/hoverTargetIndex in TileGrid remember{mutableStateOf} — NOT in GridUiState (MVI boundary maintained)"
    - "Ghost via draggableContent lambda with graphicsLayer scaleX=1.1/scaleY=1.1/shadowElevation=4dp"
    - "Hover via onDragEnter/onDragExit callbacks on dropTarget modifier"

key-files:
  created: []
  modified:
    - app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt
    - app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt
    - app/src/test/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt
    - config/detekt/detekt.yml

key-decisions:
  - "detekt LongParameterList ignoreAnnotated Composable: Compose convention — composables routinely exceed 6 params; suppression is idiomatic and matches existing FunctionNaming exemption"
  - "DraggableTile extracted as private composable: detekt LongMethod fired at 87 lines (threshold 60); extraction brings TileGrid to ~45 lines and gives DraggableTile a clear single responsibility"
  - "GHOST_SCALE as const val Float (not val Dp): detekt MayBeConst requires primitives to be const; GHOST_SHADOW_ELEVATION_DP stays as val because .dp extension is not a compile-time constant"
  - "draggingFromIndex tracked but only used to reset on drop/cancel — isDragging from DraggableItemScope is the per-tile truth; draggingFromIndex is the shared state for reset logic"
  - "dropAnimationSpec = snap() on DraggableItem: default compose-dnd drop animation caused ghost-overlay flicker after swap; snap() eliminates it"
  - "keyboardController.show() added to LaunchedEffect alongside requestFocus(): keyboard was not opening automatically on grid creation, breaking the fast letter-entry flow"

patterns-established:
  - "resolveSwap(from, to, onSwap): null-safe swap dispatch extracted to pure helper for unit testability without gesture infrastructure"
  - "DraggableTile composable pattern: composable that owns all compose-dnd wiring for a single tile; reduces parent composable line count"

requirements-completed: [INTERACT-01]

duration: ~90min
completed: 2026-06-08
---

# Phase 5 Plan 02: Drag-and-Drop Gesture Layer Summary

**compose-dnd drag layer wired onto TileGrid — long-press lifts tile as 1.1x ghost with 4dp shadow, hover target shows secondary border, drop dispatches GridIntent.SwapTiles via resolveSwap, all six INTERACT-01 behaviors device-verified including cross-word swap, ghost placeholder, cancel, and unbroken tap-to-cursor**

## Performance

- **Duration:** ~90 min
- **Started:** 2026-06-07T20:43:38Z
- **Completed:** 2026-06-08T08:10:00Z
- **Tasks:** 4 of 4 complete
- **Files modified:** 4

## Accomplishments

- `TileCard` extended with `isDragging` (transparent source slot, letter hidden) and `isDropTarget` (secondary 3dp border) params; `DROP_TARGET_MARKER = "drop_target"` zero-size tag added; `TileCardDragStateTest` all 4 tests GREEN
- `resolveSwap(from, to, onSwap)` pure helper added to `GridScreen.kt`: fires exactly once for valid distinct pair, skips null and self-drop; `TileGridDragTest` all 3 tests GREEN
- Drag gesture layer wired onto `TileGrid`: `DragAndDropContainer` wraps grid, each tile is a `DraggableItem` with `draggableContent` ghost (1.1x scale + 4dp shadow), `dropTarget` modifier triggers hover/drop callbacks; `onSwap` threaded from `GridScreen` → `viewModel.handleIntent(GridIntent.SwapTiles)`; local drag state (not in GridUiState, MVI boundary preserved)
- `DraggableTile` extracted as private composable to satisfy detekt `LongMethod` threshold
- Device verification PASS: all 6 INTERACT-01 behaviors confirmed; two UX bugs fixed during verification (snap animation, auto-keyboard)

## Task Commits

1. **Task 1: Add isDragging / isDropTarget visual states to TileCard** - `330c566` (feat)
2. **Task 2: Implement resolveSwap dispatch helper** - `0c03ab3` (feat)
3. **Task 3: Wire drag gesture layer onto TileGrid** - `2f30b84` (feat)
4. **Task 4: Device verify + bug fixes (snap animation, auto-keyboard)** - `ffeee05` (fix)

## Files Created/Modified

- `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` - Added `isDragging`, `isDropTarget` params, `DROP_TARGET_MARKER`, `when` border/bg logic, conditional letter rendering
- `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` - Added `resolveSwap`, `onSwap` threading, `DragAndDropContainer`/`DraggableItem`/`dropTarget` drag layer, `DraggableTile` composable, ghost `graphicsLayer`, `snap()` drop animation, `keyboardController.show()`
- `app/src/test/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt` - Added integration test: `afterSubmittingWordLengthsCursorIsAtTileZeroWithoutTileInteraction`
- `config/detekt/detekt.yml` - Added `LongParameterList` `ignoreAnnotated: [Composable]`

## Decisions Made

- **detekt LongParameterList for Composables:** Compose functions routinely have many params (tile, size, modifier, isActive, isDragging, isDropTarget, onClick = 7). Added `ignoreAnnotated: [Composable]` to detekt.yml — idiomatic, matches existing FunctionNaming exemption.
- **DraggableTile extracted:** TileGrid was 87 lines (threshold 60). Extracted per-tile drag wiring to `DraggableTile` private composable — TileGrid ~45 lines, DraggableTile ~55 lines, each with clear responsibility.
- **GHOST_SCALE const val:** detekt `MayBeConst` flagged `val GHOST_SCALE = 1.1f` — Float primitive must be `const val`. `GHOST_SHADOW_ELEVATION_DP` stays `val` (`.dp` extension is not compile-time).

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] resolveSwap added to GridScreen.kt during Task 1 to unblock compilation**
- **Found during:** Task 1 (TileCardDragStateTest run)
- **Issue:** `TileGridDragTest.kt` references `resolveSwap()` which doesn't exist; Kotlin compiles the entire test source set as one unit — Task 1 test could not run while Task 2's function was missing
- **Fix:** Added `resolveSwap` stub to `GridScreen.kt` before running Task 1 tests; committed with Task 2 commit (correct task attribution)
- **Files modified:** `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt`
- **Verification:** `TileCardDragStateTest` and `TileGridDragTest` both GREEN after stub added
- **Committed in:** `0c03ab3` (Task 2 commit)

**2. [Rule 2 - Missing Critical] detekt LongParameterList config for Composables**
- **Found during:** Task 1 (detekt check after TileCard edit)
- **Issue:** TileCard now has 7 params; detekt threshold is 6; this is idiomatic Compose and would block all future Composable evolution
- **Fix:** Added `LongParameterList: ignoreAnnotated: [Composable]` to `config/detekt/detekt.yml`
- **Files modified:** `config/detekt/detekt.yml`
- **Verification:** detekt passes; no existing non-Composable functions are affected
- **Committed in:** `330c566` (Task 1 commit)

**3. [Rule 1 - Bug] GHOST_SCALE as const val, DraggableTile extraction**
- **Found during:** Task 3 (detekt check)
- **Issue:** `val GHOST_SCALE = 1.1f` triggers `MayBeConst`; `TileGrid` at 87 lines triggers `LongMethod` (threshold 60)
- **Fix:** `const val GHOST_SCALE`; extracted `DraggableTile` private composable
- **Files modified:** `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt`
- **Verification:** detekt passes; all unit tests still GREEN
- **Committed in:** `2f30b84` (Task 3 commit)

---

**4. [Rule 1 - Bug] snap() drop animation eliminates ghost flicker after swap**
- **Found during:** Task 4 (device verification)
- **Issue:** After a swap completed, the compose-dnd ghost briefly animated back to its source position as an overlay on top of the already-rendered swapped tiles — visible flicker
- **Fix:** Added `dropAnimationSpec = snap()` to `DraggableItem` so the ghost disappears instantly on drop
- **Files modified:** `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt`
- **Verification:** Device re-test confirmed flicker eliminated; unit suite still GREEN
- **Committed in:** `ffeee05`

**5. [Rule 1 - Bug] keyboardController.show() for automatic keyboard on grid creation**
- **Found during:** Task 4 (device verification)
- **Issue:** Keyboard did not open automatically when the grid appeared — user had to tap a tile first, breaking the fast "4,enter,c,a,t,s" entry flow
- **Fix:** Added `keyboardController.show()` to the existing `LaunchedEffect` that also calls `requestFocus()`
- **Files modified:** `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt`, `app/src/test/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt` (integration test added)
- **Verification:** Integration test `afterSubmittingWordLengthsCursorIsAtTileZeroWithoutTileInteraction` passes; device confirmed keyboard opens without tile tap
- **Committed in:** `ffeee05`

---

**Total deviations:** 5 auto-fixed (1 compile unblock, 1 detekt config, 1 detekt violations, 2 UX bugs from device verification)
**Impact on plan:** All fixes necessary for correctness, lint compliance, and smooth UX. No scope creep.

## Issues Encountered

- ktlint `multiline-expression-wrapping` and `function-signature` violations after writing TileCard and GridScreen — resolved via `./gradlew :app:ktlintFormat` auto-correction in both cases.
- detekt `UnusedParameter` on `draggingFromIndex` in `DraggableTile` first pass — parameter removed; `isDragging` from `DraggableItemScope` is the per-tile truth; `draggingFromIndex` stays in `TileGrid` scope only for reset-on-drop logic.

## Known Stubs

None — all production code is wired. Drag dispatches real `GridIntent.SwapTiles` to `GridViewModel.handleSwapTiles`. No placeholder lambdas or TODO blocks in shipping code.

## Device Verification (Task 4)

All 6 INTERACT-01 behaviors verified on device (2026-06-08):

| # | Behavior | Result |
|---|----------|--------|
| 1 | Same-word swap: letters swap without loss | PASS |
| 2 | Cross-word swap: tiles swap across word rows | PASS |
| 3 | Ghost + source placeholder: ghost follows finger, source slot goes empty | PASS |
| 4 | Hover border: secondary-color border appears on target tile during drag | PASS |
| 5 | Cancel (drop on empty space): tile returns unchanged | PASS |
| 6 | Tap still works: cursor moves, keyboard appears | PASS |

Two UX issues were found and fixed during this session (snap animation flicker, missing auto-keyboard) — see Deviations above.

## Next Phase Readiness

- Phase 5 unit tests all GREEN (TileCardDragStateTest 4/4, TileGridDragTest 3/3, all Phase 3/4 tests passing)
- Lint clean (ktlint + detekt)
- Phase 6 (fix/unfix) ready to implement: uses double-tap gesture (D-04 in CONTEXT.md); single-tap and long-press already claimed; `ToggleFixed` reducer fully implemented and tested
- Phase 6 planning reminder: ROADMAP.md §Phase 6 still says "Long-pressing" for fix/unfix — must update to double-tap per D-04

---
*Phase: 05-drag-and-drop*
*Completed: 2026-06-08*
