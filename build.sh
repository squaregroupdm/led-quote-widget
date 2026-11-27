#!/usr/bin/env bash
# Builds LED-Quote.apk straight from the Android SDK tools (no Gradle needed).
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [ -z "$SDK" ]; then echo "Android SDK not found (ANDROID_HOME is empty)"; exit 1; fi

PLATFORM=""
for v in 34 35 36 33; do
  if [ -f "$SDK/platforms/android-$v/android.jar" ]; then PLATFORM="$SDK/platforms/android-$v"; break; fi
done
if [ -z "$PLATFORM" ]; then echo "No suitable Android platform installed:"; ls "$SDK/platforms" || true; exit 1; fi

BT=""
for d in $(ls "$SDK/build-tools" | sort -Vr); do
  t="$SDK/build-tools/$d"
  if [ -x "$t/aapt2" ] && [ -x "$t/d8" ] && [ -x "$t/zipalign" ] && [ -x "$t/apksigner" ]; then BT="$t"; break; fi
done
if [ -z "$BT" ]; then echo "No complete build-tools found:"; ls "$SDK/build-tools" || true; exit 1; fi

VERSION_CODE="${GITHUB_RUN_NUMBER:-1}"
echo "Platform:    $PLATFORM"
echo "Build tools: $BT"
echo "Version:     1.$VERSION_CODE"

rm -rf build
mkdir -p build/gen build/classes build/dex

echo "== resources =="
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -o build/unaligned.apk \
  -I "$PLATFORM/android.jar" \
  --manifest AndroidManifest.xml \
  -A assets \
  --java build/gen \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code "$VERSION_CODE" --version-name "1.$VERSION_CODE" \
  build/res.zip

echo "== java =="
javac -source 8 -target 8 -Xlint:-options -encoding UTF-8 \
  -classpath "$PLATFORM/android.jar" -d build/classes \
  $(find src build/gen -name '*.java')

echo "== dex =="
(cd build/classes && jar cf ../classes.jar .)
"$BT/d8" --release --min-api 26 --lib "$PLATFORM/android.jar" --output build/dex build/classes.jar

echo "== package =="
(cd build/dex && zip -q ../unaligned.apk classes.dex)
"$BT/zipalign" -f -p 4 build/unaligned.apk build/aligned.apk

echo "== sign =="
"$BT/apksigner" sign --ks signing/release.p12 --ks-type PKCS12 \
  --ks-pass pass:ledquote --ks-key-alias led \
  --out build/LED-Quote.apk build/aligned.apk
"$BT/apksigner" verify --verbose build/LED-Quote.apk > build/verify.txt
sed -n '1,5p' build/verify.txt
"$BT/aapt2" dump badging build/LED-Quote.apk > build/badging.txt
sed -n '1,4p' build/badging.txt
ls -la build/LED-Quote.apk
echo "BUILD OK"
