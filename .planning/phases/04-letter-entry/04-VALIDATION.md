---
phase: 4
slug: letter-entry
status: draft
nyquist_compliant: false
wave_0_complete: false
created: 2026-06-07
---

# Phase 4 — Validation Strategy

> Per-phase validation contract for feedback sampling during execution.

---

## Test Infrastructure

| Property | Value |
|----------|-------|
| **Framework** | JUnit4 4.13.2 (unit), Compose UI Test (instrumented) |
| **Config file** | None — standard AGP test source sets |
| **Quick run command** | `./gradlew :app:test` |
| **Full suite command** | `./gradlew :app:test :app:ktlintCheck :app:detekt` |
| **Estimated runtime** | ~30 seconds (unit only) |

---

## Sampling Rate

- **After every task commit:** Run `./gradlew :app:test`
- **After every plan wave:** Run `./gradlew :app:test :app:ktlintCheck :app:detekt`
- **Before `/gsd:verify-work`:** Full suite including `./gradlew :app:connectedAndroidTest` must be green
- **Max feedback latency:** 30 seconds (unit tests)

---

## Per-Task Verification Map

| Task ID | Plan | Wave | Requirement | Test Type | Automated Command | File Exists | Status |
|---------|------|------|-------------|-----------|-------------------|-------------|--------|
| 04-01-01 | 01 | 0 | ENTRY-01 | unit | `./gradlew :app:test --tests "*.GridViewModelTest"` | ❌ W0 | ⬜ pending |
| 04-01-02 | 01 | 0 | ENTRY-01 | unit | `./gradlew :app:test --tests "*.GridViewModelTest"` | ❌ W0 | ⬜ pending |
| 04-01-03 | 01 | 0 | ENTRY-01 | instrumented | `./gradlew :app:connectedAndroidTest` | ❌ W0 | ⬜ pending |
| 04-02-01 | 02 | 1 | ENTRY-01 | unit | `./gradlew :app:test --tests "*.GridViewModelTest"` | ❌ W0 | ⬜ pending |
| 04-02-02 | 02 | 1 | ENTRY-01 | unit | `./gradlew :app:test --tests "*.GridViewModelTest"` | ❌ W0 | ⬜ pending |
| 04-03-01 | 03 | 2 | ENTRY-01 | instrumented | `./gradlew :app:connectedAndroidTest` | ❌ W0 | ⬜ pending |
| 04-03-02 | 03 | 2 | ENTRY-02 | manual | human verify on device | — | ⬜ pending |

*Status: ⬜ pending · ✅ green · ❌ red · ⚠️ flaky*

---

## Wave 0 Requirements

- [ ] `app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt` — extend with failing tests for MoveCursor, Backspace, and cursorIndex-reset-on-SetWordLengths
- [ ] `app/src/androidTest/kotlin/com/example/xwordhelper/ui/GridScreenTest.kt` — extend with failing tests for active-tile border (testTag "active_tile") and tap-to-set-cursor

*Existing test infrastructure covers all other phase requirements — no new framework setup needed.*

---

## Manual-Only Verifications

| Behavior | Requirement | Why Manual | Test Instructions |
|----------|-------------|------------|-------------------|
| Virtual keyboard auto-dismisses after last slot filled | ENTRY-02 | `LocalSoftwareKeyboardController.hide()` has no reliable Compose test assertion in `createComposeRule()` | 1. Build and install app on device. 2. Enter "4" in word length field, confirm. 3. Tap first tile. 4. Type 4 letters. 5. Verify keyboard disappears without tapping Done. |

---

## Validation Sign-Off

- [ ] All tasks have `<automated>` verify or Wave 0 dependencies
- [ ] Sampling continuity: no 3 consecutive tasks without automated verify
- [ ] Wave 0 covers all MISSING references
- [ ] No watch-mode flags
- [ ] Feedback latency < 30s
- [ ] `nyquist_compliant: true` set in frontmatter

**Approval:** pending
