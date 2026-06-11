# Phase 10: Pre-fill - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-06-11
**Phase:** 10-pre-fill
**Areas discussed:** Intent design, Input field clear on submit, Placeholder / label text

---

## Intent Design

| Option | Description | Selected |
|--------|-------------|----------|
| Extend SetWordLengths | Add `initialLetters: List<Char> = emptyList()` to SetWordLengths. One intent, one session save, keyboard suppressed when letters are non-empty. | ✓ |
| Separate PrefillTiles intent | SetWordLengths stays pure (lengths only), new PrefillTiles(letters) fills tiles after. Cleaner separation but two saves per submission and more boilerplate. | |

**User's choice:** Extend SetWordLengths (Recommended)
**Notes:** Simpler — one intent for one user action, no double-save.

---

## Input Field Clear on Submit

| Option | Description | Selected |
|--------|-------------|----------|
| Yes — clear on submit | After submitting 'decanters4,3', the field empties. Clean slate for the next session. | ✓ |
| No — keep input visible | Text stays after submitting. User can see what they typed. | |

**User's choice:** Yes — clear on submit
**Notes:** Consistent with standard input field behavior.

---

## Placeholder / Label Text

| Option | Description | Selected |
|--------|-------------|----------|
| Drop label, placeholder only | Remove floating label entirely. Placeholder: "New session (e.g. decanters4,3)". Simpler outline. | ✓ |
| Keep label, update placeholder | Keep floating label (update text) + placeholder "New session (e.g. decanters4,3)". | |

**User's choice:** Placeholder only — drop the floating label
**Notes:** User noted that having both label AND placeholder is redundant; the placeholder alone carries the hint. Exact placeholder wording: "New session (e.g. decanters4,3)".

---

## Claude's Discretion

- Exact mechanism for clearing the input field on submit (callback, state key, etc.)
- Letter distribution loop implementation in handleSetWordLengths
- Test structure for new ViewModel behaviour

## Deferred Ideas

None — discussion stayed within phase scope.
