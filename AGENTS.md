# Aethra: notes for coding agents

Aethra is an Android customization app (animated wallpaper engine plus Dynamic Island), forked from Atmo Launcher.
Work happens on `main`. The repository was renamed from Atmo-Launcher to Aethra. The owner communicates in Spanish (Rioplatense).

## Read first

- `docs/aethra/ROADMAP.md`: phases, status and hard constraints.
- `docs/aethra/DECISIONS.md`: architecture decision log. Add an entry for each architectural change.
- `docs/aethra/DESIGN-SYSTEM.md`: tokens and components.
- For Home, wallpaper, widget or island design, read `docs/aethra/design/VISION.md`; `docs/aethra/design/REFERENCIAS.md` explains what to take from each reference.
- Use the repo skills `aethra-design` and `aethra-android-validation` when relevant. Use `aethra-hig-review` for design-quality critique with Android conventions. Treat the vision as outcome and acceptance criteria, not as an implementation recipe. Home stays optional.

## Hard constraints

- Keep `applicationId` `com.personal.atmoisland` and the release signing setup. Never commit keys or `local.properties`.
- No `INTERNET` permission, ads, trackers or telemetry. No root, Shizuku or ADB requirement.
- Do not remove existing functionality. Android 12+ (flavor `v31`) stays supported.
- Vulkan stays off (`includeVulkan = false`); no NDK needed.
- Do not rename the `com.app.nosatmosphereeffect` or `com.ajit.dynamicisland` packages.
- Keep original licenses and attributions.
- No controls for features that are not built.
- Do not install dependencies or push without the owner asking.

## Build and verify

Needs JDK 21 and an Android SDK with `platforms;android-37.0`, build-tools 36.0.0 and 37.0.0.
Put `sdk.dir=...` in `local.properties`.

    ./gradlew assembleV36FdroidDebug assembleV31FdroidDebug assembleV36PlayDebug
    ./gradlew testV36FdroidDebugUnitTest testV31FdroidDebugUnitTest testV36PlayDebugUnitTest
    python3 scripts/check-glass-shaders.py     # needs glslangValidator
    scripts/check-permission-split.sh          # debug and release custom permissions

Last full run (at the code of commit "Make layers a switch over any effect"): 493 unit tests, 0 failures, on the
three variants. There is no emulator in the original dev machine: the owner tests debug APKs by hand on a Galaxy S26
Ultra. Say plainly when something was not seen on a device.

## Building in Termux (Android ARM64)

The owner continues from a phone. `docs/BUILD-TERMUX.md` and `scripts/build-termux.sh` come from the original project
and were NOT run against the Aethra changes.

- `scripts/build-termux.sh` builds RELEASE APKs and needs the owner's existing signing key; it never creates one.
- Without that key, build a debug APK: reuse the script's environment, `scripts/setup-termux-sdk.py`, its temporary
  AIDL symlink and its Gradle flags, with the task `:app:assembleV36FdroidDebug`. A debug build signed on the phone has
  a different debug key than the PC one, so an installed debug Aethra must be uninstalled first (its data is lost).
- Four Robolectric suites are excluded on Linux aarch64 (see the end of `app/build.gradle.kts`). Add any new
  Robolectric test to that list.

## Code map

- `com.aethra.design`: Aethra Design System. `com.aethra.shell`: the five section Compose shell and wallpaper library.
- `renderer/layers` and `renderer/parallax`: the layers switch (ADR-014).
- `ui/hig/Hig.kt`: View toolkit of the island screens, skinned with Aethra.
- Spanish: `res/values-es/` (a test enforces parity) and, for island texts written in code,
  `com/ajit/dynamicisland/ui/IslandStringsEs.kt` through `L10n`.

## Open work

1. Layers still look "a bit odd" to the owner (shipped, postponed). The exact artifact is unknown: ask for a
   screenshot or where it shows (subject edges, corners, clock, only while moving) before changing shaders.
2. In progress, no code written yet: wallpapers that change by time of day and battery. Idea under study: ordered rules
   (time range, battery level, charging) that pick a saved profile, evaluated by the live wallpaper engine on screen on
   and unlock (`WallpaperEventController` callbacks in `AnimatedEffectWallpaperService`). `ProfileLibrary.activate`
   already broadcasts `RELOAD_WALLPAPER`, so the running engine reloads. Apply only when the matching rule changes, so a
   manual choice is not overridden at once; run the file work off the main thread.
3. Still original layouts: fine tune, clock/glass/depth editor, playlist and crop editors. The island overlay does not
   use the Aethra palette yet. See the roadmap for later phases.
