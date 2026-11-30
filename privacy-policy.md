## Privacy Policy

**Last updated: July 22, 2026**

Atmo Island is a live wallpaper application designed to process wallpapers locally on your Android device. It does not require an account and does not contain advertising or developer-operated analytics.

### Wallpaper and Image Data

Images selected for wallpapers are cropped, stored, rendered, and analyzed locally on the device. Atmo Island does not upload wallpaper images, subject masks, or generated sketches to the developer or to a remote server.

### Theme and Color Processing

Theme Playlists read Android's current Light or Dark appearance state so the app can choose the matching local playlist. When **Sync System Colors** is enabled, Atmo Island extracts colors from the active wallpaper on-device and publishes them through Android's wallpaper color API. The device manufacturer ultimately decides whether and how those colors update the wider system palette.

The hidden Palette Diagnostics screen can display the locally extracted colors, Android's wallpaper API colors, current system accent resources, device manufacturer and model, and local wallpaper-engine status or error messages. This information is shown only on the device and is not uploaded or shared with the developer.

### Canvas Sketch Subject Segmentation

Canvas Sketch can optionally isolate a prominent foreground subject before drawing the sketch. Wallpaper pixels, model input, confidence masks, and generated sketches remain in app memory or local app storage and are not transmitted to the developer. If a model does not find a confident subject, Canvas Sketch falls back to sketching the complete wallpaper. The feature is off by default and can be changed in Fine Tuning.

The model-delivery method depends on where Atmo Island was obtained:

* **Google Play build:** Subject segmentation uses Google ML Kit. Atmo Island checks whether the optional subject model is already installed without starting a download. If it is missing, the user can explicitly request it with the **Download subject model** button. Google Play services downloads and installs that module and may communicate with Google for that purpose under the [Google Privacy Policy](https://policies.google.com/privacy). Atmo Island does not access Google account information or collect model-download diagnostics. Once installed, wallpaper segmentation is performed on-device.
* **F-Droid build:** Subject segmentation uses the open-source U2NetP model bundled in the APK and a F-Droid-compatible, source-built LiteRT runtime. It requires no runtime model download and contains no ML Kit or Google Play services dependency.

### Permissions

Atmo Island uses Android's wallpaper service and the `SET_WALLPAPER` permission to provide and apply live wallpapers. The F-Droid build does not request `INTERNET` or `ACCESS_NETWORK_STATE`, broad file access, location, camera, microphone, or contacts. In the Google Play build, an explicitly requested ML Kit module is delivered by the separately installed Google Play services application using its own permissions.

The Dynamic Island feature is off by default and requires two separate system approvals if the user chooses to use it:

* **Notification access:** Android lets the listener receive notification metadata. Atmo records a package name and app label only while the user explicitly enables app discovery. It reads title/body/action labels only for packages the user selects and only while **Show notification text** is on. The app keeps at most three currently active summaries in process memory; it does not persist or log notification content, and clears it on notification removal, service disconnect, island disable, or screen-off.
* **Accessibility service:** Android requires this service to place a capsule above the status bar. The service declares `canRetrieveWindowContent=false`, listens only for window-state changes and uses the platform full-screen flag to hide the capsule. It never requests a window root, reads text, captures pixels, observes touch events, performs gestures, or interacts with the keyguard. It detaches the overlay and clears active summaries when the screen turns off or the service is revoked.

The selected app names and appearance settings are saved locally. Discovery is in-memory only. The capsule hides while the screen is off, keyguard is locked, an app is full-screen (unless the user changes that setting), either required approval is missing, or there is no selected app activity. The native Samsung lock screen, fingerprint UI, notifications and Now Bar remain under Android/One UI control.

These Android system approvals are sensitive. The app describes each one before opening the relevant system settings. Do not disable Play Protect or bypass Android warnings to enable them. OEM restrictions can prevent the overlay from working; the app does not offer a privileged bypass.

### Local Storage and Deletion

Wallpaper files, standard and theme-based playlist content, crops, preferences, and palette diagnostic traces are stored locally in the app's private storage. They can be removed by clearing Atmo Island's app data or uninstalling the app.

### Third-Party Services

The F-Droid build uses open-source Android libraries, an open-source on-device inference runtime, and an open-source bundled model. These components do not provide an external service or transmit wallpaper data.

The Google Play build additionally uses Google Play services and ML Kit solely to check, download on explicit request, install, and execute the optional subject-segmentation model. Segmentation itself is performed on-device. Atmo Island does not use third-party advertising, tracking, developer-operated analytics, or cloud image processing in either build.

### Changes

Updates to this policy will be documented in the source-code repository and published at the privacy-policy URL used by the app's store listings.

If you have questions, contact the developer at: khansaad45678900@gmail.com
