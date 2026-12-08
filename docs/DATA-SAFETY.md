# Data safety answers — Books World

Play Console → App content → Data safety. This file records the answers to enter for version 1.0.2. **The form has not been submitted.**

<div dir="rtl">

## الخلاصة

لا تُجمع بيانات ولا تُشارك. كل ما يكتبه المستخدم يبقى على جهازه.

</div>

## Section 1 — Data collection and security

| Question | Answer |
| --- | --- |
| Does your app collect or share any of the required user data types? | **No** |
| Is all of the user data collected by your app encrypted in transit? | Not applicable — no data is transmitted |
| Do you provide a way for users to request that their data be deleted? | Not applicable — data never leaves the device; users delete it by removing the app, clearing its data, or deleting books in the app |

Because the answer is "No", no data type rows are added and no purpose, retention or sharing declarations are needed.

## Why the answer is No

- No account, login or identifier of any kind is created.
- No analytics, crash reporting, advertising or attribution SDK is bundled.
- The app declares no `INTERNET` permission, so it cannot send data even in principle.
- Books, sessions, quotes, ratings, covers and settings are stored in a local Room database, the app's private files and DataStore.
- A reading card leaves the device only when the user picks a share target, saves it to their own gallery, or writes a backup file with the system file picker. The app itself starts none of these on its own.

## Permissions to declare in the listing

| Permission | Why it is in the manifest | Runtime prompt |
| --- | --- | --- |
| `CAMERA` | Photograph a book cover; the file is copied into app storage | Yes, with a short rationale first |
| `POST_NOTIFICATIONS` | Optional daily reading reminder | Yes, only when the reminder is switched on (Android 13+) |
| `RECEIVE_BOOT_COMPLETED` | Reschedule that reminder after a reboot | No |
| `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion=28`) | Save a reading card to the gallery on Android 9 and older | Yes, only when saving there |

No `INTERNET`, no `READ_MEDIA_IMAGES`, no `READ_EXTERNAL_STORAGE`, no exact-alarm permissions. Cover selection uses the system photo picker (`PickVisualMedia`), which grants a single item and no library access.

## Content and other declarations

- Ads: **no**.
- In-app purchases: **no**.
- User-generated content shared with others by the app itself: **no** (the user chooses a share target manually).
- Target audience: general, not designed for children; no data collected from anyone.
- News app / government app / financial features: **no**.
- Data deletion request URL: not required, since no data is collected.
- Privacy policy URL: publish `docs/privacy-policy.html` later, only after the owner agrees. Nothing has been published.

## Owner actions still pending (not done by this build)

- Create the public repository and merge the pull request.
- Publish the privacy policy page.
- Create the upload key and the Play Console listing.
- Fill and submit the Data safety form.
