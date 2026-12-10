#!/data/data/com.termux/files/usr/bin/bash
set -e
PLATFORM="$HOME/android-sdk/android.jar"
rm -rf build
mkdir -p build/gen build/obj build/apk
aapt2 compile --dir res -o build/res.zip
aapt2 link -o build/unaligned.apk -I "$PLATFORM" --manifest AndroidManifest.xml --java build/gen build/res.zip
find src build/gen -name "*.java" > build/sources.txt
javac -source 1.8 -target 1.8 -classpath "$PLATFORM" -d build/obj @build/sources.txt
d8 --lib "$PLATFORM" --output build/apk $(find build/obj -name "*.class")
cd build/apk && zip -u ../unaligned.apk classes.dex && cd ../..
if [ ! -f build/debug.keystore ]; then
    keytool -genkeypair -v -keystore build/debug.keystore -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -storepass android -keypass android -dname "CN=M92,O=Termux,C=SA"
fi
apksigner sign --ks build/debug.keystore --ks-pass pass:android --key-pass pass:android --out M92keyboard.apk build/unaligned.apk
echo "تم البناء الكامل بنجاح!"
