#!/usr/bin/env bash
set -euo pipefail
mkdir -p evidence
adb shell wm size 720x1280
adb shell wm density 240
adb install -r prebuilt/outputs/apk/debug/app-debug.apk
adb install -r prebuilt/outputs/apk/androidTest/debug/app-debug-androidTest.apk
# Instrumentation never logs in to a real account or submits a bet.
set +e
adb shell am instrument -w -r mz.pridebet.app.test/androidx.test.runner.AndroidJUnitRunner | tee evidence/instrumentation.txt
rc=${PIPESTATUS[0]}
set -e
adb pull /sdcard/Android/data/mz.pridebet.app/files/screenshots evidence/ || true
if [ "$rc" != 0 ] || ! grep -q 'OK (8 tests)' evidence/instrumentation.txt; then
  adb logcat -d -t 1500 > evidence/logcat.txt
  exit 1
fi
