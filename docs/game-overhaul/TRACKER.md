# Tracker

**This page is the truth about where the work stands.** If a task file, a prompt or a chat says something else, this page wins, and git wins over this page.

| | |
|---|---|
| **Overall status** | IMPLEMENTING |
| **Last changed** | 25 December 2026, seventh session, for 008 |
| **Built so far** | 001, in commit `7df1b63`. 002, in commit `888b5cb`. 004, in commit `fbf0aff`. 005, in commit `98bb78e`. 006, in commit `255c8a6`. 003, in commit `e49810d`. 007, in commit `94833c6`. 008, not committed |
| **Next task** | 009, its first part |
| **Waiting for the owner** | Nothing yet. Next: Q-11, the five-person test, when the first part of 009 is done. Then Q-02. Q-05 and Q-08 can be answered at any time. See `QUESTIONS.md` |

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
| [009](implementation/009-five-person-test.md) | Five people | 001, 003, 004, 005, 006, 008 | READY | none | none | none | none | | Part one, by an agent; then Q-11 |
| [010](implementation/010-shores-two-and-three.md) | Shores two and three | 009 | BLOCKED | none | none | none | none | Q-02 | Owner answers after 009 |
| [011](implementation/011-shores-four-and-five.md) | Shores four and five | 010 | BLOCKED | none | none | none | none | Q-02 | Wait for 010 |
| [012](implementation/012-each-shore-its-own-place.md) | Each shore its own place | 009, 011 | NOT_STARTED | none | none | none | none | | Wait for 011; stills, then Q-03 |
| [013](implementation/013-album-and-path-sheet.md) | Album and path sheet | 001, 003, 008 | READY | none | none | none | none | | After 009, see the order below |
| [014](implementation/014-places-found.md) | Places found | 006, 008 | READY | none | none | none | none | | See the order below |
| [015](implementation/015-touch-feedback.md) | Touch feedback | 004 | READY | none | none | none | none | | See the order below; Q-10 to complete |
| [016](implementation/016-sound-by-ear.md) | Sound by ear | 004 | READY | none | none | none | none | | See the order below; Q-04 between its parts |
| [017](implementation/017-play-without-seeing.md) | Play without seeing | 001, 005, 006 | READY | none | none | none | none | | See the order below |
| [018](implementation/018-wide-screens.md) | Wide screens | 001 | READY | none | none | none | none | | After 009, see the order below |
| [019](implementation/019-speed-heat-battery.md) | Speed, heat, battery | 005, 011, 012, 015, 018 | NOT_STARTED | none | none | none | none | | Wait; needs a phone |
| [020](implementation/020-free-version.md) | Free version | 013 | BLOCKED | none | none | none | none | Q-05 | Owner answers Q-05 |
| [021](implementation/021-release-build.md) | Release build | 001 to 020, 022 | BLOCKED | none | none | none | none | Q-08 | Owner answers Q-08 |
| [022](implementation/022-shore-chords.md) | Shore chords | 012, 016 | NOT_STARTED | none | none | none | none | | Wait for 016 |

**Suggested order** when several are ready: 001, 002, 004, 005, 006, 003, 007, 008, 009. Then 018, 013, 015, 016, 014, 017 while waiting for people. Then 010, 011, 012, 022, 019, 020, 021.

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
| `node tests/run.js` | 1,253 checks pass | 9,513 pass, about 2.5 min |
| `:shared:jvmTest` | 37 tests pass, 1 min 32 s | 80 pass |
| Path boards | 16, one a mirror of another | 10 new ones, and 11 old ones that wait to be replaced |
| New boards that begin with a taller pile | 0 of 16 | 5 of 10 |
| Moves of the stored answers that go further than one place | 37% | 66% on the ten |
| Made boards with spires that do nothing | 26 of 38 | 0 of 39 |
| Made boards with one resting place | 89 of 103 (first written as 90, see R11) | 35, of which 17 have moss |
| Making a made board, all 103, cold, emulator, `speed` | on the main thread | on another thread, all together 2.8 s, slowest 931 ms |
| Can it still be finished? (limit 20,000, emulator, `speed`) | not there | median under 0.1 ms, 95th in 100 22 ms, slowest 1,554 ms, of which 143 ms of processor time |
| Lost board, all but the last move made: how far the light goes | as far as on a good board | it stays where the last good move left it |
| "No" that comes after 0.5 s, web, 256 positions a frame | not there | 0.3% of moves (limit 1%) |
| Numbers lying on each other, all stored boards, 716,072 pictures at 320 x 568 | 5,103 | 0 |
| Late frames, Note 10 Lite | 8 in 5,474 | same |
| People who have played it | 0 | same |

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
| 2026-12-25 | 006 | READY to COMPLETE | While a pile is held or picked, every place it can land shows the height of the joined pile, and a thumb near a diagonal keeps its direction, in both languages and on the plain board. More than the task said: every count, not only a sum, gives way to a skip number, because the old game already laid them on each other. `motion.json` is the same to the byte. In `picture.json` 54 of 390 pictures changed, only in numbers over landings. Not checked: a real phone, how the aim feels in the hand, whether players use the sums (009), late frames, browsers other than Chromium, Android versions other than 15 |
| 2026-12-25 | 017 | NOT_STARTED to READY | 006 was the last thing it waited for |
| 2026-12-25 | 003 | READY to COMPLETE | Every daily, endless and bonus board is made by new rules, the same in both languages: each piece matters, and without moss there are mostly two places to rest or more. 102 of the 103 stored boards are new. End lines are true. In the app no made board is made on the main thread, and the open one is saved whole; the store is called `tarn2`, so old saves and settings are not read. Not checked: a real phone, "Next" while its board is still being made (it was always ready first), sound by ear, browsers other than Chromium, Android versions other than 15 |
| 2026-12-25 | 007 | NOT_STARTED to READY | 003 was the last thing it waited for |
| 2026-12-25 | 007 | READY to COMPLETE | `node tools/workshop.js idea.json` makes a sheet with the 12 best boards for an idea, and without an idea it prints the path with its faults. The measures are in `tools/measure.js`, for `tests/boards.js` too. No board, rule or file of the game changed. Not checked: whether the boards it finds are pleasant to play (one was played, by script), browsers other than Chromium |
| 2026-12-25 | 008 | NOT_STARTED to READY | 007 was the last thing it waited for |
| 2026-12-25 | 008 | READY to COMPLETE | Ten new boards open the path, chosen with the workshop and played. Keys no longer say where a board stands, in both languages, and a test puts boards in, moves them and takes them out. Eleven old boards stay as `p901` to `p912`. No daily, endless or bonus board changed. Recorded runs on the path changed because their boards did; the renamed old boards keep their length. Not checked: a real phone, people, sound by ear, TalkBack, browsers other than Chromium, Android versions other than 15 |
| 2026-12-25 | 009, 013, 014 | NOT_STARTED to READY | 008 was the last thing they waited for |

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

## Noticed, not done

| Where | What | For |
|---|---|---|
| Both games, a mouse and a finger at once | The browser calls both "primary", and the app takes the first touch of each. So a mouse button let go can end a hold that a finger began. Nothing is lost: the rewind stops early | 018, which looks at larger screens with a mouse |
| `BoardPicture.kt`, the plain board | No test covers it. It also measures each number the first time it is shown, now up to four in one frame. Only on phones that cannot draw the lake | 019, or whoever changes it next |
| A pile picked while a new board is still rising | Its rings, and now the sums, show at piles that are still under water. The rings always did. Nothing goes wrong | Nobody yet. A matter of taste |
| `LakeSurface.android.kt`, `resolution()` | When frames are late and the lake lowers its sharpness, one frame shows it too large and out of place. Seen in a film of the emulator, not looked for on a phone. It was so before 003, and it breaks "nothing flashes" | 019, sooner if a phone shows it |
| `TarnApp.kt`, class `Maker` | No test covers the waiting: two who wait for the same board, a wait that is left, a late board. Read by a reviewer, no fault found | 013, which works on the sheet |
| The web, a tile not made ahead | Making its board holds the page up, up to 1 s in a slow browser. The app does not | 013, if the web version matters by then |
| Endless and daily boards with spires | On 38 of 40 the stored answer never meets a spire. In random games one closes a move in about half | 009: ask whether people notice what the spire is for |
| Made boards, and "always building the tallest pile fails" in `GAME_SPEC.md` | The maker tries six games. With lucky ties 78 of the 103 stored boards can be finished that way, with a chance of 19% at most (`b5`, `b8`) and mostly under 5%. The rule was meant to stop a habit from winning, and it does | Whoever changes the maker next. Until then the sentence means "in six games" |
| Spires on small boards | They seldom matter. With 7 stones and a tall pile standing, only two boards were found on which two spires each change 10% of positions. One spire that changes 30% was found on one board each of 6 and 7 stones, and on 10 in 2,341 seeds of 8 stones. See R16 | 010: plan its first spire board with 8 stones, or lower the 30% through change control |
| A ring together with moss | It decides nothing, because the last pile always stands on the moss. The old boards 14 and 16 also have a ring that decides nothing | 011, whose last board asks for "everything together" |
| `shell.js` and `Sheet.kt` | No test loads either. The list of the path is tested, what is drawn from it is not | 013, which works on both |
| Path boards on the first shore, 2 and 9 | Board 2 gives no choice, and the big moment of board 9 comes first. Both do what the task asks | 009: watch faces on 2 and 9 |
