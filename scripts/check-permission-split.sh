#!/usr/bin/env bash
# Guards the debug/release split of the custom permissions (docs/aethra/DECISIONS.md, ADR-007).
# Usage: scripts/check-permission-split.sh   (needs ANDROID_HOME or ~/Android/Sdk, builds with ./gradlew)
set -euo pipefail
cd "$(dirname "$0")/.."
./gradlew -q assembleV36FdroidDebug processV36FdroidReleaseMainManifest
sdk="${ANDROID_HOME:-$HOME/Android/Sdk}"
aapt2="$(ls -d "$sdk"/build-tools/*/aapt2 | sort -V | tail -1)"
apk=app/build/outputs/apk/v36Fdroid/debug/app-v36-fdroid-debug.apk
rel=app/build/intermediates/merged_manifest/v36FdroidRelease/processV36FdroidReleaseMainManifest/AndroidManifest.xml
fail=0
declared="$("$aapt2" dump permissions "$apk" | grep -E '^permission: ' || true)"
for n in MODULE_API HOST; do
  if grep -qE "permission: com\.ajit\.dynamicisland\.permission\.$n\$" <<<"$declared"; then echo "FAIL debug declares production $n"; fail=1; fi
  if ! grep -qE "permission: com\.ajit\.dynamicisland\.permission\.$n\.debug\$" <<<"$declared"; then echo "FAIL debug misses $n.debug"; fail=1; fi
  if ! grep -q "android:name=\"com.ajit.dynamicisland.permission.$n\"" "$rel"; then echo "FAIL release misses production $n"; fail=1; fi
done
grep -q 'android:knownCerts' "$rel" || { echo "FAIL release lost knownCerts"; fail=1; }
grep -q 'permission.MODULE_API.debug\|permission.HOST.debug' "$rel" && { echo "FAIL release contains debug permission"; fail=1; }
[ "$fail" = 0 ] && echo "OK: debug uses renamed permissions, release keeps production names and knownCerts"
exit "$fail"
