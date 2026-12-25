# Changelog

## 1.3.0

- New «كتب مجانية» (Free books) section in the library: 50 hand-picked, licence-verified titles — 25 Arabic from Hindawi and 25 English from Standard Ebooks — grouped by category with language and category filters.
- Each card shows the source and licence and the page count where published; opening a book hands its page to the browser, and «أضف لمكتبتي» adds a local library entry for tracking. The app itself still declares no internet permission.
- No schema, backup format, or permission changes.

## 1.2.1

- Cover images are decoded sampled at 512px for display, and cover files are capped at 32MB, so large covers no longer exhaust memory. Added image-processing unit tests.
- No schema, backup format, or permission changes. Still no internet permission in either flavor.

## 1.2.0

- Year recap screen from Achievements: finished books, pages, reading days, longest streak, best day, pages by month, top authors, shareable recap card.
- Later and Unfinished shelves plus free-form tags per book, with shelf/tag filtering and counts in the library. Progress still derives from sessions.
- Home-screen widget with the current streak and the book in progress; updates on logging, app open and reboot.
- Reading session timer on the book screen; stopping opens the log dialog with the duration and a suggested page count. Durations are not stored.
- Room schema version 2 (additive migration: shelf column, tags tables). Backup format version 2 carries shelves and tags; version 1 backups still restore.
- Still no internet permission in either flavor.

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
