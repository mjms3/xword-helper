# Feature Landscape: Android Crossword Anagram Scratch Pad

**Domain:** Mobile letter-tile rearrangement tool for crossword solvers
**Researched:** 2026-05-20 (v1.0), 2026-06-10 (v1.1 addendum)
**Confidence:** MEDIUM — ecosystem well-surveyed; this specific niche (spatial scratchpad, no dictionary) has few direct comparators, so extrapolated from adjacent apps (anagram solvers, Scrabble helpers, word puzzle games)

---

## Table Stakes

Features users expect from any letter-manipulation tool. Absence makes the app feel broken or unfinished.

| Feature | Why Expected | Complexity | Notes |
|---------|--------------|------------|-------|
| Multi-word length input (e.g. "7,3") | Core premise of the app; users arrive with a crossword slot already in mind | Simple | Comma-separated integer input; validate no empty segments |
| Tile grid rendered per specified word lengths | Spatial layout is the whole value proposition — blank grid without this is useless | Simple | Separate visual word groups with a gap; tile count = sum of all lengths |
| Type-to-fill letter entry left-to-right | Fastest input path; users will not tap 10 tiles individually | Simple | Focus advances automatically after each letter; backspace retreats |
| Free drag-and-drop between any tile slot | Core mechanic; users need to try permutations fluidly | Moderate | Swap semantics (not push-shift); visual snap-to-slot when released |
| Fix / unfix a tile (long-press or double-tap) | Distinguishes known crossing letters from unknowns — the key insight of the app | Simple | Fixed tiles use a distinct visual state (light green per PROJECT.md); they do not participate in moves |
| Clear all / reset grid | Users iterate rapidly; dead-end arrangements need fast disposal | Simple | One-tap clear of all unfixed letters; optionally a second tap clears fixed tiles too |
| Works entirely offline | Crossword solvers are often on planes, in cafes with spotty connectivity; trust that data doesn't leave the device | Simple (by design) | No network calls, no permissions requests |
| Keyboard dismissal after letter entry | The virtual keyboard covers tiles; users need it out of the way to drag | Simple | Auto-dismiss after last tile filled; allow manual dismiss; do not re-open on tile tap |
| No crash on rotation / orientation change | Android lifecycle destroys/recreates Activity; losing a painstakingly arranged grid is a showstopper | Moderate | Retain tile state across configuration changes via ViewModel / rememberSaveable |
| Visible tile count vs. available letters | Users lose track of whether they have entered all their letters | Simple | Count indicator or disabled-state on empty slots makes gaps obvious |

---

## Differentiators

Features that separate good apps from great ones. Not expected in v1, but meaningfully increase retention and word-of-mouth.

| Feature | Value Proposition | Complexity | Notes |
|---------|-------------------|------------|-------|
| Haptic feedback on tile pick-up and snap | "Physical" tactile quality that distinguishes a polished app from a web wrapper; makes dragging feel like handling real tiles | Simple | Use `HapticFeedbackConstants.VIRTUAL_KEY` on grab, `CLOCK_TICK` on snap; follow Android haptics-principles "less is more" guideline |
| Per-word visual grouping with gap/divider | Multi-word answers (e.g. "7,3") require the solver to see word boundaries clearly; no visual gap forces mental arithmetic | Simple | Consistent 8–12dp gap between word groups; subtle background tint difference optional |
| Tile letter size auto-scales to grid width | Longer words (e.g. 11 letters) must still be legible on small phones; fixed font size breaks on 8+ tiles | Moderate | Compute tile width from screen width ÷ max word length, then scale text to ~60% of tile width |
| Undo last move | Mis-drops happen constantly during drag exploration; undo eliminates frustration without requiring a full reset | Moderate | Single-level undo is sufficient; store previous tile-position snapshot before each drag |
| Swap-on-drop semantics (not shift) | Shift-on-drop (Kanban-style) destroys spatial context; crossword solvers think in fixed positions | Simple | When tile A is dropped on occupied slot B, swap A and B positions — do not push B sideways |
| System dark mode support (follow theme) | Crossword solving happens in low-light environments (evening, bed); dark mode reduces eye strain and battery drain on OLED | Simple | Use `Theme.Material3.DayNight`; no in-app toggle needed — follow system setting automatically |
| Minimum 48dp touch targets on all tiles | Tiles for long words on small phones can fall below accessible size; small targets cause mis-drops and frustration even for non-disabled users | Moderate | Enforce minimum tile hit area of 48×48dp per Material Design 3 accessibility spec; visual tile may be smaller |
| Portrait-and-landscape layout both usable | Some users prefer landscape for long word sequences; the grid should reflow gracefully rather than becoming unusable | Moderate | Test both orientations; landscape can render tiles larger when screen is wider |

---

## Anti-Features

Things to deliberately NOT build, especially in v1. Each has a cost (complexity, scope creep, maintenance, user trust) that exceeds its value for this tool's purpose.

| Anti-Feature | Why Avoid | What to Do Instead |
|--------------|-----------|-------------------|
| Dictionary lookup / word validation | Explicitly out of scope per PROJECT.md; adds network dependency, dictionary licensing, or large bundled asset; fundamentally changes the tool from "spatial scratchpad" to "solver" | Trust the user — they are a crossword solver who already knows what word they're looking for |
| Ads (any format) | Crossword solvers are a focused, deliberate use case; interstitials mid-session destroy flow; banner ads reduce usable screen space for the grid; user reviews of competing apps cite ads as top complaint | Ship as free, no-ads; monetise later via Play Store one-time purchase if ever |
| Account / sign-in | Adds friction to the first-launch experience; creates GDPR surface area; provides no value when there is nothing to sync | No account, no sign-in, no onboarding gate |
| Session save / restore | Out of scope per PROJECT.md; a scratch pad is ephemeral by design; persisting state adds complexity without proportional benefit for the use case | If users want persistence, they can leave the app in the background |
| Push notifications | No recurring content, no social features; notifications have zero legitimate use in this app | Do not request notification permission |
| Analytics / crash reporting SDKs with phone-home | Many analytics SDKs collect device identifiers; adds a permission or privacy policy requirement; users of niche tools are unusually sensitive to data collection | Use Android Vitals in Play Console (opt-in, no SDK required) for crash data |
| Onboarding tutorial / walkthrough | The UI is three interactions: type, drag, long-press. A tutorial adds latency before first value and condescends to the target user. | Make the UI self-evident; empty state should show placeholder tiles with a one-line hint label |
| Word suggestion / autocomplete | Would require dictionary data and fundamentally pivots the product away from spatial tool; risks solving the wrong problem for the user | Stay true to the spatial-only vision |
| Multiple simultaneous puzzle sessions / tabs | Adds navigation chrome and state management complexity; the use case is always one puzzle at a time | Single-session model; new word lengths replaces current grid |
| Social sharing of arrangements | Adds image generation, share-sheet complexity, and permissions; not part of the crossword-solving workflow | Out of scope for v1 |

---

## Feature Dependencies

```
Multi-word length input
  └─ Tile grid rendered per lengths
        ├─ Type-to-fill letter entry
        │     └─ Keyboard dismissal after fill
        ├─ Free drag-and-drop
        │     ├─ Swap-on-drop semantics
        │     ├─ Haptic on pick-up / snap
        │     └─ Undo last move
        ├─ Fix / unfix tile
        │     └─ Clear all (respects fixed state)
        └─ Tile font auto-scale
              └─ 48dp minimum touch target
```

---

## MVP Recommendation

**Build for v1 (all table stakes + two high-value differentiators):**

1. Multi-word length input with validation
2. Tile grid with per-word visual grouping and gap
3. Type-to-fill with auto-advance and keyboard auto-dismiss
4. Free drag-and-drop with swap semantics
5. Fix / unfix via long-press
6. Clear all (single tap for unfixed, second confirmation for fixed)
7. State retention across orientation change
8. Haptic feedback on pick-up and snap (simple, high perceived quality)
9. System dark mode (trivial with Material3 DayNight)

**Defer from v1:**

- Undo — useful but adds state management; cut if schedule is tight
- Tile font auto-scale — implement reactively once tested on real devices with long words
- Landscape optimisation — functional in landscape is acceptable; optimised layout is a follow-up

---

## Sources (v1.0)

- [Android Authority: Anagram Solver Apps](https://www.androidauthority.com/anagram-solvers-1040279/)
- [Cashify: 12 Best Crossword Solver Apps](https://www.cashify.in/top-dozen-crossword-solver-apps-and-websites)
- [Android Developers: Haptics Design Principles](https://developer.android.com/develop/ui/views/haptics/haptics-principles)
- [Material Design 3: Accessibility — Touch Target Size](https://m3.material.io/foundations/designing/structure)
- [Android Accessibility Help: Touch Target Size](https://support.google.com/accessibility/android/answer/7101858)
- [Smart Interface Design Patterns: Drag and Drop UX](https://smart-interface-design-patterns.com/articles/drag-and-drop-ux/)
- [LogRocket: Designing Drag and Drop UIs](https://blog.logrocket.com/ux-design/drag-and-drop-ui-examples/)
- [Android Developers: Implement Dark Theme](https://developer.android.com/develop/ui/views/theming/darktheme)
- [Crossword & Anagram Solver — Google Play](https://play.google.com/store/apps/details?id=twa.poocoo.uk&hl=en_US)
- [Anagram Solver — Google Play](https://play.google.com/store/apps/details?id=com.pigdogbay.anagramsolver&hl=en_US)

---
---

# Feature Research: v1.1 — Smart Input & Word Wrap

**Domain:** Mobile letter-tile rearrangement tool for crossword solvers
**Researched:** 2026-06-10
**Confidence:** MEDIUM-HIGH for UX patterns (verified against Material 3 docs and Compose APIs); MEDIUM for edge case handling (extrapolated from adjacent tools since this exact format-parsing niche has no direct public comparators)

---

## Smart Input Parsing

### Table Stakes

| Behavior | Why Required | Notes |
|----------|--------------|-------|
| Pure letters accepted ("decanters") | Fastest possible path for a user who just typed letters into the box — zero format overhead | Treat as a single word; tile count = letter count |
| Comma-separated groups accepted ("dec,anter") | Standard delimiter; same token user already uses for numeric-only input ("7,3") — zero new mental model | Word lengths = lengths of each group; tiles pre-filled left-to-right |
| Space-separated groups accepted ("dec anter") | Natural word separator; users type this reflexively, especially those copying from a crossword grid | Treat identically to comma separation; strip leading/trailing whitespace from each group |
| Numeric-only input still works ("4,3") | Existing behaviour that must not regress | Empty tiles, no pre-fill |
| Letters placed into tiles left-to-right, word by word | Users expect input characters to appear in order in the grid; any other placement is surprising | Fill word 1 entirely before starting word 2; surplus letters spill into the next word |
| Input field accepts letters, digits, commas, and spaces only | Keyboard shows alphanumeric; filter anything else silently | Use `KeyboardType.Ascii`; drop non-matching characters before parse |
| Existing session auto-saved before new input is confirmed | Consistent with v1.0 behaviour; prevents silent data loss | No change to session lifecycle — new grid = new session |

### Differentiators

| Behavior | Value | Notes |
|----------|-------|-------|
| Numeric prefix/suffix forms ("decanters4,3" or "4,3decanters") | Power-user path: user copies a scrambled answer + word-shape from a printed crossword in one paste action | Parse by splitting on the first or last contiguous digit-run; assign letters to grid sized by the numeric part |
| Real-time parse preview in the input field | Shows user what grid shape they will get before they confirm — catches typos silently | A small annotation below the field ("→ 3 + 5 tiles, 8 letters pre-filled") reduces surprise |
| Clipboard paste handling | Users may paste a string from a crossword app screenshot or share sheet | Same parse logic; paste triggers the same code path as typed input |

### Edge Cases

These are the situations most likely to produce bugs or confusion. Every case must have a defined resolution; "crash or undefined behaviour" is not acceptable.

**Letter count vs. word-length mismatch**

| Scenario | Example Input | Defined Behaviour |
|----------|---------------|-------------------|
| Letters count equals word-length sum | "decanter" + "8" or "dec,anter" | Perfect: fill all tiles |
| Fewer letters than tiles | "dec,anter" (8 letters) against "4,5" shape | Fill from the left; remaining tiles stay empty. Do not shift or pad. |
| More letters than tiles | "decanters" (9 letters) against "4,3" (7 slots) | Fill 7 tiles; silently discard the 2 surplus letters. Do NOT error — a user copying a slightly wrong string should still get a useful grid. |
| No letters, only numbers | "4,3" | Existing behaviour: empty grid |
| No numbers, only letters | "decanters" | Single word sized to letter count (9 tiles) |
| Mixed: letters + numbers but letter count equals number-sum | "4,3decanters" | Use numeric shape (4,3); pre-fill from letters |
| Mixed: letters + numbers but letter count differs from number-sum | "5,3decanters" (8 slots, 9 letters) | Use numeric shape; fill slots left-to-right; surplus letters discarded silently |
| Single letter | "a" | Single 1-tile word with "A" pre-filled |
| Input is all whitespace or empty | "" | Do nothing; no new session, no grid change |
| Repeated delimiters ("dec,,anter") | Double comma | Treat empty token between delimiters as zero-length word; either collapse it (skip) or error inline. Recommended: collapse — user intent is clear |
| Leading/trailing delimiter (",dec,anter,") | Comma at start or end | Strip; do not create zero-length phantom words |
| Numeric zero or negative in numeric-only form ("0,3" or "-1,3") | Edge of numeric input | Reject inline with an error indicator; do not create zero- or negative-tile words |
| Very long single word (15+ letters) | "pneumonoultramicroscopic" | Word wrap handles display; parser just produces 24 tiles. See Word Wrap section. |
| Unicode / accented letters | "décanteur" | Out of scope for v1.1 (crossword tiles are always A–Z); strip or reject non-ASCII alpha silently; document this |
| Digits-only group in comma-separated letters ("d3c,ant3r") | Mixed letter+digit within a group | Ambiguous. Recommended: if the entire input matches the "letters + numeric suffix/prefix" pattern, parse accordingly; otherwise treat the group as a letter-group and discard digits within it. Do not crash. |

**Format ambiguity**

| Scenario | Example | Recommended Resolution |
|----------|---------|----------------------|
| Input is "3" (single digit) | "3" | Numeric-only: 3 empty tiles. Not a letter group. |
| Input is "a3" | "a3" | Ambiguous: could be "letter A + word-length 3" or "letter group 'a3' with digit stripped". Recommended: treat as letter group "A" sized to length 3 (numeric suffix form) — one word, 3 tiles, first pre-filled with A. |
| Input is "33" | "33" | Numeric-only: 33 empty tiles. Not letters. |
| All-caps vs all-lowercase | "DECANTERS" vs "decanters" | Normalise to uppercase on parse; tiles always display uppercase |

### Anti-features

| Anti-feature | Why Avoid |
|--------------|-----------|
| Inline error messages that block submission | Users exploring formats should not hit a wall; silent fallback is better than a blocking error for most cases. Reserve inline errors only for structurally invalid input that would create zero tiles (e.g. "0,3"). |
| Strict format enforcement requiring exact syntax | This is a scratchpad for crossword solvers under time pressure, not a form with a contract. Be liberal in what you accept. |
| Multi-step input wizard ("step 1: choose format") | Adds clicks for no benefit; the parser handles all formats from a single field |
| Remembering the last-used format as a "mode" | Format-switching modes add cognitive load; the input field should always be stateless from the user's perspective |
| Attempting to auto-correct likely typos ("did you mean 4,3?") | With no dictionary, the app cannot know user intent; silent fallback to a plausible grid is better than a guess-and-ask loop |

---

## Tile Pre-fill

### Table Stakes

| Behavior | Why Required | Notes |
|----------|--------------|-------|
| Letters fill left-to-right across word 1, then word 2, etc. | Only natural reading order; any other order would surprise users | Word boundary does not interrupt flow: if word 1 has 3 tiles and 5 letters provided, overflow into word 2 |
| Letter case normalised to uppercase | Crossword tiles are always uppercase; mixing case in tiles would look broken | Normalise at parse time |
| Pre-filled tiles are unfixed by default | User may want to rearrange after import; pre-fixing all tiles would block drag immediately | Tiles start in the same state as manually typed tiles |
| Pre-fill does not activate the software keyboard | Tile grid appears immediately ready for drag interaction; keyboard re-appearing would push the grid off screen | Parse-and-fill is a committed action, not a typing session |

### Edge Cases

| Scenario | Behaviour |
|----------|-----------|
| User pre-fills then types into a tile | Typing overwrites the pre-filled letter; auto-advance still applies |
| User pre-fills and a tile is fixed from a previous session (restored state) | Fixed tiles must be respected; skip fixed slots when filling? Or replace? Recommendation: treat pre-fill as starting a new session — all tiles begin unfixed |

---

## Word Wrap

### Table Stakes

| Behavior | Why Required | Notes |
|----------|--------------|-------|
| Single logical word that exceeds screen width renders as multiple visual rows | Without this, a 15-tile word on a compact phone (360dp width) is either clipped or requires horizontal scrolling — both are broken UX | Wrap is a display-only concern; logically it is still one word |
| Continuation row is visually connected to its parent row | User must understand that row 2 of a wrapped word is the same word, not a second word | Use a distinct visual cue: slightly indented continuation row, or a small "↩" continuation indicator at the left edge |
| Tile indices within a wrapped word remain correct | Drag-and-drop must still swap tiles by their logical index; visual row placement is cosmetic | The data model stores a flat array of tiles per word; wrap is a rendering decision only |
| Word boundary gaps still appear between wrapped words | A wrapped 12-tile word followed by a 5-tile word must still show a gap between them | Gap is placed at word boundaries, not at wrap points |
| Drag-and-drop works correctly across wrapped rows | A tile in row 1 of a wrapped word should be droppable to a slot in row 2 of the same word | Compose hit-testing works per composable bounds; wrapping does not require special drag logic if the layout is correct |

### Edge Cases

| Scenario | Behaviour |
|----------|-----------|
| Word length is exactly 1 tile wider than screen | Single tile overflows to row 2; remainder of row 1 is empty space. This looks awkward — consider padding to balance (e.g., rows of equal width with equal tile count). Recommended: compute `tilesPerRow = floor(screenWidth / tileWidth)` and wrap consistently at that count. |
| Tile size after auto-scaling is still too large | If a single tile wider than screen (pathological), fall back to minimum tile size (the existing auto-scale lower bound) and allow horizontal scroll for that word only |
| Screen rotation changes wrap point | On rotation, screen width changes; wrapped word may now fit on one row, or a previously non-wrapped word may need wrapping. Recompose recalculates automatically if wrap logic is driven by `BoxWithConstraints` or equivalent. |
| Very long word across many rows (15+ tiles) | Works fine as long as the layout scrolls vertically; the grid area should be in a `Column` inside a `ScrollableColumn` or `LazyColumn`. If the grid already uses a scrollable parent, no extra work needed. |
| Multi-word input where both words wrap | Each word wraps independently; gaps remain at word boundaries, not at wrap points within a word |
| Zero-tile word (defensive) | Should not occur if the parser rejects zero-length tokens; but if it reaches layout, render nothing for that word — do not crash |

### Anti-features

| Anti-feature | Why Avoid |
|--------------|-----------|
| Horizontal scroll as the solution for long words | Forces the user to scroll to see tiles they need to drag — this breaks the spatial overview that is the app's core value |
| Making the wrap point a user-configurable setting | The correct wrap point is always "fill the screen width with the largest tiles that satisfy the 48dp minimum" — there is no useful user choice here |
| Using FlowRow naively without maxItemsInEachRow control | FlowRow wraps by available space, which is correct for chip UIs but wrong here — tiles within one word must all have identical fixed size; use `maxItemsInEachRow = tilesPerRow` to enforce consistent grid columns |
| Different tile sizes on different rows of the same word | Creates an uneven grid that makes the arrangement harder to read; all tiles in a word must be the same size regardless of which row they are on |
| Visually separating wrapped rows from their word with extra padding | If the gap between rows of the same word looks like the gap between words, the user cannot tell word boundaries — continuation rows must be visually tighter than inter-word gaps |

---

## Input Tooltip

### Table Stakes

| Behavior | Why Required | Notes |
|----------|--------------|-------|
| Tap on ⓘ icon opens a popover showing supported input formats | The format-parsing behaviour is non-obvious on first use; a discoverable help trigger beats an onboarding screen | Use Material 3 `RichTooltip` via `TooltipBox`; triggered on tap (not long-press, which is not discoverable for an info icon) |
| Popover lists each format with a concrete example | Abstract descriptions fail; "pure letters: 'decanters'" is useful, "enter a string of letters" is not | Show 4–5 examples, one per format |
| Popover dismisses on tap outside | Standard Android popover behaviour; users expect this | `TooltipBox` handles this automatically |
| ⓘ icon is positioned adjacent to the input field | Proximity signals relevance; an icon in a toolbar or floating elsewhere creates a search task | Place inline as a trailing icon in the input row, or immediately to the right of the input field |
| Tooltip does not obstruct the input field or tile grid | If the popover covers what the user is trying to interact with, it creates friction | Position above the input field; `RichTooltipPositionProvider` places the anchor by default above the composable |

### Anti-features

| Anti-feature | Why Avoid |
|--------------|-----------|
| Using PlainTooltip instead of RichTooltip for multi-line format documentation | PlainTooltip has a 200dp max width and is designed for single-line icon descriptions — it cannot hold a multi-format example list without truncation or overflow | Use RichTooltip (320dp max width, scrollable content area) |
| Long-press as the only trigger | Long-press on a small icon is not discoverable; users will not find help they need under time pressure. Use tap as primary trigger with `tooltipState.show()` called programmatically. |
| Tooltip that auto-dismisses after 1 second | The format list has 4–5 entries; users need time to read. Use `isPersistent = true` on `rememberTooltipState` so the tooltip stays until explicitly dismissed. |
| Full-screen dialog or bottom sheet for tooltip | Overkill for a static help text; a popover anchored to the icon is less disruptive | Modal dialogs block background interaction; use non-modal tooltip |
| Repeating the placeholder text verbatim in the tooltip | The placeholder already shows a short format hint; the tooltip should add, not repeat | Tooltip content = full example list; placeholder = shortest possible cue (e.g., "7,3 or 'letters'") |
| Displaying the tooltip automatically on first launch | Treats all users as novices; the input field's placeholder provides enough guidance; proactive tooltips obscure UI and reduce trust | Only show on explicit tap |

---

## Dependencies on Existing Features

| New Feature | Depends On | Risk |
|-------------|------------|------|
| Smart input parsing | Input field (GRID-01 ✓) | Low — existing field; parsing is new logic in ViewModel |
| Tile pre-fill | Type-to-fill entry (ENTRY-01 ✓) + tile data model | Low — same tile state model; pre-fill is an alternate write path |
| Word wrap | Tile grid layout (GRID-02 ✓) + tile font auto-scale (APPEAR-02 ✓) | Medium — requires layout refactor from fixed Row to FlowRow or custom wrap logic; must not break existing drag hit-testing |
| Input tooltip | Input field composable (GRID-01 ✓) | Low — additive composable wrapper around existing field |

---

## Complexity Summary

| Feature | Estimated Complexity | Key Risk |
|---------|---------------------|----------|
| Smart input parsing (all format variants) | Medium — regex or multi-pass parser; many edge cases | Letter count vs. grid size mismatch handling; ambiguous input forms |
| Tile pre-fill | Low — variant of existing type-to-fill write path | Pre-filled tile fix state; interaction with restored sessions |
| Word wrap display | Medium — layout change with downstream effects on drag | Drag hit-testing across wrapped rows; consistent tile sizing per row |
| Input tooltip | Low — single new composable around existing field | Using RichTooltip correctly (persistent, tap-triggered, non-blocking placement) |

---

## Sources (v1.1)

- [Android Developers: Tooltip (Compose Material 3)](https://developer.android.com/develop/ui/compose/components/tooltip)
- [Android Developers: Flow Layouts in Compose (FlowRow)](https://developer.android.com/develop/ui/compose/layouts/flow)
- [Android Developers: Window Size Classes](https://developer.android.com/develop/ui/views/layout/use-window-size-classes)
- [Material Design 3: Tooltips](https://m3.material.io/components/tooltips)
- [ProAndroidDev: Tooltips in Compose Material 3](https://proandroiddev.com/tooltips-in-compose-material-3-14b49cbaf4dd)
- [Smashing Magazine: Designing Better Tooltips for Mobile](https://www.smashingmagazine.com/2021/02/designing-tooltips-mobile-user-interfaces/)
- [ProAndroidDev: Input Validation in Jetpack Compose](https://proandroiddev.com/input-validation-in-jetpack-compose-e99c18b44fe3)
- [Jetpack Compose Forms — Input Handling Patterns (Medium)](https://medium.com/@androidlab/jetpack-compose-forms-building-bulletproof-input-handling-validation-3549c2605179)
- [Mobile Form Design Best Practices — Forms on Fire](https://www.formsonfire.com/blog/mobile-form-design)
- [Droidcon: Tooltips in Compose Material 3 (May 2025)](https://www.droidcon.com/2025/05/09/tooltips-in-compose-material-3/)
