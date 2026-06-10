---
phase: 3
slug: grid-rendering
status: draft
nyquist_compliant: false
wave_0_complete: false
created: 2026-06-01
---

# Phase 3 — Validation Strategy

> Per-phase validation contract for feedback sampling during execution.

---

## Test Infrastructure

| Property | Value |
|----------|-------|
| **Framework** | JUnit 4 (JVM unit tests) + Compose UI testing (androidTest) |
| **Config file** | `app/build.gradle.kts` — test dependencies already wired |
| **Quick run command** | `./gradlew testDebugUnitTest` |
| **Full suite command** | `./gradlew testDebugUnitTest connectedDebugAndroidTest` |
| **Estimated runtime** | ~10s (unit) / ~60s (instrumented, requires emulator) |

---

## Sampling Rate

- **After every task commit:** Run `./gradlew testDebugUnitTest`
- **After every plan wave:** Run `./gradlew testDebugUnitTest` (connectedAndroidTest if emulator available)
- **Before `/gsd:verify-work`:** Full suite must be green
- **Max feedback latency:** 15 seconds (unit tests only)

---

## Per-Task Verification Map

| Task ID | Plan | Wave | Requirement | Test Type | Automated Command | File Exists | Status |
|---------|------|------|-------------|-----------|-------------------|-------------|--------|
| 03-01-01 | 01 | 0 | GRID-01 | unit | `./gradlew testDebugUnitTest` | ❌ W0 | ⬜ pending |
| 03-01-02 | 01 | 0 | GRID-02 | instrumented | `./gradlew connectedDebugAndroidTest` | ❌ W0 | ⬜ pending |
| 03-01-03 | 01 | 1 | GRID-01 | unit | `./gradlew testDebugUnitTest` | ⬜ post-W0 | ⬜ pending |
| 03-02-01 | 02 | 1 | GRID-02 | instrumented | `./gradlew connectedDebugAndroidTest` | ⬜ post-W0 | ⬜ pending |

*Status: ⬜ pending · ✅ green · ❌ red · ⚠️ flaky*

---

## Wave 0 Requirements

- [ ] `app/src/test/java/com/example/xwordhelper/ParseWordLengthsTest.kt` — JVM unit tests for GRID-01 parsing (RED before GREEN)
- [ ] `app/src/androidTest/java/com/example/xwordhelper/GridScreenTest.kt` — Compose UI tests for GRID-02 rendering (RED before GREEN)

*Per Phase 1 TDD conventions: tests must be written RED (failing) before any implementation code.*

---

## Manual-Only Verifications

| Behavior | Requirement | Why Manual | Test Instructions |
|----------|-------------|------------|-------------------|
| Visual tile sizing adapts to screen width | GRID-02 | Dynamic sizing formula (screenWidth/longestWord clamped 48-72dp) requires visual inspection | Launch app, enter "7,3", verify tiles fill width proportionally |
| Fixed tile green color renders correctly | GRID-02 | Color accuracy requires visual comparison | Enter word, long-press a tile to fix, verify Color(0xFFC8E6C9) background |

---

## Validation Sign-Off

- [ ] All tasks have `<automated>` verify or Wave 0 dependencies
- [ ] Sampling continuity: no 3 consecutive tasks without automated verify
- [ ] Wave 0 covers all MISSING references
- [ ] No watch-mode flags
- [ ] Feedback latency < 15s
- [ ] `nyquist_compliant: true` set in frontmatter

**Approval:** pending
