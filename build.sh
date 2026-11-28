#!/bin/sh
set -eu
cd "$(dirname "$0")"
: "${JAVA_HOME:?Set JAVA_HOME to JDK 17 or newer}"
: "${ANDROID_JAR:?Set ANDROID_JAR to Android platform 35 android.jar}"
: "${BUILD_TOOLS:?Set BUILD_TOOLS to Android build-tools 35.0.0 directory}"
: "${SIGNING_KEYSTORE:?Set SIGNING_KEYSTORE to your signing keystore path}"
: "${SIGNING_PASSWORD:?Set SIGNING_PASSWORD to the keystore password}"
mkdir -p build/classes build/dex
"$JAVA_HOME/bin/javac" --release 8 -cp "$ANDROID_JAR" -d build/classes src/org/tsinova/offline/*.java
"$JAVA_HOME/bin/jar" cf build/app.jar -C build/classes .
"$JAVA_HOME/bin/java" -cp "$BUILD_TOOLS/lib/d8.jar" com.android.tools.r8.D8 --min-api 26 --lib "$ANDROID_JAR" --output build/dex build/app.jar
"$BUILD_TOOLS/aapt2" compile --dir res -o build/resources.zip
"$BUILD_TOOLS/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml build/resources.zip -o build/resources.apk --min-sdk-version 26 --target-sdk-version 35
cp build/resources.apk build/unsigned.apk
(cd build/dex && /usr/bin/zip -q ../unsigned.apk classes.dex)
"$BUILD_TOOLS/zipalign" -f 4 build/unsigned.apk build/aligned.apk
"$JAVA_HOME/bin/java" -jar "$BUILD_TOOLS/lib/apksigner.jar" sign --ks "$SIGNING_KEYSTORE" --ks-pass env:SIGNING_PASSWORD --out build/tsinova-ride-standalone-0.3.5.apk build/aligned.apk
"$JAVA_HOME/bin/java" -jar "$BUILD_TOOLS/lib/apksigner.jar" verify --verbose build/tsinova-ride-standalone-0.3.5.apk
echo "Built: build/tsinova-ride-standalone-0.3.5.apk"
