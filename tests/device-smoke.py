#!/usr/bin/env python3
"""Clean-emulator smoke test. Only the debug app's data is reset; no external media."""
import io
import json
import subprocess
import wave
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "in.whiterobe.meditation.debug"


def adb(*args, data=None):
    return subprocess.run(["adb", *args], input=data, capture_output=True, check=True,
                          timeout=45).stdout


def shell(*args):
    return adb("shell", *args).decode(errors="replace").strip()


def run_phase(phase):
    component = PACKAGE + ".test/in.whiterobe.meditation.SmokeInstrumentation"
    result = subprocess.run(
        ["adb", "shell", "am", "instrument", "-w", "-e", "phase", phase, component],
        capture_output=True, text=True, timeout=300)
    print(result.stdout, result.stderr, flush=True)
    assert result.returncode == 0 and f"SMOKE_PHASE_PASSED {phase}" in result.stdout, (
        f"Instrumentation failed: {phase}")


def fixture():
    # Two distinct generated silent PCM files, using the same private collection format
    # as an offline import (no third-party music, network or user files).
    folder = "files/offline_audio/discourses/" + "a" * 64
    shell("run-as", PACKAGE, "mkdir", "-p", folder)
    tracks = []
    for i, seconds in [(1, 180), (2, 185)]:
        name = f"00000000-0000-0000-0000-{i:012d}"
        audio = io.BytesIO()
        with wave.open(audio, "wb") as wav:
            wav.setnchannels(1)
            wav.setsampwidth(2)
            wav.setframerate(8000)
            wav.writeframes(b"\x00\x00" * 8000 * seconds)
        payload = audio.getvalue()
        adb("shell", "-T", f"run-as {PACKAGE} sh -c 'cat > {folder}/{name}.audio'", data=payload)
        tracks.append({"id": name, "name": f"Test talk {i}.wav", "size": len(payload), "mime": "audio/wav"})
    manifest = json.dumps({"name": "Smoke series", "tracks": tracks}).encode()
    adb("shell", "-T", f"run-as {PACKAGE} sh -c 'cat > {folder}/manifest.json'", data=manifest)


def preferences():
    try:
        raw = shell("run-as", PACKAGE, "cat", "shared_prefs/white_robe.xml")
        return {n.get("name"): (n.get("value") or n.text or "") for n in ET.fromstring(raw)}
    except (subprocess.SubprocessError, ET.ParseError):
        return {}


def main():
    if all(shell("getprop", prop) != "1" for prop in ("ro.kernel.qemu", "ro.boot.qemu")):
        raise RuntimeError("Refusing to reset app data on a physical device")
    shell("pm", "clear", PACKAGE)
    shell("pm", "grant", PACKAGE, "android.permission.POST_NOTIFICATIONS")
    fixture()
    original = preferences()
    original_cursors = {k: v for k, v in original.items() if k and k.startswith("cursor:")}
    run_phase("initial")
    saved = preferences()
    positions = {k: int(v) for k, v in saved.items()
                 if k and k.startswith("listen:track:") and k.endswith(":position")}
    assert positions and max(positions.values()) > 0, "Discourse bookmark did not persist"
    assert ({k: v for k, v in saved.items() if k and k.startswith("cursor:")}
            == original_cursors), "Standalone playback changed meditation cursor"
    assert saved.get("history", "[]") == original.get("history", "[]"), "Meditation history changed"
    # Force-stop and relaunch: bookmarks must persist across process death.
    shell("am", "force-stop", PACKAGE)
    run_phase("resume")
    after = preferences()
    assert all(int(after.get(k, "0")) > v for k, v in positions.items()), "Cold resume did not advance the bookmark"
    assert after.get("history", "[]") == original.get("history", "[]"), "Meditation history changed"
    print("Device smoke passed: clean launch, offline series, play/pause/stop and cold resume.")


if __name__ == "__main__":
    try:
        main()
    finally:
        # The test runs on a disposable emulator. Always preserve a diagnostic screenshot.
        try:
            Path("device-smoke.png").write_bytes(adb("exec-out", "screencap", "-p"))
        except subprocess.SubprocessError:
            pass
