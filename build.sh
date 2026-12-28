set -e
: "${KEY_PASS:?Set KEY_PASS to your signing key password}"
J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf out; mkdir -p out/gen out/cls
aapt package -f -m -J out/gen -M AndroidManifest.xml -S res -I $J -F out/a.apk
javac -nowarn -source 8 -target 8 -bootclasspath $J -d out/cls $(find src out/gen -name '*.java')
dalvik-exchange --dex --min-sdk-version=21 --output=out/classes.dex out/cls
(cd out && aapt add a.apk classes.dex)
zipalign -f 4 out/a.apk out/b.apk
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -storepass:env KEY_PASS -alias k -keyalg RSA -keysize 2048 -sigalg SHA256withRSA -startdate -365d -validity 12000 -dname CN=PrayerTimes 2>/dev/null
apksigner sign --ks key.jks --ks-pass env:KEY_PASS --min-sdk-version 21 --v3-signing-enabled false --out PrayerTimes.apk out/b.apk
apksigner verify -v --min-sdk-version 21 PrayerTimes.apk
