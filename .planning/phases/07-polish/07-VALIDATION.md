---
phase: 7
slug: polish
status: draft
nyquist_compliant: false
wave_0_complete: false
created: 2026-06-08
---

# Phase 7 — Validation Strategy

> Per-phase validation contract for feedback sampling during execution.

---

## Test Infrastructure

| Property | Value |
|----------|-------|
| **Framework** | JUnit 4 + Robolectric (JVM unit tests) |
| **Config file** | `app/build.gradle.kts` (testOptions robolectric block) |
| **Quick run command** | `./gradlew :app:testDebugUnitTest --tests "com.example.xwordhelper.*" -q` |
| **Full suite command** | `./gradlew :app:testDebugUnitTest -q` |
| **Estimated runtime** | ~30 seconds |

---

## Sampling Rate

- **After every task commit:** Run `./gradlew :app:testDebugUnitTest --tests "com.example.xwordhelper.*" -q`
- **After every plan wave:** Run `./gradlew :app:testDebugUnitTest -q`
- **Before `/gsd:verify-work`:** Full suite must be green
- **Max feedback latency:** 30 seconds

---

## Per-Task Verification Map

| Task ID | Plan | Wave | Requirement | Test Type | Automated Command | File Exists | Status |
|---------|------|------|-------------|-----------|-------------------|-------------|--------|
| manifest-test | TBD | 0 | RELY-02 | unit | `./gradlew :app:testDebugUnitTest --tests "*ManifestPermissionsTest"` | ❌ W0 | ⬜ pending |
| theme-test | TBD | 0 | APPEAR-01 | unit | `./gradlew :app:testDebugUnitTest --tests "*XwordHelperThemeTest"` | ❌ W0 | ⬜ pending |
| font-scale-test | TBD | 0 | APPEAR-02 | unit | `./gradlew :app:testDebugUnitTest --tests "*TileCardFontScaleTest"` | ❌ W0 | ⬜ pending |
| orientation-test | TBD | 0 | RELY-01 | unit | `./gradlew :app:testDebugUnitTest --tests "*GridScreenOrientationTest"` | ❌ W0 | ⬜ pending |

*Status: ⬜ pending · ✅ green · ❌ red · ⚠️ flaky*

---

## Wave 0 Requirements

- [ ] `app/src/test/kotlin/com/example/xwordhelper/ManifestPermissionsTest.kt` — asserts no INTERNET permission in manifest (RELY-02)
- [ ] `app/src/test/kotlin/com/example/xwordhelper/ui/theme/XwordHelperThemeTest.kt` — asserts theme responds to dark mode (APPEAR-01)
- [ ] `app/src/test/kotlin/com/example/xwordhelper/ui/TileCardFontScaleTest.kt` — asserts font formula produces correct sp values (APPEAR-02)
- [ ] `app/src/test/kotlin/com/example/xwordhelper/ui/GridScreenOrientationTest.kt` — asserts keyboardRequested flag behavior (RELY-01)

---

## Manual-Only Verifications

| Behavior | Requirement | Why Manual | Test Instructions |
|----------|-------------|------------|-------------------|
| Dark mode tile color switches without restart | APPEAR-01 | System UI mode toggle requires device interaction | Toggle dark mode in device Settings while app is foreground; verify tiles update immediately |
| 48dp touch targets on dense 10-letter grid | APPEAR-03 | Touch area overlap detection requires physical interaction | On 360dp device, type 10-letter word; attempt tapping each tile at its visual edge |
| Orientation preserves all tile positions and fixed status | RELY-01 | Rotation requires device/emulator orientation change | Fill all tiles with letters, fix 2 tiles, rotate; verify exact same state restored |

---

## Validation Sign-Off

- [ ] All tasks have `<automated>` verify or Wave 0 dependencies
- [ ] Sampling continuity: no 3 consecutive tasks without automated verify
- [ ] Wave 0 covers all MISSING references
- [ ] No watch-mode flags
- [ ] Feedback latency < 30s
- [ ] `nyquist_compliant: true` set in frontmatter

**Approval:** pending
