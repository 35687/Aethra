# Architecture decision log

## ADR-001: Robolectric runs with app resources at SDK 36 (2026-11-30)

Context: `ModuleRegistryLoopTest` failed with `Resources$NotFoundException` for `R.array.approved_module_certs`.
Robolectric had no merged resources, and `ModuleRegistry.approvedCerts()` reads that array.

Findings: including resources made every Robolectric test fail, first because the `v36` flavor has minSdk 36 while the tests
ran at SDK 35 ("Requires newer sdk version #36"), then because Robolectric SDK 36 reads `jdk.internal.access` on JDK 21.

Decision: `isIncludeAndroidResources = true`, the three Robolectric tests run at SDK 36, and the test JVM gets
`--add-exports=java.base/jdk.internal.access=ALL-UNNAMED`. Certificate checks and `knownCerts` are untouched.

Result: 461 of 461 tests on `v36Fdroid`, `v31Fdroid` and `v36Play`.

## ADR-002: One Compose host, existing activities stay (2026-11-30)

Decision: `com.aethra.shell.AethraActivity` hosts the five sections. Existing activities (editor, gallery, island pages,
inbox) are not rewritten yet and are opened from the shell. The launcher icon stays on `ProfilesActivity`, which
forwards MAIN/LAUNCHER launches to the shell, so existing home screen icons and shortcuts keep working. Explicit intents
to `ProfilesActivity` (gallery) and to the island `MainActivity` (`EXTRA_NAV`, `EXTRA_TAB`) behave as before.
The island "Wallpapers" tab now opens the shell instead of the gallery.

Alternative rejected: moving the LAUNCHER filter to the new activity, which risks dropping existing pinned icons.

## ADR-003: Own design system on Compose foundation, not Material (2026-11-30)

Decision: tokens and components live in `com.aethra.design` and use Compose foundation only. Material3 stays as a
dependency for existing screens. The legacy Atmo theme (`AtmoEngineTheme`) is untouched until those screens migrate.
View screens get the same tokens through `AethraViewBridge`.

## ADR-004: Adaptive accent with enforced contrast (2026-11-30)

Decision: the accent pair is derived from the active wallpaper (Palette: vibrant, light vibrant, dominant) and its
lightness is moved until it reaches 4.5:1 against the background and surface of the current theme. Backgrounds and text
never adapt. Unit tests cover the contrast guarantee. The user can turn it off in Settings.

## ADR-005: Namespace, package names and versions unchanged (2026-11-30)

Decision: `com.app.nosatmosphereeffect` and `com.ajit.dynamicisland` packages stay (they carry `knownCerts`, module API
and permission names). New code lives under `com.aethra`. `versionName` and `versionCode` are not bumped until a release
is cut, because F-Droid reads them as plain numbers.

## ADR-006: Planned modules are listed, not faked (2026-11-30)

Decision: the Customize section shows modules that do not exist as a plain list labeled "Planned" with no actions.

## ADR-007: Debug builds declare renamed custom permissions (2026-11-30)

Problem: installing the Aethra debug build next to Atmo failed. Both declare the custom permissions
`com.ajit.dynamicisland.permission.MODULE_API` and `.HOST`, and Android allows one declaring app per permission name.
The debug build uses another application id and the debug key, so the second install was refused
(`INSTALL_FAILED_DUPLICATE_PERMISSION`). Uninstalling Atmo worked around it.

Decision: `app/src/debug/AndroidManifest.xml` removes the two production permissions (and the matching
`uses-permission` entries) and declares `...MODULE_API.debug` and `...HOST.debug` with plain `signature` protection.
Production is not touched: the names are part of the public module SDK contract and `knownCerts` stays only on the
production `MODULE_API` declaration. `scripts/check-permission-split.sh` verifies both sides.

Trade-offs of a debug build:
- Modules request the production names, so the platform's signature or knownSigner grant does not reach the debug host.
  Trust from the certificate allow-list in `ModuleRegistry` still works, so approved modules are still recognised.
- Receivers protected by the production HOST permission cannot be reached by the debug host. Test module delivery with a release build.
- Debug is strictly less privileged than release here (no knownSigner), never more.

## ADR-008: Re-skin Hig instead of rewriting the island screens (2026-11-30)

The island pages (about 2100 lines) are built entirely on `Hig`, a View toolkit that copied iPhone Settings. Its API is
kept and its rendering replaced: Aethra surfaces with hairline borders, light display titles, accent-wash icon chips
(the iOS multicolour tiles are gone), tinted switches and sliders. The screens' logic and strings are untouched.
`Hig` takes an `AethraColors`, so the shell passes its live palette and standalone activities resolve the same one
from `AethraViewTheme`. Hosting the three tab pages in the Island section removed the separate activity and bottom
bar; `TabBar` was deleted.

## ADR-009: Wallpaper engine screens inherit Aethra through their theme (2026-11-30)

`AtmoEngineTheme` now builds its Material3 scheme, shapes and typography from Aethra tokens (`AethraMaterialBridge`).
The legacy appearance options are retired because they contradict one identity: Material You colors and the
"expressive" shape morphing are replaced by the wallpaper-derived accent, and "pitch black" by the AMOLED mode.
Preferences stay in `AppearancePreferences` but are no longer read. Haptic feedback on controls is kept.

## ADR-010: The gallery moves into the shell, ProfilesActivity becomes a trampoline (2026-11-30)

The old gallery duplicated a bottom bar with four destinations. Its operations now live in `WallpaperLibrary` (logic
copied unchanged) and `WallpaperLibraryScreen`. `ProfilesActivity` keeps its class name because the launcher icon, the
Quick Settings tile, shortcuts and older intents reference it; it uses `Theme.NoDisplay`, forwards to the shell and
finishes. The legacy island `MainActivity` does the same. Intent forwarding is covered by `AethraForwardTest`.

## ADR-011: The app opens on the wallpaper library (2026-11-30)

`AethraSection.START` is `WALLPAPERS`: a cold start, the Back button from any other section and the legacy launcher
path all land on the library. Home stays as the second tab. A warm start resumes whatever section was open.

## ADR-012: App language, Spanish and English (2026-11-30)

Mechanism: Android per-app locales through `AppCompatDelegate.setApplicationLocales` (`AethraLanguage`), with
`locales_config.xml` for the system per-app language screen (Android 13+) and `AppLocalesMetadataHolderService` to persist
the choice on Android 12. Choices: System, Spanish, English. Settings > Language.

Coverage: every translatable resource has a Spanish version (607 engine strings and 13 plurals were added) and
`LocalizationTest` fails if a key is missing or orphaned. The island screens write their texts in English in code
(about 330 strings). Rather than rewrite about 2000 lines of logic, display text goes through `L10n.tr/f` and is looked
up in `IslandStringsEs` by its exact English text; unknown text stays English. Hig, dialogs and the composed
messages are routed through it. Logic, keys and comparisons never use translated text. A test checks that format
arguments match between English and Spanish.

Known limits: on Android 12 the per-app locale only applies to AppCompat activities (the shell and the island pages);
the older editor activities follow the system language there. Texts drawn by the island overlay itself and some
dynamic strings may still be English. English default text now says Aethra instead of Atmo.

## ADR-013: Selector and editor hub rebuilt, shared controls swapped (2026-11-30)

`EffectSelectionScreen` and the body of `MainScreen` keep their signatures and state but use Aethra components: a phone
shaped preview sized from the screen height, an effect strip instead of the two column grid, direction as a segmented
control, the continue button pinned. `AtmoTopBar` and `AtmoSegmentedControl` are now thin Aethra implementations with
the same signatures, so every editor screen picks them up. Fine tune keeps its three tabs; a live preview there was not
added because the preview only reflects saved settings, which would mislead while editing.

## ADR-014: Layers are a switch over any effect, not an effect (2026-11-30)

Alpha 5 shipped layers as their own effect (`PARALLAX`, a mode of the Frosted pipeline). Alpha 6 replaced it, for two
reasons: it could not be combined with the other effects, and its look was wrong. The blurred copy of the photo shown
behind the subject, with a widened mask, drew a soft ring around the subject even at rest.

Now `LayersPostRenderer` wraps the renderer of whichever effect is active (inside the wake transition wrapper, so a wake
plays over it). The effect draws as usual; the wrapper copies the finished frame, clock included, and redraws it as two
layers. Nothing in the effects changed. Off, it only forwards calls.

- Mask: its own `GlesSubjectMask`, made from the photo through `WallpaperFitHelper.buildForAnalysis` (it never takes the
  prepared image an effect needs). It re-requests when the wallpaper's file stamp or the surface size changes, checked
  at most once a second.
- Behind the subject: a low resolution pass blurs the frame counting only pixels that are not subject, so the back layer
  there is the surroundings' own colour. The composite widens the subject slightly and swaps in that fill, which matches
  the neighbouring background, so no ring shows. The front layer is the frame cut out by the mask.
- Not supported: Zoom and Zoom reverse (they move the photo, so the mask would stop fitting). `LayersPolicy`.
- Motion, battery and settings: tilt from gravity relative to a rest pose, optional drift, sensor only while visible,
  frames only while moving, 30 or 60 fps cap. Fine tune > Effect > Layers has the switch and the options.
- The in-app preview wraps its renderer the same way from the saved settings; the live wallpaper reads `LayersConfig`,
  set by the service whenever it configures its renderer.
- Verified: glslang compiles and links both shaders with the vertex shader; unit tests cover the shader contract, policy
  and settings. NOT verified on a device: the look, the motion direction and the frame cost.

## ADR-015: Aethra can be selected as an optional Home app (2026-12-04)

A separate `AethraLauncherActivity` declares Android's `HOME` and `DEFAULT` categories. `ProfilesActivity` retains the
existing `LAUNCHER` category and app icon, so normal app launch and wallpaper editing are unchanged. The Customize
section requests Android's Home role through `RoleManager`; the system chooser owns the default-app decision.

The Home screen lists only activities exposed through `MAIN` + `LAUNCHER`, using the existing scoped `<queries>` intent.
It adds no broad package visibility permission. Favorite package names and a selected icon tint are stored locally in
`aethra_launcher` preferences. The tint is applied only when Aethra draws app icons in its own Home screen; public
Android APIs do not allow Aethra to recolor One UI's launcher icons. No new sensitive permissions, network access,
services, or external dependencies are added.

## ADR-016: Optional launcher uses the system wallpaper behind a One UI-style home (2026-12-04)

`AethraLauncherActivity` requests `FLAG_SHOW_WALLPAPER` and keeps its window transparent, so the system's live wallpaper
continues rendering behind the Home UI instead of being copied into a static image. The Home screen uses a pinned app
grid, five-slot dock, and an animated app drawer opened by swiping up. The
drawer searches apps and long-press adds or removes them from Home; first run pins common Samsung phone, messages,
camera, browser and gallery apps when present, then fills remaining dock slots from available apps.

Icon tint remains local to Aethra's launcher; no Good Lock, global icon mutation, extra permission, or package-query
permission is added. The initial Home surface deliberately remains small until this dedicated launcher work is added.
The existing app icon still opens the Aethra shell.

## ADR-017: Build a fuller optional Home experience on public Android APIs (2026-12-05)

Aethra Home now persists pages, folders, grid density and widget IDs locally. Widgets are hosted with Android's public
`AppWidgetHost` APIs; selection, provider binding approval and provider configuration are delegated to Android/system
UI. Cancelling a widget flow deletes its allocated ID. Aethra does not request `BIND_APPWIDGET`, overlay,
accessibility, notification-listener, or broad package-visibility permissions.

The user can select 4x6 or 5x6 app grids, hide labels, create folders from selected Home apps, add Home pages, and open
native app widgets. Edit mode supports icon reordering from a dedicated drag handle; direction controls can move a
selected icon between pages. Widgets that declare horizontal or vertical resizing support expose matching size controls,
persist dimensions locally, and receive updated size guidance through `AppWidgetHostView.updateAppWidgetSize`.
This approaches ordinary One UI Home organization while remaining a third-party launcher. It does not implement
Samsung's proprietary Home/Good Lock integrations. The native Samsung Home app remains available as the system's other
Home choice. The expanded Home experience has compile verification only; no device validation is claimed.

## ADR-018: Keep Aethra Home close to the default Galaxy layout (2026-12-10)

Aethra Home should follow normal One UI Home conventions before adding its own launcher features: the system wallpaper
is unobstructed, app icons use the platform drawable without a forced Aethra mask, the dock has no glass tray, pages use
dot indicators, and swipe-up from the Home surface opens the searchable app drawer. A large clock is not forced onto
every Home page; users can place a clock or weather widget through Android's native widget picker.

Home settings keep independent 4/5-column choices for Home and Apps, app-label visibility, and a 40–64 dp icon-size
setting. These values extend the existing local layout JSON with defaults, so saved pages, widgets and folders remain
intact. The available app-icon tint stays opt-in and Aethra-local.

This is a visual and interaction approximation, not a replacement for privileged One UI Home. Samsung-only stack
behavior, proprietary widgets, system-wide icon theming, search integrations and private gestures remain outside
public Android launcher APIs. This change has compile verification for API 31 and 36; real Galaxy interaction and
visual parity remain unverified.

## ADR-019: Independent Home composition (2026-12-14)

The optional HOME activity has a separate task and a transparent wallpaper window. Android continues to display
the selected wallpaper, including the running Atmos Frost profile. Home does no wallpaper capture or processing.
The existing shell and island keep their own lifetimes.

Version 2 of the local layout stores the ordered dock separately from page components. Migrate the previous
first five pinned packages to dock components once. New installs start with four. Visibility never edits the list.
Each page can have a player and a free photo layer. Positions are relative to the available page area. The system
picker grants access to one image at a time. Home keeps a scaled copy in private storage, with rotation and corner
clipping applied at display time. These items belong to Home and do not register external widget providers.

Home observes public media sessions while resumed through the existing optional notification listener grant.
It only offers actions the selected session advertises. The island tracker publishes island state and follows
island preferences, so Home does not start that tracker or alter those preferences.

## ADR-020: Editable DIY pages (2026-12-14)

DIY is an optional layout for an individual Home page. The classic grid, app components, folders,
ordered favorites and private photo files remain the source of content. Per-page transforms store
normalized centers, width, angle, mask, stacking order and a group ID independently of grid order.
Group rotation and scaling use screen pixels to preserve distances. Completed gestures persist as
one change. The Galaxy preset seeds the first six columns at two densities and four photo frames.
Users can replace that arrangement without modifying the launcher or the wallpaper engine.

A page hosting external AppWidgets stays in grid mode. RemoteViews own their touch handling and
sizing. DIY currently transforms Home items only. The player and the dock have fixed anchors.
Notification counters use an in-memory per-package aggregate from the existing listener, subject
to Android channel eligibility. They do not copy message text or change island filtering.
