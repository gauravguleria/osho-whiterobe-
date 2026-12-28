# Security

If you discover a vulnerability, please report it privately using GitHub's
private vulnerability reporting (when enabled). Do not post signing keys,
credentials, audio files, personal information or full private file paths.

## Maintainer checklist

* Enable two-factor authentication (prefer a passkey/security key) and save
  account recovery codes offline.
* Use repository Settings → Rules → Rulesets to protect `main`:
  require pull requests and the **Android build and checks** status,
  block force pushes and deletions, and restrict bypasses. With one maintainer,
  use zero required approvals until a second trusted reviewer is available;
  review every contribution yourself. Protect release tags where practical.
* Keep GitHub Actions default token permissions read-only; disable Actions'
  ability to create/approve pull requests. Never run privileged
  `pull_request_target` builds of untrusted code. CI uses read-only permissions.
* Configure Environment **release** with deployment branches restricted to
  main. Put signing secrets in that environment (not repository files).
  Only push an app/build.gradle version bump to main after inspecting and testing the code. The release workflow then runs the checks before signing and rejects an existing or decreasing version. Manual release dispatch remains available.
  If another trusted maintainer is available, require approval for deployments.
* Enable Dependabot/security alerts and secret scanning/push protection where
  available. Enable private vulnerability reporting.
* Review releases and collaborators; public users can fork and submit issues
  or PRs but should not have write access. Limit any installed GitHub app's
  permissions to the repository. Do not accept unreviewed changes.
* Maintain an encrypted offline backup of the release keystore. The same key
  must sign updates. Never distribute the private key or paste it in chat.
* Do not upload Osho music, discourse, or photos to this public repository
  without permission. Use device-local authorized media.

## App protections

Storage Access Framework grants read access only to chosen documents.
No broad storage permission, analytics, server account or audio upload.
Local history is separate from bounded, redacted diagnostics; export is voluntary.
Cleartext network is disabled. The app requests release metadata from a fixed
GitHub HTTPS API endpoint with redirects disabled. The update notification can
open the official GitHub release page only after the user selects **View release**.
The release workflow checks signing certificate continuity and publishes the APK
and its SHA-256 checksum. Debug builds have a separate application ID.

This is an initial implementation, not an independent security audit.

### OshoWorld spoken discourses

The discourse browser requests only public English and Hindi listings from
`https://oshoworld.com`. The official [Discourse page](https://oshoworld.com/audio)
advertises free spoken-audio downloads. The live public [sample series](https://oshoworld.com/a-bird-on-the-wing-01-11)
confirmed its page metadata includes `pageData.categoryData`, `listData` and
`total`, with episode files under `/wp-content/uploads/newAudios/`. No recording was
fetched during verification. The server's catalogue pagination and media transfer
still require real-device verification.

A download begins only after selection and confirmation. The app accepts
MP3 paths returned by spoken-discourse series metadata under the verified path,
uses HTTPS on the exact host without redirects, and checks MIME and length.
Downloaded audio is stored in private offline collections with source attribution.
