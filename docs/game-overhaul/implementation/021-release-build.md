# 021. A build for the store

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | M | BLOCKED (Q-08) | QA | Owner, architect |

## 2. Objective

A signed build and everything the store asks for, ready for the owner to upload. Nothing is uploaded or published by an agent.

## 3. Design to follow

Blueprint section 12 and 14. D-019, D-020. `PORTING.md`, "Before you ship". Research R3.

## 4. Depends on

All tasks from 001 to 020, and 022 to 029, COMPLETE or closed. **One exception:** 025, 026 and 029 can only be finished with an app in the Play Console and an AdMob account. If nothing but that is missing they may be IMPLEMENTED here. Then the owner uploads the first signed build for themselves alone, on the internal track, tries the payment there, and the three are finished before anything goes further. If the owner wants to upload earlier with a smaller game, that is a change to `DECISIONS.md`, and this line changes with it. Q-08 answered. The owner has tested the app on their own phone and is content.

## 5. Code (check before relying on it)

`kmp/androidApp/build.gradle.kts` (a placeholder `applicationId`, version, no signing for release); manifest; icon and splash; `app.js` `dev`.

## 6. Steps

1. Put in the owner's name and application ID. Say once more that the ID can never change after the first upload.
2. Signing: the owner makes and keeps the key. The build reads its place and passwords from outside the repository. No key or password in git, in a log or in a document.
3. Icon: as the owner chose. Square, round and one-colour versions, read at 48 px.
4. Take out debug pages, trial switches and leftovers. `dev: false` on the web.
5. Rules on the day: target API, 16 KB pages, Data safety, content rating, privacy policy, ads declaration. Check them in Google's current pages.
6. `./gradlew :androidApp:bundleRelease`. Install what the bundle makes on an emulator with API 26 and one with the newest, and on the owner's phone if offered. Play a board in full. The release build is shrunk: look for anything it lost (sounds, shaders, fonts).
7. A list for the owner: what to upload, which forms with which answers, and which of Google's own conditions hold for the owner's kind of account (Q-08, R3). Say those as Google's rule, once, and not as advice.
8. Store text and pictures only if the owner asks.

## 7. States

First start with an empty store, start after an update from the build before, start after restoring a backup (`allowBackup` is on).

## 8. Work with

The owner for everything with a name on it.

## 9. Look up

Google's current pages for each rule in step 5.

## 10. Questions

Q-08.

## 11. Accepted when

1. The signed bundle installs and plays on API 26 and on the newest.
2. Every item under "Before you ship" is ticked, or listed as open with the reason.
3. No secrets in git (`git log -p` searched for the key's name and passwords).
4. The owner has the list from step 7.

## 12. Checks

Both test commands. The full regression list in `reviews/final-review.md`.

## 13. When done

Overall status goes to FINAL_REVIEW. The next prompt starts the final review, not another task. Follow "Ending a session".
