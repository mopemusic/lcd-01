#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
TOOLS="${ANDROID_BUILD_TOOLS:-$PWD/../bau/toolchain/android-15}"
JAR="${ANDROID_PLATFORM_JAR:-$PWD/../bau/toolchain/android-35/android.jar}"
ECJ="${ECJ_JAR:-$PWD/../bau/toolchain/ecj.jar}"
mkdir -p build/classes build/dex dist .signing
find build/classes -name '*.class' -delete
"$TOOLS/aapt2" compile --dir src/main/res -o build/resources.zip
"$TOOLS/aapt2" link -o build/resources.apk --manifest src/main/AndroidManifest.xml -I "$JAR" --java build build/resources.zip
java -jar "$ECJ" -nowarn -source 8 -target 8 -bootclasspath "$JAR" -classpath "$TOOLS/core-lambda-stubs.jar" -d build/classes $(find src/main/java build/br -name '*.java')
rm -f build/classes.jar
(cd build/classes && zip -qr ../classes.jar .)
"$TOOLS/d8" --release --min-api 26 --lib "$JAR" --output build/dex build/classes.jar
cp build/resources.apk build/unsigned.apk
(cd build/dex && zip -q -0 ../unsigned.apk classes.dex)
"$TOOLS/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk
if [ ! -f .signing/keystore.p12 ]; then
  umask 077; python -c 'import secrets;print(secrets.token_urlsafe(30))' > .signing/password
  keytool -genkeypair -keystore .signing/keystore.p12 -storetype PKCS12 -storepass:file .signing/password -keypass:file .signing/password -keyalg RSA -keysize 2048 -validity 10000 -alias lcd -dname "CN=LCD-01 Launcher,O=LCD-01"
fi
OUT="dist/LCD-01-v1.10.apk"
"$TOOLS/apksigner" sign --ks .signing/keystore.p12 --ks-pass file:.signing/password --ks-key-alias lcd --out "$OUT" build/aligned.apk
"$TOOLS/apksigner" verify --verbose --print-certs "$OUT"
"$TOOLS/zipalign" -c 4 "$OUT"
"$TOOLS/aapt2" dump badging "$OUT"
ls -l "$OUT"
