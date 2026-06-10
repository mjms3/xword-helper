---
phase: 2
slug: state-model
status: draft
nyquist_compliant: false
wave_0_complete: false
created: 2026-05-21
---

# Phase 2 — Validation Strategy

> Per-phase validation contract for feedback sampling during execution.

---

## Test Infrastructure

| Property | Value |
|----------|-------|
| **Framework** | JUnit4 4.13.2 |
| **Config file** | none — JUnit4 detected by AGP test runner automatically |
| **Quick run command** | `./gradlew :app:testDebugUnitTest --tests "com.example.xwordhelper.*"` |
| **Full suite command** | `./gradlew :app:testDebugUnitTest` |
| **Estimated runtime** | ~30 seconds |

---

## Sampling Rate

- **After every task commit:** Run `./gradlew :app:testDebugUnitTest`
- **After every plan wave:** Run `./gradlew :app:testDebugUnitTest ktlintCheck detekt`
- **Before `/gsd:verify-work`:** Full suite must be green
- **Max feedback latency:** 30 seconds

---

## Per-Task Verification Map

| Task ID | Plan | Wave | Requirement | Test Type | Automated Command | File Exists | Status |
|---------|------|------|-------------|-----------|-------------------|-------------|--------|
| 2-W0-01 | W0 | 0 | SC-1,SC-2 | infrastructure | `test -f app/src/test/kotlin/com/example/xwordhelper/util/MainDispatcherRule.kt` | ❌ W0 | ⬜ pending |
| 2-W0-02 | W0 | 0 | SC-1,SC-2 | unit stub | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest"` | ❌ W0 | ⬜ pending |
| 2-W0-03 | W0 | 0 | SC-3 | unit stub | `./gradlew :app:testDebugUnitTest --tests "*.WordRangesTest"` | ❌ W0 | ⬜ pending |
| 2-01-01 | 01 | 1 | SC-1,SC-2 | unit | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest"` | ❌ W0 | ⬜ pending |
| 2-01-02 | 01 | 1 | SC-3 | unit | `./gradlew :app:testDebugUnitTest --tests "*.WordRangesTest"` | ❌ W0 | ⬜ pending |

*Status: ⬜ pending · ✅ green · ❌ red · ⚠️ flaky*

---

## Wave 0 Requirements

- [ ] `app/src/test/kotlin/com/example/xwordhelper/util/MainDispatcherRule.kt` — shared JUnit Rule for all ViewModel tests; required by SC-1, SC-2
- [ ] `app/src/test/kotlin/com/example/xwordhelper/viewmodel/GridViewModelTest.kt` — failing stubs for SC-1 (all reducers) and SC-2 (immutability)
- [ ] `app/src/test/kotlin/com/example/xwordhelper/model/WordRangesTest.kt` — parameterized failing stubs for SC-3 (word boundary derivation)

---

## Manual-Only Verifications

| Behavior | Requirement | Why Manual | Test Instructions |
|----------|-------------|------------|-------------------|
| `GridUiState` is self-contained — no composable reaches outside the state object | SC-4 | Architectural invariant enforced by Phase 3 composable design; no automated test can verify the absence of external reach | In Phase 3, verify composables accept `GridUiState` as their only data parameter and call no external methods |

---

## Validation Sign-Off

- [ ] All tasks have `<automated>` verify or Wave 0 dependencies
- [ ] Sampling continuity: no 3 consecutive tasks without automated verify
- [ ] Wave 0 covers all MISSING references
- [ ] No watch-mode flags
- [ ] Feedback latency < 30s
- [ ] `nyquist_compliant: true` set in frontmatter

**Approval:** pending
