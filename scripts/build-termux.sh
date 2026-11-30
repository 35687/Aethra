#!/data/data/com.termux/files/usr/bin/sh
set -eu
cd "$(dirname "$0")/.."
export JAVA_HOME="$PREFIX/lib/jvm/java-21-openjdk"
export ANDROID_HOME="$HOME/.local/share/atmo-android-sdk"
export PATH="$JAVA_HOME/bin:$PATH"
for atmo_tool in java python aapt2 apksigner glslc glslangValidator; do
    command -v "$atmo_tool" >/dev/null || { echo "Missing $atmo_tool. Run: pkg install openjdk-21 python aapt2 apksigner shaderc glslang"; exit 1; }
done
python scripts/setup-termux-sdk.py
mkdir -p .build-cache output
python scripts/check-glass-shaders.py
./gradlew :app:testV36FdroidDebugUnitTest :app:assembleV36FdroidRelease \
    :app:assembleV31FdroidRelease \
    -PtermuxBuild=true -Dorg.gradle.native=false \
    -Dorg.gradle.java.home="$JAVA_HOME" \
    -Pandroid.aapt2FromMavenOverride="$PREFIX/bin/aapt2" \
    --max-workers=2 --console=plain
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
    --out output/Atmo-Island-S26.apk \
    app/build/outputs/apk/v36Fdroid/release/app-v36-fdroid-release-unsigned.apk
apksigner sign --ks "$KEYSTORE" --ks-key-alias atmoglass-s26 \
    --ks-pass "file:$PASSWORD_FILE" \
    --out output/Atmo-Island-Android12.apk \
    app/build/outputs/apk/v31Fdroid/release/app-v31-fdroid-release-unsigned.apk
apksigner verify --verbose --print-certs output/Atmo-Island-S26.apk
apksigner verify --verbose --print-certs output/Atmo-Island-Android12.apk
(cd output && sha256sum Atmo-Island-S26.apk) > output/Atmo-Island-S26.apk.sha256
(cd output && sha256sum Atmo-Island-Android12.apk) > output/Atmo-Island-Android12.apk.sha256
if [ -w /storage/emulated/0/Download ]; then
    cp output/Atmo-Island-S26.apk output/Atmo-Island-S26.apk.sha256 /storage/emulated/0/Download/
    cp output/Atmo-Island-Android12.apk output/Atmo-Island-Android12.apk.sha256 /storage/emulated/0/Download/
    echo 'APKs saved in Downloads/Atmo-Island-S26.apk and Downloads/Atmo-Island-Android12.apk'
else
    echo 'APKs are ready in output/. Termux cannot write directly to Downloads.'
    echo 'Run python scripts/serve-apk-local.py in a Termux session and open its 127.0.0.1 link in the phone browser.'
fi
