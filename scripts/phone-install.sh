#!/bin/sh
# Back up the installed build, install the debug APK, print the phone state.
# Stops at once when no phone is connected: adb otherwise waits without limit.
set -e
P=io.github.warleysr.dechainer
cd "$(dirname "$0")/.."
[ "$(adb get-state 2>/dev/null)" = "device" ] || { echo "No authorised phone on adb"; exit 1; }
mkdir -p build/backup
adb pull "$(adb shell pm path $P | head -1 | sed 's/package://' | tr -d '\r')" \
  "build/backup/dechainer-$(date +%Y%m%d-%H%M%S).apk" | tail -1
adb install -r app/build/outputs/apk/debug/app-debug.apk | tail -1
sleep 10
adb shell dumpsys package $P | grep -m1 versionName
echo "service bound: $(adb shell dumpsys accessibility | grep -c 'label=Déchaîner')"
echo "--- suspended"; adb shell dumpsys package packages | awk '/^  Package \[/{p=$2} /suspended=true/{print p}' | sort -u
echo "--- hidden"; adb shell dumpsys package packages | awk '/^  Package \[/{p=$2} /User 0:.*hidden=true/{print p}' | sort -u
echo "--- device policy restrictions"; adb shell dumpsys user | grep -A8 "Device policy restrictions" | head -10
echo "--- crashes"; adb logcat -d -t 4000 | grep -A8 "FATAL EXCEPTION" | grep -iE "dechain|Exception" | head -8 || true
