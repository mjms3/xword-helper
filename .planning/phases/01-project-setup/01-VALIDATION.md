---
phase: 1
slug: project-setup
status: draft
nyquist_compliant: false
wave_0_complete: false
created: 2026-05-20
---

# Phase 1 — Validation Strategy

> Per-phase validation contract for feedback sampling during execution.

---

## Test Infrastructure

| Property | Value |
|----------|-------|
| **Framework** | JUnit4 (JVM unit tests) + Compose UI test rules (instrumented) |
| **Config file** | None required — standard Android source set conventions |
| **Quick run command** | `./gradlew ktlintCheck test` |
| **Full suite command** | `./gradlew build ktlintCheck detekt test connectedAndroidTest` |
| **Estimated runtime** | ~30 seconds (quick) / ~5 min (full with emulator) |

---

## Sampling Rate

- **After every task commit:** Run `./gradlew ktlintCheck test`
- **After every plan wave:** Run `./gradlew build ktlintCheck detekt test`
- **Before `/gsd:verify-work`:** Full suite must be green (`./gradlew build ktlintCheck detekt test connectedAndroidTest`)
- **Max feedback latency:** 30 seconds (quick), 300 seconds (full with emulator)

---

## Per-Task Verification Map

| Task ID | Plan | Wave | Requirement | Test Type | Automated Command | File Exists | Status |
|---------|------|------|-------------|-----------|-------------------|-------------|--------|
| 1-01-01 | 01 | 0 | SETUP-01 | Build smoke | `./gradlew build` | ❌ W0 | ⬜ pending |
| 1-01-02 | 01 | 0 | SETUP-02 | Lint smoke | `./gradlew ktlintCheck detekt` | ❌ W0 | ⬜ pending |
| 1-01-03 | 01 | 0 | SETUP-03 | Manual | Stage `.kt` with violation, attempt `git commit` | ❌ W0 | ⬜ pending |
| 1-01-04 | 01 | 0 | SETUP-04 | Unit | `./gradlew test` | ❌ W0 | ⬜ pending |
| 1-01-05 | 01 | 0 | SETUP-04 | Instrumented | `./gradlew connectedAndroidTest` | ❌ W0 | ⬜ pending |

*Status: ⬜ pending · ✅ green · ❌ red · ⚠️ flaky*

---

## Wave 0 Requirements

- [ ] `gradle/libs.versions.toml` — all dependency versions (AGP 9.2.0, Compose BOM 2026.04.01, ktlint-gradle 14.2.0, detekt 1.23.8, junit 4.13.2, mockk 1.14.3, turbine 1.2.1)
- [ ] `settings.gradle.kts` — project settings, pluginManagement, dependencyResolutionManagement
- [ ] `build.gradle.kts` (root) — apply ktlint and detekt via subprojects block
- [ ] `app/build.gradle.kts` — Android application module, dependencies
- [ ] `app/src/main/AndroidManifest.xml` — minimal manifest
- [ ] `app/src/main/kotlin/com/example/xwordhelper/MainActivity.kt` — minimal Activity
- [ ] `app/src/test/kotlin/com/example/xwordhelper/ExampleViewModelTest.kt` — JUnit4 unit test example
- [ ] `app/src/androidTest/kotlin/com/example/xwordhelper/ExampleComposeTest.kt` — Compose UI test example
- [ ] `lefthook.yml` — pre-commit hook config
- [ ] `package.json` — lefthook npm dev dependency
- [ ] `.editorconfig` — ktlint style overrides
- [ ] `config/detekt/detekt.yml` — detekt configuration with build/ exclusions

---

## Manual-Only Verifications

| Behavior | Requirement | Why Manual | Test Instructions |
|----------|-------------|------------|-------------------|
| Pre-commit hook blocks lint violations | SETUP-03 | Requires a staged file with a violation and an actual `git commit` attempt | 1. Create a `.kt` file with a formatting violation (e.g. missing space after `fun`). 2. `git add` it. 3. Run `git commit -m "test"`. 4. Verify the commit is blocked with a ktlint error. |
| Compose UI test passes on device/emulator | SETUP-04 (compose) | `connectedAndroidTest` requires a connected Android device or running AVD | 1. Start AVD or connect device. 2. Run `./gradlew connectedAndroidTest`. 3. Verify `ExampleComposeTest.placeholderComposeTest` passes. |

---

## Validation Sign-Off

- [ ] All tasks have `<automated>` verify or Wave 0 dependencies
- [ ] Sampling continuity: no 3 consecutive tasks without automated verify
- [ ] Wave 0 covers all MISSING references
- [ ] No watch-mode flags
- [ ] Feedback latency < 30s (quick run)
- [ ] `nyquist_compliant: true` set in frontmatter

**Approval:** pending
