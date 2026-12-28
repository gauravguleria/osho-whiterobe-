#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
test_apk=app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
if [[ ! -f "$test_apk" ]]; then
  echo "Instrumentation APK missing: $test_apk" >&2
  exit 1
fi
sdk="${ANDROID_HOME:?Android SDK is required}"
app_apk=app/build/outputs/apk/debug/app-debug.apk
manifest=$("$sdk/build-tools/35.0.0/aapt" dump xmltree "$app_apk" AndroidManifest.xml)
if grep -Eq 'android\.permission\.REQUEST_INSTALL_PACKAGES|in\.whiterobe\.meditation\.UpdateProvider|in\.whiterobe\.meditation\.debug\.updates' <<< "$manifest"; then
  echo 'The APK must not declare an installer permission or provider.' >&2
  exit 1
fi
if ! grep -Fq 'in.whiterobe.meditation.ManagedAudioProvider' <<< "$manifest"; then
  echo 'The APK must declare the offline audio provider.' >&2
  exit 1
fi
manager="$(command -v sdkmanager)"
avdmanager="$(command -v avdmanager)"
image="system-images;android-35;google_apis;x86_64"
"$manager" --sdk_root="$sdk" "platform-tools" "emulator" "$image"
export PATH="$sdk/platform-tools:$sdk/emulator:$PATH"

# Make the CLI and emulator agree on the AVD index and data directories.
# Hosted runners may export conflicting Android home variables.
avd_root="$(mktemp -d "${RUNNER_TEMP:-/tmp}/white-robe-avd.XXXXXX")"
export ANDROID_USER_HOME="$avd_root/.android"
export ANDROID_EMULATOR_HOME="$ANDROID_USER_HOME"
export ANDROID_AVD_HOME="$ANDROID_USER_HOME/avd"
export ANDROID_SDK_HOME="$avd_root"
export ANDROID_SDK_ROOT="$sdk"
mkdir -p "$ANDROID_AVD_HOME"
export ANDROID_SERIAL=emulator-5554
name=white-robe-smoke
avd_dir="$ANDROID_AVD_HOME/$name.avd"
log=emulator-smoke.log
: > "$log"
if [[ ! -r /dev/kvm || ! -w /dev/kvm ]]; then
  echo "KVM is required for the emulator smoke test" | tee -a "$log" >&2
  exit 1
fi
echo no | "$avdmanager" create avd --force --name "$name" --package "$image" --device pixel_6 --path "$avd_dir" 2>&1 | tee -a "$log"
if [[ ! -f "$avd_dir/config.ini" ]]; then
  echo "AVD configuration missing: $avd_dir/config.ini" | tee -a "$log" >&2
  exit 1
fi
# Older avdmanager releases can register the AVD in a different home directory.
# Recover only the index for the configuration created above, never a different AVD.
if [[ ! -f "$ANDROID_AVD_HOME/$name.ini" ]]; then
  printf 'avd.ini.encoding=UTF-8\npath=%s\ntarget=android-35\n' "$avd_dir" > "$ANDROID_AVD_HOME/$name.ini"
fi
avds="$(emulator -list-avds 2>> "$log")"
printf '%s\n' "$avds" | tee -a "$log"
if ! grep -Fxq "$name" <<< "$avds"; then
  echo "Emulator cannot discover the new AVD" | tee -a "$log" >&2
  exit 1
fi
adb start-server
if adb devices | awk '$1 == "emulator-5554" {found=1} END {exit !found}'; then
  echo "Refusing to use an already-connected emulator-5554" >&2
  exit 1
fi
emulator -avd "$name" -port 5554 -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader -accel on >> "$log" 2>&1 &
pid=$!
cleanup() {
  result=$?
  if [[ "$result" != 0 ]]; then
    echo "Emulator smoke failed (exit $result); startup log follows:" >&2
    tail -100 "$log" >&2 || true
    adb devices -l >&2 || true
  fi
  timeout 10 adb emu kill >/dev/null 2>&1 || true
  kill "$pid" 2>/dev/null || true
}
trap cleanup EXIT
# Detect a dead emulator immediately rather than waiting on ADB for four minutes.
deadline=$((SECONDS + 360))
while (( SECONDS < deadline )); do
  if ! kill -0 "$pid" 2>/dev/null; then
    echo "Emulator exited before boot completed" >&2
    exit 1
  fi
  if [[ "$(timeout 5 adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)" == 1 ]]; then
    break
  fi
  sleep 2
done
if [[ "$(timeout 5 adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)" != 1 ]]; then
  echo "Emulator did not boot within six minutes" >&2
  exit 1
fi
adb shell input keyevent 82
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb install -g "$app_apk"
adb install -g "$test_apk"
python3 tests/device-smoke.py
