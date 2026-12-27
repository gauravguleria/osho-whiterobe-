#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
if command -v javac >/dev/null; then compiler=(javac); else compiler=(java -m jdk.compiler/com.sun.tools.javac.Main); fi
"${compiler[@]}" -d "$out" app/src/main/java/in/whiterobe/meditation/{Rotation,PlaybackTiming,UiText,Appearance}.java tests/{RotationTest,PlaybackTimingTest,UiTextTest,AppearanceTest}.java
java -cp "$out" RotationTest
java -cp "$out" in.whiterobe.meditation.PlaybackTimingTest
java -cp "$out" in.whiterobe.meditation.UiTextTest
java -cp "$out" in.whiterobe.meditation.AppearanceTest

bash tests/release-preflight-test.sh
