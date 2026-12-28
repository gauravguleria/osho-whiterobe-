# Osho White Robe — Evening Meditation

An independent, offline-first Android facilitator/player for local audio.
This project is not affiliated with Osho organizations. Audio is not bundled; use material you have permission to play. The default historic portrait is licensed; see [PHOTO_CREDITS.md](PHOTO_CREDITS.md).

## Features

- Dedicated Discourses listening library: import local files or series, resume a talk, track completed recordings separately from meditation, and reuse saved discourse sources.
- Stage-specific Download options for Gathering, Celebration and Discourses: preview selected local files, available storage, save offline, pause/resume/cancel, and reuse completed offline collections. OshoWorld offers free spoken-discourse downloads via its public website; use that official download flow and import local files. White Robe is independent, does not host the recordings, and does not claim ownership. Direct in-app music/remote bulk downloads are not enabled.
- Offline collection copies are private to the app. In-progress copying is not resumable after an app/process restart or configuration change; completed collections survive restart. Unused copies can be deleted from the stage’s saved collections; copies referenced by settings, profiles, the discourse library or active playback are protected. Originals are never modified or deleted.


- Guided first-run setup: choose English, Hindi or Russian, celebration, discourse, closing categories and optional gathering music. Each step can be skipped.
- Simplified Library with green stage switches in chronological order, visible reorder/remove controls, a compact Home playlist, icon navigation and advanced options on demand.
- Three bundled, credited historic portraits, a language dropdown, folder-only first-run setup, and optional individual files in Library.

- One Play button for a configurable gathering, celebration and silence,
  discourse/jokes, and closing session.
- Select folders or individual audio files through Android's document picker.
  Natural filename order, recursive folder scanning, calendar-day cycling (replays on the same day keep the same rotation selection), manual
  overrides and multiple reorderable entries per stage.
- Optional timed silence and custom track durations; resume an ongoing
  discourse from the saved position and continue through subsequent files
  until the budget is used or the series ends. Completed series cycle to the
  beginning on the next session. Each configured source has independent progress.
- Closing category rotation (Music, Kirtan, Gibberish), adjustable frequency
  or an arbitrary closing playlist in advanced closing options. One closing activity per session by default, with a one-day override.
- Local meditation history (1,000 track events), local diagnostics (500 events),
  export of redacted troubleshooting logs, reusable configuration profiles.
- Foreground Android playback service, lock-screen notification controls,
  pause/resume/skip/stop, an interactive track-position slider and a 15-second rewind. Seeking saves the actual discourse cursor without consuming the configured listening-time budget. Audio focus loss or headphone connection loss pauses.
- Dark gold interface with an included, credited Osho portrait and a user-selected portrait option.
- Check for updates, with an optional daily check on app launch. Open the
  official GitHub release page to view the signed release.

## Getting started

1. Install a test APK from the **Android CI** workflow artifact after a successful
   build, or an official signed release from Releases when available.
2. Follow the guided setup (skip any step and complete it later in Library). Enable gathering if desired, configure celebration
   and discourse folders, and select closing folders or disable closing.
3. Configure additional audio or silence, durations and rotation. Play one session
   from Home. Customize today to select different files without changing defaults.
4. Open History for track/discourse records; Settings → View / export logs for
   troubleshooting. Settings → Choose Osho portrait accepts a permitted local photo.
5. For discourses, Library links to the OshoWorld website. Download authorized
   audio using the site's own tools, then select the local series folder.

Android 8.0+ (API 26), target API 35. Playback codec support depends on the phone.
The app displays the configured celebration time; it does not auto-start or
schedule an alarm. No web scraping or bulk copyrighted download is included.
No audio is sent to a server. This first version needs real-device playback,
interruption, and update-install testing before production distribution.

## Build

Open the repository in Android Studio with JDK 17, SDK API 35 and Gradle 8.11.1,
or run `gradle :app:assembleDebug` using those tools. For Linux CI,
`bash scripts/gradle-ci.sh :app:assembleDebug :app:lintDebug` downloads the
pinned Gradle distribution and verifies its published checksum. Run the
standalone deterministic logic tests with `bash tests/run.sh`.

Debug builds use a separate package ID (`in.whiterobe.meditation.debug`),
so installing the official release is a separate app with separate settings.
Do not distribute debug builds as production updates.

## Official updates

The release job runs only on trusted main, either for a version bump in app/build.gradle or a manual dispatch, and uses a permanent signing key
supplied by the maintainer. The first official release requires one-time setup
on the repository owner's trusted Linux laptop (Debian/Ubuntu):

```bash
sudo apt install gh default-jdk git
gh auth login --hostname github.com --web
git clone https://github.com/gauravguleria/osho-whiterobe-.git
cd osho-whiterobe-
bash scripts/setup-release-signing.sh
```

If already cloned, run `git pull --ff-only` in that repository instead.
Review the script and current main before running it. It creates a PKCS12
signing key outside the repository at
`~/.local/share/white-robe-signing/white-robe.p12`, requests a private password,
restricts the release environment to main, encrypts and uploads the four
required secrets through GitHub CLI, and launches the signed release workflow.
It refuses to create a new key when an official release or signing secrets
already exist; if setup is interrupted, retain the key and ask for help rather
than replacing the secrets. Store an encrypted offline backup of the key and
save its password securely; never paste the password or key into chat or Git.

Install the first official APK once from [Releases](https://github.com/gauravguleria/osho-whiterobe-/releases/latest).
The previous debug installation remains separate and its settings do not
migrate automatically. Subsequent signed updates retain official app data.

Update both versionCode and versionName in app/build.gradle, ensure CI passes,
then push the intentional version bump to main (or run Actions → Publish signed Android release manually). The release preflight rejects existing/downgraded versions and non-increasing version codes. This builds,
verifies and publishes the signed APK as an official release with its SHA-256.
The app checks release metadata from the official GitHub repository. Selecting
**View release** opens its official release page in your browser. GitHub publishes
the signed APK and its SHA-256 checksum there.

## QA checklist (physical phone)

- Folder permissions survive reboot; revoked or missing files produce a useful error.
- Music 01 → 02 → 03 → 01 on consecutive calendar days with completed sessions; replay the same day without advancing the rotation.
- Discourse 50 min today starts at 50:00 next day; stops, skips and audio focus
  interruptions retain the actual position. Multiple separate sources keep
  independent cursors. Check end-of-file and end-of-series boundaries.
- Optional gathering, multiple rows, custom closing rotation and silence
  (including pause/resume and screen off).
- New session auto-starts its next stage without user interaction.
- Manual selections do not modify default source settings; profiles restore.
- Notification controls, Bluetooth/headphone disconnect, screen lock,
  incoming calls, app relaunch, missing permissions.
- Diagnostics remain bounded, omit file names and paths, and export successfully.
- Check for updates opens the official release page only after confirmation.
  A signed upgrade from the official release preserves progress.
- Test Android 8, Android 13 and Android 15+ including notification permission.

See [SECURITY.md](SECURITY.md) for repository configuration and safe release practice.

### v1.3.0 – Stitch-inspired interface

- The Today and Library views use the approved ivory/olive layout, with a separate focused session player. The play queue comes from the actual active plan and shows completed, skipped, interrupted, current and upcoming entries rather than scanning the library again.
- First-run setup is chronological: language, gathering, celebration & silence (choose a folder of complete recordings), discourse, closing rotation. Existing data, audio permissions and daily rotation/checkpoints are retained.
- Appearance offers Light, Dark and Follow system; the theme applies to every screen and changing it does not restart the foreground playback service. Existing credited portraits are reused offline (see `PHOTO_CREDITS.md`); a custom photo can still be selected.
- English, Hindi and Russian are available; the More languages action explicitly identifies additional translations as planned, not currently supported.
- The app remains a local-audio facilitator; the GitHub release workflow continues to verify the signing certificate against the previous official APK and publishes a checksum. Existing installs update in place with the same app ID and signing key.

### v1.3.1 – Stitch visual fidelity

The Android interface uses the approved prototype's actual PT Sans, Noto Serif and Source Code Pro typefaces, Material Symbols header/playback icons, ivory/olive surface tiers, 12dp cards, compact grouped Library and Settings rows, readiness badges, and circular playback controls. The approved Stitch project was not modified. The rewind control uses 10 seconds to match the prototype. Fonts and icon license information is in [FONT_CREDITS.md](FONT_CREDITS.md). Existing audio, progress, language, appearance settings and signing remain compatible.

For emulator and physical-device acceptance checks, see [Device QA](docs/device-qa.md).
