# Changelog

## 1.1.1

- Session correction: undo after logging, edit/delete sessions, backdated logging; progress recalculated from sessions.
- Smart daily reminder: silent when the goal is met, shows pages left and the current book, one-hour snooze, reschedules on timezone/clock change.
- Estimated finish date on the book screen from the last 28 days of reading pace.
- Library sorting (recently added/read, title, author, progress, rating), persisted in settings and backups.
- In-app language picker (System/Arabic/English) in Settings.
- Release builds now minified and resource-shrunk (R8). targetSdk 36. No internet permission in either flavor.
- No Room schema change; backup format stays version 1 (new settings fields are optional with defaults, 1.0.2 backups restore).

## 1.0.2

- Numbers follow the phone language everywhere; correct Arabic plurals; tighter book screen. Play listing, store assets, privacy and data-safety docs.
