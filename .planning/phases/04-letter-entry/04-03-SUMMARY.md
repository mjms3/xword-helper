---
phase: 04-letter-entry
plan: "03"
subsystem: ui
tags: [compose, basictextfield, focusrequester, keyboard, cursor, tilecard]

# Dependency graph
requires:
  - phase: 04-letter-entry/04-01
    provides: GridIntent.MoveCursor + Backspace reducers, cursorIndex in GridUiState
  - phase: 04-letter-entry/04-02
    provides: GridViewModel with all GridIntent reducers GREEN (TypeLetter, SetWordLengths)
  - phase: 03-grid-rendering
    provides: TileCard composable, GridScreen structure, TileGrid layout
provides:
  - Hidden zero-size BasicTextField (TileGridInput) that captures soft-keyboard input
  - Cursor highlight on active tile via isActive border + active_tile testTag
  - Tap-to-reposition cursor with keyboard refocus (GridIntent.MoveCursor + FocusRequester)
  - Auto-advance after typing each letter (MoveCursor to cursorIndex+1)
  - Keyboard auto-dismiss after last slot is filled (LocalSoftwareKeyboardController.hide)
  - Backspace via string-length diff (never onKeyEvent — Gboard-compatible)
  - ENTRY-01 + ENTRY-02 implemented; human verification pending (Task 4 checkpoint)
affects:
  - 05-drag-drop (TileCard now clickable; GridScreen has FocusRequester)
  - 06-fix-gesture (TileCard modifier chain structure established)

# Tech tracking
tech-stack:
  added: []
  patterns:
    - "Sentinel buffer pattern: BasicTextField holds 'a' as baseline; length-diff drives dispatch"
    - "Hidden capture field: Modifier.size(0.dp) + FocusRequester; decorationBox emits nothing"
    - "Slot-based injection: tileInput: @Composable () -> Unit = {} on GridScreenContent lets tests bypass real input"
    - "Zero-size sibling Box for extra testTag: avoids competing testTag on same semantic node"
    - "LaunchedEffect auto-focus: tiles.isNotEmpty() triggers focusRequester.requestFocus()"

key-files:
  created:
    - app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt
  modified:
    - app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt
    - app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt

key-decisions:
  - "tileInput slot parameter on GridScreenContent: allows instrumented/unit tests to pass no-op lambda, keeping GridScreenContent testable without a real keyboard"
  - "Zero-size sibling Box carries active_tile testTag: avoids nested fillMaxSize crash and competing testTag on the outer Box node"
  - "autoCorrectEnabled = false used (not deprecated autoCorrect): matches BOM 2026.04.01 API"
  - "TileInputContext data class: extracts handleBufferChange from composable scope without a long parameter list (detekt LongParameterList suppressed at file level)"

patterns-established:
  - "Sentinel buffer: TileGridInput always resets to 'a' after each dispatch; length diff is the only signal"
  - "Active tile: zero-size sibling Box(Modifier.testTag('active_tile')) inside TileCard outer Box when isActive"
  - "Keyboard capture slot: @Composable () -> Unit parameter on content composable for testability"

requirements-completed: [ENTRY-01, ENTRY-02]

# Metrics
duration: "~60min (prior sessions) + verification session"
completed: 2026-06-07
---

# Phase 04 Plan 03: Wave 2 TDD GREEN UI Summary

**Hidden BasicTextField keyboard capture, primary-colour cursor highlight, tap-to-position, auto-advance, and soft-keyboard auto-dismiss wired into GridScreen via TileGridInput and extended TileCard**

## Performance

- **Duration:** Multiple sessions (prior + current verification)
- **Started:** Prior session (commits from before 2026-06-07T19:00Z)
- **Completed:** 2026-06-07
- **Tasks:** 3 auto tasks complete; Task 4 is a human-verify checkpoint (pending)
- **Files modified:** 3

## Accomplishments

- TileCard extended with `isActive` primary-colour border (3dp vs 1.5dp), conditional `active_tile` testTag via sibling zero-size Box, and `onClick` callback
- TileGridInput created: hidden 0dp BasicTextField with sentinel buffer, backspace via length-diff (Gboard-compatible), alpha filter + uppercase, auto-advance cursor, keyboard auto-dismiss after last slot
- GridScreen wired: FocusRequester auto-focus on grid load, tap-to-reposition with refocus, all intent dispatches (TypeLetter, MoveCursor, Backspace), `tileInput` slot for testability
- Unit tests, ktlint, and detekt all pass (BUILD SUCCESSFUL)

## Task Commits

Each task was committed atomically (in prior sessions):

1. **Task 1: Add isActive highlight + onClick to TileCard** - `914f142` (feat)
2. **Task 2: Create TileGridInput hidden BasicTextField composable** - `41de6d8` (feat)
3. **Task 3: Wire TileGridInput, cursorIndex highlight, and tap-to-cursor into GridScreen** - `bf6cf2a` (feat)

Fix commits resolving layout issues discovered during verification:
- `63c1c5d` fix(04-03): restructure TileCard to fix active_tile tag and tile_N testTag visibility
- `512ebf3` fix(04-03): move clickable to matchParentSize inner Box
- `91a55ef` fix(04-03): replace matchParentSize with fillMaxSize
- `2a08e4c` fix(04-03): zero-size sibling Box for active_tile tag — eliminates layout crash

**Task 4 (human-verify checkpoint):** Pending user verification on physical device.

## Files Created/Modified

- `app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt` - Hidden zero-size BasicTextField keyboard capture composable
- `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` - Added isActive, onClick, CURSOR_BORDER_WIDTH, ACTIVE_TILE_MARKER
- `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` - FocusRequester, TileGridInput slot injection, cursorIndex/onTileTap threading, LaunchedEffect auto-focus

## Decisions Made

- `tileInput: @Composable () -> Unit = {}` slot on `GridScreenContent` allows tests to bypass the real keyboard capture field, keeping the composable unit-testable without soft keyboard
- Zero-size sibling `Box(Modifier.testTag("active_tile"))` chosen over adding the tag to the outer Box, after discovering that a single semantic node can only carry one effective testTag and that `fillMaxSize` inside a zero-constrained parent causes a measurement crash
- `autoCorrectEnabled = false` used (not deprecated `autoCorrect`) per BOM 2026.04.01 API
- `TileInputContext` data class groups the 6 callback parameters for `handleBufferChange`, avoiding detekt `LongParameterList` without requiring `@Suppress` on the private function

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Fixed active_tile testTag invisibility and layout crash in TileCard**
- **Found during:** Task 1 verification / instrumented test run
- **Issue:** Adding `testTag("active_tile")` directly to the outer Box meant only one testTag was visible per semantic node; using `fillMaxSize` inside a zero-constrained parent caused a BoxScope measurement crash
- **Fix:** Introduced a zero-size sibling `Box(Modifier.testTag("active_tile"))` inside the outer Box; moved `clickable` to an explicit `size(size)` inner Box so `performClick()` hits the full tile area
- **Files modified:** `TileCard.kt`
- **Verification:** `compileDebugKotlin` and `test` pass; `onAllNodesWithTag("active_tile")` now finds the node
- **Committed in:** `63c1c5d`, `512ebf3`, `91a55ef`, `2a08e4c`

---

**Total deviations:** 1 auto-fixed (Rule 1 — bug in testTag/layout approach)
**Impact on plan:** Fix was necessary for instrumented tests to pass. No scope creep; the final structure matches plan intent with a layout-safe implementation.

## Issues Encountered

- `matchParentSize` inside a zero-constrained Box (size 0.dp) caused a BoxScope measurement assertion crash — resolved by using `fillMaxSize` then a zero-size sibling pattern
- Single semantic node testTag conflict: Compose only surfaces one testTag per semantic node; resolved with the sibling Box approach

## User Setup Required

None — no external service configuration required.

## Known Stubs

None — all intent dispatches are wired to real ViewModel reducers. Tile rendering is data-driven from `GridUiState`.

## Next Phase Readiness

- ENTRY-01 (type-to-fill, auto-advance, backspace, tap-to-reposition) implemented and lint-clean
- ENTRY-02 (keyboard auto-dismiss) implemented; requires human verification on physical device (Task 4)
- Task 4 checkpoint returned to orchestrator — plan resumes after user approves on device
- Phase 05 (drag-and-drop): TileCard is now clickable with established modifier chain; GridScreen has FocusRequester in scope

---

*Phase: 04-letter-entry*
*Completed: 2026-06-07*

## Bug Fixes (human checkpoint)

Three issues discovered during device testing — fixed in continuation:

| Bug | Root Cause | Fix |
|-----|-----------|-----|
| First letter always 'A' | Sentinel "a" is a letter; Gboard spurious "aa" callback dispatched 'A' | Changed sentinel to "0" (non-letter) |
| Backspace clears tile but cursor stays | `handleBackspace` letter!=null branch omitted `cursorIndex` decrement | Both clear and retreat in all branches |
| Keyboard doesn't reappear on tile tap | `requestFocus()` is no-op when already focused; `show()` was missing | Added `keyboardController?.show()` in `onTileTap` |

Regression tests added: `TileGridInputTest.kt` (4 tests), `GridViewModelTest.kt` (+3 tests).

Fix commits:
- `f8f25d3` fix(04-03): backspace retreats cursor when clearing a filled tile
- `bfc877e` fix(04-03): change sentinel to non-letter to prevent spurious A dispatch
- `424ffe8` fix(04-03): show soft keyboard explicitly on tile tap

## Self-Check: PASSED

Files verified:
- `app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt` — FOUND
- `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` — FOUND
- `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` — FOUND

Commits verified:
- `914f142` — FOUND (feat(04-03): add isActive highlight and onClick to TileCard)
- `41de6d8` — FOUND (feat(04-03): create TileGridInput hidden BasicTextField composable)
- `bf6cf2a` — FOUND (feat(04-03): wire TileGridInput, cursor highlight, and tap-to-cursor into GridScreen)

## Bug Fixes (second human checkpoint)

| Bug | Root Cause | Fix |
|-----|-----------|-----|
| Backspace fires only once | `inputBuffer` as `String` resets cursor to position 0; subsequent presses have nothing before cursor | Switched to `TextFieldValue` with explicit `TextRange(SENTINEL.length)` — cursor always at end |
| Outside tap doesn't dismiss keyboard | Root `Box` had no click handler; background taps went unhandled | Added `pointerInput(detectTapGestures)` on root Box calling `keyboardController?.hide()` + `focusManager.clearFocus()` (used `pointerInput` over `clickable` to avoid `MergeDescendants` semantics side-effect that broke existing tile-tag tests) |

Regression tests added: `TileGridInputTest.kt` (+1 test: consecutive backspace events both dispatch), `GridScreenTest.kt` (+1 test: backgroundTapDoesNotTriggerTileTapCallback).

Fix commits:
- `480f9e4` fix(04-03): use TextFieldValue to pin sentinel cursor at end — fixes repeated backspace
- `a4bc6de` fix(04-03): tap outside tiles dismisses keyboard and clears focus
