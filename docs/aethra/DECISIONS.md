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

## ADR-014: Parallax layers as a mode of the Frosted pipeline (2026-11-30)

Effect `PARALLAX` splits the photo into a background and a subject layer with the subject mask the engine already
makes, and moves them against each other.

- Reuse: `FrostedRenderer`, controller, state and service take a `layered` flag. It selects `shaders/parallax/parallax.frag`
  (the Frosted shader with its `main` replaced, so the clock, glass clock and clock depth come for free), keeps the mask
  always on, and adds a motion source. No new Vulkan host: `PARALLAX` is not in the Vulkan effect list, so it runs on
  OpenGL ES, which stays the default anyway.
- Layers: both layers sample the photo magnified by `1 + 2 * maxShift` so a shift never leaves the image. Far layer
  depth -0.7, near layer +0.7. Behind the subject the far layer shows the blurred copy of the photo (radius 48) so no
  ghost of the subject is left. Until a mask exists the whole photo moves as one layer.
- Motion (`ParallaxMotion`): tilt from gravity (accelerometer fallback), relative to a rest pose that follows the
  phone over about three seconds; optional slow drift; easing independent of frame rate. No permission is needed.
- Battery: the sensor is registered only while the wallpaper is visible and only for Tilt or Both; frames are requested
  only while the layers are still travelling (Tilt) or always (Drift, Both); a 30 or 60 fps cap is enforced on the GL
  thread. The preview releases its renderer so the sensor does not stay registered.
- Settings (Fine tune > Effect > Layers): movement mode, depth, smoothness, background shade, frame rate, reverse direction.
- Verified: glslang compiles and links the shader with the Frosted vertex shader; unit tests cover the shader contract,
  settings limits and the catalog. NOT verified on a device: motion direction, feel, and frame cost.
