---
phase: 8
slug: session-history
status: draft
nyquist_compliant: false
wave_0_complete: false
created: 2026-06-09
---

# Phase 8 — Validation Strategy

> Per-phase validation contract for feedback sampling during execution.

---

## Test Infrastructure

| Property | Value |
|----------|-------|
| **Framework** | JUnit4 + Robolectric 4.16.1 |
| **Config file** | `testOptions.unitTests.isIncludeAndroidResources = true` in `app/build.gradle.kts` |
| **Quick run command** | `./gradlew :app:testDebugUnitTest --tests "*.session*" --tests "*.SessionDao*" --tests "*.GridViewModel*"` |
| **Full suite command** | `./gradlew :app:testDebugUnitTest` |
| **Estimated runtime** | ~60 seconds |

---

## Sampling Rate

- **After every task commit:** Run `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest" --tests "*.SessionDaoTest"`
- **After every plan wave:** Run `./gradlew :app:testDebugUnitTest`
- **Before `/gsd:verify-work`:** Full suite must be green
- **Max feedback latency:** ~60 seconds

---

## Per-Task Verification Map

| Task ID | Plan | Wave | Requirement | Test Type | Automated Command | File Exists | Status |
|---------|------|------|-------------|-----------|-------------------|-------------|--------|
| SESS-01 | TBD | 0 | New word lengths creates new session + auto-saves previous | unit (ViewModel) | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest"` | ❌ Wave 0 | ⬜ pending |
| SESS-02 | TBD | 0 | Session list observable from Room | unit (DAO) | `./gradlew :app:testDebugUnitTest --tests "*.SessionDaoTest"` | ❌ Wave 0 | ⬜ pending |
| SESS-03 | TBD | 0 | Switch session restores correct tile state | unit (ViewModel) | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest"` | ❌ Wave 0 | ⬜ pending |
| SESS-04 | TBD | 0 | Delete session removes it from list | unit (ViewModel + DAO) | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest"` | ❌ Wave 0 | ⬜ pending |
| SESS-05 | TBD | 0 | Oldest session dropped when count exceeds maxSessions | unit (ViewModel) | `./gradlew :app:testDebugUnitTest --tests "*.GridViewModelTest"` | ❌ Wave 0 | ⬜ pending |
| SESS-06 | TBD | 0 | maxSessions persisted + read back from DataStore | unit (SettingsRepository) | `./gradlew :app:testDebugUnitTest --tests "*.SettingsRepositoryTest"` | ❌ Wave 0 | ⬜ pending |
| SESS-07 | TBD | 0 | History sheet rows display with AnnotatedString labels | unit (Compose) | `./gradlew :app:testDebugUnitTest --tests "*.HistoryBottomSheetTest"` | ❌ Wave 0 | ⬜ pending |
| SESS-08 | TBD | 0 | Active session row visually distinct | unit (Compose) | `./gradlew :app:testDebugUnitTest --tests "*.HistoryBottomSheetTest"` | ❌ Wave 0 | ⬜ pending |
| SESS-09 | TBD | — | App restart restores last active session (persistence) | manual-only | Human verify on device | — | ⬜ pending |

*Status: ⬜ pending · ✅ green · ❌ red · ⚠️ flaky*

---

## Wave 0 Requirements

- [ ] `app/src/test/kotlin/.../viewmodel/SessionIntentsTest.kt` — stubs for SESS-01, SESS-03, SESS-04, SESS-05 (new intents on `GridViewModel`)
- [ ] `app/src/test/kotlin/.../data/SessionDaoTest.kt` — stubs for SESS-02 (DAO Flow queries with in-memory DB)
- [ ] `app/src/test/kotlin/.../data/SettingsRepositoryTest.kt` — stubs for SESS-06 (DataStore read/write)
- [ ] `app/src/test/kotlin/.../ui/HistoryBottomSheetTest.kt` — stubs for SESS-07, SESS-08 (Compose Robolectric tests)
- [ ] `app/src/test/kotlin/.../data/FakeSessionRepository.kt` — shared test double used in ViewModel tests
- [ ] `libs.versions.toml` and `app/build.gradle.kts` — KSP + Room + DataStore + kotlinx-serialization dependencies (prerequisite before any Wave 0 tests compile)

---

## Manual-Only Verifications

| Behavior | Requirement | Why Manual | Test Instructions |
|----------|-------------|------------|-------------------|
| App restart restores last active session | SESS-09 | Requires real device/emulator restart cycle; Robolectric doesn't simulate process death | 1. Open app, enter word lengths, type letters. 2. Force-stop app. 3. Reopen. 4. Verify same session restored. |
| History bottom sheet swipe-to-delete | UI | Robolectric swipe simulation is unreliable for SwipeToDismissBox | 1. Create 2+ sessions. 2. Open history. 3. Swipe session row left. 4. Confirm row removed. |
| Settings dialog number picker | UI | Native number picker widget not testable in Robolectric | 1. Tap settings icon. 2. Change session count. 3. Dismiss dialog. 4. Verify limit enforced on next session creation. |

---

## Validation Sign-Off

- [ ] All tasks have `<automated>` verify or Wave 0 dependencies
- [ ] Sampling continuity: no 3 consecutive tasks without automated verify
- [ ] Wave 0 covers all MISSING references
- [ ] No watch-mode flags
- [ ] Feedback latency < 60s
- [ ] `nyquist_compliant: true` set in frontmatter

**Approval:** pending
