# Atmo Launcher: Dynamic Island 2.4.1 integration

## Intent

Replace Atmo Island's small notification capsule with the complete Android app implementation at `ajitpal/dynamic-island-android` tag `v2.4.1` (commit `c1c934f1091455d538e5453b3828e6dce1aa0129`). Keep the app package `com.personal.atmoisland`, display name **Atmo Launcher**, the black camera-cutout overlay, and Atmo's existing wallpaper/profile tools.

## Approach

Vendor the upstream app sources and its module SDK into the existing Android project so its activity parser, media tracker, stack, animation, gestures, setup, diagnostics, and settings are the code users run. Adapt only Android namespace/resource wiring, branding, the Atmo wallpaper entry, and privacy defaults. Keep the upstream MIT notice in the repository.

## Privacy and platform constraints

- The built Atmo Launcher APK must not request `INTERNET`; keep module downloads outside the host app and never fetch anything in the background.
- The upstream accessibility service may receive window-state/package events only; keep `canRetrieveWindowContent=false` and never read a view tree, event text, screenshot or gesture stream.
- Notification previews remain controlled by Android Notification Access; do not log notification content.
- The upstream encrypted notification Inbox is off by default. App backups are disabled so notification ciphertext and private settings are not copied to cloud backups.
- Preserve user-controlled permissions and Android confirmation flows; no root, Shizuku, Play Protect bypass, or silent installation.
- Camera placement comes from the system display cutout. If the device/OEM does not report that geometry, keep upstream calibration and fallback behavior.

## Atmo integration

- The upstream Dynamic Island UI becomes the launcher experience branded **Atmo Launcher**.
- Atmo's existing profile/wallpaper activity remains available from the Settings tab.
- Preserve the upstream black theme as the default and retain its size, shape, opacity, calibration and animation controls.

## Verification

Run the upstream core unit tests and current Atmo JVM suite; build API 31 and API 36 release variants; verify the merged manifest has no `INTERNET`, `QUERY_ALL_PACKAGES`, or `SYSTEM_ALERT_WINDOW`, the accessibility service cannot retrieve window content, the application id remains separate from Atmo Glass, and signed APK checksums match the Downloads/GitHub assets.
