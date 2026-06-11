# Phase 9: Parser Foundation - Context

**Gathered:** 2026-06-10
**Status:** Ready for planning

<domain>
## Phase Boundary

Deliver a pure-Kotlin `parseSmartInput` function that handles one simplified input grammar:
`[letters][numbers]` (both optional; spaces stripped before parsing).

This is strictly additive — `ParseWordLengths.kt` and its 9 tests are untouched.

</domain>

<decisions>
## Implementation Decisions

### Supported Input Grammar

User-requested simplification — the supported format is ONLY:

```
<letters><number-spec>    (both optional; all spaces stripped first)

  "decanters"     → 9-letter word, tiles pre-filled with D,E,C,A,N,T,E,R,S
  "decanters4,3"  → words sized 4,3; letters fill left-to-right (D,E,C,A | N,T,E); surplus discarded
  "4,3"           → existing numeric-only behavior; empty tiles
  "abc"           → 3-letter word, tiles pre-filled with A,B,C
```

- **D-01:** Spaces stripped from input before any parsing: `input.replace(" ", "")` or equivalent
- **D-02:** Regex must be anchored: `/^[A-Za-z]*(\d+(?:,\d+)*)?$/` (after space-strip). Anything not matching → `null`
- **D-03:** Letters are uppercased (matching existing `TileGridInput.uppercaseChar()` pattern)
- **D-04:** Invalid inputs return `null` (strict, no lenient partial parsing). "abc,def" returns null. "4abc" returns null.

### Explicitly Removed Formats

These formats were originally scoped but the user has removed them:

- ~~Comma-separated letter groups (`dec,anter` → two words)~~ — REMOVED
- ~~Space-separated letter groups (`dec anter` → two words)~~ — REMOVED (spaces now stripped; "dec anter" → "decanter", one word)
- ~~Numeric prefix + letters (`4,3decanters`)~~ — REMOVED
- ~~Underscore blank placeholder (`C_TS` → slot 2 empty)~~ — REMOVED

### Surplus / Deficit Handling

- **D-05:** Surplus letters (more letters than grid capacity): silently discarded
- **D-06:** Deficit (fewer letters than grid): trailing tile slots are empty (`null`)

### Return Type

- **D-07 (Claude's Discretion):** `ParsedInput` can use a flat `List<Char>` for `letters` (since no nulls are needed without `_` support). The Phase 10 implementor distributes letters across `wordLengths` at wire-up time. Alternatively, pre-distribute into `List<List<Char?>>` — either is acceptable; choose the simpler approach for the simplified grammar.

### Cursor Position (Phase 10 concern — captured here)

- **D-08:** After pre-fill, cursor lands on the first empty tile (i.e., `cursorIndex = min(letters.size, totalTileCount - 1)`).

### Requirements Update Required

The following requirements in REQUIREMENTS.md are superseded by this simplification and must be updated when the plan is written:
- INPUT-02 (comma-separated letter groups) → remove or mark as out of scope
- INPUT-03 (space-separated letter groups) → remove (spaces are stripped; no multi-word letter groups)
- INPUT-05 (numeric prefix + letters) → remove
- INPUT-06 (`_` blank placeholder) → remove

INPUT-01, INPUT-04, INPUT-07, INPUT-08, INPUT-09, INPUT-10 remain valid.

### Claude's Discretion

- `ParsedInput` field name and exact type (`letters: List<Char>` vs `initialLetters: List<List<Char?>>`) — choose what's cleanest for Phase 10 wiring
- detekt compliance strategy (when expressions, ReturnCount max 2)
- Test helper functions and naming conventions (follow `@file:Suppress("MagicNumber")` pattern from `ParseWordLengthsTest.kt`)

</decisions>

<canonical_refs>
## Canonical References

**Downstream agents MUST read these before planning or implementing.**

### Existing Parser Pattern
- `app/src/main/kotlin/com/example/xwordhelper/ui/ParseWordLengths.kt` — package, `internal` visibility, pure function pattern to follow
- `app/src/test/kotlin/com/example/xwordhelper/ui/ParseWordLengthsTest.kt` — test structure, `@file:Suppress("MagicNumber")`, test naming, all 10 cases that must remain green

### Letter Casing Precedent
- `app/src/main/kotlin/com/example/xwordhelper/ui/TileGridInput.kt` — line 89: `.uppercaseChar()` — existing convention for uppercasing letters before tile storage

### Detekt Config
- `config/detekt/detekt.yml` — ReturnCount default (max 2); MagicNumber rule; LongParameterList exemptions

### Project Conventions
- `CLAUDE.md` — TDD (red-green-refactor), naming over comments, no implementation before failing tests

</canonical_refs>

<code_context>
## Existing Code Insights

### Reusable Assets
- `ParseWordLengths.kt` (5 lines) — minimal, clean pattern; new function should mirror this style
- `Tile.kt` — `letter: Char?` field; parser output maps directly to this
- `TileGridInput.kt` — `.uppercaseChar()` at line 89 — confirms uppercase convention

### Established Patterns
- Pure functions in `ui/` package with `internal` visibility
- `@file:Suppress("MagicNumber")` in test files (not production)
- No early returns — use `when` expressions + guard returns to stay within detekt ReturnCount limit

### Integration Points
- Phase 10 wires `parseSmartInput()` into `WordLengthInput.kt` `onSubmit` lambda
- `GridIntent.SetWordLengths` + new `GridIntent.PrefillTiles` (added in Phase 10) consume `ParsedInput`

</code_context>

<specifics>
## Specific Ideas

- The input "dec anter" with space-stripping becomes "decanter" — an 8-letter single word. This is the CORRECT behavior after the simplification decision.
- The regex after space-strip: `/^([A-Za-z]*)(\d+(?:,\d+)*)?$/` — letters group empty string for pure-numeric, numbers group absent for pure-letter.

</specifics>

<deferred>
## Deferred Ideas

None — discussion stayed within phase scope.

</deferred>

---

*Phase: 09-parser-foundation*
*Context gathered: 2026-06-10*
