---
phase: 01-project-setup
plan: 01
subsystem: infra
tags: [android, gradle, kotlin, jetpack-compose, agp, version-catalog]

# Dependency graph
requires: []
provides:
  - Buildable Android Kotlin + Jetpack Compose project skeleton (AGP 9.2.0, Gradle 9.4.1)
  - libs.versions.toml as single source of truth for all dependency versions
  - Minimal MainActivity launching a Compose "Xword Helper" Text composable
  - Verified ./gradlew clean build green — SETUP-01 satisfied
affects: [02-code-quality, 03-grid-rendering, 04-tile-input, 05-drag-drop, 06-ocr, 07-release]

# Tech tracking
tech-stack:
  added:
    - AGP 9.2.0 (Android Gradle Plugin)
    - Gradle 9.4.1
    - Kotlin 2.3.0 (bundled in AGP 9 / Gradle 9.4.1)
    - org.jetbrains.kotlin.plugin.compose 2.3.0 (Compose Compiler Gradle plugin)
    - Compose BOM 2026.04.01 (material3, ui, ui-tooling-preview)
    - activity-compose 1.10.1
  patterns:
    - Version catalog (libs.versions.toml) for all dependency version management
    - AGP 9 built-in Kotlin pattern — no org.jetbrains.kotlin.android plugin
    - kotlin { compilerOptions {} } block instead of deprecated android.kotlinOptions {}
    - org.gradle.java.home in gradle.properties pointing at JBR for systems with JRE-only installs

key-files:
  created:
    - gradle/libs.versions.toml
    - settings.gradle.kts
    - build.gradle.kts
    - gradle.properties
    - .gitignore
    - gradle/wrapper/gradle-wrapper.properties
    - gradle/wrapper/gradle-wrapper.jar
    - gradlew
    - gradlew.bat
    - app/build.gradle.kts
    - app/proguard-rules.pro
    - app/src/main/AndroidManifest.xml
    - app/src/main/kotlin/com/example/xwordhelper/MainActivity.kt
    - local.properties (gitignored, machine-specific)
  modified:
    - .gitignore

key-decisions:
  - "Compose Compiler Gradle plugin (org.jetbrains.kotlin.plugin.compose 2.3.0) must be declared explicitly — AGP 9 ships Kotlin built-in but does NOT auto-wire the Compose compiler plugin for Kotlin 2.0+"
  - "org.gradle.java.home set to JetBrains Runtime (/home/maxs/.local/share/JetBrains/Toolbox/apps/pycharm/jbr) because system only has OpenJDK JRE (no javac); JBR provides full JDK with compiler"

patterns-established:
  - "Pattern: All Gradle dependency versions live exclusively in gradle/libs.versions.toml — no inline version strings in any .kts build file"
  - "Pattern: AGP 9 no-kotlin-android — the org.jetbrains.kotlin.android plugin is absent; Kotlin is bundled in AGP 9"
  - "Pattern: kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_11) } } — use this block, never android.kotlinOptions"

requirements-completed: [SETUP-01]

# Metrics
duration: ~70min (including SDK install wait and two build-fix iterations)
completed: 2026-05-21
---

# Phase 01 Plan 01: Android Project Skeleton Summary

**AGP 9.2.0 + Gradle 9.4.1 + Compose BOM 2026.04.01 skeleton with version catalog; ./gradlew clean build green and app-debug.apk (11MB) produced**

## Performance

- **Duration:** ~70 min (including Task 0 human SDK install wait and two build-fix iterations)
- **Started:** 2026-05-21T07:00:00Z
- **Completed:** 2026-05-21T08:38:00Z
- **Tasks:** 4 (Task 0: human-action, Tasks 1-3: auto)
- **Files modified:** 14

## Accomplishments

- Full Android Kotlin + Jetpack Compose project skeleton buildable from a clean checkout
- libs.versions.toml is the single source of truth for all versions (AGP, SDK levels, Compose BOM, activity-compose)
- Minimal MainActivity with a Text("Xword Helper") composable compiles and packages into an APK
- SETUP-01 requirement satisfied: `./gradlew clean build` exits 0 and produces `app/build/outputs/apk/debug/app-debug.apk`

## Task Commits

Each task was committed atomically:

1. **Task 1: Version catalog, settings, root build, gradle wrapper** - `7f72f06` (chore)
2. **Task 2: App module, manifest, MainActivity, local.properties** - `14b6c9d` (chore)
3. **Task 3: Build fixes — Compose Compiler plugin + JBR JDK path** - `6a9e12b` (feat)

## Files Created/Modified

- `gradle/libs.versions.toml` - Single source of truth for AGP, SDK levels, Compose BOM, activity-compose versions
- `settings.gradle.kts` - pluginManagement, dependencyResolutionManagement, include(":app")
- `build.gradle.kts` - Root build with android.application and kotlin.compose plugins (apply false)
- `gradle.properties` - JVM args, AndroidX opts, org.gradle.java.home pointing at JBR
- `.gitignore` - Android + JetBrains + macOS/Linux patterns; local.properties excluded
- `gradle/wrapper/gradle-wrapper.properties` - Pinned to Gradle 9.4.1
- `gradle/wrapper/gradle-wrapper.jar` - Gradle wrapper binary
- `gradlew` / `gradlew.bat` - Wrapper scripts (gradlew is executable)
- `app/build.gradle.kts` - AGP 9 app build: compose enabled, kotlin-compose plugin applied, JVM 11
- `app/src/main/AndroidManifest.xml` - Declares MainActivity as LAUNCHER activity
- `app/src/main/kotlin/com/example/xwordhelper/MainActivity.kt` - Minimal ComponentActivity with Text composable
- `app/proguard-rules.pro` - Empty placeholder (minify disabled in release for now)
- `local.properties` - sdk.dir=/home/maxs/Android/Sdk (gitignored, machine-specific)

## Decisions Made

- **Compose Compiler plugin must be explicit:** Despite the plan's research noting "AGP 9 ships Kotlin built-in (no kotlin-android needed)", the `org.jetbrains.kotlin.plugin.compose` plugin still needs to be declared separately. The built-in Kotlin means no `org.jetbrains.kotlin.android` plugin; it does NOT mean the Compose compiler plugin is automatic. Fixed by adding `kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version = "2.3.0" }` to libs.versions.toml and applying it at root (apply false) and in the app module.

- **JBR as Gradle JVM:** The system only has OpenJDK JRE (no `javac`), so Gradle's Java toolchain resolution failed with "does not provide the required capabilities: [JAVA_COMPILER]". The JetBrains Runtime bundled with PyCharm at `/home/maxs/.local/share/JetBrains/Toolbox/apps/pycharm/jbr` is a full JDK with `javac`. Set `org.gradle.java.home` in gradle.properties to this path. This is a machine-specific path but gradle.properties is committed — future developers on other machines may need to remove or update this property.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Missing Compose Compiler Gradle plugin for Kotlin 2.0+**
- **Found during:** Task 3 (Run gradlew build)
- **Issue:** Build failed: "Starting in Kotlin 2.0, the Compose Compiler Gradle plugin is required when compose is enabled." The plan's research correctly noted no `kotlin-android` plugin, but omitted the required `org.jetbrains.kotlin.plugin.compose` plugin.
- **Fix:** Added `kotlin-compose` entry to `[plugins]` in libs.versions.toml (version 2.3.0, matching Kotlin bundled in Gradle 9.4.1), added `alias(libs.plugins.kotlin.compose) apply false` to root build.gradle.kts, and `alias(libs.plugins.kotlin.compose)` to app/build.gradle.kts.
- **Files modified:** gradle/libs.versions.toml, build.gradle.kts, app/build.gradle.kts
- **Verification:** Build passes after applying the plugin
- **Committed in:** 6a9e12b (Task 3 commit)

**2. [Rule 1 - Bug] System OpenJDK JRE lacks javac — Gradle toolchain failure**
- **Found during:** Task 3 (second build attempt after fix 1)
- **Issue:** Build failed: "Toolchain installation '/usr/lib/jvm/java-21-openjdk-amd64' does not provide the required capabilities: [JAVA_COMPILER]". System packages only installed `openjdk-21-jre` and `openjdk-21-jre-headless`, not the full JDK.
- **Fix:** Set `org.gradle.java.home=/home/maxs/.local/share/JetBrains/Toolbox/apps/pycharm/jbr` in gradle.properties. The JetBrains Runtime (JBR) bundled with PyCharm is a full JDK that includes `javac`.
- **Files modified:** gradle.properties
- **Verification:** Build passes; `./gradlew clean build` exits 0 producing 11MB debug APK
- **Committed in:** 6a9e12b (Task 3 commit)

---

**Total deviations:** 2 auto-fixed (2 bugs found during build verification)
**Impact on plan:** Both fixes required to satisfy SETUP-01. No scope creep — no new features, only correcting the build configuration to match the actual runtime environment.

## Issues Encountered

- The plan research referenced AGP 9 "shipping Kotlin built-in" but this only means the `org.jetbrains.kotlin.android` plugin is not needed — the Compose compiler plugin is a separate concern and always needs explicit declaration for Kotlin 2.0+.
- The machine-specific JBR path in gradle.properties (`org.gradle.java.home`) will need updating for other developer machines. Alternative approaches: install `openjdk-21-jdk` via apt, or remove this property and rely on `JAVA_HOME` being set in the environment.

## Known Stubs

- `MainActivity.kt` `Placeholder()` composable: hardcoded `Text("Xword Helper")` with no real UI. This is intentional — the plan explicitly deferred full UI to Phase 3. The stub is the plan's goal, not a deficiency.

## Next Phase Readiness

- Build infrastructure complete; Plan 02 (code quality: ktlint, detekt) can proceed immediately
- The `org.gradle.java.home` machine-specific path in gradle.properties should be reviewed — other developers may need to install `openjdk-21-jdk` or set `JAVA_HOME` instead
- No test source sets created — Plan 03 adds testing infrastructure

---
*Phase: 01-project-setup*
*Completed: 2026-05-21*
