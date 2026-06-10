# Phase 3: Grid Rendering - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-05-31
**Phase:** 03-grid-rendering
**Areas discussed:** Tile visual design, Word-length input UX, Long-word scaling, Screen structure

---

## Tile Visual Design

| Option | Description | Selected |
|--------|-------------|----------|
| Outlined square card | Visible border, no fill, no shadow. Letter is the focus. | ✓ |
| Elevated card with shadow | Slight elevation for 3D/tactile feel. Material Card with elevation. | |
| Filled flat square | Colored background fill, no border. More game-like. | |

**User's choice:** Outlined square card

---

| Option | Description | Selected |
|--------|-------------|----------|
| Slightly rounded (4–8dp) | Polished without being blob-shaped. Standard Material radius. | ✓ |
| Fully sharp (0dp) | Grid-paper look. Tiles butt together. | |
| Very rounded (12–16dp+) | Bubbly, game-tile look. | |

**User's choice:** Slightly rounded (4–8dp)

---

| Option | Description | Selected |
|--------|-------------|----------|
| Same as filled tile, just blank | Outlined box, empty centre. All slots always visible. | ✓ |
| Dimmed / ghosted outline | Lighter border and faint hint. Makes filled tiles pop. | |
| No visual until filled | Empty slots are invisible gaps. | |

**User's choice:** Same as filled tile, just blank

---

| Option | Description | Selected |
|--------|-------------|----------|
| Light green background fill | Outline stays, background turns light green tint. | ✓ |
| Green outline only | Border turns green, background stays neutral. | |
| Green fill + lock icon | Small lock icon alongside letter. | |

**User's choice:** Light green background fill

---

## Word-Length Input UX

| Option | Description | Selected |
|--------|-------------|----------|
| Top of screen, above the grid | Top-to-bottom flow. Field always visible. | ✓ |
| Bottom of screen, below the grid | Thumb-reachable but keyboard pushes content up. | |
| Collapsible header / dialog | Grid takes full screen; tap to change lengths. | |

**User's choice:** Top of screen, above the grid

---

| Option | Description | Selected |
|--------|-------------|----------|
| IME Done action / keyboard Enter | Standard Android pattern. No extra button. | ✓ |
| Explicit 'Apply' button | Tap to confirm. More discoverable. | |
| Automatic on valid input | Grid rebuilds per keypress. | |

**User's choice:** IME Done / keyboard Enter

---

| Option | Description | Selected |
|--------|-------------|----------|
| Silently ignore — keep previous grid | No error message. Low noise for a scratch pad. | ✓ |
| Show inline error text below field | Standard Material validation. Helpful but noisy. | |
| Clear the grid on invalid input | Forces valid entry. Could be confusing. | |

**User's choice:** Silently ignore invalid input

---

## Long-Word Scaling

| Option | Description | Selected |
|--------|-------------|----------|
| Tiles shrink to fit screen width | tileSize = screenWidth / wordLength. All tiles visible. Simplifies drag. | ✓ |
| Row scrolls horizontally | Fixed tile size, long rows scroll. Complex for Phase 5 drag. | |
| Tiles wrap to multiple lines per word | Preserves tile size, but ambiguous word identity. Complicates drag. | |

**User's choice:** Tiles shrink to fit screen width

---

## Screen Structure

| Option | Description | Selected |
|--------|-------------|----------|
| No TopAppBar — just input + grid | Maximum grid space. Clean scratch-pad feel. | ✓ |
| TopAppBar with title 'Xword Helper' | Standard Android shell. Adds ~56dp height. | |
| Minimal title row (not full AppBar) | Small text label. A compromise. | |

**User's choice:** No TopAppBar

---

| Option | Description | Selected |
|--------|-------------|----------|
| Blank vertical Spacer (16–24dp) between word rows | Clean whitespace. Simple. | ✓ |
| Thin horizontal divider line | Visual separator. Slightly noisier. | |
| Word number label (Word 1, Word 2) | Context about which row is which word. More UI elements. | |

**User's choice:** Blank vertical Spacer between word rows

---

## Claude's Discretion

- Exact tile size clamping bounds (minimum and maximum dp)
- `BoxWithConstraints` vs `LocalConfiguration` for screen width
- Exact green colour token for fixed tiles
- Padding around grid and input field
- `OutlinedTextField` vs plain `TextField`
- Package structure for new composables

## Deferred Ideas

None — discussion stayed within phase scope.
