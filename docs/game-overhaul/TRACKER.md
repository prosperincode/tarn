# Tracker

**This page is the truth about where the work stands.** If a task file, a prompt or a chat says something else, this page wins, and git wins over this page.

| | |
|---|---|
| **Overall status** | IMPLEMENTING |
| **Last changed** | 26 December 2026, end of the eighteenth session |
| **Built so far** | 001, in commit `7df1b63`. 002, in commit `888b5cb`. 004, in commit `fbf0aff`. 005, in commit `98bb78e`. 006, in commit `255c8a6`. 003, in commit `e49810d`. 007, in commit `94833c6`. 008, in commit `7ff739d`. The play log mended, 009 closed, 010 and 011: in the commit "Complete the path with fifty boards". The trial of 012: in commit `f5d55a1`. 012: in commit `7b706c6`. 018: in commit `39b1fda`. 013: in commit `85f98cf`. 014: in commit `9bbd9a8`. 015, not yet felt: in commit `bc7fe55`. 017: in commit `98dc5cf`. 016, part one: in commit `7b1690d`. 020, the design: in commit `a12a770`. 023: in the commit "Know what is open and what is paid" |
| **Next task** | **Finish 023: does a backup bring the save back, and leave the payment out?** See "Left to do" in its task file. Then 024, one good move, and 025, the payment. With the answers to `LISTENING_LIST.md`: complete 015, then 016 part two, then 022 |
| **Waiting for the owner** | **One sitting of about 35 minutes with [LISTENING_LIST.md](LISTENING_LIST.md) answers Q-04 (sound) and Q-10 (touch).** It frees 015, 016 and 022. Q-08 frees 021 and the ends of 025, 026 and 029. Q-13 can be answered at any time. See `QUESTIONS.md` |

## Tasks

| ID | Title | Waits for | Status | Owner | Last finished step | Checks | Review | Stopped by | Next action |
|---|---|---|---|---|---|---|---|---|---|
| [001](implementation/001-endings-are-never-lost.md) | Endings are never lost | none | COMPLETE | session of 24 and 25 December 2026 | All 10 | Web 3,142, Kotlin 40; browser and emulator (API 35) | VERIFIED, fresh reviewer | | None |
| [002](implementation/002-outlook.md) | Outlook | none | COMPLETE | session of 25 December 2026 | All 10 | Web 4,478, Kotlin 46; browser and emulator (API 35), timing in R11 | VERIFIED, fresh reviewer | | None |
| [003](implementation/003-boards-worth-playing.md) | Boards worth playing | 002 | COMPLETE | session of 25 December 2026, fifth | All 12 | Web 8,281, Kotlin 78; browser and emulator (API 35), timing in R15. Spires were not in the way of the stored answers, see R15 | VERIFIED, fresh reviewer | | None |
| [004](implementation/004-hold-undo.md) | Hold undo | 001 | COMPLETE | session of 25 December 2026, second | All | Web 5,994, Kotlin 54; browser and emulator (API 35), TalkBack included | VERIFIED, fresh reviewer | | None |
| [005](implementation/005-honest-light.md) | Honest light | 002, 004 | COMPLETE | session of 25 December 2026, third | All 10 | Web 6,509, Kotlin 62; browser and emulator (API 35), late frames compared in R13 | VERIFIED, fresh reviewer | | None |
| [006](implementation/006-count-ahead.md) | Count ahead | none | COMPLETE | session of 25 December 2026, fourth | All 7 | Web 7,567, Kotlin 68; browser and emulator (API 35), overlaps counted in R14 | VERIFIED, fresh reviewer | | None |
| [007](implementation/007-board-workshop.md) | Board workshop | 002, 003 | COMPLETE | session of 25 December 2026, sixth | All 7 | Web 9,148, Kotlin 78 (no Kotlin changed); browser. Five ideas, 12 candidates each, 3 to 14 s | VERIFIED: a fresh reviewer asked for changes, all made | | None |
| [008](implementation/008-first-shore.md) | First shore | 001, 003, 007 | COMPLETE | session of 25 December 2026, seventh | All 9 | Web 9,513, Kotlin 80; all ten played in the browser and on an emulator (API 35) | VERIFIED: a fresh reviewer found no "must" and five "should", all settled | | None |
| [009](implementation/009-five-person-test.md) | (closed: not wanted, Q-11) | none | COMPLETE | the owner, 25 December 2026 | | Web 9,538, Kotlin 80 | Changes to the play log: VERIFIED, fresh reviewer | | None |
| [010](implementation/010-shores-two-and-three.md) | Shores two and three | 008 | COMPLETE | session of 25 December 2026, eighth | All 8 | Web 10,513, Kotlin 80; all twenty played in the web game, first and last of each shore on an emulator (API 35) | VERIFIED: a fresh reviewer found no "must" and two "should", both settled | | None |
| [011](implementation/011-shores-four-and-five.md) | Shores four and five | 010 | COMPLETE | session of 25 December 2026, eighth | All 7 | Web 11,362, Kotlin 80; all twenty played in the web game, first and last of each shore on an emulator (API 35) | VERIFIED: a fresh reviewer found no "must" and two "should", both settled | | None |
| [012](implementation/012-each-shore-its-own-place.md) | Each shore its own place | 011 | COMPLETE | session of 25 December 2026, ninth | All 8 | Web 12,012, Kotlin 82; shore 1 the same value for value; contrast of every mark on all 40 boards; browser and emulator (API 35). "No late frame" could not be shown on an emulator: in 019 | VERIFIED: no "must", two "should", both mended | | None |
| [013](implementation/013-album-and-path-sheet.md) | Album and path sheet | 001, 003, 008 | COMPLETE | session of 26 December 2026, eleventh | All 8 | Web 14,912, Kotlin 100; browser and emulators, phone (API 35) and tablet (API 36), 320 dp with text at twice the size, late frames in EVIDENCE | VERIFIED, fresh reviewer | | None |
| [014](implementation/014-places-found.md) | Places found | 006, 008 | COMPLETE | session of 26 December 2026, twelfth | All 6. Step 5, the screen reader, went to 017, which makes the items it needs | Web 15,020, Kotlin 104; browser and emulator (API 35), both lights, grey, 320 wide, contrast in EVIDENCE | VERIFIED, fresh reviewer | | None |
| [015](implementation/015-touch-feedback.md) | Touch feedback | 004 | IMPLEMENTED | session of 26 December 2026, thirteenth | All 8. **Never felt** | Web 15,020, Kotlin 110; what Android was asked for, read on an emulator (API 35) in all three ways and with the phone's switch off; app and page opened on API 26 | A fresh reviewer: one "must" (a sentence), one "should" (the aim felt like a skip), both mended | Q-10 | The owner tries it (Q-10). Then the strengths in `Touch.kt`, if they ask, and COMPLETE |
| [016](implementation/016-sound-by-ear.md) | Sound by ear | 004 | BLOCKED | session of 26 December 2026, fifteenth | 4, the end of part one. **Never heard** | Web 15,020, Kotlin 133; what Android was sent, read on an emulator (API 35); loudness of every sound in EVIDENCE | Part one: a fresh reviewer, one "must" (a row of the list), three "should", all mended | Q-04 | The owner listens (`LISTENING_LIST.md`). Then part two |
| [017](implementation/017-play-without-seeing.md) | Play without seeing | 001, 005, 006 | COMPLETE | session of 26 December 2026, fourteenth | All 9 | Web 15,020, Kotlin 125; boards 1 to 3 finished with TalkBack 15 on an emulator (API 35) by its own gestures; late frames with TalkBack off as before | A fresh reviewer: one "must" (a sentence in `GAME_SPEC.md`), three "should", all mended | | None. **Nobody has heard the voice** |
| [018](implementation/018-wide-screens.md) | Wide screens | 001 | COMPLETE | session of 26 December 2026, tenth | All 9 | Web 13,805, Kotlin 87; browser; tablet emulator (API 36) and phone emulator (API 35); end line on all 50 boards | VERIFIED: a fresh reviewer found no "must" and five "should", four mended, one left with its reason | | None. Q-13 may change the lock |
| [019](implementation/019-speed-heat-battery.md) | Speed, heat, battery | 005, 011, 012, 015, 018, 028 | NOT_STARTED | none | none | none | none | | Wait; needs a phone |
| [020](implementation/020-free-version.md) | Free version, the design | 013 | COMPLETE | sessions of 26 December 2026, seventeenth and eighteenth | 2 of 2: rules changed, design in the blueprint, split into 023 to 029 | Web 15,020, Kotlin 133; no code changed; room for a banner reckoned for 153 boards (R26) | The design: a fresh reviewer, four "must", eight "should", all mended |  | None |
| [021](implementation/021-release-build.md) | Release build | 001 to 020, 022 to 029 | BLOCKED | none | none | none | none | Q-08 | Owner answers Q-08 and has tested the app |
| [022](implementation/022-shore-chords.md) | Shore chords | 012, 016 | NOT_STARTED | none | none | none | none | | Wait for 016 |
| [023](implementation/023-offers-and-payment-states.md) | Offers and payment states | 020 | IMPLEMENTED | session of 26 December 2026, eighteenth | All 6. The switch `OFFERS` is off | Web 15,024, Kotlin 161; six faults put in, each noticed by its test; the web sheet in a browser; on an emulator the app opened a saved, finished bonus board 2 in Moonrise, and "Next" opened bonus board 3. Backup and restore: not shown to work | A fresh reviewer: no "must", three "should", all mended |  | The backup check in its task file |
| [024](implementation/024-one-good-move.md) | One good move | 023 | NOT_STARTED | none | none | none | none |  | Wait for the last check of 023 |
| [025](implementation/025-payment.md) | Payment | 023 | NOT_STARTED | none | none | none | none | Q-08 to complete | Wait for the last check of 023 |
| [026](implementation/026-ads-asked-for.md) | Ads asked for, and consent | 024, 025 | NOT_STARTED | none | none | none | none | Q-08 to complete | Wait for 024 and 025 |
| [027](implementation/027-ads-between-boards.md) | Ads between boards | 026 | NOT_STARTED | none | none | none | none |  | Wait for 026 |
| [028](implementation/028-banner.md) | Banner | 027 | NOT_STARTED | none | none | none | none |  | Wait for 027 |
| [029](implementation/029-papers.md) | Papers for ads and payment | 026 | NOT_STARTED | none | none | none | none | Q-08 to complete | Wait for 026 |

**Suggested order:** the last check of 023, 024, 025, 026, 027, 028, 029; 015 (strengths in `Touch.kt`), 016 part two and 022 whenever the listening is done; then 019. Then the owner tests the whole app, and 021 makes it ready for the Play Store.

## What each status means

| Status | Means | May go to |
|---|---|---|
| NOT_STARTED | Waits for other tasks only | READY, BLOCKED |
| READY | Everything it waits for is COMPLETE, and no answer is needed to begin | IN_PROGRESS, BLOCKED |
| IN_PROGRESS | A session is at work, or stopped half way. "Last finished step" says where | BLOCKED, IMPLEMENTED |
| BLOCKED | Waits for an answer, a person or a thing. "Stopped by" names it | NOT_STARTED, READY, IN_PROGRESS |
| IMPLEMENTED | All steps are done in code. Not all checks have been run | REVIEW_REQUIRED, IN_PROGRESS, BLOCKED |
| REVIEW_REQUIRED | All checks have been run and written down | VERIFIED, CHANGES_REQUESTED |
| CHANGES_REQUESTED | The review found something | IN_PROGRESS |
| VERIFIED | The review found nothing left to change | COMPLETE, CHANGES_REQUESTED |
| COMPLETE | All of the list below is true | CHANGES_REQUESTED, if a later task finds it broken |

**COMPLETE needs all of these:** every step done or its absence explained and accepted; every "accepted when" line met, with how it was seen; both test commands pass; the checks in section 12 run; the review done and its findings settled; nothing else broken; documents changed; the change log below has a line. "It should work" is not a check. What nobody has felt, heard or seen is written as such.

**Closed as not wanted:** if the owner's answer makes a task unnecessary, its status is COMPLETE and its title gets "(closed: not wanted, Q-…)". Tasks that wait for it may go on.

**Overall status:** DISCOVERY, RESEARCH, PLANNING, READY_FOR_IMPLEMENTATION, IMPLEMENTING, FINAL_REVIEW, REMEDIATION, COMPLETE. It becomes IMPLEMENTING when the first task starts, FINAL_REVIEW when every task is COMPLETE, REMEDIATION if that review asks for changes, COMPLETE only when it says APPROVED.

## Numbers to beat

| | Before the overhaul | Now |
|---|---|---|
| `node tests/run.js` | 1,253 checks pass | 15,024 pass, 1 to 5 min |
| `:shared:jvmTest` | 37 tests pass, 1 min 32 s | 161 pass |
| The board with a screen reader | cannot be played | boards 1 to 3 finished by ear alone, on an emulator |
| Path boards | 16, one a mirror of another | 50, all new |
| New boards that begin with a taller pile | 0 of 16 | 43 of 50 |
| Moves of the stored answers that go further than one place | 37% | 61% on the fifty |
| Made boards with spires that do nothing | 26 of 38 | 0 of 39 |
| Made boards with one resting place | 89 of 103 (first written as 90, see R11) | 35, of which 17 have moss |
| Making a made board, all 103, cold, emulator, `speed` | on the main thread | on another thread, all together 2.8 s, slowest 931 ms |
| Can it still be finished? (limit 20,000, emulator, `speed`) | not there | median under 0.1 ms, 95th in 100 22 ms, slowest 1,554 ms, of which 143 ms of processor time |
| Lost board, all but the last move made: how far the light goes | as far as on a good board | it stays where the last good move left it |
| "No" that comes after 0.5 s, web, 256 positions a frame | not there | 0.3% of moves (limit 1%) |
| Numbers lying on each other, all stored boards, 716,072 pictures at 320 x 568 | 5,103 | 0 |
| End line over the brightest twentieth of the water, worst of 50 boards and nine window sizes | 1.2 to 1 (1.8 on phones) | 5.06 (5.74 on phones) |
| Late frames, Note 10 Lite | 8 in 5,474 | same |

## Change log

| Date | Task | From, to | What was done, and what was not |
|---|---|---|---|
| 2026-12-24 | Planning | PLANNING to READY_FOR_IMPLEMENTATION | Plan written and checked. No code changed |
| 2026-12-24 | 005 | BLOCKED to NOT_STARTED | The owner answered Q-01 with A. It now waits for 002 and 004 only |
| 2026-12-25 | 001 | READY to COMPLETE | A finished board comes back on its finished picture, silent, with its buttons, on the web and on Android. "Finished" is worked out from the moves. A new display size no longer restarts the app. Not checked: a real phone, sound by ear, TalkBack, browsers other than Chromium, Android versions other than 15 |
| 2026-12-25 | 004, 018 | NOT_STARTED to READY | 001 was the last thing they waited for |
| 2026-12-25 | 002 | READY to COMPLETE | `Outlook` in both languages: can a position still be finished, and what can happen on a board. The position key was unsound and is mended in both. Nothing the player sees or hears changed. Not checked: any real phone |
| 2026-12-25 | 003 | NOT_STARTED to READY | 002 was the last thing it waited for |
| 2026-12-25 | 004 | READY to COMPLETE | Undo takes back one move when it is let go; held, it rewinds, in both languages. In `motion.json` no old run changed: the first eight are the same to the last digit. Three runs were added at the end: board 16 held, the same with less motion, and board 15 held while another pile is still in the air. `picture.json` went from 8 to 11 runs in the same way. Not checked: a real phone, how it feels in the hand, sound by ear, vibration, browsers other than Chromium, Android versions other than 15 |
| 2026-12-25 | 005, 015, 016 | NOT_STARTED to READY | 004 was the last thing they waited for |
| 2026-12-25 | 005 | READY to COMPLETE | The light rises only while the board can still be finished, and going on after that brings a thin still ring round undo, in both languages. `early` became `honest`, on by default. All recorded runs changed as the task said: the dawn comes up to a few frames later, and in run 3, a lost board, it now holds. Nothing else in them moved. One run was added. Not checked: a real phone, whether players notice it, TalkBack's voice, browsers other than Chromium, Android versions other than 15 |
| 2026-12-25 | 006 | READY to COMPLETE | While a pile is held or picked, every place it can land shows the height of the joined pile, and a thumb near a diagonal keeps its direction, in both languages and on the plain board. More than the task said: every count, not only a sum, gives way to a skip number, because the old game already laid them on each other. `motion.json` is the same to the byte. In `picture.json` 54 of 390 pictures changed, only in numbers over landings. Not checked: a real phone, how the aim feels in the hand, late frames, browsers other than Chromium, Android versions other than 15 |
| 2026-12-25 | 017 | NOT_STARTED to READY | 006 was the last thing it waited for |
| 2026-12-25 | 003 | READY to COMPLETE | Every daily, endless and bonus board is made by new rules, the same in both languages: each piece matters, and without moss there are mostly two places to rest or more. 102 of the 103 stored boards are new. End lines are true. In the app no made board is made on the main thread, and the open one is saved whole; the store is called `tarn2`, so old saves and settings are not read. Not checked: a real phone, "Next" while its board is still being made (it was always ready first), sound by ear, browsers other than Chromium, Android versions other than 15 |
| 2026-12-25 | 007 | NOT_STARTED to READY | 003 was the last thing it waited for |
| 2026-12-25 | 007 | READY to COMPLETE | `node tools/workshop.js idea.json` makes a sheet with the 12 best boards for an idea, and without an idea it prints the path with its faults. The measures are in `tools/measure.js`, for `tests/boards.js` too. No board, rule or file of the game changed. Not checked: whether the boards it finds are pleasant to play (one was played, by script), browsers other than Chromium |
| 2026-12-25 | 008 | NOT_STARTED to READY | 007 was the last thing it waited for |
| 2026-12-25 | 008 | READY to COMPLETE | Ten new boards open the path, chosen with the workshop and played. Keys no longer say where a board stands, in both languages, and a test puts boards in, moves them and takes them out. Eleven old boards stay as `p901` to `p912`. No daily, endless or bonus board changed. Recorded runs on the path changed because their boards did; the renamed old boards keep their length. Not checked: a real phone, sound by ear, TalkBack, browsers other than Chromium, Android versions other than 15 |
| 2026-12-25 | 009, 013, 014 | NOT_STARTED to READY | 008 was the last thing they waited for |
| 2026-12-25 | 009 | READY to COMPLETE (closed: not wanted) | The owner is the only user and the only tester (Q-11). What was made for the test is taken out. Five faults in the web game's play log, found on the way, stay mended: Copy on a home address, a finished board called "open", "Start again" that kept the old sitting, a sitting lost when the phone ends the page, and what came after the back gesture |
| 2026-12-25 | 010, 011 | BLOCKED to READY and NOT_STARTED | The owner answered Q-02 with A, 50 boards |
| 2026-12-25 | 010 | READY to COMPLETE | Ten boards with moss and ten with spires, played by script and looked at. Five old boards left the path, and the sheet names the shores. `make_data.js` records a dead end for every board that can be lost. Not checked: any real phone |
| 2026-12-25 | 011 | NOT_STARTED to READY | 010 was the last thing it waited for |
| 2026-12-25 | 011 | READY to COMPLETE | Ten boards with quartz and ten with the ring, played by script and looked at. The last old boards, their excuses and shore 9 are gone: the path has its 50 boards. Not checked: any real phone |
| 2026-12-25 | 012 | NOT_STARTED to READY | 011 was the last thing it waited for |
| 2026-12-25 | 012 | READY to BLOCKED | Steps 1 and 2 are done: a trial of five shores in the web game behind `LOOK.shore = 'five'`, and one page of pictures. It waits for Q-03 |
| 2026-12-25 | 012 | BLOCKED to COMPLETE | The owner answered Q-03 with A, five shores. Hills, light, the change between them and the finished pictures, on the web and in the app. Not checked: any real phone, so also not "no late frame at the change of shore" |
| 2026-12-26 | 018 | READY to COMPLETE | The lake fills any window, on the web and in the app, and the board stands in a box of at most 520 in the middle. The app is marked as a game. A soft shade lies behind the end line, on phones too: the only thing that changed there. Not checked: any real tablet, folding phone or phone, Android 17, a mouse in the app, browsers other than Chromium |
| 2026-12-26 | 013 | READY to COMPLETE | Every finished board can be found again and every day from 1 January 2026 to today can be played, on the web and in the app: a month to walk back through, all endless and all bonus boards, and shores that fold beyond the furthest one reached. Not checked: any real phone, TalkBack's voice, browsers other than Chromium, the iPhone part (not even compiled) |
| 2026-12-26 | 020 | Still BLOCKED | 013 was the last task it waited for. Now only the answer to Q-05 is missing |
| 2026-12-26 | 014 | READY to COMPLETE | On a board played again a small flat stone under the water marks each place where its cairn has rested, on the web, in the app and in both plain versions. It lies at the foot of the pile, not in the middle of the place as planned, because there the pile would hide it. In the recorded data only a new run and the pictures after "Again" in one old run changed. "Rested here before" for a screen reader went to 017. Not checked: any real phone, how it looks in the hand, late frames, browsers other than Chromium, Android versions other than 15, the iPhone part (not compiled) |
| 2026-12-26 | 015 | READY to IMPLEMENTED | In the app pick up, aim, each skip, landing in three strengths, undo and the release each have a touch of their own, asked for with their sound. Android's primitives, its ready-made effects, or landings only, chosen once at the start. A debug page plays each by name. The web game and all recorded data are the same. **Never felt:** no person and no real phone. Also not checked: Android 10 to 14, late frames (the emulator could not settle it), the pulse on an old phone |
| 2026-12-26 | 017 | READY to COMPLETE | In the app, while a screen reader is on, every pile is an item that says its height, its place and what is special about it, with its legal moves as actions. A pile keeps its item when it moves, so the reader stays with it. Without a listening service nothing is there and nothing changed. Boards 1 to 3 were finished on an emulator by a script that knew only what TalkBack said. Not checked: the voice as it sounds, any real phone, other versions of TalkBack and Android, other screen readers, the iPhone part (not compiled) |
| 2026-12-26 | 016 | READY to BLOCKED | Part one. A page to listen by, `LISTENING_LIST.md`, for Q-04 and Q-10 together. Three trial sounds with a switch each, all off, on a page "Sounds" in debug builds: water, and the octave above the drone and above the refused tone. Without them the mixer gives the same samples as before, and the release has nothing of them. Every sound was measured: on a speaker that plays nothing below 200 Hz the drone and the refused tone nearly go, and a landing of 12 stones falls 10 dB behind a small one. **Never heard by anybody.** Also not checked: any real phone or speaker, a call that comes in (the emulator could not settle it), headphones pulled out |
| 2026-12-26 | 020 | Still BLOCKED | No code changed. The owner's prompt came with the listening list empty, so 015 and 016 are as they were. As the prompt asked, Q-05 was looked at again: what comparable games do and earn (R25), four options and a new recommendation, B+: ads between boards and a banner after ten quiet boards, a hint for an ad, one payment that removes all ads. It would change several rules, listed in Q-05, which stand until the owner says yes. Q-08 now says what Google shows of a developer who sells something. Not checked: most figures are estimates or come from companies that sell ads |
| 2026-12-26 | 020 | BLOCKED to IN_PROGRESS to BLOCKED | The owner answered Q-05: "B+, rules yes, $4.99". Steps 1 and 2 are done. The rules in `CLAUDE.md` are changed, the design stands in section 13 of the blueprint with every sentence and the states of the payment, and the building is split into 023 to 029, all BLOCKED on Q-14. Google's own pages changed two things: the ad comes before the buttons of the finished picture, and the banner has a risk that Q-05 did not name (R26). No code, library or permission. Not checked: how anything of it looks, because nothing is built |
| 2026-12-26 | 020 | BLOCKED to COMPLETE | The owner answered Q-14: "Yes to all". The banner stays, and no sentence changes |
| 2026-12-26 | 023 | BLOCKED to IMPLEMENTED | `Offers.kt` knows what is free, what was opened, the six states of the payment, the free hints and whether an ad is due. The doors to Google Play and to ads are there, with an empty version each. One switch, off, holds all of it back, so the app plays as before. The payment stands in a file that no backup takes along. The web game lost its AD marks: both lights and bonus boards are simply open. No library, no permission. Not finished: a restore on an emulator brought nothing back, not even the ordinary save, and why is not known |
| 2026-12-26 | 024 to 029 | BLOCKED to NOT_STARTED | Q-14 is answered. They wait for other tasks only |

## The first shore, played

One honest line about each, from an AI that played them by script and by mouse and looked at stills. Nobody has felt them yet.

| Board | A random player finishes | What it is like |
|---|---|---|
| 1 | 100% | It cannot go wrong, and says "press, pull" and nothing more |
| 2 | 100% | One move at a time, two places and then three. It shows the idea but asks for no choice, so it may feel like being led |
| 3 | 72% | A row that swings 1, 2, 3, 4 from side to side. The loveliest of the early ones |
| 4 | 50% | The first that is easily lost: a pile of two is left facing empty water. Clear why, once seen |
| 5 | 33% | Four in a row of four is stuck for good. It teaches "too tall" quickly, and could annoy |
| 6 | 23% | Two rows and a corner to turn. Fair, the plainest of the ten |
| 7 | 39% | Symmetrical, six places to rest. A real breath |
| 8 | 22% | A stone left alone at the end is landed on last. The best "oh" |
| 9 | 17% | Begins with three and then four places at once. Strong start, and the rest is quieter than it |
| 10 | 9% | The same trick on both arms, while the tall corner waits. The first that must be thought out |

## Shores two and three, played

By the same AI, by script with drags and taps, looking at stills and at every move of the stored answers. Nobody has felt them yet.

| Board | A random player finishes | What it is like |
|---|---|---|
| Moss 1 | 100% | A little cross round the moss, and a pile that comes in from the side. Kind and clear |
| Moss 2 | 50% | Three in a row become three high and reach the moss exactly. The clearest "so that is how it works" of the shore |
| Moss 3 | 46% | Two piles of three have to be made far apart. Open, a little bare |
| Moss 4 | 32% | The row gathers at the far end and comes home in one skip of four. The loveliest move of the shore |
| Moss 5 | 25% | A skip of three at once, then two quiet pairs. Neat and even |
| Moss 6 | 20% | The cross folds itself up. The low pile has to go up into it first, which is the surprise |
| Moss 7 | 46% | The rest. Three of four first moves are good. A little like Moss 1, turned round |
| Moss 8 | 13% | A row of single stones that all look useful. The order is everything |
| Moss 9 | 9% | No short skips at all. Brisk, less pretty than its neighbours |
| Moss 10 | 4% | Four single stones fold down, and the last skip is five places. A strong end |
| Spires 1 | 34% | The pile of three looks straight across at a stone and may not go. The spire explains itself |
| Spires 2 | 25% | The pile of two wants to go across and cannot. Up it goes, and then over the whole board in one skip. Two places to end |
| Spires 3 | 15% | Two, one, two, three, four: a pile that grows with every landing |
| Spires 4 | 13% | Hardly a short skip in it. Good to look at, two piles beside a spire |
| Spires 5 | 7% | Two spires for the first time. The upper half and the lower half are almost two boards |
| Spires 6 | 5% | A long tail at one side, and a way down that is closed. The plainest to look at |
| Spires 7 | 25% | The rest. The same on both sides, the spire in the middle, and two places to end. The most beautiful of the shore |
| Spires 8 | 5% | One spire inside and one at the edge. Small and hard |
| Spires 9 | 3% | The pile of two cannot go across. Eleven first moves, four of them good |
| Spires 10 | 1.5% | Thirteen first moves, four of them good. Must be thought out from the end |

## Shores four and five, played

By the same AI, in the same way. Nobody has felt them yet.

| Board | A random player finishes | What it is like |
|---|---|---|
| Quartz 1 | 25% | Only one of four moves is right, and it is the quartz. Then it runs 1, 2, 3, 4 through the whole board. The loveliest first board of a shore |
| Quartz 2 | 21% | A pile sweeps down and along the bottom, the quartz steps in behind it. Airy |
| Quartz 3 | 19% | The same on both sides, the quartz below the middle like a small altar. Calm and clear |
| Quartz 4 | 12% | The quartz goes down, up, down and up again in a single line. The most playful |
| Quartz 5 | 6% | Two columns, two little games. Nearly every skip is long |
| Quartz 6 | 32% | The rest. All six first moves are good |
| Quartz 7 | 5% | The quartz sits at the end and waits. Many short moves, the plainest of the ten |
| Quartz 8 | 2% | Up, down, along, and one small last step. Neat |
| Quartz 9 | 1.4% | The spire guards the quartz. The last skip of two over it is quiet and good |
| Quartz 10 | 0.9% | Tight and full. Must be thought out from the end |
| The ring 1 | 50% | Two flowers of stones, one of them in the ring. Whoever builds at the wrong end sees at once what the ring is for |
| The ring 2 | 25% | Two tall piles look at each other. Which one is to cross |
| The ring 3 | 14% | Four places to end, one ring. Two sides that climb |
| The ring 4 | 12% | Small, and a cairn comes easily, only not in the ring |
| The ring 5 | 6% | Six of seven skips are long. The best of the ring alone |
| The ring 6 | 30% | The rest. Every first move is good |
| The ring 7 | 4% | The pile of three goes home first, over everything. A good surprise |
| The ring 8 | 3% | Ring and quartz at the two ends of one row, four stones far below. The most beautiful of the shore to look at |
| The ring 9 | 1.2% | A long way round three sides |
| The ring 10 | 0.4% | See below |

**Why this last board.** Five with twelve stones, a spire, quartz and a ring were compared move by move. All five end with the quartz crossing into the ring. In this one the left side folds itself up in 2, 3 and 4, down and up again, and then the right side answers with 1, 1, 2, 3 and 4, so seven of nine skips are long and neither half only fills space. In the others one half is short steps, or the spire is felt less (12% to 15% of positions, here 17%).

## Noticed, not done

| Where | What | For |
|---|---|---|
| Two slow starts on an emulator | With the computer out of memory, the app of 023 did not answer at its first start, and at the second Android gave up waiting for it. At the third it opened and played. The load is the likely reason, not a proven one | The last check of 023: open it on a quiet computer |
| The app, a mouse and a finger at once | The web is mended in 018: the first of the two has the board until it is let go. In the app the second one makes the first put its pile back. Nothing is lost. Read in the code, not tried | Nobody yet |
| `BoardPicture.kt`, the plain board | No test covers it. The marks of 014 were looked at in a build that forced it. It also measures each number the first time it is shown, now up to four in one frame. Only on phones that cannot draw the lake | 019, or whoever changes it next |
| A pile picked while a new board is still rising | Its rings, and now the sums, show at piles that are still under water. The rings always did. Nothing goes wrong | Nobody yet. A matter of taste |
| `LakeSurface.android.kt`, `resolution()` | When frames are late and the lake lowers its sharpness, one frame shows it too large and out of place. Seen in a film of the emulator, not looked for on a phone. It was so before 003, and it breaks "nothing flashes" | 019, sooner if a phone shows it |
| `TarnApp.kt`, class `Maker` | No test covers the waiting | Done in 013: it is in `shared/` now, and `AlbumTest` covers it |
| The web, a tile not made ahead | Making its board held the page up | Done in 013: 12 ms a frame |
| The web, the first small or large picture of a visit | It sets up a lake for pictures, which holds the page up once, up to 1 s in the browser here. It was so before 013 | Nobody, unless the web version matters |
| The boards sheet, a board in the middle of play | Opening another board from the sheet drops the moves made on the open one, because one open board is saved. A tap on the tile of the open board begins it anew. It was so before 013. "No lost progress" in `CLAUDE.md` speaks against it | The owner decides whether it matters. See the end of the session log of 013 |
| A month at 320 dp | A day is 42 wide and 50 high, under 48, because seven columns do not fit. From 360 dp on it is 48 or more | Nobody |
| Endless and daily boards with spires | On 38 of 40 the stored answer never meets a spire. In random games one closes a move in about half | Done for the path in 010: on every board of the third shore a spire closes a move on the way of the stored answer. Made boards are as they were |
| Made boards, and "always building the tallest pile fails" in `GAME_SPEC.md` | The maker tries six games. With lucky ties 78 of the 103 stored boards can be finished that way, with a chance of 19% at most (`b5`, `b8`) and mostly under 5%. The rule was meant to stop a habit from winning, and it does | Whoever changes the maker next. Until then the sentence means "in six games" |
| Spires on small boards | They seldom matter. With 7 stones and a tall pile standing, only two boards were found on which two spires each change 10% of positions. One spire that changes 30% was found on one board each of 6 and 7 stones, and on 10 in 2,341 seeds of 8 stones. See R16 | Settled in 010: the first spire board has 8 stones and 34%. See R17 |
| A ring together with moss | It decides nothing, because the last pile always stands on the moss. The old boards 14 and 16 also have a ring that decides nothing | Settled in 011: the last board has no moss. The daily and endless boards never have both |
| `shell.js` and `Sheet.kt` | No test loads either. Since 013 everything they show comes from `album.js` and `Album.kt`, which are tested. How it is drawn, focus and the way back were only looked at | Nobody yet |
| The web, site data cleared while the game is open | The game writes its board, its moves and its log down again as the page closes, so nothing is cleared. A second tab with Tarn does the same when it closes | Nobody yet |
| The web, a page that comes back out of the browser's memory | It is loaded anew, so it needs its server at that moment. Chrome keeps such pages in memory even with `no-store` | Whoever puts the web game on a server |
| Path boards on the first shore, 2 and 9 | Board 2 gives no choice, and the big moment of board 9 comes first. Both do what the task asks | The owner, when playing 2 and 9 |
| The smallest screens (320 x 568), a tall pile in the top row | A pile of ten can stand in front of the title "Tarn". No count and no pile is covered. Seen on the last board, before its last move | Left in 018, because on a phone nothing was to change. A matter of taste |
| A count above a spire | Where a spire stands right in front of a taller pile, the count of the pile covers the tip of the spire (`p507`, `p410`). Both can be read | Nobody yet. A matter of taste |
| The app with less motion, "Next" | One frame shows the new board with the end line and its buttons still over it. Seen in a film of a slow emulator | 019. Not seen again in 018, and not looked for |
| The flat web version | A change of shore that begins in play paints the whole background anew 36 times. Only without WebGL2 | Nobody, unless the flat version matters |
| Very low windows, such as a phone on its side | Places are small there: 26 dp wide at 915 x 412, 17 at 800 x 360. Playable, not comfortable. The app is upright on phones, so only a browser or a split screen gets there | Nobody yet |
| A window of more than 2,600 dp | The hills go on level beyond the second box on each side. No Android device is that wide | Nobody |
| The shade behind the end line at first light | On a phone it looks like deeper water. In wide or low windows it can be seen as a dark place on the bright water. Lighter, and the words fall under 4.5 over the brightest glints | The owner, when looking at finished pictures |
| Touches in the first moment after the start | The thread that shakes the phone also reads the 54 sound files when the app opens. A touch asked for then comes late, and several come together. It was so before 015 | 019, if a phone shows it |
| A landing cut short | A touch that comes more than 50 ms after a landing, from another pile still in the air, ends the landing's thud early. How long a thud lasts is up to the phone | The owner, with Q-10 |
| A voice and the sound of the game | With TalkBack the game's sounds and the voice come at the same time. Whether they get in each other's way has been heard by nobody | The owner, if they ever try TalkBack. 016 may ask |
| A lost board opened again, on a slow phone | If the answer comes more than half a second after the board, the board's line is said twice, the second time with "This cannot be finished from here" | Nobody yet |
| Q-05, how the free version earns | Its recommendation was older than the owner's rule that revenue comes first | Done in the sixteenth session: R25, and Q-05 written anew |
| How long a person takes for a board | Nobody knows. With ads at most every two minutes it decides how many there are. The web game's play log keeps the time of every sitting played there | 027, and the owner when playing |
