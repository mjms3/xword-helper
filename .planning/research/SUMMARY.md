# Project Research Summary

**Project:** xword-helper — Android Anagram Scratch Pad
**Domain:** Gesture-heavy letter-tile manipulation UI (Android)
**Researched:** 2026-05-20
**Confidence:** HIGH

## Executive Summary

Xword-helper is a spatial scratch pad for crossword solvers: the user specifies word lengths, fills letter tiles, and drags tiles into candidate arrangements. There is no dictionary, no networking, and no persistence. The entire value proposition is tactile tile manipulation, which makes gesture quality the primary technical constraint. Experts building this kind of app use native Jetpack Compose — not Flutter or React Native — because anything that interposes between a finger and the renderer risks gesture latency or conflict in a dense, small-tile grid.

The recommended approach is MVI with a single `GridViewModel` holding an immutable flat tile list. All gesture events (drag, drop, fix-toggle, keystroke) flow up as sealed-class intents; a single `StateFlow<GridUiState>` flows down to `GridScreen`. This unidirectional model is not just idiomatic — it is a hard requirement here because gesture handlers that read stale state silently break drag behavior. The flat tile list with derived row ranges eliminates all cross-word-boundary index translation in swap logic.

The highest-probability risks are: (1) combining gesture detectors in one `pointerInput` block causes silent dead code — one gesture simply stops working; (2) mutable list state held behind `mutableStateOf` does not trigger recomposition — the grid freezes visually after a swap; (3) the long-press-to-drag and double-tap-to-fix gesture windows overlap and misfire in real use. All three are preventable with known patterns but require deliberate attention in the state model and gesture design phases before any UI is built.

## Key Findings

### Recommended Stack

Native Kotlin + Jetpack Compose (BOM 2026.04.01 / Compose 1.11.0) is the unambiguous choice. It runs directly on Android's Skia/HWUI pipeline, eliminating any bridge between gesture events and layout. Flutter's cross-platform advantage no longer justifies the added surface complexity now that Compose Multiplatform has reached a stable UI tier; React Native's drag-and-drop story requires three co-dependent libraries for free-form (non-list) drag. For a solo Android-first developer, native Compose also gives the shortest debugging loop (Android Studio previews, Layout Inspector, Compose profiler — all zero-config).

The one library decision requiring early validation is `compose-dnd` 0.5.0. It handles drag ghost and state bookkeeping nicely for sortable lists but its fitness for a free-form swap grid needs a short spike in Phase 1. The fallback is raw `Modifier.pointerInput` + `detectDragGesturesAfterLongPress`, which is well-documented and fully sufficient.

**Core technologies:**
- Kotlin 2.x + AGP 8.x: language and build toolchain — required by Play Store target SDK 35
- Compose BOM 2026.04.01 (Compose 1.11.0): UI and gesture primitives — native rendering, no bridge
- Material3 1.4.0 (via BOM): theming and tile color tokens — `DayNight` gives free dark mode
- `compose-dnd` 0.5.0 (evaluate via spike): higher-level drag container — fall back to raw `detectDragGesturesAfterLongPress` if free-form grid unsupported
- ML Kit text-recognition 16.0.1 + CameraX 1.5.1: on-device OCR (future phase only)

**Do not use:**
- `LazyGrid` / `LazyRow` for tile layout — lazy measurement breaks drag-ghost offset calculations
- `dragAndDropSource` / `dragAndDropTarget` as the sole DnD mechanism — these are cross-app ClipData APIs, not intra-app gesture primitives

### Expected Features

**Must have in v1 (table stakes):**
- Multi-word length input (e.g. "7,3") with validation
- Tile grid rendered per specified word lengths with visible word-group gaps
- Type-to-fill with auto-advance and auto-keyboard-dismiss after last tile
- Free drag-and-drop between any tile slot with swap semantics (not push-shift)
- Fix / unfix a tile via long-press; fixed tiles visually distinct (light green), cannot be drag source
- Clear all unfixed letters (one tap); optional second confirmation clears fixed tiles
- State retained across orientation change (ViewModel + `rememberSaveable`)
- Fully offline — no network calls, no permissions requests

**Should have in v1 (high value, low cost):**
- Haptic feedback on tile pick-up and snap — dramatically increases perceived quality, trivial to add
- System dark mode via `Theme.Material3.DayNight` — automatic, zero extra work

**Defer from v1:**
- Undo last move — useful but adds snapshot state management; cut if schedule is tight
- Tile font auto-scale for long words — implement reactively after testing on real devices
- Landscape layout optimisation — functional in landscape is acceptable; optimised is a follow-up
- OCR screenshot import (ML Kit + CameraX) — explicitly future phase

**Do not build:**
Dictionary lookup, ads, accounts, sign-in, onboarding tutorial, push notifications, analytics SDKs, session persistence, social sharing.

### Architecture Approach

MVI with a single `GridViewModel` is the correct pattern. The state model is a flat `List<TileState>` (each tile: `index`, `letter: Char?`, `isFixed: Boolean`) inside an immutable `GridUiState` that also carries `wordLengths: List<Int>` and `draggingIndex: Int?`. Word boundaries for rendering are derived on-the-fly from `wordLengths` using a `rowRanges()` helper — never stored in state. All gesture events arrive at the ViewModel as a sealed `TileIntent`; the ViewModel decides legality (reject swap if source is fixed) and emits a new state snapshot. No composable contains business logic.

**Major components:**
1. `GridViewModel` — holds `StateFlow<GridUiState>`; reduces all intents; no Compose dependency; fully unit-testable
2. `GridScreen` — top-level composable; collects state; owns no logic; derives row ranges and distributes slices
3. `TileRow` — renders one word's tiles as a `Row`; receives a `List<TileState>` slice
4. `TileSlot` — individual tile; applies drag source, drop target, and `combinedClickable`; fires raw index events upward
5. `WordLengthInput` — text field for length spec; fires `onGridSpecified(List<Int>)` to ViewModel

Key gesture rule: `dragAndDropSource` and `combinedClickable` sit on separate modifier nodes — they do not conflict. Never combine `detectDragGestures` and `detectTapGestures` in a single `pointerInput` block.

### Critical Pitfalls

1. **Combining gesture detectors in one `pointerInput` block** — the second `detect*` call is unreachable dead code; the gesture silently never fires. Fix: chain separate `Modifier.pointerInput` instances, or use `combinedClickable` alongside `dragAndDropSource` as distinct modifier nodes.

2. **Mutable list in `mutableStateOf` not triggering recomposition** — mutating a `MutableList` in place keeps the same object reference; Compose sees no change; the grid freezes visually. Fix: always produce a new list (`tiles.toMutableList().apply { ... }.toList()`) or use `mutableStateListOf()`.

3. **Stale state captured in `pointerInput` lambda** — using `Unit` as key freezes captured values (e.g., `isFixed`) at composition time. Fix: wrap captured mutable state in `rememberUpdatedState`.

4. **Long-press / double-tap timing conflict** — drag threshold (~400–500 ms) and double-tap window (~300 ms) are close enough that gestures misfire in real use. Fix: use long-press for fix-toggle instead of double-tap, keeping both actions in the long-press family. Decide gesture vocabulary before writing code.

5. **Keystore loss before Play App Signing enrollment** — losing the `.jks` file when not enrolled means the Play Store listing is permanently unrecoverable. Fix: enroll in Play App Signing before first upload; back up keystore to two independent locations; store credentials in `local.properties` (gitignored), never in Gradle files.

## Implications for Roadmap

### Phase 1: State Model and ViewModel (no UI)
**Rationale:** Nothing else can be built or tested without a correct data model. Silent bugs (mutable list, stale closures) must be ruled out before they are baked into composables.
**Delivers:** `TileState`, `GridUiState`, `GridViewModel` with all intent reducers; unit tests for every mutation (type, swap, toggle-fixed, reject-fixed-drag).
**Avoids:** Pitfalls 2 (stale closure), 3 (mutable list). Also sets up programmatic swap required for TalkBack accessibility.
**Research flag:** Standard patterns — no additional research needed.

### Phase 2: Static Grid Rendering
**Rationale:** Visual correctness of flat-list → row-slices derivation must be confirmed before gestures are layered on. Cheaper to fix layout math here than after gesture handlers depend on it.
**Delivers:** `GridScreen`, `TileRow`, `TileSlot` rendering a hardcoded state snapshot. Validates tile visual states and word-group gaps. Physical-device check for minimum tile size.
**Avoids:** Pitfall 7 (touch target overlap) — establish minimum tile size constraint here.
**Research flag:** Standard patterns.

### Phase 3: Word Length Input
**Rationale:** Thin slice that validates the full input → state → render loop before adding gesture complexity.
**Delivers:** `WordLengthInput` wired to ViewModel; grid resizes when lengths change.
**Research flag:** Standard patterns.

### Phase 4: Typing Input
**Rationale:** Keyboard-to-slot filling is the most common interaction and the simplest gesture. Validating it before drag reduces variables when debugging Phase 5.
**Delivers:** Sequential slot filling via keyboard; auto-advance; keyboard auto-dismiss after last tile.
**Research flag:** Standard patterns.

### Phase 5: Drag-and-Drop
**Rationale:** Core mechanic and highest-risk phase. Requires Phases 1–2 complete.
**Delivers:** Drag source/target on `TileSlot`; `draggingIndex` highlight; cross-word drag; swap-on-drop semantics.
**Avoids:** Pitfall 1 (combined detectors), Pitfall 6 (coordinate mapping), Pitfall 8 (animation jank from composition-phase offset reads).
**Research flag:** Spike on `compose-dnd` 0.5.0 for free-form grid — allocate fallback time for raw `detectDragGesturesAfterLongPress`.

### Phase 6: Fix / Unfix Gesture
**Rationale:** Must follow Phase 5 because the guard behavior (fixed tile cannot be drag source) requires drag to be working to validate.
**Delivers:** `combinedClickable` long-press toggling `isFixed`; fixed tile styled green and excluded from drag; haptic feedback.
**Avoids:** Pitfall 4 (long-press / double-tap conflict) — long-press only, not double-tap.
**Research flag:** Standard patterns once gesture vocabulary is decided.

### Phase 7: Polish and Accessibility
**Rationale:** Correctness before completeness. Haptics and TalkBack alternatives are fast to add once the core works.
**Delivers:** Haptic feedback (pick-up, snap, fix-toggle); system dark mode via `DayNight`; `Modifier.semantics { customActions }` for TalkBack tile-move alternatives.
**Avoids:** Pitfall 11 (TalkBack inaccessibility), Pitfall 12 (missing haptics).
**Research flag:** Standard patterns.

### Phase 8: Release Setup
**Rationale:** Must happen before any Play Store upload, not after. Keystore mistakes are irreversible.
**Delivers:** Production keystore enrolled in Play App Signing; explicit `signingConfig` for release build; credentials in `local.properties`; keystore backed up.
**Avoids:** Pitfalls 5 (keystore loss) and 14 (release build signed with debug key).
**Research flag:** Standard patterns.

### Phase Ordering Rationale

- State model first because all gesture and rendering code depends on it, and its bugs are silent (no crashes, just wrong behavior).
- Static rendering before gestures because layout math errors are much cheaper to find without gesture state in flight.
- Typing before drag because it validates the ViewModel intent loop at lower risk before the hard part.
- Fix-toggle after drag because the primary invariant to test is that fixed tiles cannot be dragged — which requires drag to work first.
- Release setup as a named phase, not an afterthought — keystore loss is irreversible.

### Research Flags

Phases likely needing a spike during planning:
- **Phase 5 (Drag-and-Drop):** Validate `compose-dnd` 0.5.0 for free-form (non-list) swap grid before committing; allocate fallback time.

Phases with standard, well-documented patterns (skip research-phase):
- Phases 1–4, 6–8: all use official Compose / Android APIs with strong documentation.

## Confidence Assessment

| Area | Confidence | Notes |
|------|------------|-------|
| Stack | HIGH | Compose BOM, ML Kit, CameraX versions verified against official Android Developers docs; framework comparison grounded in release notes |
| Features | MEDIUM | No direct comparator for this exact niche; extrapolated from adjacent anagram/Scrabble helper apps and Play Store reviews |
| Architecture | HIGH / MEDIUM | Official docs for all Compose APIs (HIGH); tile state model derived from established patterns rather than a single reference implementation (MEDIUM) |
| Pitfalls | HIGH | Gesture pitfalls corroborated by official docs, Android Issue Tracker, and multiple community sources |

**Overall confidence:** HIGH

### Gaps to Address

- **`compose-dnd` 0.5.0 for free-form grid:** Spike required in Phase 5 before committing; fallback is raw `detectDragGesturesAfterLongPress`.
- **Gesture vocabulary for fix-toggle:** Research recommends long-press over double-tap; validate with at least one real user before Phase 6 is locked. The state model supports either — this is a UX decision.
- **Minimum tile size on a small-screen device:** The 48dp constraint and tile count (up to ~12 for long answers) has not been validated on a physical small-screen phone. Phase 2 should include a device check before tile size is locked.

## Sources

### Primary (HIGH confidence)
- Android Developers — Drag and drop (Compose): https://developer.android.com/develop/ui/compose/touch-input/user-interactions/drag-and-drop
- Android Developers — Tap and press (Compose): https://developer.android.com/develop/ui/compose/touch-input/pointer-input/tap-and-press
- Android Developers — Compose UI Architecture: https://developer.android.com/develop/ui/compose/architecture
- Android Developers — Compose performance best practices: https://developer.android.com/develop/ui/compose/performance/bestpractices
- Android Developers — App signing: https://developer.android.com/studio/publish/app-signing
- Google ML Kit — Text Recognition v2 (16.0.1): official Google for Developers docs
- CameraX 1.5.x stable: Android Developers blog
- Compose BOM 2026.04.01: official BOM mapping page

### Secondary (MEDIUM confidence)
- compose-dnd 0.5.0 (MohamedRejeb/compose-dnd) — GitHub / Maven
- Google Issue Tracker #242221780 — Compose UI Testing library gesture interference
- MVI with Compose — Medium / DZone community articles (2025)
- Canopas — Gestures in Jetpack Compose

### Tertiary (inference / extrapolation)
- Feature scope: Play Store reviews of Crossword & Anagram Solver, Anagram Solver (PigDogBay)
- Gesture timing thresholds: Android platform source constants (community-documented)

---
*Research completed: 2026-05-20*
*Ready for roadmap: yes*
