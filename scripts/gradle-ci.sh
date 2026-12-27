#!/usr/bin/env bash
set -euo pipefail
version=8.11.1
checksum=f397b287023acdba1e9f6fc5ea72d22dd63669d59ed4a289a29b1a76eee151c6
# Official SHA-256 from https://gradle.org/release-checksums/
base="${RUNNER_TEMP:-/tmp}/whiterobe-gradle-$version"
mkdir -p "$base"
zip="$base/gradle.zip"
curl --fail --silent --show-error --location --proto '=https' --tlsv1.2 --retry 3 -o "$zip" "https://services.gradle.org/distributions/gradle-$version-bin.zip"
printf '%s  %s\n' "$checksum" "$zip" | sha256sum --check
unzip -q -o "$zip" -d "$base"
exec "$base/gradle-$version/bin/gradle" --no-daemon "$@"
