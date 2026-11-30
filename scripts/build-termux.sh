#!/data/data/com.termux/files/usr/bin/sh
set -eu
cd "$(dirname "$0")/.."
export JAVA_HOME="$PREFIX/lib/jvm/java-21-openjdk"
export ANDROID_HOME="$HOME/.local/share/atmo-android-sdk"
export PATH="$JAVA_HOME/bin:$PATH"
for atmo_tool in java python aapt2 apksigner aidl glslc glslangValidator; do
    command -v "$atmo_tool" >/dev/null || { echo "Missing $atmo_tool. Run: pkg install openjdk-21 python aapt2 apksigner aidl shaderc glslang"; exit 1; }
done
python scripts/setup-termux-sdk.py
mkdir -p .build-cache output
python scripts/check-glass-shaders.py
AIDL_TOOL="$ANDROID_HOME/build-tools/37.0.0/aidl"
AIDL_BACKUP="$AIDL_TOOL.termux-backup"
restore_aidl() {
    if [ -e "$AIDL_BACKUP" ]; then
        mv "$AIDL_BACKUP" "$AIDL_TOOL"
    fi
}
if [ -e "$AIDL_TOOL" ]; then
    if [ -e "$AIDL_BACKUP" ]; then
        echo "Refusing to overwrite an existing AIDL backup: $AIDL_BACKUP"
        exit 1
    fi
    mv "$AIDL_TOOL" "$AIDL_BACKUP"
    trap restore_aidl EXIT
    ln -s "$PREFIX/bin/aidl" "$AIDL_TOOL"
fi
./gradlew :app:testV36FdroidDebugUnitTest :app:assembleV36FdroidRelease \
    :app:assembleV31FdroidRelease \
    -PtermuxBuild=true -Dorg.gradle.native=false \
    -Dorg.gradle.java.home="$JAVA_HOME" \
    -Pandroid.aapt2FromMavenOverride="$PREFIX/bin/aapt2" \
    --max-workers=2 --console=plain
restore_aidl
trap - EXIT
SIGNING_DIR=${ATMOS_SIGNING_DIR:-.signing}
KEYSTORE=${ATMOS_SIGNING_KEYSTORE:-$SIGNING_DIR/s26-release.p12}
PASSWORD_FILE=${ATMOS_SIGNING_PASSWORD_FILE:-$SIGNING_DIR/store-password}
if [ ! -r "$KEYSTORE" ] || [ ! -r "$PASSWORD_FILE" ]; then
    echo 'Missing the existing release signing key or password file.'
    echo 'Set ATMOS_SIGNING_DIR to the private .signing directory; the build will not generate a replacement key.'
    exit 1
fi

umask 077
apksigner sign --ks "$KEYSTORE" --ks-key-alias atmoglass-s26 \
    --ks-pass "file:$PASSWORD_FILE" \
    --out output/Atmo-Launcher-S26.apk \
    app/build/outputs/apk/v36Fdroid/release/app-v36-fdroid-release-unsigned.apk
apksigner sign --ks "$KEYSTORE" --ks-key-alias atmoglass-s26 \
    --ks-pass "file:$PASSWORD_FILE" \
    --out output/Atmo-Launcher-Android12.apk \
    app/build/outputs/apk/v31Fdroid/release/app-v31-fdroid-release-unsigned.apk
apksigner verify --verbose --print-certs output/Atmo-Launcher-S26.apk
apksigner verify --verbose --print-certs output/Atmo-Launcher-Android12.apk
(cd output && sha256sum Atmo-Launcher-S26.apk) > output/Atmo-Launcher-S26.apk.sha256
(cd output && sha256sum Atmo-Launcher-Android12.apk) > output/Atmo-Launcher-Android12.apk.sha256
if [ -w /storage/emulated/0/Download ]; then
    cp output/Atmo-Launcher-S26.apk output/Atmo-Launcher-S26.apk.sha256 /storage/emulated/0/Download/
    cp output/Atmo-Launcher-Android12.apk output/Atmo-Launcher-Android12.apk.sha256 /storage/emulated/0/Download/
    echo 'APKs saved in Downloads/Atmo-Launcher-S26.apk and Downloads/Atmo-Launcher-Android12.apk'
else
    echo 'APKs are ready in output/. Termux cannot write directly to Downloads.'
    echo 'Run python scripts/serve-apk-local.py in a Termux session and open its 127.0.0.1 link in the phone browser.'
fi
