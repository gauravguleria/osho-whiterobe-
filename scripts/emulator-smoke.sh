#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
sdk="${ANDROID_HOME:?Android SDK is required}"
manager="$(command -v sdkmanager)"
image="system-images;android-35;google_apis;x86_64"
"$manager" --sdk_root="$sdk" "platform-tools" "emulator" "$image"
export PATH="$sdk/platform-tools:$sdk/emulator:$PATH"
if [[ ! -r /dev/kvm || ! -w /dev/kvm ]]; then
  echo "KVM is required for the emulator smoke test" >&2
  exit 1
fi
echo no | avdmanager create avd --force --name white-robe-smoke --package "$image" --device pixel_6
emulator -avd white-robe-smoke -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect -accel on > emulator-smoke.log 2>&1 &
pid=$!
trap 'adb emu kill >/dev/null 2>&1 || true; kill "$pid" 2>/dev/null || true' EXIT
timeout 240 adb wait-for-device
for i in $(seq 1 120); do
  [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == 1 ]] && break
  sleep 2
done
[[ "$(adb shell getprop sys.boot_completed | tr -d '\r')" == 1 ]]
adb shell input keyevent 82
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb install -g app/build/outputs/apk/debug/app-debug.apk
python3 tests/device-smoke.py
