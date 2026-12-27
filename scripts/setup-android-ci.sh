#!/usr/bin/env bash
set -euo pipefail

# GitHub's hosted runners don't always expose an Android SDK on PATH.
# Install a pinned official command-line tools archive when necessary.
export JAVA_HOME="${JAVA_HOME_17_X64:-${JAVA_HOME:?JDK 17 is required}}"
export PATH="$JAVA_HOME/bin:$PATH"
sdk="${ANDROID_HOME:-${RUNNER_TEMP:-/tmp}/white-robe-android-sdk}"
if [[ -d "$sdk" && ! -w "$sdk" ]]; then
  sdk="${RUNNER_TEMP:-/tmp}/white-robe-android-sdk"
fi
mkdir -p "$sdk"
manager="$(command -v sdkmanager || true)"
if [[ -z "$manager" ]]; then
  manager="$(find "$sdk/cmdline-tools" -type f -name sdkmanager 2>/dev/null | head -1 || true)"
fi
if [[ -z "$manager" ]]; then
  archive="${RUNNER_TEMP:-/tmp}/white-robe-commandlinetools.zip"
  checksum=4e4c464f145a7512b57d088ac6c278c03c9eea610886b35a5e0804e74eedf583
  curl --fail --silent --show-error --location --proto '=https' --tlsv1.2 --retry 3 \
    -o "$archive" "https://dl.google.com/android/repository/commandlinetools-linux-15859902_latest.zip"
  printf '%s  %s\n' "$checksum" "$archive" | sha256sum --check
  mkdir -p "$sdk/cmdline-tools/latest"
  unpack="$(mktemp -d)"
  unzip -q "$archive" -d "$unpack"
  cp -a "$unpack/cmdline-tools/." "$sdk/cmdline-tools/latest/"
  rm -rf "$unpack" "$archive"
  manager="$sdk/cmdline-tools/latest/bin/sdkmanager"
fi
# yes exits with SIGPIPE when sdkmanager closes stdin, so preserve sdkmanager's result.
set +o pipefail
yes | "$manager" --sdk_root="$sdk" --licenses >/dev/null
set -o pipefail
"$manager" --sdk_root="$sdk" "platforms;android-35" "build-tools;35.0.0"
if [[ -n "${GITHUB_ENV:-}" ]]; then
  printf 'JAVA_HOME=%s\nANDROID_HOME=%s\nANDROID_SDK_ROOT=%s\n' "$JAVA_HOME" "$sdk" "$sdk" >> "$GITHUB_ENV"
  printf '%s\n' "$JAVA_HOME/bin" "$(dirname "$manager")" >> "$GITHUB_PATH"
fi
