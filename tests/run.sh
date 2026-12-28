#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
if command -v javac >/dev/null; then compiler=(javac); else compiler=(java -m jdk.compiler/com.sun.tools.javac.Main); fi
"${compiler[@]}" -d "$out" app/src/main/java/in/whiterobe/meditation/{Rotation,PlaybackTiming,UiText,Appearance,CollectionMath,CollectionReference,DiscourseProgress,FolderSelection}.java tests/{RotationTest,PlaybackTimingTest,UiTextTest,AppearanceTest,CollectionMathTest,CollectionReferenceTest,DiscourseProgressTest,FolderSelectionTest}.java
java -cp "$out" RotationTest
java -cp "$out" in.whiterobe.meditation.PlaybackTimingTest
java -cp "$out" in.whiterobe.meditation.UiTextTest
java -cp "$out" in.whiterobe.meditation.AppearanceTest
java -cp "$out" in.whiterobe.meditation.CollectionMathTest
java -cp "$out" in.whiterobe.meditation.CollectionReferenceTest
java -cp "$out" in.whiterobe.meditation.DiscourseProgressTest

java -cp "$out" in.whiterobe.meditation.FolderSelectionTest

bash tests/release-preflight-test.sh
