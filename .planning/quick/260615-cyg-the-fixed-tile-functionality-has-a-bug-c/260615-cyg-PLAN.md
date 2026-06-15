---
phase: quick-260615-cyg
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt
  - app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt
autonomous: true
requirements: [FIXBUG-FIXED-TILES]
must_haves:
  truths:
    - "Typing a letter into a slot that holds a fixed tile does not overwrite the fixed tile's letter"
    - "Backspacing onto a fixed tile does not clear the fixed tile's letter"
    - "Backspace still retreats the cursor past a fixed tile so earlier tiles remain reachable"
    - "Typing into and backspacing on non-fixed tiles continues to work exactly as before"
  artifacts:
    - path: "app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt"
      provides: "handleTypeLetter and handleBackspace guard against fixed tiles"
      contains: "isFixed"
  key_links:
    - from: "handleTypeLetter"
      to: "Tile.isFixed"
      via: "guard clause skipping overwrite of fixed tile"
      pattern: "isFixed"
    - from: "handleBackspace"
      to: "Tile.isFixed"
      via: "guard preserving letter when current tile is fixed"
      pattern: "isFixed"
---

<objective>
Fix the fixed-tile protection bug: fixed tiles can currently be overwritten by typing and cleared by backspace.

A tile that has been fixed (via long-press / `ToggleFixed`) is meant to be locked. The swap (`handleSwapTiles`) and toggle (`handleToggleFixed`) reducers already guard against fixed tiles, but `handleTypeLetter` and `handleBackspace` do not. As a result, typing a letter over a fixed slot overwrites it, and backspacing onto a fixed slot clears it.

Purpose: Restore the core "fix in place" guarantee — fixed letters must not move, be overwritten, or be deleted without first being unfixed.
Output: Two guarded reducers in `GridViewModel.kt`, plus regression tests in `GridViewModelTest.kt`.
</objective>

<execution_context>
@$HOME/.claude/get-shit-done/workflows/execute-plan.md
@$HOME/.claude/get-shit-done/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md

@app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt
@app/src/main/kotlin/com/example/xwordhelper/model/Tile.kt
@app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt

<interfaces>
Tile (app/src/main/kotlin/com/example/xwordhelper/model/Tile.kt):
```kotlin
@Serializable
data class Tile(val id: Int, val letter: Char?, val isFixed: Boolean)
```

Current buggy reducers in GridViewModel.kt:
```kotlin
private fun handleTypeLetter(state: GridUiState, index: Int, char: Char): GridUiState {
    if (index !in state.tiles.indices) return state
    val updatedTiles = state.tiles.toMutableList()
        .also { it[index] = it[index].copy(letter = char) }.toList()
    return state.copy(tiles = updatedTiles)
}

private fun handleBackspace(state: GridUiState): GridUiState {
    val cursor = state.cursorIndex
    val currentTile = state.tiles.getOrNull(cursor) ?: return state
    val newCursor = maxOf(0, cursor - 1)
    val updatedTiles = state.tiles.toMutableList()
        .also { it[cursor] = currentTile.copy(letter = null) }.toList()
    return state.copy(tiles = updatedTiles, cursorIndex = newCursor)
}
```

Reference: handleSwapTiles already blocks when `state.tiles[index].isFixed` is true,
and handleToggleFixed uses `getOrNull` + early return. Follow the same guard style.

detekt ReturnCount limit is 2 (see STATE.md decisions) — keep early returns minimal.
Cursor advance on type-forward happens in TileGridInput.handleBufferChange (onTypeChar then
onMoveCursor), so handleTypeLetter only needs to protect the letter, not the cursor.
</interfaces>
</context>

<tasks>

<task type="auto" tdd="true">
  <name>Task 1: RED — add failing fixed-tile protection tests</name>
  <files>app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt</files>
  <behavior>
    Add four regression tests (mirroring existing test style, @Suppress("MagicNumber") already at class level):

    - typeLetterDoesNotOverwriteFixedTile:
      SetWordLengths(listOf(2)); TypeLetter(0,'A'); ToggleFixed(0); TypeLetter(0,'B').
      Assert tiles[0].letter == 'A' and tiles[0].isFixed == true.

    - typeLetterStillWritesUnfixedTile (guard does not break normal path):
      SetWordLengths(listOf(2)); TypeLetter(0,'A'); ToggleFixed(0); TypeLetter(1,'B').
      Assert tiles[1].letter == 'B'.

    - backspaceDoesNotClearFixedTileButRetreatsCursor:
      SetWordLengths(listOf(3)); TypeLetter(1,'A'); ToggleFixed(1); MoveCursor(1); Backspace.
      Assert tiles[1].letter == 'A' (preserved), tiles[1].isFixed == true,
      and cursorIndex == 0 (cursor still retreats past the fixed tile).

    - backspaceStillClearsUnfixedTile (guard does not break normal path):
      SetWordLengths(listOf(2)); TypeLetter(1,'A'); MoveCursor(1); Backspace.
      Assert tiles[1].letter == null and cursorIndex == 0.
  </behavior>
  <action>
    Append the four tests above to GridViewModelTest.kt following the existing
    `runTest { viewModel.handleIntent(...) }` pattern. Use viewModel.uiState.value to read state.
    Do not modify production code in this task — these tests MUST fail RED for the two
    overwrite/clear cases (the two "still works" tests will pass against current code, which is fine).
  </action>
  <verify>
    <automated>./gradlew :app:testDebugUnitTest --tests "com.example.xwordhelper.viewmodel.GridViewModelTest.typeLetterDoesNotOverwriteFixedTile" --tests "com.example.xwordhelper.viewmodel.GridViewModelTest.backspaceDoesNotClearFixedTileButRetreatsCursor"</automated>
  </verify>
  <done>Two new tests fail RED with assertion errors (fixed letter overwritten / cleared); the build compiles.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: GREEN — guard handleTypeLetter and handleBackspace against fixed tiles</name>
  <files>app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt</files>
  <behavior>
    handleTypeLetter: when the target tile is fixed, return state unchanged (do not overwrite letter).
    handleBackspace: when the tile at the cursor is fixed, preserve its letter but still retreat
    the cursor (return state.copy(cursorIndex = maxOf(0, cursor - 1)) with tiles unchanged).
  </behavior>
  <action>
    Update handleTypeLetter: change the guard to also bail when the target is fixed.
    Keep ReturnCount within detekt's limit of 2 by combining conditions, e.g.:
      `val target = state.tiles.getOrNull(index) ?: return state`
      `if (target.isFixed) return state`
    then copy(letter = char) as before. (Two returns total — within limit.)

    Update handleBackspace: after fetching `currentTile = state.tiles.getOrNull(cursor) ?: return state`,
    if `currentTile.isFixed`, return `state.copy(cursorIndex = maxOf(0, cursor - 1))` (tiles unchanged).
    Otherwise clear the letter and retreat the cursor exactly as before. Keep returns within the
    detekt limit (use a single `if (currentTile.isFixed) ... else ...` expression for the tiles/return
    rather than multiple early returns if needed).

    Follow naming-over-comments: no explanatory comments; the isFixed guard is self-documenting.
  </action>
  <verify>
    <automated>./gradlew :app:testDebugUnitTest --tests "com.example.xwordhelper.viewmodel.GridViewModelTest"</automated>
  </verify>
  <done>All GridViewModelTest tests pass GREEN, including the four new ones and all pre-existing type/backspace/swap/toggle tests.</done>
</task>

<task type="auto">
  <name>Task 3: Verify lint and full unit-test suite stay green</name>
  <files>app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt</files>
  <action>
    Run detekt/ktlint plus the full debug unit-test suite to confirm the guard additions
    do not violate ReturnCount or formatting rules and do not regress any other reducer.
    If detekt ReturnCount flags either handler, refactor the guard into a single combined
    boolean or a when/if-expression body (matching the handleSwapTiles `swapBlocked` pattern)
    rather than adding extra early returns.
  </action>
  <verify>
    <automated>./gradlew :app:testDebugUnitTest :app:ktlintCheck :app:detekt</automated>
  </verify>
  <done>Full unit-test suite passes; ktlintCheck and detekt report no new violations.</done>
</task>

</tasks>

<verification>
- Typing over a fixed tile leaves its letter and isFixed flag intact.
- Backspacing onto a fixed tile preserves the letter while still retreating the cursor.
- Non-fixed typing and backspace behavior is unchanged (regression tests pass).
- handleSwapTiles / handleToggleFixed behavior unchanged.
- detekt ReturnCount and ktlint pass.
</verification>

<success_criteria>
- `./gradlew :app:testDebugUnitTest :app:ktlintCheck :app:detekt` all pass.
- Four new regression tests present and green in GridViewModelTest.kt.
- `handleTypeLetter` and `handleBackspace` both reference `isFixed` as a guard.
</success_criteria>

<output>
After completion, create `.planning/quick/260615-cyg-the-fixed-tile-functionality-has-a-bug-c/260615-cyg-SUMMARY.md`
</output>
