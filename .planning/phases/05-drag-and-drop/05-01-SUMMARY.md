---
phase: 05-drag-and-drop
plan: 01
subsystem: ui
tags: [compose-dnd, drag-and-drop, tdd, red-tests, dependency-management]

requires:
  - phase: 04-letter-entry
    provides: TileCard composable with tile/isActive/onClick API; GridIntent.SwapTiles; GridUiState; Robolectric test infrastructure

provides:
  - compose-dnd 0.4.0 declared in version catalog and wired as production dependency
  - TileCardDragStateTest.kt: 4 RED tests for isDragging and isDropTarget visual state params
  - TileGridDragTest.kt: 3 RED tests for resolveSwap() swap-dispatch contract
  - Spike checkpoint to decide compose-dnd vs raw-gesture implementation path

affects: [05-02-drag-and-drop, future TileCard consumers]

tech-stack:
  added: ["com.mohamedrejeb.dnd:compose-dnd:0.4.0"]
  patterns:
    - "Wave 0 TDD RED: test files compile-fail against not-yet-added params — RED confirmed before implementation"
    - "resolveSwap pure helper pattern: isolates swap-dispatch logic from gesture stream for pure JUnit testability"

key-files:
  created:
    - app/src/test/kotlin/com/example/xwordhelper/ui/TileCardDragStateTest.kt
    - app/src/test/kotlin/com/example/xwordhelper/ui/TileGridDragTest.kt
  modified:
    - gradle/libs.versions.toml
    - app/build.gradle.kts

key-decisions:
  - "compose-dnd pinned to 0.4.0 (latest on Maven Central); plan specified 0.5.0 which does not exist"
  - "minSdk bumped 23 -> 24: compose-dnd-android 0.4.0 declares minSdk 24 in its manifest"
  - "Spike decision (compose-dnd PASS/FAIL) recorded at Task 3 checkpoint — plan 02 branches on this"

patterns-established:
  - "resolveSwap(from: Int?, to: Int?, onSwap: (Int, Int) -> Unit): pure helper to be implemented in GridScreen.kt, testable without gesture infrastructure"

requirements-completed: [INTERACT-01]

duration: 4min
completed: 2026-06-07
---

# Phase 5 Plan 01: Drag-and-Drop Setup (Wave 0 — RED Tests + compose-dnd Spike) Summary

**compose-dnd 0.4.0 added to classpath and Wave 0 RED tests written for TileCard drag-state params and resolveSwap() dispatch contract; spike checkpoint awaiting human device verification**

## Performance

- **Duration:** ~4 min
- **Started:** 2026-06-07T20:22:22Z
- **Completed:** 2026-06-07T20:26:04Z (at checkpoint)
- **Tasks:** 2 of 3 complete (Task 3 is a human-verify checkpoint)
- **Files modified:** 4

## Accomplishments

- `compose-dnd 0.4.0` declared in `libs.versions.toml` and wired as `implementation(libs.compose.dnd)` in `app/build.gradle.kts`; resolves on `debugRuntimeClasspath`
- `TileCardDragStateTest.kt`: 4 compile-failing RED tests assert `isDragging` (source tile shows empty) and `isDropTarget` (drop-target tag) params that do not yet exist on `TileCard`
- `TileGridDragTest.kt`: 3 compile-failing RED tests assert `resolveSwap()` pure helper contract (valid swap fires once, drop-on-null skips, drop-on-self skips)
- minSdk bumped 23 → 24 to satisfy `compose-dnd-android 0.4.0` manifest requirement

## Task Commits

1. **Task 1: Add compose-dnd 0.4.0 to version catalog and app dependencies** - `8f7ba4e` (chore)
2. **Task 2: Write RED tests for TileCard drag states and TileGrid swap dispatch** - `00739ed` (test)
3. **Task 3: compose-dnd spike** - AWAITING CHECKPOINT (human-verify)

## Files Created/Modified

- `gradle/libs.versions.toml` - Added `composeDnd = "0.4.0"` version and `compose-dnd` library alias; bumped `minSdk` to `"24"`
- `app/build.gradle.kts` - Added `implementation(libs.compose.dnd)` after `lifecycle.runtime.compose`
- `app/src/test/kotlin/com/example/xwordhelper/ui/TileCardDragStateTest.kt` - RED tests: `draggingTileShowsNoLetter`, `nonDraggingTileShowsLetter`, `dropTargetTileCarriesDropTargetTag`, `normalTileHasNoDropTargetTag`
- `app/src/test/kotlin/com/example/xwordhelper/ui/TileGridDragTest.kt` - RED tests: `dropDispatchesSwapTilesWithSourceAndTargetIndices`, `dropOutsideAnyTileDoesNotDispatch`, `dropOnSelfDoesNotDispatch`

## Decisions Made

- **compose-dnd 0.4.0 (not 0.5.0):** Plan specified 0.5.0 but Maven Central only has up to 0.4.0. Pinned to latest available release. API surface is functionally equivalent for the spike.
- **minSdk 24:** `compose-dnd-android 0.4.0` declares `minSdk 24` in its AndroidManifest. Project was at 23. Bumped to 24 — ML Kit 16.0.1 supports down to 23 so this doesn't affect the OCR future path.
- **resolveSwap pure helper design:** Per RESEARCH Open Question 3, the gesture event stream is un-unit-testable; the swap-dispatch logic is extracted to a pure `resolveSwap(from, to, onSwap)` helper. Tests verify only this helper in isolation. Plan 02 implements the helper in `GridScreen.kt`.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] compose-dnd version downgraded from 0.5.0 to 0.4.0**
- **Found during:** Task 1 (dependency resolution verification)
- **Issue:** Plan specified `composeDnd = "0.5.0"` but `com.mohamedrejeb.dnd:compose-dnd:0.5.0` does not exist on Maven Central — latest release is 0.4.0
- **Fix:** Changed `composeDnd = "0.5.0"` to `composeDnd = "0.4.0"` in `libs.versions.toml`
- **Files modified:** `gradle/libs.versions.toml`
- **Verification:** `./gradlew :app:dependencies --configuration debugRuntimeClasspath` shows `com.mohamedrejeb.dnd:compose-dnd:0.4.0` without FAILED
- **Committed in:** `8f7ba4e` (Task 1 commit)

**2. [Rule 3 - Blocking] minSdk bumped 23 → 24 to unblock compose-dnd manifest merger**
- **Found during:** Task 2 (first test run attempt)
- **Issue:** `compose-dnd-android 0.4.0` declares `minSdk 24`; project was at `minSdk 23`; Gradle manifest merger threw `processDebugMainManifest FAILED`
- **Fix:** Changed `minSdk = "23"` to `minSdk = "24"` in `libs.versions.toml`
- **Files modified:** `gradle/libs.versions.toml`
- **Verification:** Manifest merger passes; build proceeds to compilation
- **Committed in:** `00739ed` (Task 2 commit)

---

**Total deviations:** 2 auto-fixed (1 wrong version, 1 blocking manifest conflict)
**Impact on plan:** Both required to resolve non-existent library and manifest incompatibility. No scope creep. API surface of 0.4.0 is equivalent to planned 0.5.0 for the spike.

## Issues Encountered

- `assertDoesNotExist` and `assertExists` are member functions on `SemanticsNodeInteraction` (not top-level extension imports) — fixed import cleanup before commit.
- ktlint: blank line at start of class body in `TileGridDragTest.kt` — removed before final commit.

## Spike Decision (Task 3 — AWAITING HUMAN)

**Status:** Awaiting checkpoint completion.

**What to verify on device/emulator:**
1. Drag ghost follows the finger (floating tile copy appears under finger during drag)
2. Cross-word drop fires: long-press tile in row 1, drag to row 2 slot, release → `onDrop` logs `from=1, to=3` (correct cross-row indices)

**Also note for plan 02:**
- Does `dropTarget` expose `onDragEnter`/`onDragOver` hover callback? (needed for D-06 hover border)
- Does `DraggableItem` allow ghost customization via config param or `graphicsLayer` inside `isDragging` lambda?

**Plan 02 branches on this result:**
- PASS → use `DragAndDropContainer` / `DraggableItem` / `dropTarget` path
- FAIL → use raw `detectDragGesturesAfterLongPress` + `onGloballyPositioned` + manual ghost `Box` path

## Known Stubs

None — this plan delivers only dependency wiring and RED tests. No production UI code was written.

## Next Phase Readiness

- Plan 02 can proceed as soon as the human spike confirms the implementation path (Task 3 checkpoint)
- RED tests are in place; plan 02 turns them GREEN by adding `isDragging`/`isDropTarget` to `TileCard` and implementing `resolveSwap()` in `GridScreen.kt`

---
*Phase: 05-drag-and-drop*
*Completed: 2026-06-07 (partial — Task 3 checkpoint pending)*
