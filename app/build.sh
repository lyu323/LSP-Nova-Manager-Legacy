#!/usr/bin/env bash
# Build a real, installable APK without Gradle / AndroidX / Compose.
# Only aapt2 + javac + d8 + zipalign + apksigner from the Android SDK are needed.
set -euo pipefail

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [ -z "$SDK" ]; then echo "ANDROID_HOME is not set" >&2; exit 1; fi
BT="$SDK/build-tools/35.0.0"
PLATFORM="$SDK/platforms/android-35/android.jar"
APP="$(cd "$(dirname "$0")" && pwd)"
OUT="$APP/build"

rm -rf "$OUT"
mkdir -p "$OUT/compiled" "$OUT/gen" "$OUT/classes" "$OUT/dex"

echo "==> aapt2 compile"
"$BT/aapt2" compile --dir "$APP/res" -o "$OUT/compiled/res.zip"

echo "==> aapt2 link"
"$BT/aapt2" link \
  -o "$OUT/base.apk" \
  -I "$PLATFORM" \
  --manifest "$APP/AndroidManifest.xml" \
  -R "$OUT/compiled/res.zip" \
  --auto-add-overlay \
  -0 arsc \
  --java "$OUT/gen" \
  --min-sdk-version 26 \
  --target-sdk-version 35 \
  --version-code 1 \
  --version-name "1.0.0"

echo "==> javac"
find "$OUT/gen" "$APP/src" -name '*.java' > "$OUT/sources.txt"
javac -source 8 -target 8 -encoding UTF-8 \
  -classpath "$PLATFORM" \
  -d "$OUT/classes" \
  @"$OUT/sources.txt"

echo "==> d8"
"$BT/d8" --lib "$PLATFORM" --min-api 26 --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class' | sort)

echo "==> package dex"
(cd "$OUT/dex" && zip -q "$OUT/base.apk" classes.dex)

echo "==> zipalign"
"$BT/zipalign" -f 4 "$OUT/base.apk" "$OUT/aligned.apk"

echo "==> keystore"
keytool -genkeypair -keystore "$OUT/nova.keystore" \
  -alias nova -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass android -keypass android \
  -dname "CN=LSP Nova, OU=Open Source, O=LSP Nova, L=CN, ST=CN, C=CN" >/dev/null 2>&1

echo "==> apksigner"
"$BT/apksigner" sign \
  --ks "$OUT/nova.keystore" --ks-pass pass:android \
  --key-pass pass:android --ks-key-alias nova \
  --v1-signing-enabled true --v2-signing-enabled true \
  --out "$OUT/LSP-Nova-Manager.apk" "$OUT/aligned.apk"

"$BT/apksigner" verify --verbose "$OUT/LSP-Nova-Manager.apk"
echo "==> done: $OUT/LSP-Nova-Manager.apk"
ls -lh "$OUT/LSP-Nova-Manager.apk"
