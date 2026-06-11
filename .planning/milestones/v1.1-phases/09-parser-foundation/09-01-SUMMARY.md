---
phase: 09-parser-foundation
plan: 01
subsystem: parsing
tags: [kotlin, regex, unit-testing, tdd, parser]

requires: []
provides:
  - "ParseSmartInput.kt — pure Kotlin parser for simplified smart input grammar"
  - "ParseSmartInputTest.kt — 27-test TDD suite covering all valid forms and invalid inputs"
  - "REQUIREMENTS.md — INPUT-02/03/05/06 marked out of scope per simplified grammar decision"
affects: [phase-10, phase-11, phase-12]

tech-stack:
  added: []
  patterns:
    - "Anchored regex with named capture groups for input tokenization"
    - "parseSmartInput() pure internal function pattern (mirrors ParseWordLengths.kt)"
    - "Flat List<Char> for pre-fill letters; Phase 10 distributes across wordLengths at wire-up"

key-files:
  created:
    - app/src/main/kotlin/com/example/xwordhelper/ui/ParseSmartInput.kt
    - app/src/test/kotlin/com/example/xwordhelper/ui/ParseSmartInputTest.kt
  modified:
    - .planning/REQUIREMENTS.md

key-decisions:
  - "ParsedInput uses flat List<Char> (not List<List<Char?>>) — no underscore support means no nulls needed"
  - "Single anchored SMART_INPUT_REGEX covers all three valid forms; anything else returns null (strict D-04)"
  - "Space-strip before regex match — 'dec anter' → 'decanter', one word (not two)"
  - "Pre-existing GridScreen LongMethod detekt violation unrelated to Phase 9; not introduced here"

patterns-established:
  - "parseSmartInput() pattern: strip spaces, matchEntire anchored regex, return null on mismatch"
  - "ParsedInput.letters is pre-fill order only; Phase 10 wire-up distributes left-to-right across wordLengths"

requirements-completed: []

duration: ~15min (execution + ktlint fix)
completed: 2026-06-11
---

# Phase 9: Parser Foundation Summary

**Pure Kotlin `parseSmartInput()` with anchored regex, 27-test TDD suite, and REQUIREMENTS.md cleanup for simplified 3-form grammar**

## Performance

- **Duration:** ~15 min
- **Started:** 2026-06-11
- **Completed:** 2026-06-11
- **Tasks:** 3
- **Files modified:** 3

## Accomplishments
- REQUIREMENTS.md updated — INPUT-02, 03, 05, 06 marked out of scope (comma-separated groups, space-separated groups, numeric prefix, underscore placeholder all removed)
- 27-test suite written RED against TODO stub, covering all three valid forms and invalid inputs
- Full implementation written GREEN: space-strip, anchored `SMART_INPUT_REGEX`, pure-letters and letters-with-numeric helpers
- All 10 existing `ParseWordLengthsTest` regression cases still pass

## Task Commits

1. **Task 1: Mark removed formats out of scope in REQUIREMENTS.md** - `3e3ee83` (chore)
2. **Task 2 (RED): Write failing test suite** - `7e7ed4a` (test)
3. **Task 3 (GREEN): Implement parseSmartInput** - `5d192c7` (impl)

## Files Created/Modified
- `app/src/main/kotlin/com/example/xwordhelper/ui/ParseSmartInput.kt` — ParsedInput data class + parseSmartInput() + two private helpers
- `app/src/test/kotlin/com/example/xwordhelper/ui/ParseSmartInputTest.kt` — 27 tests across pure numeric, pure letters, letters+suffix, invalid inputs, edge cases
- `.planning/REQUIREMENTS.md` — INPUT-02/03/05/06 marked out of scope

## Decisions Made
- Used flat `List<Char>` for `ParsedInput.letters` (D-07 discretion) — no nulls needed without underscore support; Phase 10 distributes left-to-right at wire-up time
- Single anchored `SMART_INPUT_REGEX = Regex("""^([A-Za-z]*)(\d+(?:,\d+)*)?$""")` handles all three valid forms; strict null return for anything else

## Deviations from Plan

### Auto-fixed Issues

**1. ktlint function-signature violation in parseLettersWithNumeric**
- **Found during:** Task 3 lint check
- **Issue:** Single-line function signature with two parameters exceeded ktlint line length — 4 violations (function-signature ×3, multiline-expression-wrapping ×1)
- **Fix:** Expanded parameters to multi-line format; moved chain expression start to new line
- **Verification:** `./gradlew :app:ktlintCheck` exits 0
- **Committed in:** `5d192c7` (included in Task 3 commit)

---

**Total deviations:** 1 auto-fixed (ktlint formatting)
**Impact on plan:** Zero scope change — formatting only.

## Issues Encountered
- Agent API socket error after 13 min — implementation was written but uncommitted. Orchestrator recovered by committing directly, fixing ktlint issues, and continuing.
- Pre-existing `GridScreen.kt` LongMethod detekt violation (87/60) causes `./gradlew detekt` to fail. Not introduced by Phase 9. New `ParseSmartInput.kt` is clean.

## Next Phase Readiness
- `parseSmartInput(input: String): ParsedInput?` is ready for Phase 10 wiring into `WordLengthInput.kt` `onSubmit` lambda
- `ParsedInput(wordLengths: List<Int>, letters: List<Char>)` — Phase 10 distributes letters left-to-right across words and emits `GridIntent.SetWordLengths` + new `GridIntent.PrefillTiles`
- Cursor position after pre-fill: `min(letters.size, totalTileCount - 1)` per D-08

---
*Phase: 09-parser-foundation*
*Completed: 2026-06-11*
