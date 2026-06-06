---
phase: quick
plan: 260606-egy
type: execute
wave: 1
depends_on: []
files_modified:
  - app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt
autonomous: true
requirements: []

must_haves:
  truths:
    - "Tiles for a 10-letter word fit horizontally without overflow"
    - "Tiles for a 4-letter word are not oversized (max 56dp)"
    - "Tile size calculation subtracts total gap width before dividing"
  artifacts:
    - path: "app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt"
      provides: "Corrected TILE_MIN_SIZE=24dp, TILE_MAX_SIZE=56dp, gap-aware rawTileSize"
  key_links:
    - from: "TileGrid composable"
      to: "TileCard(size:)"
      via: "tileSizeDp computed from gap-subtracted maxWidth"
      pattern: "maxWidth - TILE_HORIZONTAL_GAP \\* \\(longestWord - 1\\)"
---

<objective>
Fix three tile-sizing bugs in GridScreen.kt's TileGrid composable:
1. Max cap too high (72dp → 56dp) — 4-tile rows look oversized
2. Min floor too high (48dp → 24dp) — 10-tile rows overflow because tiles are forced to 48dp
3. rawTileSize doesn't subtract gap widths — tiles are always slightly too wide

Purpose: Tiles must fit on-screen for all valid word lengths (1–15 letters) on a standard phone.
Output: GridScreen.kt with corrected constants and gap-aware size formula; all existing tests remain green.
</objective>

<execution_context>
@$HOME/.claude/get-shit-done/workflows/execute-plan.md
</execution_context>

<context>
@app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt
@app/src/main/kotlin/com/example/xwordhelper/ui/TileCard.kt
@app/src/androidTest/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt
</context>

<tasks>

<task type="auto">
  <name>Task 1: Fix tile-size constants and gap-aware formula in TileGrid</name>
  <files>app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt</files>
  <action>
In GridScreen.kt, make three targeted edits to the file-level private constants and TileGrid composable body. Do NOT touch any other composable or import.

1. Change TILE_MIN_SIZE from 48.dp to 24.dp
2. Change TILE_MAX_SIZE from 72.dp to 56.dp  
   (Rename the constant to TILE_MAX_HEIGHT to match the description in STATE.md blocker note — but if renaming would cause confusion, keeping TILE_MAX_SIZE is also acceptable; consistency with existing name is fine.)
3. Replace the rawTileSize calculation inside TileGrid:

   Before:
   ```kotlin
   val rawTileSize = maxWidth / longestWord
   ```

   After:
   ```kotlin
   val rawTileSize = (maxWidth - TILE_HORIZONTAL_GAP * (longestWord - 1)) / longestWord
   ```

   This subtracts the total gap width (gap * number_of_gaps) from the available width before dividing, so the sum of tile widths plus gaps never exceeds maxWidth.

The `tileSizeDp = rawTileSize.coerceIn(TILE_MIN_SIZE, TILE_MAX_SIZE)` line does not change.
TileCard's `size: Dp` parameter does not change.
The @file:Suppress("MagicNumber") annotation stays; no new magic numbers are introduced (all values use named constants).
  </action>
  <verify>
    <automated>cd /home/maxs/git-repos/xword-helper && ./gradlew ktlintCheck detekt compileDebugKotlin --quiet 2>&1 | tail -20</automated>
  </verify>
  <done>
- TILE_MIN_SIZE is 24.dp, TILE_MAX_SIZE is 56.dp (or TILE_MAX_HEIGHT if renamed consistently)
- rawTileSize subtracts TILE_HORIZONTAL_GAP * (longestWord - 1) before dividing by longestWord
- ktlintCheck, detekt, and compileDebugKotlin all pass with no errors
  </done>
</task>

</tasks>

<verification>
After the task completes, confirm:
- `grep "TILE_MIN_SIZE = 24" app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` finds a match
- `grep "56.dp" app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` finds a match
- `grep "TILE_HORIZONTAL_GAP \* (longestWord - 1)" app/src/main/kotlin/com/example/xwordhelper/ui/GridScreen.kt` finds a match
- `./gradlew ktlintCheck detekt compileDebugKotlin` exits 0
</verification>

<success_criteria>
GridScreen.kt compiles cleanly. For a 10-letter word on a 360dp screen: rawTileSize = (360dp - 4dp×9) / 10 = (360-36)/10 = 32.4dp, which is above the 24dp floor, so 10 tiles × 32.4dp + 9 × 4dp gaps = 360dp exactly — no overflow. For a 4-letter word: rawTileSize ≈ (360-12)/4 = 87dp, capped to 56dp — no oversizing.
</success_criteria>

<output>
No SUMMARY file needed for quick tasks. Return ## PLANNING COMPLETE to the orchestrator.
</output>
