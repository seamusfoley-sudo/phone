#!/bin/bash
# Launch the app on the emulator with a saved account and report crashes + a screenshot.
set -u
PKG=ie.spnvoip.phone
APK=app/build/outputs/apk/debug/app-debug.apk

seed() {  # $1 = outbound proxy ("" for none)
  cat > /tmp/account.xml <<XML
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="username">301</string>
    <string name="password">testpass</string>
    <string name="domain">pbx.example.com</string>
    <string name="transport">TCP</string>
    <int name="keepalive" value="120" />
    <int name="expiry" value="3600" />
    <string name="pickup">*8</string>
    <string name="dpickup">**</string>
    <string name="proxy">$1</string>
</map>
XML
  adb push /tmp/account.xml /data/local/tmp/account.xml >/dev/null
  adb shell "run-as $PKG sh -c 'mkdir -p shared_prefs && cp /data/local/tmp/account.xml shared_prefs/account.xml'"
}

run_case() {  # $1 = label, $2 = proxy
  echo "================ CASE: $1 ================"
  adb shell am force-stop $PKG
  adb shell pm clear $PKG >/dev/null
  for p in android.permission.RECORD_AUDIO android.permission.POST_NOTIFICATIONS android.permission.READ_CONTACTS; do
    adb shell pm grant $PKG $p 2>/dev/null
  done
  seed "$2"
  adb logcat -c
  adb shell am start -W -n $PKG/.MainActivity
  sleep 20
  if adb shell pidof $PKG >/dev/null; then echo "RESULT[$1]: app process ALIVE"; else echo "RESULT[$1]: app process DEAD"; fi
  echo "---- crash log ($1) ----"
  adb logcat -d -b crash
  adb logcat -d | grep -E "AndroidRuntime|FATAL|Spnvoip|liblinphone|DEBUG   :" | head -150
  echo "---- screenshot ($1) base64 ----"
  adb exec-out screencap -p | base64 -w0; echo
  echo "---- end screenshot ----"
}

adb install -r -g "$APK" || exit 1
run_case "no-proxy" ""
run_case "with-proxy" "sbc.example.com:5060"
