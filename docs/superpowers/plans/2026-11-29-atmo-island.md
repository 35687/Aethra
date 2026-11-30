# Atmo Island Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Convert the current Atmo Glass S26 launcher into Atmo Island while preserving wallpaper/profile tools and adding a permission-gated, privacy-limited Android dynamic island.

**Architecture:** A new Compose dashboard owns the Isla, Apariencia, Privacidad and Fondos routes. Pure Kotlin policies validate visual settings and event filtering. A NotificationListenerService keeps selected notification summaries/actions in memory; an explicitly user-enabled AccessibilityService with no window-content access hosts the island overlay, hides it on the keyguard, and renders Compose/Views only on events. Existing wallpaper/profile activities remain available.

**Tech Stack:** Kotlin, Android Services, Jetpack Compose/Material 3, Android WindowManager, JUnit 4, Gradle product flavors.

**Spec:** `docs/superpowers/specs/2026-11-29-atmo-island-design.md`

## Global Constraints

- Keep applicationId `com.personal.atmoglass.s26`, existing signing continuity, and every current wallpaper/clock/profile feature.
- Do not add INTERNET, network clients, analytics, ads, purchases, root/Shizuku/Xposed, screen capture, `QUERY_ALL_PACKAGES`, or data persistence for notification contents.
- Notification access and Accessibility must be optional, separately explained, and user-controlled; Accessibility declares `canRetrieveWindowContent=false`.
- Hide the overlay on keyguard and never draw over lock-screen security UI.
- API 31+ compatibility is required; OEM feature/event coverage remains conditional on public APIs.
- Do not publish or replace a GitHub release/APK before the user reviews the exact build.

## Review Focus

- Notification with private text from an unselected app is ignored; package selection defaults empty.
- Revoking notification or accessibility access tears down listeners/windows and produces a clear inactive state.
- Keyguard activation immediately hides/detaches the island.
- Rotation, cutout, font scale, and invalid dimensions do not place the island off-screen.
- Repeated identical notifications update in place and removal clears the event without retaining history.

---

### Task 1: Pure island model and privacy policies

**Files:**
- Create: `app/src/main/java/com/app/nosatmosphereeffect/island/IslandPreferences.kt`
- Create: `app/src/main/java/com/app/nosatmosphereeffect/island/IslandEvent.kt`
- Create: `app/src/main/java/com/app/nosatmosphereeffect/island/IslandEventPolicy.kt`
- Test: `app/src/test/java/com/app/nosatmosphereeffect/island/IslandEventPolicyTest.kt`
- Test: `app/src/test/java/com/app/nosatmosphereeffect/island/IslandPreferencesTest.kt`

**Interfaces:**
- `IslandPreferences` stores appearance settings and selected package names only.
- `IslandEventPolicy.shouldAccept(packageName: String, selectedPackages: Set<String>, enabled: Boolean): Boolean`.
- `IslandEvent` contains only transient display fields and PendingIntent actions; it has no serializer.

- [ ] Write tests proving disabled/empty/unselected sources are rejected and selected sources accepted.
- [ ] Run the two tests and confirm they fail because the production model is absent.
- [ ] Implement the pure models and bounded-value normalization.
- [ ] Run the two tests and the full existing JVM suite.

### Task 2: Atmo Island Compose shell and glass dashboard

**Files:**
- Create: `app/src/main/java/com/app/nosatmosphereeffect/activity/IslandActivity.kt`
- Create: `app/src/main/java/com/app/nosatmosphereeffect/ui/island/IslandHomeScreen.kt`
- Create: `app/src/main/java/com/app/nosatmosphereeffect/ui/island/IslandAppearanceScreen.kt`
- Create: `app/src/main/java/com/app/nosatmosphereeffect/ui/island/IslandPrivacyScreen.kt`
- Create: `app/src/main/java/com/app/nosatmosphereeffect/ui/island/GlassSurface.kt`
- Modify: `app/src/main/AndroidManifest.xml` launcher declaration
- Modify: `app/src/main/res/values/strings.xml`, `app/src/main/res/values-es/strings.xml`
- Test: UI/policy tests under existing test source set.

**Interfaces:**
- Dashboard routes: `island`, `appearance`, `privacy`, `wallpapers`.
- Existing `ProfilesActivity` remains the Wallpapers route; `MainActivity` remains reachable as wallpaper settings.

- [ ] Add UI assertions for dashboard title, preview states and navigation route labels using available Compose test support; if unavailable, add pure route tests.
- [ ] Run tests to verify the expected route/content assertions fail.
- [ ] Implement glass surfaces with static gradients, subtle border/reflection and no per-frame idle animation.
- [ ] Make the notification and accessibility permissions visible as separate status cards with explicit Android Settings launch actions.
- [ ] Change the launcher to IslandActivity and link Fondos/Settings to existing screens.
- [ ] Run tests and compile the debug variant.

### Task 3: In-memory notifications and media event bridge

**Files:**
- Create: `app/src/main/java/com/app/nosatmosphereeffect/island/IslandEventStore.kt`
- Create: `app/src/main/java/com/app/nosatmosphereeffect/service/IslandNotificationListenerService.kt`
- Create: service metadata XML under `app/src/main/res/xml/`
- Modify: `app/src/main/AndroidManifest.xml`
- Test: `IslandEventPolicyTest.kt`, `IslandEventStoreTest.kt`

**Interfaces:**
- Store is process-local, bounded to a small active event set, and clears on service disconnect.
- Listener filters selected package names before extracting text, exposes notification PendingIntents only while the notification is active, and never logs/persists content.

- [ ] Add store tests for replacing duplicate keys, bounded activity count and removal/clear.
- [ ] Run the tests and confirm expected missing behavior.
- [ ] Implement store and listener; expose media playback notifications and supported actions without inventing actions.
- [ ] Declare the listener with an accurate disclosure and no network permission.
- [ ] Run tests, manifest/privacy checks and compile.

### Task 4: Optional island overlay lifecycle

**Files:**
- Create: `app/src/main/java/com/app/nosatmosphereeffect/service/IslandAccessibilityService.kt`
- Create: `app/src/main/java/com/app/nosatmosphereeffect/island/IslandOverlayController.kt`
- Create: `app/src/main/java/com/app/nosatmosphereeffect/ui/island/IslandOverlayView.kt`
- Modify: `app/src/main/AndroidManifest.xml`, service XML and island dashboard.
- Test: `IslandOverlayPolicyTest.kt`

**Interfaces:**
- The service declares `canRetrieveWindowContent=false`, listens only to window-state changes for app/keyguard visibility, and does not dispatch gestures.
- Controller adds/removes a `TYPE_ACCESSIBILITY_OVERLAY` only while service enabled, screen interactive, app configured and keyguard unlocked.
- Overlay is event-driven, tappable only within its own bounds, supports compact/expanded modes and dismisses/hides on keyguard.

- [ ] Test pure visibility policy for disabled, locked, fullscreen-hidden and active states; verify RED.
- [ ] Implement visibility policy and overlay lifecycle.
- [ ] Render transient events with notification-provided PendingIntent actions only; clear references when removed.
- [ ] Run tests and debug compile; record device-only checks that cannot run in this environment.

### Task 5: API 31 flavor, branding, privacy docs and build

**Files:**
- Modify: `app/build.gradle.kts`, resource labels/theme/icons, README and `privacy-policy.md`.
- Create: API31 dependency flavor entries if required by existing dependency split.
- Test: flavor configuration/manifest checks and full JVM suite.

- [ ] Add API 31 flavor with compatible AndroidX dependencies without changing existing v33/v35/v36 distribution variants.
- [ ] Verify variant minSdk values and all merged manifests contain no INTERNET or QUERY_ALL_PACKAGES.
- [ ] Rebrand launcher/app surfaces to Atmo Island while retaining existing applicationId and wallpaper feature names inside their own tools.
- [ ] Run the existing full JVM tests and applicable API31/current debug builds.
- [ ] If release credentials are locally available, build and verify a signed APK without reading or exposing credentials; copy only with existing Termux storage permission. Otherwise report the exact limitation and provide the unsigned debug artifact path.

### Task 6: Final review and handoff

- [ ] Inspect complete diff for accidental network dependency, private files, logs of notification data, or stale branding.
- [ ] Run `git diff --check`, unit tests and APK permission/package/signature checks.
- [ ] Update README with install/permission flow and honest device test limits.
- [ ] Commit implementation on `atmo-island-handoff`; do not create a GitHub Release or replace the published APK.
