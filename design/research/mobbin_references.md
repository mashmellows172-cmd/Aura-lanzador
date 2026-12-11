# Mobbin references

Status: no references collected (2026-12-10).

## What happened

Sorry, the Mobbin MCP isn't working right now. Every call was refused with: "Mobbin MCP requires a paid plan." Plan details: https://mobbin.com/pricing

Five `search_screens` calls (iOS, deep mode) were sent in one batch before the refusal came back, and all five were refused. I did not retry, and per the brief I did not use web search or memory of specific app screens in Mobbin's place. So this file has no app names and no `mobbin_url` links.

Queries that were planned, to rerun once the plan includes the MCP:

| Topic | Tool | Query |
|---|---|---|
| Launcher home | `search_screens` | "home screen with a text-only list of apps" |
| Notifications | `search_screens` | "notifications list with expandable grouped notifications" |
| AI entry and chat | `search_screens` | "AI assistant chat in a bottom sheet with suggestion chips" |
| Theme settings | `search_screens` | "appearance settings with light, dark and automatic theme options" |
| Motion settings | `search_screens` | "animation and motion settings screen" |

Mobbin has no Android catalog, so all results would be iOS screens, cited as iOS.

## Working patterns without references

None of the points below come from a reference. They follow from the project brief and are opinions until a search backs them.

**Home list.** My opinion is to keep one column of app names, left aligned on a fixed 8 dp dot grid, with the A-Z scroller on the right edge and the bulge driven by finger distance only. A red dot before the name, and one secondary line of notification text below it, keep each row to two lines at most.

**Notification rows.** My opinion is to expand notifications inside the row on swipe right, as an accordion that pushes the rows below down, with one row open at a time. Dismiss is a swipe left on a single notification, and reply and mark read sit as text buttons under it, not icons.

**Media row.** My opinion is to show the media player as a normal row at the top of the list while music plays, with the dotted waveform on the secondary line, so it does not add a new surface.

**Ask Gemini entry.** My opinion is to put a single pill at the bottom of the home screen that opens a bottom sheet chat, with the suggestion chips shown only before the first message and the voice button inside the input field. Long press on the pill opens the Gemini app.

**Theme settings.** My opinion is to use one segmented control with Light, Dark and Auto, and show the Auto sub options (follow system, sunset schedule) only when Auto is selected.

**Motion settings.** My opinion is to show the presets (Calm, Nothing, Snappy, Minimal, Off) first, with the sliders for stiffness, damping, speed, wave intensity and stagger under an "Advanced" section, plus a small live preview row that replays the animation when a value changes.

## What to avoid

- Red on anything other than notification dots, the active A-Z letter and destructive actions. More than that and the dots stop standing out.
- Icons in the list. The brief is text only, and icons would compete with the red dots.
- Sliders without a live preview. A spring value means nothing until you see it move.
- A full screen chat for Gemini. A bottom sheet keeps the home list behind it and is quicker to close.

Not confirmed: how shipped apps handle any of these, until the Mobbin searches run.
