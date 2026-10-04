#!/bin/bash
# Hata ayıklama APK'sını derler; ekrana yalnız ilk hatayı basar. Bağlı bir Android cihaz varsa yükleyip açar.
# JDK 21 kullanılır (JDK 25 ile Gradle çalışmıyor).
cd "$(dirname "$0")"
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
./gradlew -q assembleDebug > build.log 2>&1 || { grep -m1 -E "^e:|What went wrong" -A2 build.log; exit 1; }
APK=app/build/outputs/apk/debug/app-debug.apk
ADB="$HOME/Library/Android/sdk/platform-tools/adb"
if "$ADB" get-state >/dev/null 2>&1; then
  "$ADB" install -r "$APK" >/dev/null && "$ADB" shell am start -n com.ozden.namaz/.AnaEtkinlik >/dev/null && echo "Cihazda çalışıyor."
else
  echo "APK hazır: $APK"
fi
