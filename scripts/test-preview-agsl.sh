#!/data/data/com.termux/files/usr/bin/sh
set -eu
cd "$(dirname "$0")/.."
atmo_sdk="$HOME/.local/share/atmo-android-sdk"
mkdir -p .build-cache/preview-test/classes .build-cache/preview-test/dex
if [ "$#" -eq 0 ]; then
    python - <<'PY'
from pathlib import Path
s=Path('app/src/main/java/com/app/nosatmosphereeffect/ui/components/ClockGlassPreview.kt').read_text()
Path('.build-cache/preview-test/production.agsl').write_text(s.split('private const val GLASS_AGSL = """',1)[1].split('"""',1)[0])
PY
    set -- "$PWD/.build-cache/preview-test/production.agsl"
fi
javac --release 17 -classpath "$atmo_sdk/platforms/android-37.0/android.jar" \
    -d .build-cache/preview-test/classes scripts/tests/AtmoPreviewCheck.java
java -cp "$atmo_sdk/build-tools/37.0.0/lib/d8.jar" com.android.tools.r8.D8 --min-api 36 \
    --lib "$atmo_sdk/platforms/android-37.0/android.jar" --output .build-cache/preview-test/dex \
    .build-cache/preview-test/classes/AtmoPreviewCheck.class
chmod 444 .build-cache/preview-test/dex/classes.dex
CLASSPATH="$PWD/.build-cache/preview-test/dex/classes.dex" /system/bin/app_process / AtmoPreviewCheck "$1"
