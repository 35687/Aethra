# Aethra roadmap

Aethra is an open source, modular customization suite for Android with a focus on Samsung One UI. It continues Atmo Launcher
(wallpaper engine from NOSAtmosphereEffect plus Dynamic Island Android v2.4.1) under its own identity.

Status legend: DONE (built and verified by build and tests), PARTIAL, PLANNED. Nothing marked DONE has been
verified on a physical device unless the entry says so.

## Hard constraints (apply to every phase)

- Keep `applicationId` `com.personal.atmoisland` and the release signing configuration.
- No `INTERNET` permission in the main app. No ads, trackers or telemetry. Android backup stays off.
- No root, Shizuku or ADB requirement. Native lock screen, fingerprint and Now Bar stay untouched.
- Android 12+ (flavor `v31`) stays supported. All existing effects, profiles, clock, modules and island features stay.
- Vulkan stays disabled (`includeVulkan = false`) until its stability is evaluated on its own. OpenGL ES and AGSL stay.
- Keep original licenses and attributions (`THIRD_PARTY_NOTICES.md`, `third_party/`).
- Each module is optional and requests only the permissions it needs.
- No UI control ships unless it does something real. Unbuilt modules are listed as "Planned", not as buttons.
- Regression reference: 461 original unit tests must keep passing on `v36Fdroid`, `v31Fdroid` and `v36Play`.

## Phase 0: baseline (DONE)

- Clone, environment, build and test baseline recorded.
- The two failing `ModuleRegistryLoopTest` tests fixed without touching certificate checks. See DECISIONS.md, ADR-001.

## Phase 1: Aethra Design System and shell (DONE, not yet seen on a device)

- Tokens (colors, type, shape, spacing, motion), themes Dark, AMOLED, Light and Adaptive, accent from wallpaper with enforced contrast.
- Own icon set, logo mark, launcher icon, reusable Compose components, View bridge (`AethraViewBridge`).
- Five-section shell: Home, Wallpapers, Island, Customize, Settings. Legacy intents, tiles and shortcuts keep working.
- Optional One UI-inspired Home launcher: system wallpaper pass-through, transparent dock, dot page indicator,
  swipe-up app drawer, local icon tints, editable pages, app folders, 4/5/6-column Home and 4/5-column Apps grids,
  adjustable icon size, labels, and native widgets through Android's system picker/bind flow. Icon tiles can be
  reordered using the edit-mode drag handle; supported widgets expose width/height controls that report their chosen
  size through Android's public `AppWidgetHostView` API. Compile verified on API 31 and 36; visual and interaction
  parity has not been checked on a Galaxy device. See ADR-018 for scope and limits.
- Optional Home prototype (ADR-019) adds an independently hidden dock, monochrome icons, free photo placement
  and a per-page media card. DIY pages (ADR-020) support grouping, drag, pinch, rotation and an editable
  Galaxy preset. Android AppWidgets remain on classic pages. See [Galaxy acceptance checks](design/HOME-S26.md). Physical validation is pending.
- Still not implemented: folder editing after creation, full One UI settings parity, and Samsung-private integrations.
  These are not available through public Samsung APIs.
- Pending in this phase: tune visuals on the Galaxy S26 Ultra after first install.

## Phase 2: one interface (Alpha 2, PARTIAL, not yet seen on a device)

Done in Alpha 2 (verified by build and 479 unit tests only):
- Island screens (overview, modules, configuration, detail pages, inbox, onboarding, permission disclosure) render through
  `Hig`, now an Aethra toolkit. Overview, Modules and Configuration live inside the Island section behind a segmented
  control. The legacy island `MainActivity` only forwards intents to the shell.
- Wallpaper library rebuilt in the shell: large swipeable previews, all former gallery operations.
- Every Material3 screen of the wallpaper engine (editor, effect selector, fine tune, clock editor, playlists, crop,
  palette diagnostics) takes colors, shapes and type from the Aethra palette through `AtmoEngineTheme`.
  Shared components lost scalloped spinning badges and pill morphing.
- One appearance setting (System, Dark, AMOLED, Light, wallpaper accent) for the whole app.

Still to do (structure is the original, only the skin is Aethra):
- Done in Alpha 4: effect selector (large preview, effect strip, direction, pinned continue) and the editor hub (phone shaped
  preview, effect and image buttons, wallpaper and clock group). Top bar and segmented control are shared Aethra versions.
- Still original structure: fine tune (tabs), clock/glass/depth editor (`ClockAdjustActivity`), playlist and crop editors.
- Island sub pages (`PageActivity`) and Inbox still open as their own full screens with a back button.
- Island screens: Spanish through a lookup table (ADR-012); move to string resources when those screens are rewritten in Compose.
- Make `IslandOverlay` read `AethraViewBridge`/the Aethra palette.
- Onboarding restyled by `Hig` but not restructured.

## Phase 3: Aethra Profiles (PLANNED)

- Full customization profile: wallpaper, clock, island, icons, widgets.
- Local import and export as `.aethra` files (zip with manifest and checksums, no network, schema versioned).
- Local automations (time, battery, charging) and profile preview.
- Builds on `ProfileLibrary` and the Samsung routine integration that already exist.

## Phase 4: Aethra Engine (PLANNED, in this order)

1. Quality controls: render resolution, FPS cap, battery saver, adaptive rendering. Measure on device before claiming gains.
2. Time and battery driven wallpapers.
3. Subject and background layers with parallax: BUILT in Alpha 6 as a switch that works over any effect except Zoom (ADR-014), reusing the existing subject isolation. Not yet tried on a device. Next: touch parallax, per-layer blur, depth from the mask edge.
4. Smart clock placement that avoids the subject.
5. Particles, lighting, interactive effects, custom transitions.
6. Music reactive wallpapers, only if a no-extra-permission route exists (to be researched; may need audio capture permission).
7. Glass, depth and refraction improvements.

Vulkan evaluation is a separate, later task.

## Phase 5: Aethra Island (PLANNED)

- Redesigned configuration, media controls and visualizer, timers and stopwatch, device battery, quick actions,
  connection indicators, per-app customization, configurable animations.
- Existing modules (SDK, registry, catalogue, certificate trust levels) are kept as is.

## Phase 6: Aethra Icons (PARTIAL, needs research)

- Local icon tint is available in the optional Aethra launcher; it affects only icons that launcher draws.
- Own icon style generator: monochrome, glass, AMOLED, adaptive. Preview. Icon pack compatibility. Dynamic icon widgets.
- Integration with Theme Park and Modes and Routines already exists as links and routine shortcuts.
- Applying icons automatically in One UI: research only. Android has no public API for a third party to change the
  launcher icons of other apps. Aethra will not claim to modify native icons unless a supported route is verified.

## Phase 7: optional modules (PLANNED, architecture first)

Aethra Widgets, Dock, Gestures, Charging, Shortcuts, Lighting, Studio, Volume, Performance.
Each is a separate optional module with its own permission list, enabled by the user.
A module contract (descriptor, required permissions, entry points) will be defined before the first module is written.

## Release notes for testers

- Debug builds use applicationId suffix `.debug` and the debug key, so they install next to the original app.
- Release builds need the existing keystore (`app/keystores/release-key.jks` and credentials in `local.properties` or
  environment). These are never committed.
