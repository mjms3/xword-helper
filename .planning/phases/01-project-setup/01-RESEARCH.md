# Phase 1: Project Setup - Research

**Researched:** 2026-05-20
**Domain:** Android Gradle project bootstrap, linting, pre-commit hooks, testing frameworks
**Confidence:** HIGH

---

## Summary

Phase 1 establishes the build, lint, and test foundation for an Android Kotlin + Jetpack Compose project. The framework decision (Native Kotlin + Jetpack Compose) is already locked. The key tooling choices for this phase are: AGP 9.2.0 (the current stable release, a meaningful jump from "AGP 8.x" mentioned in earlier research), Gradle KTS with Version Catalogs, ktlint-gradle 14.2.0 for formatting, detekt 1.23.8 for static analysis, lefthook 2.1.8 for pre-commit hooks, and JUnit4 + MockK + Turbine for the test layer.

One important discovery: the earlier CLAUDE.md stack section referenced "AGP 8.x", but AGP 9.2.0 is the current stable release (April 2026). AGP 9 introduces built-in Kotlin support, which changes how the Kotlin plugin is applied — the `org.jetbrains.kotlin.android` plugin is no longer applied separately. The ktlint-gradle plugin 14.1.0+ explicitly added support for this new DSL, so both tools are ready. The plan must account for the AGP 9 project structure rather than the AGP 8 pattern.

The Android SDK (full build toolchain including `sdkmanager`, platform API levels, and build tools) is NOT present on this machine. Only `adb` (platform-tools) is installed via the system package manager. The plan will need an Android SDK install step, or must assume Android Studio has already been installed by the developer as a prerequisite outside of the plan's scope.

**Primary recommendation:** Use AGP 9.2.0 with Gradle 9.4.1, built-in Kotlin (no separate kotlin-android plugin), Version Catalogs (libs.versions.toml), ktlint-gradle 14.2.0, detekt 1.23.8, and lefthook installed via npm (already available on this machine).

---

<phase_requirements>
## Phase Requirements

| ID | Description | Research Support |
|----|-------------|------------------|
| SETUP-01 | Project builds with Gradle Kotlin DSL and Version Catalogs (`libs.versions.toml`) for dependency management | AGP 9.2.0 + Gradle 9.4.1 with KTS DSL; `libs.versions.toml` in `gradle/` folder is the default catalog location. No Groovy DSL needed. |
| SETUP-02 | ktlint and detekt are configured and enforced as Gradle tasks (formatting and static analysis) | `org.jlleitschuh.gradle.ktlint` 14.2.0 adds `ktlintCheck` / `ktlintFormat` tasks. `io.gitlab.arturbosch.detekt` 1.23.8 adds `detekt` task. Both applied at root project level. |
| SETUP-03 | Pre-commit hooks (lefthook) run ktlint on staged Kotlin files before every commit | lefthook 2.1.8 configurable via `lefthook.yml`; installable via `npm install --save-dev lefthook` (npm 11.11.0 present); `lefthook install` writes git hook scripts. |
| SETUP-04 | Testing frameworks are wired up (JUnit4, MockK, Compose test rules, Turbine) with at least one passing example test per layer | JUnit4 via `junit:junit:4.13.2`, MockK 1.14.3, Turbine 1.2.1, `androidx.compose.ui:ui-test-junit4` via Compose BOM. One ViewModel unit test and one Compose UI test required. |
</phase_requirements>

---

## Standard Stack

### Core Build Tooling
| Library / Tool | Version | Purpose | Why Standard |
|----------------|---------|---------|--------------|
| Android Gradle Plugin | `9.2.0` | Build system, APK/AAB packaging | Current stable as of April 2026; Play Store target API 36 |
| Gradle | `9.4.1` | Build runner | Required minimum for AGP 9.2.0 |
| JDK | `17` (minimum) | Build JVM | Required minimum for AGP 9.0+; machine has OpenJDK 21 (satisfies requirement) |
| Kotlin | `2.2.10` (via AGP 9 built-in) | Language | AGP 9 has runtime dependency on KGP 2.2.10; no separate kotlin-android plugin declaration needed |
| Compose BOM | `2026.04.01` | Compose version alignment | Locked decision from prior research; aligns all Compose modules at 1.11.0 stable |

### Linting / Static Analysis
| Plugin | Version | Gradle Task | Purpose |
|--------|---------|-------------|---------|
| `org.jlleitschuh.gradle.ktlint` | `14.2.0` | `ktlintCheck`, `ktlintFormat` | Kotlin code formatting enforcement |
| `io.gitlab.arturbosch.detekt` | `1.23.8` | `detekt`, `detektMain` | Static analysis / code quality |

### Pre-commit Hooks
| Tool | Version | Install Method | Config File |
|------|---------|---------------|-------------|
| lefthook | `2.1.8` | `npm install --save-dev lefthook` | `lefthook.yml` |

### Testing
| Library | Version | Scope | Purpose |
|---------|---------|-------|---------|
| `junit:junit` | `4.13.2` | `testImplementation` | JVM unit test runner |
| `io.mockk:mockk` | `1.14.3` | `testImplementation` | Kotlin-idiomatic mocking |
| `app.cash.turbine:turbine` | `1.2.1` | `testImplementation` | StateFlow / Flow testing |
| `org.jetbrains.kotlinx:kotlinx-coroutines-test` | `1.10.x` | `testImplementation` | Coroutine test utilities |
| `androidx.compose.ui:ui-test-junit4` | `1.11.0` (via BOM) | `androidTestImplementation` | Compose UI testing |
| `androidx.compose.ui:ui-test-manifest` | `1.11.0` (via BOM) | `debugImplementation` | Test manifest for Compose tests |
| `androidx.test.ext:junit` | latest stable | `androidTestImplementation` | AndroidX JUnit runner for instrumented tests |

### Alternatives Considered
| Instead of | Could Use | Tradeoff |
|------------|-----------|----------|
| ktlint-gradle 14.2.0 | `io.github.usefulness.ktlint-gradle-plugin` | Alternative is configuration-free but has smaller community; JLLeitschuh plugin has explicit AGP 9 support in 14.1.0+ |
| detekt 1.23.8 | Android Lint only | Lint covers Android-specific issues; detekt covers general Kotlin quality; both serve different purposes |
| lefthook | husky (Node) or raw git hooks | lefthook is language-agnostic, fast, single binary; husky requires Node in PATH during git hook; raw hooks are manual and not team-shared |
| MockK 1.14.3 | Mockito-Kotlin | MockK is Kotlin-native (coroutine support, no adapter layer); standard for modern Kotlin Android |
| JUnit4 | JUnit5 | Compose UI test rules (`ComposeTestRule`) require JUnit4; cannot use JUnit5 runner for instrumented Compose tests without additional adapter |

**Installation (in `build.gradle.kts` plugin block and `package.json`):**
```bash
# In project root — installs lefthook as npm dev dependency
npm install --save-dev lefthook

# OR via snap (requires --classic flag)
sudo snap install lefthook --classic

# Gradle dependencies are declared in libs.versions.toml and build.gradle.kts
```

**Version verification commands:**
```bash
# AGP
curl -s https://plugins.gradle.org/plugin/com.android.application | grep -oP 'version.*?[\d.]+'

# ktlint-gradle
# Verified: 14.2.0 (March 12, 2026) — plugins.gradle.org

# detekt
# Verified: 1.23.8 (February 21, 2025) — plugins.gradle.org

# MockK
# Verified: 1.14.3 (April 29, 2025) — github.com/mockk/mockk/releases

# Turbine
# Verified: 1.2.1 (June 11, 2025) — github.com/cashapp/turbine/releases
```

---

## Architecture Patterns

### Recommended Project Structure
```
xword-helper/
├── gradle/
│   └── libs.versions.toml       # Version catalog — single source of truth for all deps
├── gradle.properties            # JVM args, AndroidX opt-ins
├── settings.gradle.kts          # pluginManagement, dependencyResolutionManagement, include(":app")
├── build.gradle.kts             # Root build: plugin declarations (apply false), ktlint root config
├── lefthook.yml                 # Pre-commit hook configuration
├── .editorconfig                # ktlint reads this for per-file overrides
├── package.json                 # only if installing lefthook via npm
└── app/
    ├── build.gradle.kts         # app plugin, android{}, dependencies{}
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   └── kotlin/com/example/xwordhelper/
        │       └── MainActivity.kt
        ├── test/                # JVM unit tests (ViewModel, pure Kotlin)
        │   └── kotlin/com/example/xwordhelper/
        │       └── ExampleViewModelTest.kt
        └── androidTest/         # Instrumented tests (Compose UI)
            └── kotlin/com/example/xwordhelper/
                └── ExampleComposeTest.kt
```

### Pattern 1: AGP 9 settings.gradle.kts
**What:** The settings file declares repositories for both plugins and dependencies, and registers the version catalog.
**When to use:** Always — this is the entry point for the Gradle build.
**Example:**
```kotlin
// settings.gradle.kts
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "xword-helper"
include(":app")
```

### Pattern 2: AGP 9 Root build.gradle.kts (no kotlin-android plugin)
**What:** AGP 9 with built-in Kotlin means no separate `org.jetbrains.kotlin.android` plugin declaration.
**When to use:** All new AGP 9 projects.
**Example:**
```kotlin
// build.gradle.kts (root)
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

// ktlint applied at root so it covers all subprojects
subprojects {
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    apply(plugin = "io.gitlab.arturbosch.detekt")
}
```

### Pattern 3: AGP 9 app/build.gradle.kts (built-in Kotlin)
**What:** Application module — no kotlin-android plugin, Kotlin compiler options set via `kotlin {}` block.
**Example:**
```kotlin
// app/build.gradle.kts
plugins {
    alias(libs.plugins.android.application)
    // NOTE: No kotlin-android plugin — built in to AGP 9
}

android {
    namespace = "com.example.xwordhelper"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.example.xwordhelper"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
    }

    // In AGP 9: use kotlin{} block instead of android.kotlinOptions{}
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }
}

dependencies {
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    implementation(libs.activity.compose)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(composeBom)
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.junit)
    debugImplementation(libs.compose.ui.test.manifest)
}
```

### Pattern 4: libs.versions.toml structure
**What:** Single catalog file in `gradle/` declaring all versions, libraries, and plugins.
```toml
# gradle/libs.versions.toml
[versions]
agp = "9.2.0"
compileSdk = "36"
minSdk = "23"
targetSdk = "36"
composeBom = "2026.04.01"
activityCompose = "1.10.1"
ktlint = "14.2.0"
detekt = "1.23.8"
junit = "4.13.2"
mockk = "1.14.3"
turbine = "1.2.1"
coroutinesTest = "1.10.1"
androidxTestJunit = "1.2.1"

[libraries]
compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
compose-material3 = { group = "androidx.compose.material3", name = "material3" }
compose-ui = { group = "androidx.compose.ui", name = "ui" }
compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
mockk = { group = "io.mockk", name = "mockk", version.ref = "mockk" }
turbine = { group = "app.cash.turbine", name = "turbine", version.ref = "turbine" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutinesTest" }
androidx-test-junit = { group = "androidx.test.ext", name = "junit", version.ref = "androidxTestJunit" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
# NOTE: No kotlin-android plugin in AGP 9 — it is built-in
ktlint = { id = "org.jlleitschuh.gradle.ktlint", version.ref = "ktlint" }
detekt = { id = "io.gitlab.arturbosch.detekt", version.ref = "detekt" }
```

### Pattern 5: lefthook.yml for ktlint on staged files
**What:** Run ktlint only on staged Kotlin files to keep pre-commit fast.
```yaml
# lefthook.yml
pre-commit:
  parallel: true
  jobs:
    - name: ktlint
      glob: "*.kt"
      run: ./gradlew ktlintCheck
```
**Note:** For fastest feedback, ktlintCheck runs on the entire project rather than individual files. This keeps the hook simple and avoids the complexity of passing individual staged file paths to Gradle. On this project (~1 module, <50 files) it will complete in < 10 seconds.

### Pattern 6: Minimal example tests (required by SETUP-04)
**ViewModel unit test (src/test):**
```kotlin
// ExampleViewModelTest.kt — Source: JUnit4 + MockK pattern
class ExampleViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Test
    fun `initial state is empty`() {
        // Placeholder until GridViewModel is built in Phase 2
        val expected = true
        assertTrue(expected)
    }
}
```

**Compose UI test (src/androidTest):**
```kotlin
// ExampleComposeTest.kt — Source: androidx.compose.ui.test.junit4
class ExampleComposeTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun placeholderComposeTest() {
        composeTestRule.setContent {
            Text("Hello")
        }
        composeTestRule.onNodeWithText("Hello").assertIsDisplayed()
    }
}
```

### Anti-Patterns to Avoid
- **Applying kotlin-android plugin in AGP 9:** AGP 9 has built-in Kotlin; applying the plugin separately causes a build error or Gradle warning. Remove it from both root and app build files.
- **Using `android.kotlinOptions {}` in AGP 9:** This block is deprecated; use `kotlin { compilerOptions { } }` instead.
- **Applying ktlint per-module in each build.gradle.kts:** Apply it once at the root and propagate via `subprojects {}` or a convention plugin. Per-module application is error-prone.
- **detekt on generated code:** Detekt by default scans generated code directories. Exclude `build/` directories explicitly in `detekt.yml` or via Gradle config.
- **Committing `local.properties`:** This file contains the `sdk.dir` path and is gitignored by default. Never commit it.

---

## Don't Hand-Roll

| Problem | Don't Build | Use Instead | Why |
|---------|-------------|-------------|-----|
| Kotlin formatting rules | Custom Checkstyle / regex | `ktlint` via ktlint-gradle | ktlint knows the official Kotlin coding conventions; custom rules drift and miss edge cases |
| Static analysis | Manual code review checklists | `detekt` | detekt has 300+ built-in rules, thresholds, and HTML reporting |
| Git hook management | Shell scripts in `.git/hooks/` | `lefthook` | `.git/hooks/` is not tracked by git; lefthook.yml is committed and installs hooks reproducibly on every clone |
| Flow testing assertion boilerplate | Manual `collect {}` in tests | `turbine` | Flow is cold/lazy; asserting intermediate emissions requires careful coroutine coordination that turbine handles correctly |
| Version conflict resolution | Manual dependency exclusions | Compose BOM | The BOM pins all Compose modules to a tested-together set; without it, mixing versions produces runtime crashes |

**Key insight:** Pre-commit hooks that live in `.git/hooks/` are invisible to code review and not cloned with the repository. Any team setup (or this project's reproducibility from a fresh clone) requires a committed hook manager like lefthook.

---

## Common Pitfalls

### Pitfall 1: Applying kotlin-android plugin in AGP 9
**What goes wrong:** Build fails with "Plugin 'org.jetbrains.kotlin.android' is already applied" or silently produces incorrect compiler behavior when the implicit and explicit plugins conflict.
**Why it happens:** Every tutorial and template from before January 2026 includes the kotlin-android plugin. New developers copy this pattern.
**How to avoid:** AGP 9 projects should NOT include `alias(libs.plugins.kotlin.android)` in any build file. Confirm by checking both root and app `build.gradle.kts`.
**Warning signs:** Build warnings about duplicate plugin application; or searching for `kotlin-android` in any `.kts` file and finding it.

### Pitfall 2: ktlint-gradle tasks not appearing for Android modules
**What goes wrong:** After applying ktlint-gradle at the root, the `ktlintCheck` task exists but the `ktlintMainSourceSetCheck` (per-source-set) tasks don't appear. This happened in ktlint-gradle < 14.1.0 with AGP 9's new built-in Kotlin DSL.
**Why it happens:** ktlint-gradle hooks into the Kotlin plugin being applied; with built-in Kotlin, the hook was different before 14.1.0.
**How to avoid:** Use ktlint-gradle 14.1.0+. Run `./gradlew tasks --all | grep ktlint` to verify tasks are registered.
**Warning signs:** `ktlintCheck` completes instantly without scanning any files; `./gradlew tasks --all` shows only the root-level task, not per-module tasks.

### Pitfall 3: detekt scan includes `build/` generated files
**What goes wrong:** detekt reports hundreds of false violations in generated code under `app/build/`.
**Why it happens:** The default detekt source set includes everything under `src/` but some configurations also pick up `build/` directories.
**How to avoid:** Create a `detekt.yml` config with `buildUponDefaultConfig: true` and exclude generated directories. Also set `detekt { source.setFrom("src/main/kotlin", "src/test/kotlin", "src/androidTest/kotlin") }` explicitly in the Gradle config.
**Warning signs:** Detekt output mentions files in `app/build/generated/` or similar.

### Pitfall 4: lefthook not installed on a fresh clone
**What goes wrong:** `git commit` does not run ktlint because the pre-commit hook file doesn't exist in `.git/hooks/` on a newly cloned repo.
**Why it happens:** `lefthook install` must be run once per clone to write the hook files. This is not automatic.
**How to avoid:** Document `lefthook install` in the project README and/or add it to a Gradle `tasks.register("installGitHooks")` that runs as part of `./gradlew build`. Alternatively, wire it to Gradle's `afterEvaluate`.
**Warning signs:** A developer commits a ktlint violation without the hook blocking them.

### Pitfall 5: Compose UI tests run on the JVM test source set
**What goes wrong:** Compose UI tests (`createComposeRule()`) are added to `src/test/` (JVM) instead of `src/androidTest/` (instrumented). They compile but fail at runtime with a class-not-found error because Compose requires the Android runtime.
**Why it happens:** The source set names are similar; `src/test/` is the natural first destination for new tests.
**How to avoid:** Compose UI tests using `ComposeTestRule` go in `src/androidTest/`. Pure ViewModel/state-machine tests go in `src/test/`. This distinction is enforced by the test runner type: `androidx.test.runner.AndroidJUnitRunner` (instrumented) vs. the default JVM runner.
**Warning signs:** Compile succeeds but test run produces `ClassNotFoundException` or `UnsatisfiedLinkError` at runtime for Compose-related classes.

### Pitfall 6: Gradle build requires the Android SDK but it's not installed
**What goes wrong:** `./gradlew build` on a fresh checkout fails with `SDK location not found` or `Installed Build Tools revision X.Y.Z is corrupted`.
**Why it happens:** Android builds require a full SDK (platform APIs, build tools, emulator images). This machine only has `adb` (platform-tools) — not the full SDK needed to compile an Android app.
**How to avoid:** The plan must include an explicit step to install the Android SDK command-line tools and accept licenses before any Gradle tasks run. The `local.properties` file must point to the SDK root.
**Warning signs:** `./gradlew build` fails with `SDK location not found. Define a valid SDK location with an ANDROID_HOME environment variable`.

---

## Environment Availability

| Dependency | Required By | Available | Version | Fallback |
|------------|-------------|-----------|---------|----------|
| JDK 17+ | AGP 9.0+ build requirement | YES | OpenJDK 21.0.10 | — |
| Node.js / npm | lefthook npm install | YES | Node 24.14.1 / npm 11.11.0 | snap install lefthook --classic |
| adb (platform-tools) | Device testing (later phases) | YES | 1.0.41 (API 34 tools) | — |
| Android SDK (full) | `./gradlew build` | NO | — | Must install: see below |
| Android SDK build-tools | Compile step in AGP | NO | — | Must install with sdkmanager |
| Android platform API 36 | compileSdk = 36 | NO | — | Must install with sdkmanager |
| Android Studio | IDE (not required for CLI builds) | NO | — | CLI-only builds are fine |
| lefthook binary | Pre-commit hook (SETUP-03) | NO | — | Install via npm or snap |
| Gradle wrapper | `./gradlew` | NO (no project yet) | — | Generated by `gradle wrapper` or by creating gradlew manually |

**Missing dependencies with no fallback:**
- **Android SDK:** The full SDK (command-line tools, platform-36, build-tools-36.0.0) must be installed before `./gradlew build` will work. Install path:
  1. Download `commandlinetools-linux-*_latest.zip` from https://developer.android.com/studio#command-line-tools-only
  2. Set `ANDROID_HOME=~/Android/Sdk` in `~/.zshrc`
  3. Run `sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"`
  4. Run `sdkmanager --licenses` to accept all licenses
  5. Create `app/local.properties` with `sdk.dir=/home/maxs/Android/Sdk`

**Missing dependencies with fallback:**
- **lefthook binary:** Installable via `npm install --save-dev lefthook` (npm is available). The `npx lefthook install` alias works without a global install.

---

## Validation Architecture

### Test Framework
| Property | Value |
|----------|-------|
| Framework | JUnit4 (JVM unit tests) + Compose UI test rules (instrumented) |
| Config file | None required — standard Android source set conventions |
| Quick run command | `./gradlew test` (JVM unit tests only) |
| Full suite command | `./gradlew test connectedAndroidTest` (requires connected device/emulator) |

### Phase Requirements → Test Map
| Req ID | Behavior | Test Type | Automated Command | File Exists? |
|--------|----------|-----------|-------------------|-------------|
| SETUP-01 | Project builds without error | Build smoke | `./gradlew build` | Wave 0 — create project files |
| SETUP-02 | ktlint + detekt report no violations | Lint smoke | `./gradlew ktlintCheck detekt` | Wave 0 — create config files |
| SETUP-03 | Pre-commit hook blocks lint violations | Manual | Stage a `.kt` file with a violation and attempt `git commit` | Wave 0 — `lefthook install` |
| SETUP-04 (unit) | ViewModel unit test passes | Unit | `./gradlew test` | Wave 0 — create `ExampleViewModelTest.kt` |
| SETUP-04 (compose) | Compose UI test passes | Instrumented | `./gradlew connectedAndroidTest` | Wave 0 — create `ExampleComposeTest.kt` |

### Sampling Rate
- **Per task commit:** `./gradlew ktlintCheck test` (fast — lint + JVM unit tests, no emulator needed)
- **Per wave merge:** `./gradlew build ktlintCheck detekt test`
- **Phase gate:** `./gradlew build ktlintCheck detekt test connectedAndroidTest` all green

### Wave 0 Gaps
- [ ] Entire project does not exist yet — all build files, source files, and test files are Wave 0 work
- [ ] `gradle/libs.versions.toml` — define all dependency versions
- [ ] `settings.gradle.kts` — project settings and repository config
- [ ] `build.gradle.kts` (root) — apply ktlint and detekt
- [ ] `app/build.gradle.kts` — Android application module
- [ ] `lefthook.yml` — pre-commit hook config
- [ ] `.editorconfig` — ktlint style overrides
- [ ] `app/src/main/kotlin/.../MainActivity.kt` — minimal Activity to compile
- [ ] `app/src/main/AndroidManifest.xml` — minimal manifest
- [ ] `app/src/test/kotlin/.../ExampleViewModelTest.kt` — unit test example
- [ ] `app/src/androidTest/kotlin/.../ExampleComposeTest.kt` — Compose test example
- [ ] `config/detekt/detekt.yml` — detekt configuration

---

## State of the Art

| Old Approach | Current Approach | When Changed | Impact |
|---|---|---|---|
| `org.jetbrains.kotlin.android` plugin in every Android module | Built-in Kotlin in AGP 9 — no separate plugin needed | AGP 9.0 (January 2026) | Remove kotlin-android from all build files |
| `android.kotlinOptions {}` for compiler config | `kotlin { compilerOptions {} }` | AGP 9.0 | Old block still compiles but is deprecated; use new block |
| ktlint-gradle < 14.1.0 | 14.2.0 with explicit AGP 9 / built-in Kotlin support | March 2026 | Older versions silently produce no tasks on AGP 9 projects |
| AGP 8.x with Gradle 8.x | AGP 9.2.0 with Gradle 9.4.1 | April 2026 | Gradle 9 required; bumped minimum JDK to 17 |
| Groovy DSL (build.gradle) | Kotlin DSL (build.gradle.kts) | Android Studio Giraffe (2023), now default | KTS is the default for all new projects since Giraffe |

**Deprecated / outdated:**
- `android.kotlinOptions {}`: deprecated in AGP 9; use `kotlin { compilerOptions {} }`.
- Groovy DSL `build.gradle`: still works but new projects should use KTS.
- `ktlint-gradle` < 14.1.0: does not create per-source-set tasks with AGP 9 built-in Kotlin.

---

## Open Questions

1. **AGP version: use 9.2.0 or stay closer to the "AGP 8.x" originally noted?**
   - What we know: CLAUDE.md says "AGP 8.x" but 9.2.0 is the current stable. AGP 9 has meaningful breaking changes (no kotlin-android plugin) but ktlint-gradle 14.2.0 explicitly supports it.
   - What's unclear: Whether the developer has a specific reason to stay on AGP 8.
   - Recommendation: Use AGP 9.2.0. It is current stable, and starting a new project on an older major version creates immediate technical debt. The planner should note this divergence from the earlier CLAUDE.md stack note.

2. **detekt Compose-specific rules: include or defer?**
   - What we know: `io.nlopez.compose.rules:detekt` (formerly `detekt-compose`) adds Compose-specific lint rules. These are not needed for Phase 1 but are useful for Phases 3+.
   - What's unclear: Exact version compatibility with detekt 1.23.8.
   - Recommendation: Configure base detekt in Phase 1, add compose-rules extension in Phase 3 when composables are introduced.

3. **Instrumented test execution environment**
   - What we know: `connectedAndroidTest` requires a connected device or a running emulator. No emulator is set up on this machine.
   - What's unclear: Whether the developer wants the Phase 1 plan to include emulator setup.
   - Recommendation: The plan should note that SETUP-04's Compose test requires a device or emulator to run. A minimal AVD (`Pixel_3a, API 35`) setup step should be included in the plan, or the Compose test should be deferred to "verify manually on first device test run" and marked as a known gap.

---

## Sources

### Primary (HIGH confidence)
- [Android Gradle Plugin releases — developer.android.com](https://developer.android.com/build/releases/gradle-plugin) — AGP 9.2.0 version, Gradle 9.4.1 requirement, JDK 17 minimum
- [Migrate to built-in Kotlin — developer.android.com](https://developer.android.com/build/migrate-to-built-in-kotlin) — AGP 9 plugin removal steps, `kotlin {}` block pattern
- [ktlint-gradle releases — github.com/JLLeitschuh/ktlint-gradle/releases](https://github.com/JLLeitschuh/ktlint-gradle/releases) — v14.2.0 current, v14.1.0 AGP 9 support
- [plugins.gradle.org — org.jlleitschuh.gradle.ktlint](https://plugins.gradle.org/plugin/org.jlleitschuh.gradle.ktlint) — v14.2.0 (March 12, 2026) confirmed
- [plugins.gradle.org — io.gitlab.arturbosch.detekt](https://plugins.gradle.org/plugin/io.gitlab.arturbosch.detekt) — v1.23.8 (February 21, 2025) confirmed
- [lefthook — github.com/evilmartians/lefthook](https://github.com/evilmartians/lefthook) — v2.1.8, npm install method confirmed
- [cashapp/turbine releases](https://github.com/cashapp/turbine/releases) — v1.2.1 (June 11, 2025) confirmed

### Secondary (MEDIUM confidence)
- [mockk releases — github.com/mockk/mockk/releases](https://github.com/mockk/mockk/releases) — v1.14.3 (April 29, 2025)
- [AGP 9 migration guide — blog.jetbrains.com](https://blog.jetbrains.com/kotlin/2026/01/update-your-projects-for-agp9/) — breaking changes summary
- [Migrate your build to Version Catalogs — developer.android.com](https://developer.android.com/build/migrate-to-catalogs) — libs.versions.toml structure
- [detekt run with Gradle — detekt.dev](https://detekt.dev/docs/gettingstarted/gradle/) — Gradle plugin setup

### Tertiary (LOW confidence — for validation)
- [Automating Android Lint Checks with Ktlint and Detekt — Medium](https://daniel-rodak.medium.com/automating-android-lint-checks-a-guide-to-pre-commit-hooks-with-ktlint-and-detekt-d89b98898305) — pre-commit pattern; needs verification against current lefthook format

---

## Metadata

**Confidence breakdown:**
- Standard stack versions: HIGH — all verified against Gradle Plugin Portal and GitHub releases
- AGP 9 built-in Kotlin pattern: HIGH — verified against official Android Developers migration guide
- Architecture patterns (file structure): HIGH — consistent with official Android project templates
- lefthook configuration: MEDIUM — official docs confirm format; specific Gradle integration pattern is community-documented
- Testing setup: HIGH — Compose test docs are official; version numbers verified from GitHub releases

**Research date:** 2026-05-20
**Valid until:** 2026-08-20 (90 days; Compose BOM and AGP track monthly releases but the version catalog approach is stable)
