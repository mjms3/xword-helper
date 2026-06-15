---
phase: quick-260615-jqq
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt
  - app/src/test/kotlin/com/example/xwordhelper/ui/TileGridInputTest.kt
autonomous: true
requirements: [INPUT-HOLD-BKSP]
must_haves:
  truths:
    - "Holding backspace on the soft keyboard repeatedly clears tiles backwards until release"
    - "Repeated backspaces skip over fixed tiles without deleting or overwriting them"
    - "A single backspace tap behaves exactly as before (one tile cleared, cursor retreats one)"
    - "Repeat stops naturally at index 0 when all non-fixed tiles are cleared"
  artifacts:
    - path: "app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt"
      provides: "onPreviewKeyEvent backspace-repeat handling on the hidden BasicTextField + pure shouldDispatchBackspace helper"
      contains: "fun shouldDispatchBackspace"
    - path: "app/src/test/kotlin/com/example/xwordhelper/ui/TileGridInputTest.kt"
      provides: "Unit tests for shouldDispatchBackspace covering key-down, repeat, key-up, and non-backspace keys"
  key_links:
    - from: "TileGridInput.kt onPreviewKeyEvent"
      to: "onBackspace() -> GridIntent.Backspace"
      via: "shouldDispatchBackspace(key, type) guard"
      pattern: "shouldDispatchBackspace"
    - from: "GridIntent.Backspace"
      to: "GridViewModel.handleBackspace (existing fixed-tile skip)"
      via: "each repeat dispatches one Backspace intent"
      pattern: "onBackspace\\(\\)"
---

<objective>
Make press-and-hold on the soft-keyboard backspace key repeatedly delete tiles backwards, skipping fixed tiles, until the key is released or all non-fixed tiles are cleared. Single-tap backspace is unchanged.

Purpose: Crossword solvers frequently clear a whole word to retry an arrangement. Tapping backspace once per tile is slow; hold-to-repeat matches standard text-field muscle memory.

Output: A repeat-aware key-event handler in the UI layer (`TileGridInput`) that dispatches one `GridIntent.Backspace` per backspace key-down event (initial + Android auto-repeats), reusing the existing ViewModel fixed-tile-skip logic. No new ViewModel state.
</objective>

<execution_context>
@$HOME/.claude/get-shit-done/workflows/execute-plan.md
@$HOME/.claude/get-shit-done/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@./CLAUDE.md

# Files this plan touches
@app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt
@app/src/test/kotlin/com/example/xwordhelper/ui/TileGridInputTest.kt

# Read-only context — DO NOT modify. The fixed-tile-skip behaviour already lives here.
@app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt

<interfaces>
<!-- Key contracts the executor needs — no codebase exploration required. -->

GridIntent.Backspace is a `data object` dispatched today via the `onBackspace: () -> Unit` callback
passed into TileGridInput. GridScreen wires it as:
    onBackspace = { viewModel.handleIntent(GridIntent.Backspace) }

GridViewModel.handleBackspace (existing, DO NOT CHANGE) already implements fixed-tile skipping:
    - If tile at cursor is fixed: cursor retreats by one, NO letter cleared.
    - If tile at cursor is unfixed: clear its letter, cursor retreats by one.
    - At cursor 0: clears tile 0 (if unfixed), cursor stays at 0.
  => Dispatching N consecutive Backspace intents naturally walks backwards over fixed tiles
     without deleting them, and stops mutating once cursor reaches 0. The UI layer only needs
     to fire the right NUMBER of Backspace intents while the key is held.

Existing single-tap path (KEEP WORKING): the hidden BasicTextField uses a SENTINEL "0" buffer;
handleBufferChange() fires onBackspace() when the buffer shrinks. This path must remain intact
as the single-tap mechanism. The new repeat handler is ADDITIVE via onPreviewKeyEvent.

Compose key-event APIs to use:
    import androidx.compose.ui.input.key.Key
    import androidx.compose.ui.input.key.KeyEvent
    import androidx.compose.ui.input.key.KeyEventType
    import androidx.compose.ui.input.key.key
    import androidx.compose.ui.input.key.type
    import androidx.compose.ui.input.key.onPreviewKeyEvent
  - Android delivers a fresh KeyEventType.KeyDown for the initial press AND for each
    OS-driven auto-repeat while the key is held; KeyEventType.KeyUp fires on release.
  - Backspace key is `Key.Backspace`.
</interfaces>
</context>

<tasks>

<task type="auto" tdd="true">
  <name>Task 1: TDD the pure backspace-key decision helper</name>
  <files>
    app/src/test/kotlin/com/example/xwordhelper/ui/TileGridInputTest.kt,
    app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt
  </files>
  <behavior>
    Add an internal pure function in TileGridInput.kt:
        internal fun shouldDispatchBackspace(key: Key, type: KeyEventType): Boolean
    It returns true ONLY when key == Key.Backspace AND type == KeyEventType.KeyDown.
    Rationale: Android emits one KeyDown for the initial press and one KeyDown per auto-repeat
    while held, so dispatching on every KeyDown gives the desired repeat-delete-while-held loop
    with zero extra state. KeyUp and non-backspace keys must NOT dispatch.

    RED — add these tests to TileGridInputTest.kt (fail first, helper does not yet exist):
    - Test 1 `backspaceKeyDownDispatches`: shouldDispatchBackspace(Key.Backspace, KeyEventType.KeyDown) == true
    - Test 2 `backspaceKeyUpDoesNotDispatch`: shouldDispatchBackspace(Key.Backspace, KeyEventType.KeyUp) == false
    - Test 3 `nonBackspaceKeyDownDoesNotDispatch`: shouldDispatchBackspace(Key.A, KeyEventType.KeyDown) == false
    - Test 4 `repeatedKeyDownsEachDispatch`: calling it twice with (Key.Backspace, KeyDown) returns true both
      times (documents that each OS auto-repeat KeyDown is treated as a delete — drives the hold loop)
  </behavior>
  <action>
    1. RED: Add the four tests above to TileGridInputTest.kt. Import androidx.compose.ui.input.key.Key
       and androidx.compose.ui.input.key.KeyEventType. Run tests, confirm they fail to compile / fail RED
       because shouldDispatchBackspace does not exist yet.
    2. GREEN: Add to TileGridInput.kt:
         internal fun shouldDispatchBackspace(key: Key, type: KeyEventType): Boolean =
             key == Key.Backspace && type == KeyEventType.KeyDown
       Add the needed key imports. Keep it a single-expression body (no early returns) to stay within
       detekt ReturnCount. Run tests, confirm all four pass GREEN.
    Do NOT touch GridViewModel.kt — fixed-tile skipping already lives there and is exercised by
    GridViewModelTest (backspaceDoesNotClearFixedTileButRetreatsCursor).
  </action>
  <verify>
    <automated>cd /home/maxs/git-repos/xword-helper && ./gradlew testDebugUnitTest --tests "com.example.xwordhelper.ui.TileGridInputTest" -q</automated>
  </verify>
  <done>shouldDispatchBackspace exists; all four new tests pass; existing TileGridInputTest tests still pass.</done>
</task>

<task type="auto">
  <name>Task 2: Wire onPreviewKeyEvent into the hidden BasicTextField for hold-to-repeat</name>
  <files>app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt</files>
  <action>
    Attach an onPreviewKeyEvent modifier to the existing hidden BasicTextField in TileGridInput so
    held-backspace key events drive repeated deletes through the SAME onBackspace callback already
    in scope.

    1. Add `.onPreviewKeyEvent { event -> ... }` to the BasicTextField's Modifier chain (alongside the
       existing .size(0.dp).focusRequester(focusRequester)). Implement the lambda as:
         if (shouldDispatchBackspace(event.key, event.type)) { onBackspace(); true } else { false }
       Returning true consumes the backspace key event so the IME does not ALSO mutate the sentinel
       buffer and double-fire via handleBufferChange (preventing double-delete per physical press).
       Returning false for all other keys lets normal letter typing flow through handleBufferChange
       unchanged.
    2. Add imports: androidx.compose.ui.input.key.key, androidx.compose.ui.input.key.onPreviewKeyEvent,
       androidx.compose.ui.input.key.type (Key/KeyEventType already imported from Task 1).
    3. Keep the existing onValueChange/handleBufferChange sentinel logic INTACT. If, on a given device,
       backspace is delivered only through the IME buffer path (not as a key event), the sentinel path
       still provides single-tap deletion — so single-tap is never broken regardless of which path fires.
       The onPreviewKeyEvent consume only happens when shouldDispatchBackspace is true.
    4. Per CLAUDE.md naming-over-comments: name the lambda parameter `keyEvent` (not `event`) and rely on
       shouldDispatchBackspace's name to convey intent; do not add explanatory comments.

    Note: there is no host-side Robolectric harness for raw hardware KeyEvent injection in this project,
    so the wiring itself is verified by the human-verify checkpoint on device; the dispatch DECISION is
    fully unit-covered by Task 1.
  </action>
  <verify>
    <automated>cd /home/maxs/git-repos/xword-helper && ./gradlew testDebugUnitTest --tests "com.example.xwordhelper.ui.*" -q && ./gradlew detekt ktlintCheck -q</automated>
  </verify>
  <done>BasicTextField has onPreviewKeyEvent delegating to shouldDispatchBackspace + onBackspace; all ui unit tests pass; detekt and ktlint clean; single-tap sentinel path untouched.</done>
</task>

<task type="checkpoint:human-verify" gate="blocking">
  <what-built>
    Hold-backspace repeat-delete in TileGridInput: while the soft-keyboard backspace key is held,
    one GridIntent.Backspace is dispatched per OS key-down (initial + auto-repeats), reusing the
    existing fixed-tile-skip logic in GridViewModel. Single-tap backspace unchanged.
  </what-built>
  <how-to-verify>
    Install on a device/emulator: `./gradlew installDebug`
    1. Enter word lengths (e.g. "7,3") and type several letters, e.g. fill the first word.
    2. Double-tap one of the filled tiles to FIX it (it turns green).
    3. Place the cursor at the end and PRESS AND HOLD the soft-keyboard backspace.
       Expect: tiles clear one-by-one backwards automatically while held; the FIXED green tile is
       skipped (NOT cleared) as the cursor walks past it; clearing stops when the key is released
       or the start of the grid is reached.
    4. Now do a SINGLE quick tap of backspace on a filled unfixed tile.
       Expect: exactly one tile clears and the cursor retreats one slot — identical to old behaviour.
  </how-to-verify>
  <resume-signal>Type "approved" or describe what misbehaved (e.g. fixed tile got cleared, double-delete per tap, single-tap broken).</resume-signal>
</task>

</tasks>

<verification>
- `./gradlew testDebugUnitTest` passes, including all TileGridInputTest and GridViewModelTest cases.
- `./gradlew detekt ktlintCheck` clean.
- No changes to GridViewModel.kt, GridIntent.kt, or GridScreen.kt (fixed-skip + wiring already correct).
- Human-verify confirms hold-to-repeat skips fixed tiles and single-tap is unchanged on device.
</verification>

<success_criteria>
- Holding backspace clears non-fixed tiles repeatedly until release or grid start.
- Fixed tiles are skipped (cursor passes over them, letter preserved) — invariant guard never trips.
- Single-tap backspace deletes exactly one tile and retreats the cursor by one.
- Repeat behaviour is driven entirely from the UI layer (onPreviewKeyEvent), no new ViewModel state.
</success_criteria>

<output>
After completion, create `.planning/quick/260615-jqq-hold-backspace-to-delete-multiple-tiles-/260615-jqq-SUMMARY.md`
</output>
