# White Robe v1.4 acceptance testing

The debug APK has a separate application ID (`in.whiterobe.meditation.debug`); keep your signed app installed. Do not uninstall it to test a debug APK. The debug build has its own configuration and copies.

## Automated Android smoke

Pull-request CI builds the debug APK, runs lint and pure regression tests, then runs `scripts/emulator-smoke.sh` on a disposable API 35 emulator. This test clears only the debug application **on an emulator**, creates two silent WAV fixtures locally, opens the Discourses screen, selects a saved offline series via the UI, plays, pauses, stops and cold-starts to resume. The synthetic collection bypasses the Android folder picker; this is not an end-to-end test of importing external files. The CI diagnostic screenshot and emulator log are available as artifacts.

The smoke script checks that the packaged manifest omits the APK installer
permission and provider and keeps the offline audio provider.

## Manual acceptance (real Android device)

Use only recordings you are allowed to possess. Test without network access after copying.

- Fresh setup: skip or complete the wizard; Today, Library, Discourses are available. Select Russian and Hindi; change dark/light themes.
- Gathering, Celebration and Discourse: add an existing folder and a single file, then import a collection. Review selected item count, required/available space and duplicate handling; pause, resume, cancel and reopen. Unselected items should not be copied. Original files must remain.
- Select a saved collection for each stage. Delete an unused offline collection: verify space is reclaimed and original files are untouched. Deleting an assigned or actively playing collection must be blocked. Remove references before retrying.
- Today's customization: import, apply, cancel; verify saved defaults and today's selection do not overwrite one another.
- Standalone: add a series, start a new talk, seek, pause, stop, relaunch and resume. Complete a talk, verify next starts at zero and completion count increments. Replay a completed talk and resume its new bookmark. Check that meditation history and cursor remain unchanged.
- While meditation is playing or paused, standalone browsing is available but starting playback is blocked. Repeat in the opposite direction; notifications return to the right player. Leaving the player must not stop playback.
- Test missing/revoked local files, interrupted import, duplicate filenames in different subfolders, nearly full storage and a large collection. Failed or cancelled copies must not replace the currently assigned source.
- Check large font (130%), light/dark and TalkBack at 360dp and 412dp widths; ensure player controls, long talk titles and dialog buttons remain accessible.
- On an official signed build with a newer release available, open **Check for updates**. **Later** keeps you in the app. **View release** opens the official GitHub release page. An automatic notification follows the same flow.
- Confirm OshoWorld browser handoff is labelled accurately: discourse catalog is external; automatic remote collection downloading is not available. Music stays local.

Release only after the real-device acceptance check and user approval. No external audio is included in the APK.
