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
    -PtermuxBuild=true -Dorg.gradle.native=false \
    -Dorg.gradle.java.home="$JAVA_HOME" \
    -Pandroid.aapt2FromMavenOverride="$PREFIX/bin/aapt2" \
    --max-workers=2 --console=plain
umask 077
mkdir -p .signing
if [ ! -e .signing/s26-release.p12 ]; then
    if [ ! -e .signing/store-password ]; then
        python -c 'import secrets; print(secrets.token_hex(32))' > .signing/store-password
    fi
    java sun.security.tools.keytool.Main -genkeypair -keystore .signing/s26-release.p12 -storetype PKCS12 \
        -storepass:file .signing/store-password -alias atmoglass-s26 \
        -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=Atmo Glass S26'
fi
apksigner sign --ks .signing/s26-release.p12 --ks-key-alias atmoglass-s26 \
    --ks-pass file:.signing/store-password \
    --out output/Atmo-Glass-S26.apk \
    app/build/outputs/apk/v36Fdroid/release/app-v36-fdroid-release-unsigned.apk
apksigner verify --verbose --print-certs output/Atmo-Glass-S26.apk
(cd output && sha256sum Atmo-Glass-S26.apk) > output/Atmo-Glass-S26.apk.sha256
if [ -w /storage/emulated/0/Download ]; then
    cp output/Atmo-Glass-S26.apk /storage/emulated/0/Download/
    cp output/Atmo-Glass-S26.apk.sha256 /storage/emulated/0/Download/
    echo 'APK saved in Downloads/Atmo-Glass-S26.apk'
else
    echo 'APK ready in output/Atmo-Glass-S26.apk. Android has not granted Termux access to Downloads.'
    echo 'Use Android storage permission or the document/share picker to export it.'
fi
