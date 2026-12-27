#!/bin/bash
set -e; export PATH=/usr/lib/jvm/java-17-openjdk/bin:$PATH; cd "$(dirname "$0")"; export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
BT=/opt/android-sdk/build-tools/36.0.0; AJ=/opt/android-sdk/platforms/android-34/android.jar
rm -rf out; mkdir -p out/cls
$BT/aapt2 link -o out/base.apk -I $AJ --manifest AndroidManifest.xml -A assets
$JAVA_HOME/bin/javac -source 8 -target 8 -cp $AJ -d out/cls src/com/jg/bigwords/*.java 2>&1 | grep -v warning || true
$BT/d8 --lib $AJ --output out out/cls/com/jg/bigwords/*.class
cp out/base.apk out/app.apk; (cd out && zip -q app.apk classes.dex)
[ -f ks.jks ] || $JAVA_HOME/bin/keytool -genkeypair -keystore ks.jks -storepass bigwords -alias k -keypass bigwords -dname CN=bw -keyalg RSA -keysize 2048 -validity 10000
$BT/zipalign -f 4 out/app.apk out/aligned.apk
$BT/apksigner sign --ks ks.jks --ks-pass pass:bigwords --out bigwords.apk out/aligned.apk
echo built bigwords.apk
