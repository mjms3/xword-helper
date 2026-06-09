# Requirements: Xword Helper

**Defined:** 2026-05-20
**Core Value:** Fast, tactile rearrangement of letters within a correctly-sized grid — no paper, no mental juggling.

## v1 Requirements

### Project Setup

- [x] **SETUP-01**: Project builds with Gradle Kotlin DSL and Version Catalogs (`libs.versions.toml`) for dependency management
- [x] **SETUP-02**: ktlint and detekt are configured and enforced as Gradle tasks (formatting and static analysis)
- [x] **SETUP-03**: Pre-commit hooks (lefthook) run ktlint on staged Kotlin files before every commit
- [x] **SETUP-04**: Testing frameworks are wired up (JUnit4, MockK, Compose test rules, Turbine for Flow testing) with at least one passing example test per layer

### Grid Setup

- [x] **GRID-01**: User can specify one or more word lengths (e.g. "7,3") to configure a multi-word grid
- [x] **GRID-02**: Grid renders a row of empty letter tiles for each specified word length, with a visible gap between words

### Letter Entry

- [x] **ENTRY-01**: User can type a string of letters that fills tile slots left-to-right with the cursor auto-advancing after each character
- [ ] **ENTRY-02**: Virtual keyboard auto-dismisses after the last tile slot is filled

### Tile Interaction

- [x] **INTERACT-01**: User can drag any tile to any slot across any word; on drop, the tile swaps positions with the tile at the target slot (swap semantics, not push-shift)
- [x] **INTERACT-02**: User can long-press an unfixed tile to fix it; the tile turns light green and cannot be dragged
- [x] **INTERACT-03**: User can long-press a fixed tile to unfix it; the tile returns to its default appearance and becomes draggable again

### Reliability

- [x] **RELY-01**: Tile state (positions, fixed/unfixed status, letters) is retained across device orientation changes
- [x] **RELY-02**: App functions entirely offline with no network requests or permissions beyond basic Android defaults

### Appearance

- [x] **APPEAR-01**: App follows the system dark/light mode theme automatically (Material 3 DayNight)
- [x] **APPEAR-02**: Tile font size auto-scales so letters remain legible for long words (up to at least 10 letters) on small screens
- [x] **APPEAR-03**: All tile touch targets meet the 48dp minimum (Material Design accessibility spec)

## v2 Requirements

### Tile Interaction

- **INTERACT-V2-01**: User can undo the last tile drag (single-level undo)
- **INTERACT-V2-02**: User can clear all unfixed tiles in one tap to reset guesses while keeping fixed letters

### Data Entry

- **ENTRY-V2-01**: User can import letters by photographing or sharing a screenshot of a crossword puzzle (OCR via ML Kit)

### Platform

- **PLATFORM-V2-01**: App is available on iOS

## Out of Scope

| Feature | Reason |
|---------|--------|
| Dictionary lookup / word validation | Fundamental product boundary — spatial tool, not a solver |
| Session save / restore | Scratch pad is ephemeral by design; leaving the app in the background is sufficient |
| Ads (any format) | Top complaint in competing apps; damages the focused crossword-solving UX |
| Account / sign-in | No data to sync; adds GDPR surface area for zero benefit |
| Push notifications | No recurring content or social features |
| Analytics SDKs with phone-home | Use Android Vitals in Play Console instead (no SDK required) |
| Onboarding tutorial / walkthrough | Three interactions — type, drag, long-press — are self-evident |
| Social sharing of arrangements | Adds image generation complexity outside the solving workflow |
| Multiple simultaneous sessions | One puzzle at a time; new input replaces current grid |
| Haptic feedback | Nice-to-have; deferred to keep v1 scope tight |

## Traceability

| Requirement | Phase | Status |
|-------------|-------|--------|
| SETUP-01 | Phase 1 | Complete |
| SETUP-02 | Phase 1 | Complete |
| SETUP-03 | Phase 1 | Complete |
| SETUP-04 | Phase 1 | Complete |
| GRID-01 | Phase 3 | Complete |
| GRID-02 | Phase 3 | Complete |
| ENTRY-01 | Phase 4 | Complete |
| ENTRY-02 | Phase 4 | Pending |
| INTERACT-01 | Phase 5 | Complete |
| INTERACT-02 | Phase 6 | Complete |
| INTERACT-03 | Phase 6 | Complete |
| RELY-01 | Phase 7 | Complete |
| RELY-02 | Phase 7 | Complete |
| APPEAR-01 | Phase 7 | Complete |
| APPEAR-02 | Phase 7 | Complete |
| APPEAR-03 | Phase 7 | Complete |

**Coverage:**
- v1 requirements: 16 total
- Mapped to phases: 16
- Unmapped: 0 ✓

---
*Requirements defined: 2026-05-20*
*Last updated: 2026-05-20 after roadmap creation (phase mappings added)*
