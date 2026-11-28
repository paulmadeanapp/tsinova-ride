# Build from source

The app uses plain Java and Android command-line build tools; there is no Gradle project or external
runtime dependency. Install JDK 17+, Android SDK platform 35 and Android build-tools 35.0.0.

Set absolute paths in your shell (substitute your own locations):

```sh
export JAVA_HOME="/path/to/jdk-17"
export ANDROID_JAR="/path/to/android-sdk/platforms/android-35/android.jar"
export BUILD_TOOLS="/path/to/android-sdk/build-tools/35.0.0"
export SIGNING_KEYSTORE="/private/path/to/your-signing-key.p12"
read -r -s -p 'Keystore password: ' SIGNING_PASSWORD
printf '\n'
export SIGNING_PASSWORD
sh build.sh
unset SIGNING_PASSWORD
```

The password prompt example uses Bash; launch Bash first if your shell uses different `read` syntax.
The build script expects the keystore/key password arrangement supported by the existing apksigner
invocation. Output: `build/tsinova-ride-standalone-0.3.5.apk`.

Use a privately held signing key. It is not part of this repository. A developer's own key produces
a separately signed build; it normally cannot replace the official project build with the same
package ID. Never commit signing credentials or private keys. Change application ID for a fork
intended to coexist, updating affected manifest/package references as appropriate.

Run the existing host tests with:

```sh
sh tests/run.sh
```

Only JAVA_HOME is required for the host tests. They cover protocol framing/encoding, controller
state, trip integration and range learning. They are not physical BLE or Android UI tests.
Build/signature validation does not establish that the APK is bit-for-bit reproducible from source;
a reproducibility claim needs its own clean rebuild comparison.
