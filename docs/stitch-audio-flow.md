# White Robe · Audio sources and Discourses

## Stitch design brief

Create a **duplicate** of the existing White Robe Android design for this exploration. Preserve the approved screens and component library. Design a 390 dp portrait flow with two distinct starting points.

- **Library → stage** sets the audio for a meditation. A folder represents one source, even when it contains many recordings.
- **Discourses → series** plays talks independently. The same series can have two saved positions, one for personal listening and one for meditation.

Use the following frames as design targets. Transfer states describe the intended interaction when a provider supports the operation. Do not present concept frames as screenshots of a working integration.

## Visual direction

Retain the existing header, settings and theme controls. Extend the segmented navigation to **Today · Library · Discourses**. Keep Today as the default. Show one clear primary action per screen. Avoid a second navigation bar, large artwork, promotional banners or extra dashboard counters.

Use 20 dp outer margins, 8 dp spacing increments, 12 dp group corners, 8 dp button corners and touch targets of at least 48 dp. Use Noto Serif for headings, PT Sans for text and buttons, and Source Code Pro for times. Keep long filenames readable and allow labels to wrap. Preserve the existing portrait wherever it already appears.

| Token | Light | Dark |
| --- | --- | --- |
| Background | #FAF9F5 | #121411 |
| Group surface | #F4F4EF | #1A1C19 |
| Primary action | #264227 | #AECFA9 |
| On primary | #FFFFFF | #1B361C |
| Text | #1A1C19 | #E3E3DE |
| Secondary text | #434841 | #C3C8BE |

## Frames and transitions

### 01 · Choose audio inside a stage

Show **Celebration & silence** with its existing enable switch, current recording and playback settings. Keep **Add folder** and **Add file** together. Offer **Import collection** immediately below. Use the same layout for **Gathering music** and **Discourse & jokes**. Preserve **Add silence** and the row's **Change audio** action. Leave **Closing meditation** unchanged.

Selecting a new collection opens a preview without changing the current source. In setup, return to the same step. In a Today-only edit, return to the draft and retain Apply and Cancel.

### 02 · Choose where to get recordings

Use one small source sheet with a title that names the destination stage. **From this device** opens Android's folder or file picker. Indicate that an ordinary folder selection uses the original files. Label a separate offline copy explicitly so the storage cost is clear.

For spoken talks, **Browse OshoWorld discourses** opens the [English and Hindi catalog](https://oshoworld.com/audio) in the browser. Give one clear instruction on return, “Choose the folder or files you saved.” The site offers free discourse downloads. Its Download controls belong to the site. Keep browser downloads separate from in-app copy progress.

For music, show local choices. If a remote source is displayed without a rights-cleared catalog, use the non-interactive message “Online music is unavailable. Choose music from your device.” Never draw a working download button for an unavailable source.

### 03 · Review a collection

Show the folder name and a **Select all** checkbox above numbered rows. Include subfolder names where titles repeat. Use a mixed checkbox state for partial selection. Keep the selection summary and action above the system navigation inset.

Use illustrative data such as “8 of 10 selected · 2 already saved”, “315 MB needed · 2.1 GB available” and **Save 6 new recordings**. Reuse existing copies when available. Distinguish identical names from identical recordings. If a size is missing, identify the unknown count without claiming an exact total. When space is insufficient, explain how much more is needed and keep editing available.

### 04 · Save offline

Use a single progress bar, current filename, count and size. Offer **Pause** and **Cancel**. Show **Resume** while paused. If work resumes at a file boundary, say which file will restart. Confirm cancellation with a statement about which completed copies will remain. Never remove the original files.

Only show verified recordings as ready. For a partial failure, separate saved, skipped and failed counts and offer **Retry failed**. On success show **Use in Celebration** or **Add to Discourses**, matching the starting screen. Returning later must never overwrite a different stage or an expired Today-only draft.

### 05 · Discourses

Make this screen usable without configuring a meditation. In the empty state, show **Add a series** and the OshoWorld browser link. In the populated state, lead with one **Continue listening** group, then a compact list of saved series. For example, show “Morning talks” with “Talk 4 of 12 · 18:24 elapsed” and **Resume**. Use the recording title for a single talk. Leave the meditation timer, rotation and Auto/Manual controls on Today.

Opening a series shows its talks in natural order, including 2 before 10. Mark the saved talk in text. A missing talk gets a **Choose again** action. A freshly added series begins with **Play**. Merely opening a series must leave every saved position intact.

### 06 · Standalone player

Show the series name, talk title, “4 of 12”, one seek bar and elapsed and total time. Make Play/Pause the largest control. Keep Rewind, Next and Stop secondary. Back returns to Discourses without stopping playback. A listener can return to the current player from the active playback surface.

Save the current talk and offset when playback pauses or stops. At natural completion remember the next talk at zero. After the last talk show **Series complete** and an explicit **Play again** action. Keep personal listening out of meditation history and daily rotation.

### 07 · Playback already in use

Browsing remains available while another session is playing or paused. If a listener tries to start a talk during meditation, show “Meditation is in progress” and **Return to meditation**. When a discourse is active, Today offers **Return to player**. Starting the other mode requires ending the current one. Never start a second stream, silently stop a session or reset either saved position.

## Handoff checks

- Provide light and dark frames with representative English, Hindi and Russian labels. Check 360 and 412 dp widths at 130% font size. Preserve Devanagari marks, seek times, system insets and full touch targets.
- Include empty, partial selection, insufficient storage, paused, interrupted and complete variants. Identify selection and status with text or icons in addition to color. Give icon controls meaningful TalkBack labels.
- Walk through a saved series in airplane mode. Stop on talk 4, reopen the app and resume at the saved offset. Open the same series for meditation and confirm that its own position is unchanged.
- Demonstrate cancellation, an unreadable folder, a revoked file permission and an unavailable online source. Each state must offer a valid local next step.
- Review the native Android build against these frames separately. Any remote catalog, licensing agreement or automated transfer requires separate verification.
