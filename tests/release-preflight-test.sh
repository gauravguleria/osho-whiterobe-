#!/usr/bin/env bash
set -euo pipefail
dir="$(mktemp -d)"
trap 'rm -rf "$dir"' EXIT
script="$(cd "$(dirname "$0")/.." && pwd)/scripts/release-preflight.sh"
cd "$dir"
mkdir app bin
git init -q
git config user.name 'Test'
git config user.email 'test@example.invalid'
printf "    versionCode 2\n    versionName '1.1.0'\n" > app/build.gradle
git add app/build.gradle
git commit -qm old
git tag v1.1.0
printf '%s\n' '#!/bin/sh' 'printf "%s\n" v1.1.0' > bin/gh
chmod +x bin/gh
export PATH="$dir/bin:$PATH" GITHUB_REF=refs/heads/main GITHUB_REPOSITORY=gauravguleria/osho-whiterobe- GITHUB_OUTPUT="$dir/result"
run_case(){
  local version="$1" code="$2" expected="$3" actual
  printf "    versionCode %s\n    versionName '%s'\n" "$code" "$version" > app/build.gradle
  rm -f "$GITHUB_OUTPUT"
  if bash "$script" >/dev/null 2>&1; then
    actual="$(sed -n 's/^publish=//p' "$GITHUB_OUTPUT")"
  else actual=reject; fi
  [[ "$actual" == "$expected" ]] || { echo "Preflight $version/$code: expected $expected, received $actual"; exit 1; }
}
run_case 1.2.0 3 true
run_case 1.1.0 2 false
run_case 1.0.0 1 reject
run_case 1.2.0 2 reject
git tag v1.2.0
run_case 1.2.0 3 reject
echo "5 signed-release version gate checks passed."
