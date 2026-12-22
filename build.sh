#!/bin/sh
# Needs: aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 (Ubuntu packages) and a JDK.
set -e
cd "$(dirname "$0")"
J=/usr/lib/android-sdk/platforms/android-23/android.jar
V="--min-sdk-version 26 --target-sdk-version 34"
rm -rf out && mkdir -p out/gen out/obj
aapt package -f -m -J out/gen -M AndroidManifest.xml -S res -I $J $V
javac -nowarn --release 8 -cp $J -d out/obj src/com/yogi/tracker/*.java out/gen/com/yogi/tracker/R.java
dalvik-exchange --dex --min-sdk-version=26 --output=out/classes.dex out/obj
aapt package -f -M AndroidManifest.xml -S res -A assets -I $J $V -F out/u.apk
(cd out && aapt add u.apk classes.dex >/dev/null)
zipalign -p -f 4 out/u.apk out/a.apk
apksigner sign --ks "${KEYSTORE:-tracker.keystore}" --ks-pass "pass:${KEYSTORE_PASS:?set KEYSTORE_PASS}" --out Banki.apk out/a.apk
apksigner verify Banki.apk
