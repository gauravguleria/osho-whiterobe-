# White Robe Android UI/UX review (v1.3.1)

## Evidence and scope

- Approved reference: the existing 15-view Stitch prototype and design system, unchanged.
- Existing implementation: v1.3.1, commit `e04e5c9688df0aa8ccddd685bb9bad786d59b355`.
- Independent static UX review plus Google Stitch audit in a duplicate project. Stitch could not fetch GitHub source directly; reviewed supplied verified source findings and subsequently **11 real emulator screenshots**.
- Disposable GitHub Actions capture: [run 52206388871](https://github.com/gauravguleria/osho-whiterobe-/actions/runs/52206388871). Synthetic local WAV fixtures, no personal files, no production installation. The artifact is temporary. Today light/dark, Welcome, Gathering, Discourse, Library, Celebration editor, Closing rotation, Customize Today, Settings and light player were directly reviewed in Stitch. The capture also has Hindi/Russian Today and other onboarding states. The capture labeled dark player actually remained light and the system-picker PNG is not reliable; those states still require verification. These are **diagnostic snapshots, not approved golden images**.
- Stitch confirmed Today’s palette and sliders (tune) settings icon match. It identified excessive card height, missing inline overrides and progress, badge/spacing differences, and a low-contrast welcome status bar. Some recommendations must be adapted for the app: closing remains optional, authorized OshoWorld browsing and editable durations stay available, the seekbar indicates actual track time while the separate stage timer indicates the scheduled budget, and skipping an entry is not necessarily skipping an entire stage.

## Review changes

- Today-only edits are a separate draft, with Apply/Cancel and date expiry; permanent discourse reset remains in Library only.
- Required audio checks prevent advancing empty or unreadable setup; preserving existing file/silence choices on repeated setup. Optional gathering has an explicit skip. Closing categories and custom playlist mode remain supported.
- Source rows use a compact edit surface, with no blank row on canceled picker and explicit, nondestructive removal/reordering. Library summaries resolve actual daily audio/resume information off the UI thread.
- Start validates the current preview; changed resolution requires review before playback. Verify exactly the same plan is supplied to the player.
- Visual corrections: system bars, onboarding pills and selection feedback, 8dp button corners, filled play icon, Today-only notice and direct closing selection, less clutter and saved progress/recent playback in Settings. No change to signed release process or the approved prototype.
- Still to validate: corrected native screen captures, expandable queue for multiple planned tracks, refined discourse restart/skip controls with no destructive course progress, and full visual/accessibility matrix. No golden baseline has been accepted.

## Functional and visual acceptance cases (planned; not executed here)

| ID | Scenario | Expected |
|---|---|---|
| UX-01 | Fresh install, English/Hindi/Russian, Skip setup | Incomplete checklist with clear recovery; no Start with missing required audio. |
| UX-02 | Choose empty/revoked Celebration or Discourse folder | Next stays disabled; clear error and reselect action; Back and Skip remain usable. |
| UX-03 | Gathering off; closing off; valid core folders | Session starts without optional stages. |
| UX-04 | Repeat setup with valid file/silence or advanced closing playlist | Existing effective source and closing mode remain intact unless explicitly changed. |
| UX-05 | Open Customize Today, edit, press Back/Cancel, reopen | Auto config, rotation, cursor and applied today overrides unchanged. |
| UX-06 | Apply a different closing for today, start tomorrow | Today override only; tomorrow resumes Auto schedule. |
| UX-07 | Tap Add another then cancel SAF; add multiple files and reorder/remove | No phantom entry; actual order; original files remain on device. |
| UX-08 | Play a discourse for a limited budget then reopen next day | Correct series/track and exact saved offset; seeking/skip stop safely. |
| UX-09 | Change accessible files/cursor after Today preview, then Start | No silent preview drift, refreshed plan and explicit start. |
| UX-10 | Active player loading/playing/seeking/paused/complete | Accurate status; track time versus stage budget; proper buttons and skip-entry confirmation. |
| UX-11 | Theme/language change while playback active | Playback continues without reset or duplicate session. |
| UX-12 | Settings saved progress, logs, export, update check | Actual local progress/history; no private filenames or URIs in diagnostic logs; update mechanism unchanged. |
| VIS-01 | 360dp/390dp/412dp, light/dark, EN/HI/RU, 1x and 1.3x font | No clipped text, overlap or unreachable controls; readable status bars. |
| VIS-02 | All 15 prototype views with matched synthetic fixture data | Inspect 20dp margins, 8dp buttons, 12dp cards, surface/color tokens, typography, icons and spacing; preserve real licensed portraits. |
| VIS-03 | Empty, long filenames, multiple audio sources, in-progress/paused/error | States have meaningful labels, valid touch targets and consistent layouts. |
| VIS-04 | After corrected screen approval | Save approved native screenshots at fixed device/API/font/locale; mask only genuinely dynamic data and report differences in CI. No automatic approval of new baselines. |
