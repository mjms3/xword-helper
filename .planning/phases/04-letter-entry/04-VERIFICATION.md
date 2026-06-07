---
phase: 04-letter-entry
verified: 2026-06-07T20:00:00Z
status: passed
score: 2/2 must-haves verified
re_verification: false
human_verification:
  - test: "Keyboard auto-dismisses after last slot filled"
    expected: "Virtual keyboard disappears without the user tapping Done"
    why_human: "LocalSoftwareKeyboardController.hide() has no reliable assertion in createComposeRule(); confirmed on physical device by user"
    result: CONFIRMED
---

# Phase 4: Letter Entry Verification Report

**Phase Goal:** Users can fill tile slots by typing, with the cursor and keyboard behaving naturally
**Verified:** 2026-06-07
**Status:** passed
**Re-verification:** No — initial verification

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | Typing a sequence of letters fills tile slots left-to-right with each character appearing in its slot and the focus advancing automatically | VERIFIED | `handleBufferChange` dispatches `onTypeChar(cursorIndex, ch)` then `onMoveCursor(cursorIndex+1)`; `GridViewModel.handleTypeLetter` writes char to tile; 17 `GridViewModelTest` tests pass including `moveCursorSetsCursorIndex`, `backspaceClearsLetterAtCursorAndRetreatsCursor`, `multipleBackspaceRetreatCursorSequentially`; `TileGridInputTest` covers dispatch logic with 5 passing tests |
| 2   | After the last tile slot is filled, the virtual keyboard dismisses without the user tapping a done button | VERIFIED | `handleBufferChange` calls `context.keyboardController?.hide()` when `nextIndex > context.tiles.lastIndex`; human device test confirmed — user typed 4 letters into a 4-slot grid and keyboard dismissed automatically |

**Score:** 2/2 truths verified

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt` | Hidden BasicTextField capturing keyboard input; dispatches TypeLetter, MoveCursor, Backspace; hides keyboard after last slot | VERIFIED | 107 lines; sentinel buffer "0" pattern; `handleBufferChange` pure function extracted for testability; all three dispatch paths substantive and correct |
| `app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt` | Tile renders letter; highlights active tile with primary-colour border; fires onClick | VERIFIED | 84 lines; `isActive` toggles `CURSOR_BORDER_WIDTH` (3dp) and primary border color; zero-size sibling `Box(testTag("active_tile"))` correctly exposed; `Text(tile.letter?.toString() ?: "")` renders real data |
| `app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` | Wires TileGridInput + FocusRequester + tap-to-cursor + keyboard dismiss on background tap | VERIFIED | `LaunchedEffect` auto-focuses on grid load; `onTileTap` calls `MoveCursor` + `requestFocus()` + `keyboardController?.show()`; `pointerInput(detectTapGestures)` on root Box calls `keyboardController?.hide()` + `focusManager.clearFocus()` |
| `app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt` | `handleMoveCursor` and `handleBackspace` reducers; `cursorIndex` in state | VERIFIED | Both reducers implemented at lines 107-127; `handleBackspace` clears current tile AND retreats cursor in all branches; boundary clamp with `maxOf(0, cursor-1)` |
| `app/src/main/kotlin/com/example/xwordhelper/intent/GridIntent.kt` | `MoveCursor` and `Backspace` intents | VERIFIED | `MoveCursor(index: Int)` data class and `Backspace` data object present |
| `app/src/main/kotlin/com/example/xwordhelper/model/GridUiState.kt` | `cursorIndex: Int` field | VERIFIED | Field present with default `0`; resets to `0` on `SetWordLengths` (verified by `setWordLengthsResetsCursorIndexToZero` test) |
| `app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt` | ViewModel unit tests for cursor and backspace | VERIFIED | 17 tests total; includes `moveCursorSetsCursorIndex`, `backspaceClearsLetterAtCursorAndRetreatsCursor`, `backspaceOnEmptyTileRetreatsCursorAndLeavesAdjacentTileUntouched`, `backspaceAtIndexZeroWithEmptyTileIsNoOp`, `backspaceClearsCurrentTileAndRetreatsCursor`, `backspaceAtIndexZeroClearsTileAndStaysAtZero`, `multipleBackspaceRetreatCursorSequentially`, `setWordLengthsResetsCursorIndexToZero` — all pass |
| `app/src/test/kotlin/com/example/xwordhelper/ui/TileGridInputTest.kt` | Unit tests for handleBufferChange dispatch logic | VERIFIED | 5 tests: spurious sentinel non-dispatch, real letter uppercase, non-letter ignored, backspace dispatch, consecutive backspace both dispatch — all pass |
| `app/src/test/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt` | Compose UI tests for tile rendering, active tile tag, tile tap | VERIFIED | 9 tests; `activeTileCarriesActiveTileTag`, `tappingTileInvokesOnTileTapWithFlatIndex`, `backgroundTapDoesNotTriggerTileTapCallback` all pass |

### Key Link Verification

| From | To | Via | Status | Details |
| ---- | -- | --- | ------ | ------- |
| `GridScreen` | `TileGridInput` | `tileInput` slot lambda | WIRED | `TileGridInput(tiles, cursorIndex, focusRequester, onTypeChar, onMoveCursor, onBackspace)` called at GridScreen.kt:73 |
| `TileGridInput` | `GridViewModel` | `onTypeChar → GridIntent.TypeLetter` | WIRED | Lambda at GridScreen.kt:77 dispatches `TypeLetter(i, c)` |
| `TileGridInput` | `GridViewModel` | `onMoveCursor → GridIntent.MoveCursor` | WIRED | Lambda at GridScreen.kt:78 dispatches `MoveCursor(i)` |
| `TileGridInput` | `GridViewModel` | `onBackspace → GridIntent.Backspace` | WIRED | Lambda at GridScreen.kt:79 dispatches `Backspace` |
| `TileGridInput` | keyboard controller | `keyboardController?.hide()` on last slot | WIRED | TileGridInput.kt:94 — `LocalSoftwareKeyboardController.current` stored at line 48, called when `nextIndex > tiles.lastIndex` |
| `GridScreen` | keyboard controller | `keyboardController?.show()` on tile tap | WIRED | GridScreen.kt:70 — `onTileTap` block calls show() |
| `GridScreen` | keyboard controller | `keyboardController?.hide()` on background tap | WIRED | GridScreen.kt:109 — root Box `pointerInput(detectTapGestures)` calls hide() + clearFocus() |
| `TileCard` | `GridScreen` | `isActive = flatIndex == cursorIndex` | WIRED | GridScreen.kt:148 passes derived bool; border width and colour driven by `isActive` flag |
| `GridViewModel.cursorIndex` | `TileGridInput` | `uiState.cursorIndex` prop | WIRED | GridScreen.kt:66 passes `uiState.cursorIndex` to `GridScreenContent`; line 75 passes to `TileGridInput` |

### Data-Flow Trace (Level 4)

| Artifact | Data Variable | Source | Produces Real Data | Status |
| -------- | ------------- | ------ | ------------------ | ------ |
| `TileCard` | `tile.letter` | `GridUiState.tiles[flatIndex]` from `GridViewModel` | Yes — `handleTypeLetter` writes typed char to tile copy; `handleBackspace` clears to null | FLOWING |
| `TileCard` | `isActive` | `flatIndex == cursorIndex`, `cursorIndex` from `GridUiState` | Yes — `handleMoveCursor` and `handleBackspace` update `cursorIndex`; `handleSetWordLengths` resets to 0 | FLOWING |
| `TileGridInput` | `cursorIndex` prop | `uiState.cursorIndex` from StateFlow | Yes — same ViewModel state observable | FLOWING |

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| `handleBackspace` clears tile and retreats cursor | Covered by `backspaceClearsCurrentTileAndRetreatsCursor` JUnit test | PASS | PASS |
| Consecutive backspace events both fire | Covered by `consecutive backspace events both dispatch` JUnit test | PASS | PASS |
| Spurious sentinel duplication does not dispatch a letter | Covered by `spuriousSentinelDuplicationDoesNotDispatchLetter` JUnit test | PASS | PASS |
| Active tile tag visible in compose tree | Covered by `activeTileCarriesActiveTileTag` Robolectric compose test | PASS | PASS |
| Full test suite (`./gradlew :app:testDebugUnitTest --rerun-tasks`) | BUILD SUCCESSFUL, 47 tests, 0 failures, 0 errors | PASS | PASS |

### Requirements Coverage

| Requirement | Source Plan | Description | Status | Evidence |
| ----------- | ----------- | ----------- | ------ | -------- |
| ENTRY-01 | 04-01-PLAN, 04-02-PLAN | User can type a string of letters that fills tile slots left-to-right with cursor auto-advancing | SATISFIED | `handleTypeLetter` + `handleMoveCursor` in ViewModel; `handleBufferChange` auto-advances cursor; 8 cursor/backspace ViewModel tests pass; human confirmed letters fill correctly and backspace clears and retreats |
| ENTRY-02 | 04-03-PLAN | Virtual keyboard auto-dismisses after the last tile slot is filled | SATISFIED | `keyboardController?.hide()` called when `nextIndex > tiles.lastIndex` in `handleBufferChange`; human device test confirmed; REQUIREMENTS.md status row still shows "Pending" — this is a stale tracker artifact, not a code gap |

**Note on REQUIREMENTS.md:** The checklist line `- [ ] **ENTRY-02**` and the status table entry `ENTRY-02 | Phase 4 | Pending` have not been updated to reflect completion. The implementation is present and verified. The tracker document needs a housekeeping update but does not represent a gap in goal achievement.

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
| ---- | ---- | ------- | -------- | ------ |
| `TileCard.kt` | 57 | Comment explaining zero-size sibling Box workaround | Info | Justifiable — documents non-obvious layout constraint caused by Compose semantic node limitation; qualifies as external framework constraint under project conventions |

No placeholder returns, empty handlers, stub implementations, or TODO/FIXME markers found in any phase file.

### Human Verification Required

All human verification has been completed by the user on a physical device.

**Confirmed behaviors:**
1. Letters fill tiles correctly — each typed letter appears in its slot (not always 'A')
2. Backspace clears the current tile and retreats the cursor, repeatedly
3. Tapping a tile re-shows the keyboard
4. Tapping outside tiles dismisses the keyboard

### Gaps Summary

No gaps. All automated checks pass and human device testing is confirmed. The only observation is the stale REQUIREMENTS.md status for ENTRY-02 — this is a documentation artifact, not a code deficiency, and does not affect goal achievement.

---

_Verified: 2026-06-07T20:00:00Z_
_Verifier: Claude (gsd-verifier)_
