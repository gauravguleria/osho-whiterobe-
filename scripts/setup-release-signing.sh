#!/usr/bin/env bash
# Run only on the repository owner's trusted Linux computer.
set +x
set -euo pipefail
umask 077

repo=gauravguleria/osho-whiterobe-
remote="github.com/$repo"
environment="release"
endpoint="repos/$repo/environments/$environment"
key_dir="$HOME/.local/share/white-robe-signing"
keystore="$key_dir/white-robe.p12"
alias=white-robe

fail() { printf 'ERROR: %s\n' "$*" >&2; exit 1; }
trap 'unset WHITE_ROBE_LOCAL_PASSWORD confirmation' EXIT
for command in gh keytool base64 git; do
  command -v "$command" >/dev/null || fail "Install $command first (sudo apt install gh default-jdk git)."
done
[[ -t 0 ]] || fail "Run interactively in your own terminal."
[[ "$(gh api --hostname github.com user --jq .login)" == gauravguleria ]] ||
  fail "Sign in to GitHub as gauravguleria before continuing."
[[ "$(gh api --hostname github.com "repos/$repo" --jq '.permissions.admin')" == true ]] ||
  fail "Repository owner/admin access is required."

# Check that the script was reviewed in an up-to-date copy of the official main branch.
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
local_sha="$(git -C "$root" rev-parse HEAD)"
remote_sha="$(gh api --hostname github.com "repos/$repo/commits/main" --jq .sha)"
[[ "$local_sha" == "$remote_sha" ]] || fail "Run git pull --ff-only and review latest main first."
[[ -z "$(git -C "$root" status --porcelain)" ]] || fail "Use a clean checkout of the repository."

# A previously published official build must never be switched to a new key.
releases="$(gh api --hostname github.com --paginate "repos/$repo/releases" --jq '.[].tag_name')"
[[ -z "$releases" ]] || fail "A release already exists. Reuse its original signing key; do not generate another."

# Only the approved main branch can access signing secrets.
environments="$(gh api --hostname github.com --paginate "repos/$repo/environments" --jq '.environments[].name')"
if ! grep -Fxq "$environment" <<<"$environments"; then
  printf '%s' '{"deployment_branch_policy":{"protected_branches":false,"custom_branch_policies":true}}' |
    gh api --hostname github.com --method PUT "$endpoint" --input - >/dev/null
fi
policy="$(gh api --hostname github.com "$endpoint" --jq '.deployment_branch_policy.custom_branch_policies')"
[[ "$policy" == true ]] ||
  fail "In GitHub Settings > Environments > release, select 'Selected branches and tags' and add only branch main; then rerun."
rules="$(gh api --hostname github.com --paginate "$endpoint/deployment-branch-policies" --jq '.branch_policies[] | [.name, (.type // "branch")] | join(":")')"
if [[ -z "$rules" ]]; then
  gh api --hostname github.com --method POST "$endpoint/deployment-branch-policies" -f name=main -f type=branch >/dev/null
fi
rules="$(gh api --hostname github.com --paginate "$endpoint/deployment-branch-policies" --jq '.branch_policies[] | [.name, (.type // "branch")] | join(":")')"
[[ "$rules" == main:branch ]] || fail "The release environment must allow only the main branch."

# Never silently replace existing signing secrets, even after an interrupted run.
names="$(gh secret list --repo "$remote" --env "$environment" --json name --jq '.[].name')"
repository_names="$(gh secret list --repo "$remote" --json name --jq '.[].name')"
if grep -Eq '^WHITE_ROBE_(KEYSTORE_B64|STORE_PASSWORD|KEY_ALIAS|KEY_PASSWORD)$' <<<"$names"$'\n'"$repository_names"; then
  fail "Signing secrets already exist. Do not overwrite them or generate a new key. Ask the maintainer to verify the existing key/setup."
fi

printf '\nThis creates/reuses the permanent signing key outside the Git repository.\n'
printf 'Key location: %s\n' "$keystore"
printf 'You must back up this file and its password securely. Do not send them to anyone.\n'
install -d -m 700 "$key_dir"
read -r -s -p 'Keystore password (at least 12 characters): ' WHITE_ROBE_LOCAL_PASSWORD; printf '\n'
[[ ${#WHITE_ROBE_LOCAL_PASSWORD} -ge 12 ]] || fail "Password must contain at least 12 characters."
read -r -s -p 'Confirm password: ' confirmation; printf '\n'
[[ "$WHITE_ROBE_LOCAL_PASSWORD" == "$confirmation" ]] || fail "Passwords do not match."
unset confirmation
export WHITE_ROBE_LOCAL_PASSWORD

if [[ -e "$keystore" ]]; then
  [[ -f "$keystore" && ! -L "$keystore" ]] || fail "Existing keystore must be a regular file."
  printf 'Reusing the existing local key, never replacing it.\n'
else
  keytool -genkeypair -storetype PKCS12 -keystore "$keystore" \
    -alias "$alias" -keyalg RSA -keysize 3072 -validity 10000 \
    -dname 'CN=White Robe, O=White Robe' \
    -storepass:env WHITE_ROBE_LOCAL_PASSWORD -keypass:env WHITE_ROBE_LOCAL_PASSWORD
fi
chmod 600 "$keystore"
keytool -list -storetype PKCS12 -keystore "$keystore" -alias "$alias" \
  -storepass:env WHITE_ROBE_LOCAL_PASSWORD >/dev/null

printf '\nUploading encrypted environment secrets to the official repository...\n'
base64 -w0 "$keystore" | gh secret set WHITE_ROBE_KEYSTORE_B64 --repo "$remote" --env "$environment"
printf '%s' "$WHITE_ROBE_LOCAL_PASSWORD" | gh secret set WHITE_ROBE_STORE_PASSWORD --repo "$remote" --env "$environment"
printf '%s' "$alias" | gh secret set WHITE_ROBE_KEY_ALIAS --repo "$remote" --env "$environment"
printf '%s' "$WHITE_ROBE_LOCAL_PASSWORD" | gh secret set WHITE_ROBE_KEY_PASSWORD --repo "$remote" --env "$environment"
unset WHITE_ROBE_LOCAL_PASSWORD
printf '\nSigning setup complete! Save an encrypted backup of %s and the password.\n' "$keystore"
printf 'Publishing the first official signed release from main...\n'
# Do not launch if main changed since this checkout was reviewed.
[[ "$(gh api --hostname github.com "repos/$repo/commits/main" --jq .sha)" == "$local_sha" ]] ||
  fail "main changed during setup. Review the changes and then run the release workflow manually."
gh workflow run release.yml --ref main --repo "$remote"
printf 'Release build started. Follow: https://github.com/%s/actions/workflows/release.yml\n' "$repo"
printf 'When successful, install the official APK once from https://github.com/%s/releases/latest\n' "$repo"
