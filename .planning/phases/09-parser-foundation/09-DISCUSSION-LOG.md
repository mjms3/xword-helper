# Phase 9: Parser Foundation - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-06-10
**Phase:** 09-parser-foundation
**Areas discussed:** Supported input grammar (scope simplification), Invalid input handling, Cursor position after pre-fill

---

## Supported Input Grammar

| Option | Description | Selected |
|--------|-------------|----------|
| Full grammar (original) | All 6 formats: pure letters, comma groups, space groups, letters+suffix, prefix+letters, `_` | |
| Simplified `[letters][numbers]` | Only: pure letters, letters+numeric-suffix, pure numbers. Strip spaces. No `_`. | ✓ |

**User's choice:** Simplified grammar — `<some letters>x,y,z,...` with spaces stripped
**Notes:** "I want to simplify the requirements I think we should just support: `<some letters>x,y,z,...` ie letters then letter count as we currently do. we should ignore spaces in the input (just strip them out) and no need to support _"

---

## Invalid Input Handling

| Option | Description | Selected |
|--------|-------------|----------|
| Strict: return null | Anchored regex must match; anything else is a no-op | ✓ |
| Lenient: grab letters at start | Extract longest leading letter sequence, ignore rest | |

**User's choice:** Strict — return null for anything not matching `^[A-Za-z]*(\d+(?:,\d+)*)?$`

---

## Cursor Position After Pre-fill

| Option | Description | Selected |
|--------|-------------|----------|
| First empty tile | Cursor = min(letters.size, totalTileCount - 1) | ✓ |
| After last pre-filled tile | Effectively the same — noted for Phase 10 implementor | |

**User's choice:** First empty tile (Recommended)

---

## Claude's Discretion

- `ParsedInput` exact field types (`List<Char>` vs `List<List<Char?>>`)
- detekt compliance strategy
- Test helper functions and naming

## Deferred Ideas

None.
