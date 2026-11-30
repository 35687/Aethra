## Privacy Policy

**Last updated: November 29, 2026**

Atmo Launcher is an Android app for a local Dynamic Island overlay and animated wallpapers. It processes notifications and wallpaper content locally on your device. It does not require an account and does not contain advertising or developer-operated analytics.

### Wallpaper and Image Data

Images selected for wallpapers are cropped, stored, rendered, and analyzed locally on the device. Atmo Launcher does not upload wallpaper images, subject masks, or generated sketches to the developer or to a remote server.

### Theme and Color Processing

Theme Playlists read Android's current Light or Dark appearance state so the app can choose the matching local playlist. When **Sync System Colors** is enabled, Atmo Launcher extracts colors from the active wallpaper on-device and publishes them through Android's wallpaper color API. The device manufacturer ultimately decides whether and how those colors update the wider system palette.

The hidden Palette Diagnostics screen can display the locally extracted colors, Android's wallpaper API colors, current system accent resources, device manufacturer and model, and local wallpaper-engine status or error messages. This information is shown only on the device and is not uploaded or shared with the developer.

### Canvas Sketch Subject Segmentation

Canvas Sketch can optionally isolate a prominent foreground subject before drawing the sketch. Wallpaper pixels, model input, confidence masks, and generated sketches remain in app memory or local app storage and are not transmitted to the developer. If a model does not find a confident subject, Canvas Sketch falls back to sketching the complete wallpaper. The feature is off by default and can be changed in Fine Tuning.

The model-delivery method depends on where Atmo Launcher was obtained:

* **Google Play build:** Subject segmentation uses Google ML Kit. Atmo Launcher checks whether the optional subject model is already installed without starting a download. If it is missing, the user can explicitly request it with the **Download subject model** button. Google Play services downloads and installs that module and may communicate with Google for that purpose under the [Google Privacy Policy](https://policies.google.com/privacy). Atmo Launcher does not access Google account information or collect model-download diagnostics. Once installed, wallpaper segmentation is performed on-device.
* **F-Droid build:** Subject segmentation uses the open-source U2NetP model bundled in the APK and a F-Droid-compatible, source-built LiteRT runtime. It requires no runtime model download and contains no ML Kit or Google Play services dependency.

### Permissions

Atmo Launcher uses Android's wallpaper service and the `SET_WALLPAPER` permission to provide and apply live wallpapers. The Atmo Launcher build removes `INTERNET` from its merged manifest. It requests `ACCESS_NETWORK_STATE` and `ACCESS_WIFI_STATE` for the optional connectivity island controls; those permissions do not grant Internet access. It does not request broad file access, location, camera, microphone, or contacts. In the Google Play build, an explicitly requested ML Kit module is delivered by the separately installed Google Play services application using its own permissions.

The Dynamic Island overlay requires separate system approvals if the user chooses to use it. The overlay starts enabled in app preferences, but it will not run until the required system services are granted:

* **Notification access:** Android lets the listener receive notification metadata and active notification data on-device to render media, calls, timers, and other island activities. App discovery and package selections are stored locally. Text display follows the app privacy controls. The encrypted Inbox is off by default; if the user opts in, selected notification contents may be retained encrypted locally for the configured retention period (default seven days). Android app backup is disabled. No notification data is sent to a developer-operated server.
* **Accessibility service:** Android requires this service to place a capsule above the status bar. The service declares `canRetrieveWindowContent=false` and listens only for window-state changes to track the foreground app. It does not retrieve a window root, read on-screen text, capture pixels, observe touch events, perform gestures, or interact with the keyguard. Android may show the overlay above the lock screen; the app does not replace or unlock Samsung keyguard. With **Privacy lock** enabled, message and generic notification content is hidden while the keyguard is locked.

The selected app names and appearance settings are saved locally. Discovery is in-memory only. The capsule aligns to the device display cutout and is black at rest. It can be hidden for landscape or full-screen apps through its settings, and will not run without the required service approvals. The native Samsung lock screen, fingerprint UI, notifications and Now Bar remain under Android/One UI control; when locked, the overlay can appear above the status region while notification previews stay hidden by Privacy lock.

These Android system approvals are sensitive. The app describes each one before opening the relevant system settings. Do not disable Play Protect or bypass Android warnings to enable them. OEM restrictions can prevent the overlay from working; the app does not offer a privileged bypass.

### Local Storage and Deletion

Wallpaper files, standard and theme-based playlist content, crops, preferences, and palette diagnostic traces are stored locally in the app's private storage. They can be removed by clearing Atmo Launcher's app data or uninstalling the app.

### Dynamic Island and notification data

The integrated Dynamic Island Android v2.4.1 code processes active notification data locally. The Inbox is opt-in and uses Android Keystore-backed encryption; its default state is off. Its configured retention period defaults to seven days. The manifest sets `allowBackup=false` and removes the `INTERNET` permission. Optional third-party modules are separate apps installed only through a user-initiated action; Atmo Launcher does not silently download modules. The source and upstream privacy statement are included with the MIT attribution under `third_party/dynamic-island-android-v2.4.1`.

## Third-Party Services

The F-Droid build uses open-source Android libraries, an open-source on-device inference runtime, and an open-source bundled model. These components do not provide an external service or transmit wallpaper data.

The Google Play build additionally uses Google Play services and ML Kit solely to check, download on explicit request, install, and execute the optional subject-segmentation model. Segmentation itself is performed on-device. Atmo Launcher does not use third-party advertising, tracking, developer-operated analytics, or cloud image processing in either build.

### Changes

Updates to this policy will be documented in the source-code repository and published at the privacy-policy URL used by the app's store listings.

If you have questions, contact the developer at: khansaad45678900@gmail.com
