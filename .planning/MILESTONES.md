# Milestones: Xword Helper

---

## v1.0 MVP — SHIPPED 2026-06-10

**Phases:** 1–8 (24 plans + 3 quick tasks)
**Timeline:** 21 days (2026-05-20 → 2026-06-10)
**Commits:** 190
**Kotlin LOC:** 3,074 (production + test)
**Git tag:** `v1.0`

### Delivered

A fully functional Android anagram scratch pad: type word lengths, fill tiles with letters, drag them freely between any slot, lock known letters in place, and persist multiple sessions across app restarts.

### Key Accomplishments

1. **Kotlin/Compose toolchain** — AGP 9.2.0 project with ktlint, detekt, and lefthook pre-commit enforcement from day 1
2. **MVI ViewModel** — fully unit-tested `GridViewModel` with immutable state transitions before any UI existed
3. **Interactive tile grid** — multi-word layout derived from "7,3" style input, with auto-advancing cursor and keyboard dismiss
4. **Free-form drag-and-drop** — compose-dnd 0.4.0 with ghost, hover highlight, and swap semantics across any two slots
5. **Fix/unfix gesture** — double-tap toggles light-green fixed state; fixed tiles reject drag attempts
6. **Material 3 polish** — DayNight theme, 48dp touch targets, proportional font scaling (10sp–22sp), orientation retention
7. **Session history** — Room + DataStore persistence with history bottom sheet, swipe-to-delete, configurable session limit (3–50), and force-stop restore

### Archive

- `.planning/milestones/v1.0-ROADMAP.md` — full phase details
- `.planning/milestones/v1.0-REQUIREMENTS.md` — all 25 requirements with outcomes

### Known Gaps

- ENTRY-02 and SESS-01 through SESS-09 not reflected in formal REQUIREMENTS.md before archive — documentation gap only; all features device-verified
- Fixed-letter text in history bottom sheet is functional but subtle (dark green) — UX improvement deferred to v1.1

---
