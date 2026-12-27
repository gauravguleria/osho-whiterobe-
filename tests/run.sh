#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
if command -v javac >/dev/null; then compiler=(javac); else compiler=(java -m jdk.compiler/com.sun.tools.javac.Main); fi
"${compiler[@]}" -d "$out" app/src/main/java/in/whiterobe/meditation/{Rotation,PlaybackTiming,UiText}.java tests/{RotationTest,PlaybackTimingTest,UiTextTest}.java
java -cp "$out" RotationTest
java -cp "$out" in.whiterobe.meditation.PlaybackTimingTest
java -cp "$out" in.whiterobe.meditation.UiTextTest

bash tests/release-preflight-test.sh
