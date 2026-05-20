# Feature Landscape: Android Crossword Anagram Scratch Pad

**Domain:** Mobile letter-tile rearrangement tool for crossword solvers
**Researched:** 2026-05-20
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

## Sources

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
