---
phase: 5
slug: drag-and-drop
status: draft
nyquist_compliant: false
wave_0_complete: false
created: 2026-06-07
---

# Phase 5 — Validation Strategy

> Per-phase validation contract for feedback sampling during execution.

---

## Test Infrastructure

| Property | Value |
|----------|-------|
| **Framework** | JUnit4 + Robolectric 4.16.1 + Compose UI Test |
| **Config file** | `app/build.gradle.kts` — `testOptions { unitTests { isIncludeAndroidResources = true } }` |
| **Quick run command** | `./gradlew :app:testDebugUnitTest --tests "*.TileCardDragStateTest" --tests "*.TileGridDragTest"` |
| **Full suite command** | `./gradlew :app:testDebugUnitTest` |
| **Estimated runtime** | ~30 seconds |

---

## Sampling Rate

- **After every task commit:** Run `./gradlew :app:testDebugUnitTest --tests "*.TileCardDragStateTest" --tests "*.TileGridDragTest"`
- **After every plan wave:** Run `./gradlew :app:testDebugUnitTest`
- **Before `/gsd:verify-work`:** Full suite must be green
- **Max feedback latency:** 30 seconds

---

## Per-Task Verification Map

| Task ID | Plan | Wave | Requirement | Test Type | Automated Command | File Exists | Status |
|---------|------|------|-------------|-----------|-------------------|-------------|--------|
| 5-W0-01 | W0 | 0 | INTERACT-01 | unit (Robolectric) | `./gradlew :app:testDebugUnitTest --tests "*.TileCardDragStateTest"` | ❌ W0 | ⬜ pending |
| 5-W0-02 | W0 | 0 | INTERACT-01 | unit (Robolectric) | `./gradlew :app:testDebugUnitTest --tests "*.TileGridDragTest"` | ❌ W0 | ⬜ pending |
| 5-xx-xx | TBD | 1+ | INTERACT-01 | unit (Robolectric) | `./gradlew :app:testDebugUnitTest` | ❌ W0 | ⬜ pending |

*Status: ⬜ pending · ✅ green · ❌ red · ⚠️ flaky*

---

## Wave 0 Requirements

- [ ] `app/src/test/kotlin/com/example/xwordhelper/ui/TileCardDragStateTest.kt` — covers `isDragging` (source placeholder) and `isDropTarget` (hover border) visual states (RED tests first per TDD rule)
- [ ] `app/src/test/kotlin/com/example/xwordhelper/ui/TileGridDragTest.kt` — covers `SwapTiles` intent dispatch on drop (RED tests first)

*Existing `GridViewModelTest.kt` already covers the swap reducer — no new ViewModel tests needed.*

---

## Manual-Only Verifications

| Behavior | Requirement | Why Manual | Test Instructions |
|----------|-------------|------------|-------------------|
| Cross-word drag (word 0 → word 1) swaps tiles | INTERACT-01 | Gesture involves physical touch across composable rows; Robolectric cannot simulate multi-composable drag path | Long-press tile in first word, drag to slot in second word, verify both letters swap |
| Ghost follows finger during drag | INTERACT-01 | Visual animation not testable in Robolectric | Long-press any tile, drag slowly — verify ghost renders elevated above other tiles |
| compose-dnd hover state (`onDragEnter`) fires on target | INTERACT-01 (spike) | Library behavior unconfirmed in docs; must observe at runtime | Drag tile over target — verify secondary border appears on hover target |

---

## Validation Sign-Off

- [ ] All tasks have `<automated>` verify or Wave 0 dependencies
- [ ] Sampling continuity: no 3 consecutive tasks without automated verify
- [ ] Wave 0 covers all MISSING references
- [ ] No watch-mode flags
- [ ] Feedback latency < 30s
- [ ] `nyquist_compliant: true` set in frontmatter

**Approval:** pending
