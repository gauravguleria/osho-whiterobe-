#!/usr/bin/env bash
set -euo pipefail
# Only a new, monotonically increasing version from trusted main is eligible.
[[ "${GITHUB_REF:-}" == refs/heads/main && "${GITHUB_REPOSITORY:-}" == gauravguleria/osho-whiterobe- ]]
versions="$(mktemp)"
trap 'rm -f "$versions"' EXIT
gh api --paginate "repos/$GITHUB_REPOSITORY/releases" --jq '.[] | select(.draft == false and .prerelease == false) | .tag_name' > "$versions"
python3 - "$versions" <<'PY'
import os, pathlib, re, subprocess, sys
def metadata(content):
    versions=re.findall(r"^\s*versionName '([0-9]+\.[0-9]+\.[0-9]+)'\s*$", content, re.M)
    codes=re.findall(r"^\s*versionCode ([0-9]+)\s*$", content, re.M)
    if len(versions)!=1 or len(codes)!=1 or not 0<int(codes[0])<=2100000000:
        raise SystemExit("Invalid Android version metadata")
    return versions[0],int(codes[0])
def semver(text):
    if not re.fullmatch(r"v[0-9]+\.[0-9]+\.[0-9]+",text):
        raise SystemExit("Unexpected stable release tag")
    return tuple(int(part) for part in text[1:].split("."))
version,code=metadata(pathlib.Path("app/build.gradle").read_text())
tag="v"+version
published=pathlib.Path(sys.argv[1]).read_text().splitlines()
publish=True
latest=""
if published:
    latest=max(published,key=semver)
    if semver(tag)<semver(latest):raise SystemExit("Refusing version downgrade")
    if tag==latest:
        print("This version is already published; nothing to do.")
        publish=False
    else:
        previous=subprocess.check_output(["git","show","refs/tags/"+latest+":app/build.gradle"],text=True)
        _,old_code=metadata(previous)
        if code<=old_code:raise SystemExit("Android versionCode must increase")
if publish and subprocess.run(["git","show-ref","--verify","--quiet","refs/tags/"+tag]).returncode==0:
    raise SystemExit("Unpublished tag already exists; review before publishing")
with open(os.environ["GITHUB_OUTPUT"],"a") as output:
    output.write(f"version={version}\npublish={'true' if publish else 'false'}\nprevious={latest}\n")
PY
