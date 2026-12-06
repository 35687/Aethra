# Aethra One UI-style Home Experience

## Intent

Expand Aethra's optional Android Home activity from a pinned-app screen into a usable, familiar Galaxy-style home experience. It should keep the system wallpaper and Samsung-native lock screen/notifications/Now Bar, while avoiding Good Lock, root, Shizuku, broad permissions, network access, and private Samsung APIs.

## Goals

- Multiple home pages with a selected main page and swipe navigation.
- Place, drag-reorder, move between pages and remove app shortcuts; create a named folder by selecting at least two Home apps; open folder contents.
- Host installed Android app widgets through the public `AppWidgetHost` API, with Android's system picker/bind/configuration flows and provider-supported resize controls.
- Basic Home settings for grid density, icon labels, and Aethra-local icon tint/size.
- Long-press edit mode with direct drag handles, page move controls, widget sizing affordances, clear affordances, system-like spacing and rounded app surfaces; retain Aethra visual identity and wallpaper pass-through.
- Persist layout and widget IDs across activity/process restarts and provide an empty/reset path if stored items are invalid.
- Keep Android 12+ API 31 and Galaxy S26 API 36 variants supported.

## Non-goals and limits

- This does not replace or modify Samsung One UI Home internals. Aethra must be selected as Android's Home app to display its surface.
- Samsung-only services such as Now Brief, Good Lock modules, Samsung's private widget catalog and proprietary home gestures remain unavailable to a third-party launcher.
- No lock-screen replacement, notification listener, accessibility service, overlay permission, root, Shizuku, or network capability.
- The exact One UI proprietary artwork is not copied; use Android-provided app icons/widgets and Aethra surfaces.

## Approaches considered

1. Open One UI Home and add Aethra settings over it: rejected because it cannot deliver integrated layout/custom icon controls and cannot safely manipulate Samsung's private launcher.
2. Draw mock widgets/cards in Compose: rejected because apps' actual widget interactions, configuration and updates would be missing.
3. Implement a real optional launcher using public Android APIs, including `AppWidgetHost`: selected because it provides the closest behavior while leaving lock screen, biometrics, notifications and Now Bar to the system. Widgets require explicit system-mediated binding and configuration.

## UX and architecture

The Home view is a horizontally paged grid over the current system wallpaper. The dock remains anchored. The app drawer opens with an upward swipe and exposes all launchable apps with search. Long-press enters edit mode and shows Home actions (Widgets, Home settings, wallpaper shortcut); app shortcut context actions include remove, app info, and folder creation. A folder opens as a rounded surface over the wallpaper. Widget placement is mediated by Android's picker, bind permission activity and optional provider configuration activity.

Persist a versioned local launcher layout model (pages, ordered shortcuts, folders, widget IDs/provider component, grid settings) in app-private storage. Use the existing favorite/tint values only as migration input; do not reset an owner's current layout on upgrade. Store only normal package/component names and widget IDs; no account, contacts, messages, or other personal data.

## Constraints

- Keep `applicationId=com.personal.atmoisland`, release signing, existing modules and licenses.
- No dependency installation, Internet, ads, trackers or telemetry.
- Use Android public APIs. Request only the Android system Home role and system widget binding consent as needed.
- Build and inspect APKs for API 31 and 36; do not claim device validation without a Galaxy test.

## Builder calls

- Use fixed cell grids with 4x6 and 5x6 presets. Drag handles reorder app and folder cells; directional controls also move selected cells between pages. Free-form positioning remains out of scope.
- Native widgets use configurable grid spans and height controls only when their provider advertises that resize direction; update size guidance through the public `AppWidgetHostView` API. Deletion must call `deleteAppWidgetId`.
- If widget hosting cannot be completed safely in this iteration, keep the picker UI out of the build rather than shipping a fake or dead control.
