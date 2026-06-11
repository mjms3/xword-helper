# Roadmap: Xword Helper

## Milestones

- ✅ **v1.0 MVP** — Phases 1–8 (shipped 2026-06-10) · [Archive](milestones/v1.0-ROADMAP.md)
- ✅ **v1.1 Smart Input & Word Wrap** — Phases 9–11 (shipped 2026-06-11) · [Archive](milestones/v1.1-ROADMAP.md)

## Phases

<details>
<summary>✅ v1.0 MVP (Phases 1–8) — SHIPPED 2026-06-10</summary>

- [x] **Phase 1: Project Setup** — Gradle/Kotlin DSL, linting, pre-commit hooks, testing frameworks (3/3 plans — completed 2026-05-21)
- [x] **Phase 2: State Model** — ViewModel, tile data model, MVI architecture, no UI (2/2 plans — completed 2026-05-31)
- [x] **Phase 3: Grid Rendering** — Static Compose grid driven by ViewModel state, word-length input (3/3 plans — completed 2026-06-06)
- [x] **Phase 4: Letter Entry** — Type-to-fill with auto-advance and keyboard auto-dismiss (3/3 plans — completed 2026-06-07)
- [x] **Phase 5: Drag and Drop** — Free tile swapping across any slot with swap semantics (2/2 plans — completed 2026-06-08)
- [x] **Phase 6: Fix / Unfix** — Long-press gesture to fix/unfix tiles with fixed-tile drag guard (1/1 plan — completed 2026-06-08)
- [x] **Phase 7: Polish** — Font scaling, 48dp touch targets, dark mode, orientation retention (3/3 plans — completed 2026-06-09)
- [x] **Phase 8: Session History** — Multiple saved anagrams with switching and persistence across app closures (7/7 plans — completed 2026-06-10)

</details>

<details>
<summary>✅ v1.1 Smart Input & Word Wrap (Phases 9–11) — SHIPPED 2026-06-11</summary>

- [x] **Phase 9: Parser Foundation** — Pure `ParseSmartInput.kt` + 27-test TDD suite; 3-form grammar (1/1 plan — completed 2026-06-11)
- [x] **Phase 10: Pre-fill** — `SetWordLengths` with `initialLetters`; letter distribution; input placeholder hint (3/3 plans — completed 2026-06-11)
- [x] **Phase 11: Word Wrap** — `computeTilesPerRow`/`computeRowChunks` pure functions; TileGrid chunked rendering; drag-across-rows device-verified (2/2 plans — completed 2026-06-11)

</details>

### 📋 v1.2 (Planned)

*Next milestone — requirements to be defined via `/gsd:new-milestone`*

## Progress

| Phase | Milestone | Plans Complete | Status | Completed |
|-------|-----------|----------------|--------|-----------|
| 1. Project Setup | v1.0 | 3/3 | Complete | 2026-05-21 |
| 2. State Model | v1.0 | 2/2 | Complete | 2026-05-31 |
| 3. Grid Rendering | v1.0 | 3/3 | Complete | 2026-06-06 |
| 4. Letter Entry | v1.0 | 3/3 | Complete | 2026-06-07 |
| 5. Drag and Drop | v1.0 | 2/2 | Complete | 2026-06-08 |
| 6. Fix / Unfix | v1.0 | 1/1 | Complete | 2026-06-08 |
| 7. Polish | v1.0 | 3/3 | Complete | 2026-06-09 |
| 8. Session History | v1.0 | 7/7 | Complete | 2026-06-10 |
| 9. Parser Foundation | v1.1 | 1/1 | Complete | 2026-06-11 |
| 10. Pre-fill | v1.1 | 3/3 | Complete | 2026-06-11 |
| 11. Word Wrap | v1.1 | 2/2 | Complete | 2026-06-11 |
