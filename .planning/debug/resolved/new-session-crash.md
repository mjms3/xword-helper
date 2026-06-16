---
status: resolved
trigger: "App crashes every time the user starts a new anagram solving session (entering word lengths like '7,3' and pressing submit)."
created: 2026-06-16T00:00:00Z
updated: 2026-06-16T00:01:00Z
---

## Current Focus

hypothesis: findMutatedFixedTile false-fires on handleSetWordLengths because new session tiles reuse the same sequential integer IDs (0, 1, 2…) as the previous session, and the function only checks whether the OLD tile was fixed — not whether the NEW tile is also fixed.
test: Trace handleSetWordLengths: new tiles always have isFixed=false. findMutatedFixedTile checks `previous.isFixed && newById[previous.id]?.letter != previous.letter`. When an old tile had id=N, letter='A', isFixed=true and the new tile has id=N, letter=null, isFixed=false, the condition fires because 'A' != null — despite the new tile being completely unfixed/replaced.
expecting: Fix = add `newById[previous.id]?.isFixed == true` to the conjunction so only tiles still fixed in the new state are checked.
next_action: Apply fix to findMutatedFixedTile, add regression test, run tests.

## Symptoms

expected: Word-length submission clears the grid and creates a fresh tile layout ready for letter entry
actual: App crashes immediately when the user submits new word lengths
errors: No crash log — deduced from code. IllegalStateException from assertFixedLettersUnchanged check(violator == null).
reproduction: 1) Enter any word lengths, 2) fix one or more tiles (double-tap → green), 3) submit new word lengths → crash. May also crash without fixing tiles if letter slots overlap by ID.
started: Today, after three quick tasks: quick-260615-cyg (guard handleTypeLetter/handleBackspace against isFixed), quick-260615-d5z (added assertFixedLettersUnchanged + findMutatedFixedTile), quick-260615-jqq (SENTINEL change in TileGridInput.kt)

## Eliminated

- hypothesis: crash caused by quick-260615-jqq SENTINEL change in TileGridInput.kt
  evidence: SENTINEL change is UI/input filtering only; handleSetWordLengths path does not touch SENTINEL logic
  timestamp: 2026-06-16T00:00:00Z

- hypothesis: crash caused by quick-260615-cyg guard changes
  evidence: Those guards make handleTypeLetter/handleBackspace return early on isFixed — they cannot cause assertFixedLettersUnchanged to fire
  timestamp: 2026-06-16T00:00:00Z

## Evidence

- timestamp: 2026-06-16T00:00:00Z
  checked: Tile.kt
  found: Tile.id is a plain Int with no auto-increment; assigned at construction site
  implication: IDs are determined by the caller, not a global counter

- timestamp: 2026-06-16T00:00:00Z
  checked: handleSetWordLengths in GridViewModel.kt lines 160-212
  found: New tiles are built as `Tile(id = rangeStart + slotIndex, letter = initialLetters.getOrNull(...), isFixed = false)`. For a 3-tile session the IDs are always 0, 1, 2. For a 7,3 session they are always 0..9. IDs restart from 0 every new session.
  implication: Two consecutive sessions of the same or overlapping lengths produce tiles with the same IDs. ID collision is guaranteed for any repeated or compatible length input.

- timestamp: 2026-06-16T00:00:00Z
  checked: findMutatedFixedTile lines 24-33
  found: Condition is `previous.isFixed && newById[previous.id]?.let { it.letter != previous.letter } == true`. This ONLY checks that the OLD tile was fixed. It does NOT require the NEW tile to also be fixed. So when old tile (id=0, letter='A', isFixed=true) is compared with new tile (id=0, letter=null, isFixed=false), the condition evaluates to true → returns the violator → assertFixedLettersUnchanged throws.
  implication: The assertion fires on every new-session submission after any tile has been fixed. This is the confirmed root cause.

- timestamp: 2026-06-16T00:00:00Z
  checked: handleIntent lines 94-106
  found: assertFixedLettersUnchanged is called for ALL non-SwitchSession/DeleteSession intents, including SetWordLengths. previousTiles is captured before reduce(), newState.tiles is the freshly built tile list.
  implication: The assertion always runs on SetWordLengths, using old tiles as "old" and brand-new tiles as "new".

- timestamp: 2026-06-16T00:00:00Z
  checked: FixedTileInvariantTest.kt — existing test fixedTileAbsentInNewListReturnsNull
  found: Test covers the case where old fixed tile ID (0) is absent from new list (only id=2 present) → returns null. BUT it does NOT cover the case where the new list contains the same ID but with isFixed=false — the new-session scenario.
  implication: A regression test for the exact crash scenario is missing.

## Resolution

root_cause: findMutatedFixedTile only checks `previous.isFixed` but not `newTile.isFixed`. When handleSetWordLengths replaces the entire tile list with fresh unfixed tiles that happen to share the same sequential IDs, the function incorrectly treats the transition from (id=N, letter='A', isFixed=true) → (id=N, letter=null, isFixed=false) as a fixed-tile mutation. The invariant is meant to catch tiles that REMAIN fixed but have their letter changed — not tiles that were unfixed by a session reset.
fix: Change findMutatedFixedTile to also require that the matching new tile is still fixed: add `&& newById[previous.id]?.isFixed == true` (or equivalently check `newTile.isFixed` inside the let block). Add regression test newSessionAfterFixedTilesDoesNotTriggerInvariant.
verification: ./gradlew testDebugUnitTest passes (BUILD SUCCESSFUL, 32 tasks). New tests newSessionReplacesFixedTileWithUnfixedSameIdReturnsNull and newSessionAfterFixedTilesDoesNotCrash both green. All pre-existing tests unchanged.
files_changed: [app/src/main/kotlin/com/example/xwordhelper/viewmodel/GridViewModel.kt, app/src/test/kotlin/com/example/xwordhelper/viewmodel/FixedTileInvariantTest.kt]
