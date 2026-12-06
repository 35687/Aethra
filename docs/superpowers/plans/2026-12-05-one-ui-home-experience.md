# Aethra One UI-style Home Experience Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Expand Aethra's optional launcher with Galaxy-style pages, app organization, Android widgets and local Home settings.

**Architecture:** Keep `AethraLauncherActivity` as the public Home-role entry point. Add a versioned app-private layout model and a widget host controller, then render Home pages, folders, widgets and drawer through Compose/AndroidView. Use Android's system widget selection and permission activities.

**Tech Stack:** Kotlin, Jetpack Compose, Android `AppWidgetHost`/`AppWidgetManager`, SharedPreferences or the repository's existing local serialization patterns.

**Spec:** `docs/superpowers/specs/2026-12-05-one-ui-home-experience-design.md`

## Global Constraints

- Keep applicationId `com.personal.atmoisland` and release signing.
- No Internet permission, ads, trackers, telemetry, root, Shizuku, broad package visibility, or sensitive runtime permissions.
- Preserve native lock screen, fingerprint, notifications and Now Bar.
- Support Android 12+ (API 31) and API 36.
- Keep Vulkan disabled and existing functionality/licenses intact.
- Do not add or run automated tests unless requested; verify with compilation and APK/manifest inspection.

## Review Focus

- Existing saved favorites/layout must migrate without losing shortcuts.
- Removed apps and invalid widget provider IDs must render safely and be removable.
- Widget binding/configuration cancellation must clean allocated IDs.
- Empty pages and a missing default page must recover to a usable Home screen.
- Gestures must not swallow taps, scrolls, back navigation, or app-widget interaction.

---

### Task 1: Launcher layout model and migration

**Files:**
- Create `app/src/main/java/com/aethra/launcher/LauncherLayout.kt`
- Modify `app/src/main/java/com/aethra/launcher/LauncherPreferences.kt`

- [x] Define stable JSON models for pages, shortcuts, folders, widget IDs and Home settings.
- [x] Migrate current favorites/order into the first page and dock, then preserve state across restarts.
- [x] Persist changes and prune unavailable shortcuts; widget IDs remain removable.
- [x] Run `./gradlew -PtermuxBuild=true :app:compileV36FdroidDebugKotlin :app:compileV31FdroidDebugKotlin`.

### Task 2: Pages, edit mode, shortcut movement and folders

**Files:**
- Modify `app/src/main/java/com/aethra/launcher/AethraLauncherScreen.kt`
- Modify `app/src/main/java/com/aethra/launcher/AethraLauncherActivity.kt`

- [x] Render persisted pages with horizontal paging, page indicators and selected main page.
- [x] Add edit mode from long-press on empty Home area; expose Widgets, Add page, Home settings and exit actions.
- [x] Support adding from drawer, removing from Home (not uninstall), moving selected items with directional controls, and creating/opening named folders.
- [x] Preserve dock positions and app launching behavior.
- [x] Run both compile tasks.

### Task 3: Native app widget host

**Files:**
- Create `app/src/main/java/com/aethra/launcher/LauncherWidgetHost.kt`
- Modify `app/src/main/java/com/aethra/launcher/AethraLauncherActivity.kt`
- Modify `app/src/main/java/com/aethra/launcher/AethraLauncherScreen.kt`
- Modify `app/src/main/AndroidManifest.xml` only if the public host API requires an explicit declaration.

- [x] Create and start/stop `AppWidgetHost`; persist widget IDs and delete IDs on removal.
- [x] Launch Android's widget picker, bind approval flow and provider configuration; clean IDs when cancelled.
- [x] Render provider views with `AndroidView` and expose widget removal in edit mode.
- [x] Do not request overlay/accessibility/notification permissions for widgets.
- [x] Run both compile tasks and inspect the manifest source for added permissions.

### Task 4: Home settings, appearance and strings

**Files:**
- Modify `app/src/main/java/com/aethra/launcher/AethraLauncherScreen.kt`
- Modify `app/src/main/java/com/aethra/launcher/LauncherPreferences.kt`
- Modify both `app/src/main/res/values/strings.xml` and `values-es/strings.xml`
- Update `docs/aethra/ROADMAP.md` and `docs/aethra/DECISIONS.md`

- [x] Add 4x6/5x6 grid presets and app-label visibility; keep icon tint in the existing Aethra Customize screen.
- [x] Add paged Home, folders and widget surfaces while retaining Aethra typography and surfaces.
- [x] Add Spanish and English copy for all newly added controls and errors.
- [x] Document Samsung/private-API limitations and mark device validation as pending.
- [x] Run both compile tasks and `git diff --check`.

### Task 5: Release artifact

**Files:**
- Modify `app/build.gradle.kts`
- Release notes and APK output files (not committed)

- [x] Increment version name/code after checking the latest GitHub release.
- [x] Rebuild API 31 and API 36 release APKs after the final ordering fix, then sign with the existing key.
- [x] Verify signatures, package/version/minSdk, HOME role intent filter, permissions and SHA-256.
- [x] Copy versioned APKs/checksum files to Downloads and update README.
- [x] Mark physical-device validation as pending; no device validation claim is made.

### Task 6: Direct tile reordering and native widget sizing

**Files:**
- Modify `app/src/main/java/com/aethra/launcher/AethraLauncherScreen.kt`
- Modify `app/src/main/java/com/aethra/launcher/LauncherLayout.kt`
- Modify `app/src/main/res/values/strings.xml` and `values-es/strings.xml`
- Modify `docs/aethra/ROADMAP.md` and `docs/aethra/DECISIONS.md`

- [x] Add a dedicated edit-mode drag handle and persist tile order after drop.
- [x] Add width and height controls only when a widget provider declares that resize direction supported.
- [x] Persist dimensions and send changed widget size guidance via `AppWidgetHostView.updateAppWidgetSize(Bundle, List<SizeF>)`.
- [x] Compile API 31 and API 36 Kotlin variants; automated tests were not run.
- [ ] Validate gestures and widget providers on a Galaxy device.
