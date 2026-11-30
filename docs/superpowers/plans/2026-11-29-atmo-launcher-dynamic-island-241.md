# Atmo Launcher Dynamic Island 2.4.1 Implementation Plan

> **For agentic workers:** Use this plan task by task. Steps use checkbox syntax for tracking.

**Goal:** Replace Atmo's minimal island with the exact open-source core from Dynamic Island Android v2.4.1, branded Atmo Launcher and privacy tightened.

**Architecture:** Vendor the pinned upstream app and SDK sources into the existing Android app. Keep the current Android application ID and wallpaper code, expose wallpapers through the upstream Settings UI, and use the upstream accessibility overlay, notification parser and media tracker.

**Tech Stack:** Kotlin, Android Views, Android Accessibility/Notification Listener services, Gradle Android library module, JUnit/Robolectric.

**Spec:** `docs/superpowers/specs/2026-11-29-atmo-launcher-dynamic-island-241-design.md`

## Global Constraints

- Upstream source is pinned to tag `v2.4.1`, commit `c1c934f1091455d538e5453b3828e6dce1aa0129`.
- Keep `applicationId = com.personal.atmoisland` and display name `Atmo Launcher`.
- Keep `INTERNET`, `QUERY_ALL_PACKAGES`, and `SYSTEM_ALERT_WINDOW` out of the merged APK.
- Keep Accessibility `canRetrieveWindowContent=false`; never inspect notification text in logs.
- Notification Inbox persistence is opt-in and backup is disabled.
- Preserve the original MIT copyright and permission notice.

## Review Focus

- Camera cutout missing or padded by One UI; upstream geometry fallback/calibration still works.
- Notification access revoked; island listener and media tracker stop and no content remains active.
- Sensitive message received while locked; lock-screen privacy setting hides preview text.
- Inbox remains empty by default and only persists content after the user enables it.
- Existing Atmo wallpaper profiles still open from the new launcher.

---

### Task 1: Vendor pinned upstream core and SDK

**Files:**
- Copy: upstream `app/src/main/java/com/ajit/dynamicisland/**` into the app source set.
- Copy: upstream app resources/assets and `module-sdk/src/main/**`.
- Modify: `settings.gradle.kts`, `module-sdk/build.gradle.kts`, `app/build.gradle.kts`, app proguard rules.
- Create: `third_party/dynamic-island-android-v2.4.1/LICENSE` and source attribution.
- Copy: upstream core unit tests into the app test source set.

- [x] Add the library module and compatible dependencies, keeping the existing Compose/wallpaper dependencies.
- [x] Merge upstream resource names without replacing Atmo's launcher artwork.
- [x] Adapt only generated `R` references needed by the existing app namespace.
- [x] Run upstream core unit tests and compile the v31 release variant.

### Task 2: Make the upstream app Atmo Launcher and preserve Atmo wallpapers

**Files:**
- Modify: `app/src/main/AndroidManifest.xml`, app labels, `MainActivity.kt`, `SettingsTab.kt`.
- Remove: the prior custom island launcher, accessibility/listener services, and overlay code.

- [x] Make upstream `MainActivity` the only launcher activity and use `Atmo Launcher` as the visible app name.
- [x] Keep the upstream black theme and display-cutout positioning/calibration behavior.
- [x] Add a Settings entry that opens the existing Atmo `ProfilesActivity`.
- [x] Declare the upstream accessibility, notification listener, and Quick Settings tile; merge existing Samsung and wallpaper components.
- [x] Confirm the overlay is placed using display cutout geometry and can be disabled in upstream settings.

### Task 3: Tighten privacy defaults

**Files:**
- Modify: upstream `core/Prefs.kt`, `InboxStore.kt` if required, merged manifest backup policy.
- Test: `PrefsPrivacyDefaultsTest.kt`.

- [x] Write a test that asserts notification Inbox is disabled by default; run and confirm it fails.
- [x] Change the default to off while retaining explicit user opt-in and AES-GCM/Keystore storage.
- [x] Disable app backup and ensure the merged manifest does not request Internet access.
- [x] Inspect logs, notification parsing and module startup for notification content leaks or automatic network access.
- [x] Run the privacy-default test and all upstream/current JVM tests.

### Task 4: Build, verify and publish branch artifacts

- [x] Build API 31 and API 36 signed APKs with the existing release key.
- [x] Verify package, signature, permissions, source tag attribution and APK hashes.
- [x] Copy signed APKs/checksums into Downloads and `assets/` on `atmo-island-handoff`.
- [x] Update README/install/privacy notes, commit, and push the branch without changing `main` or creating a release.
