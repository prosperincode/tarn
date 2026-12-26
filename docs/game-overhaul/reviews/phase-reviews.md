# Reviews of tasks

Every task is reviewed before it is COMPLETE. The best reviewer is a fresh one, given the task file and the change but not the author's reasons. If the author reviews their own work, the entry says so.

## What to look at

| # | Question |
|---|---|
| 1 | Is every step done, or its absence explained? |
| 2 | Does it do what the blueprint and the decisions say, and no more? |
| 3 | Do rules and undo still behave? |
| 4 | Does it feel right in the hand, or is it written that nobody has felt it? |
| 5 | Does it look like the same game, in both lights, small and large? |
| 6 | Is every screen clear, reachable by thumb, readable at large text? |
| 7 | Motion: right length, right curve, nothing flashes, less motion respected? |
| 8 | Sound and touch: same instants, stop when hidden, off when switched off? |
| 9 | Boards: rules of quality hold, and they were played? |
| 10 | States: no forbidden state can be reached; late answers have no effect; closing at any moment loses nothing? |
| 11 | Speed: nothing new is made, loaded or waited for during play? |
| 12 | Android versions and screen sizes named in the task? |
| 13 | What else uses the changed code, and was that looked at? |
| 14 | Is the code simple, in the style of its neighbours, with nothing left over? |
| 15 | Can the next person work with it: tools, commands, documents? |
| 16 | Is each "accepted when" line met, and how was it seen? |
| 17 | Would the tests fail without the change? Try it for the main one |
| 18 | Do the documents say what is now true? |

## How grave

| Grade | Means | Then |
|---|---|---|
| Must | Wrong, broken, untrue, or against a standing rule | CHANGES_REQUESTED |
| Should | Works, but weaker than the task asked for | Fixed now, or a task of its own with a number |
| Could | A matter of taste or polish | Written down, may be left |

A task is VERIFIED when no "must" is open and every "should" is fixed or has a number.

## Entry

```
## 0NN, date
Reviewer: fresh / the author
Looked at: files, stills, builds
Findings: grade, what, where, what became of it
Not looked at:
Result: VERIFIED / CHANGES_REQUESTED
```

## Entries

## Planning, 24 December 2026

Reviewer: fresh. A helper that had not seen the reasons, reading only.
Looked at: all plan files against the code that 001 to 008 name. It ran `node tests/run.js` and, in a copy, `make_motion.js`. No builds, no device.
Findings: 14, all fixed the same day. The gravest: made boards could still be made on the main thread (003, 013); new spires could close the stored answer (003); a third test holds the old ending (001); a tap on the web undoes on press (004); losing keyboard use of undo (004); an unclear late answer (005); recorder runs tied to boards that 010 and 011 remove; 012 could start too early.
Not looked at: 009 to 022 in the same depth. Their code will have changed by then, so section 5 of each must be checked again when it starts.
Result: changes made by the author. The changes were checked by script, not by the reviewer again.

## 001, 25 December 2026

Reviewer: fresh. A helper that had not seen the author's reasons, reading only, with a copy of the web game to try things in.
Looked at: the whole change, the code round it, both test files. It ran `run.js`, `phases.js` and `make_motion.js` in its copy, and took parts of the fix out. No Gradle, device or browser.
Findings, none a "must":

| Grade | What | What became of it |
|---|---|---|
| Should | `#clean` on the web had no way on from a finished picture | Fixed: opens the next board. Has a check |
| Should | The lake kept the old display size's sharpness, because the app no longer restarts. Up to 78% more pixels than meant | Fixed in `LakeSurface.android.kt`. Measured on the emulator: 823, 617 and 1,016 pixels wide at 420, 560 and 340, each as worked out |
| Should | The end line could stay in the wrong letters if the font came late | Fixed: written again when the letters are ready. In the browser used here they always were, so the late case itself was not seen |
| Could | The check on the play log could not fail | Fixed |
| Could | Two needless lines in `kit.js` and `view.js` | Taken out |
| Could | The web did not repair a lost record, and saved the move before the record | Fixed. Has a check |
| Could | A damaged list of moves stopped the web game from opening | Fixed. Has checks |
| Could | A comment in `Session.kt` was badly wrapped | Fixed |
| Could | `leave()` sends a pile that is being aimed. Old for a hidden page, new for the phone's back button in the wrapped web app and for `pagehide`. Android's own app puts the pile back | Left, undo takes it back. In the tracker, for 004 |

Found by the author on the emulator before the review: "Picture" on a finished board with no stored picture stopped the game. Fixed in `Session`, with a test that failed first.
The fixes made after the review were checked by both test commands, by all 20 closings in the browser again and by measuring on the emulator, not by the reviewer again.

How each "accepted when" line was seen:

1. Browser: the page really reloaded with the winning pile in the air, and the finished picture with its buttons was there (screenshot). Also 5 moments by 4 ways of closing: 20 of 20.
2. Emulator, Android 15: `am force-stop` in the air, settling, hush, release and keep, each seen in a recording or a still. `wm density` in release and in keep: the event log shows no new activity. An activity destroyed and created again by the system in keep also came back on the picture.
3. Next pressed for real on both: board 2. The saved text was the same before closing and after opening.
4. Without the new state 1,106 checks fail; with the old flag believed 878. In Kotlin the old opening fails five tests.
5. Path, daily, endless and (web) bonus boards, unfinished, came back at the same move on both.

First frame: in the recording the lake opens straight onto the finished picture. On this slow emulator the buttons stood over the lake's plain cover first, and after closing in the air or while settling the recording ended before the cover cleared. How long the cover stays on a phone is not known.
Not looked at: a real phone, sound by ear, vibration, TalkBack, other browsers, other Android versions, small and tall screens after reopening, a reopened picture in the moon light.
Result: VERIFIED

## 002, 25 December 2026

Reviewer: fresh. A helper that had not seen the author's reasons, reading only, with a copy of the web game to try things in.
Looked at: the whole change and the tasks that build on it (003, 005). It ran `run.js`, `make_motion.js` and `make_outlook.js` in its copy, counted 112 of the 119 boards with rules of its own, asked 8,014 random positions, and put in six faults. Kotlin by reading only. No Gradle, emulator or browser.
Findings, none a "must". No wrong "no" and no difference between the languages:

| Grade | What | What became of it |
|---|---|---|
| Should | On the web the work can be stopped but not gone on with, and 005 and 003 want it spread over frames | Not asked for here. Written into the steps of 005 and 003 |
| Should | The developer switch `early` got the larger limit and could hold the page for 0.3 to 0.5 s | Fixed: a limit of 3,000 there, as before |
| Could | In the app a question must be given a copy of the position | Written in `Outlook.kt` and in 005 |
| Could | `chart` does not give the cells that moves skip across, and several charts may not fit in 003's 2 s | Written into 003 |
| Could | All 8 recorded unknown answers are one move into `e53` | Left. The limit itself is tried on the other 292 positions: one position fewer than needed must give "not known" |
| Could | The tracker was out of date | It was still being written |

One of its faults was not caught: comparing only the number of moves. It cannot matter, because taking a piece away only ever adds moves.
The fixes made after the review were checked by both test commands and, for `early`, by a script, not by the reviewer again.

How each "accepted when" line was seen:

1. `OutlookTest` gives the answers and counts of `outlook.json` for all 300 positions and all 119 charts. The web test does the same but for the 23 largest charts, which `make_outlook.js` itself made on the web.
2. Path boards: all 16 right. Spires of `p7`: 0. One resting place: 89, not the planned 90. The plan's own count was one off (R11); three ways of counting agree.
3. 7 unknown in 11,106 positions, 0.06%. The plan expected about 0.6%. It is lower because each position is now counted once.
4. `make_motion.js` gives the same two files. In the browser old and new looked alike on three boards, three of six stills to the last pixel; the others were a frame apart, because the page's clock ran on.

Checks in section 12: timing in the `speed` build on an emulator of its own (Android 15), by a temporary log that is out of the code again (`git diff` on `androidApp` is empty). Numbers in the tracker and R11. The final app, a debug build, was played through board 1 by drag. The one line changed after that in `kmp` is a comment.
Not looked at: a real phone, the final code as a `speed` build without the log, iPhone, browsers other than Chromium.
Result: VERIFIED

## 004, 25 December 2026

Reviewer: fresh. A helper that had not seen the author's reasons, with a copy of the web game to try things in.
Looked at: the whole change, the code round it and all tests. It ran `run.js`, `undo.js` and `make_motion.js` in its copy and put in 27 faults. Kotlin by reading only. No Gradle, emulator or browser.
Findings, none a "must":

| Grade | What | What became of it |
|---|---|---|
| Should | Undo pressed just before everything held still was lost, because the board went on to its release | Fixed in both: a finished board waits while undo is pressed. Tests in both. In `DECISIONS.md`, because the task said otherwise |
| Should | No test ever reached the limit of three piles in the air | Fixed: a test in both languages with piles put in the air by hand |
| Should | In no recorded run was another pile in the air when a rewind step came | Fixed: a third new run, on board 15 |
| Could | On the web a `resize` that changed no size ended a hold | Fixed |
| Could | One test could not fail | Replaced |
| Could | Not tested: a picked pile, the end after the last move, how soft the notes get in Kotlin | Tests added |
| Could | Constants open to all in `Stage`, an unused argument | Tidied |
| Could | A mouse and a finger at once can end each other's hold | Left. In the tracker, for 018 |
| Suspected | In the app, "hidden" relies on Android taking the touch away | Seen on the emulator: Home and the screen going off both end the hold, and nothing runs on afterwards |

It agreed with keeping `clickable`. Of its 27 faults the tests caught 16, and 3 only change the recording. Of the 8 missed, 6 are caught by the tests added since. The other 2 are in `shell.js`, which no test loads; those paths were seen in the browser.
The fixes made after the review were checked by both test commands, by putting faults in again, and in the browser and on the emulator, not by the reviewer again.

How each "accepted when" line was seen:

1. App: all eight old runs in `motion.json` are the same to the last digit and `MotionTest` replays them; a real tap took back one move. Browser: nothing on press, one move on release.
2. Browser, with the page's clock stepped by hand at 60 frames a second: moves went back at 0.35, 0.58, 0.8, 1.02, 1.23, 1.47, 1.68 and 1.9 s, and after letting go not one more. Emulator, optimised build, real touches: 1.75 s took back seven, and 2.0 s all eight in both runs that kept their frame rate, one of them with no time lost. That letting go stops it within one frame is from the tests and the browser; on the emulator only that no later move went.
3. The random test holds, taps, drags and hides in both languages, and compares stones with the rules after every step.
4. Emulator: TalkBack on, real touches through the emulator's own touch screen. One touch put its focus on undo and took back nothing; a double tap took back one, three times out of three. Enter, Space, the pad's centre and the number pad's Enter each took back one with undo in focus. Also: double tap and hold rewinds.
5. `MotionTest` compares 2,644 frames and 345 pictures in 11 runs.

Checks in section 12:

- **Brightness** over a full rewind, every second frame, before the review's fixes (which do not touch the light): the largest step was 0.18% at dawn and 0.14% by the moon, and at most 0.05% of the screen flickered. `EVIDENCE.md` allows 25%.
- **Undo in flight, the winning move, restart:** on both. The winning move was taken back by tap and by hold while its pile was in the air, and play went on. In the browser also on the very last frame before the board rests.
- **Slow frames:** a frame counts as 0.05 s at most, as always, so a rewind on a struggling device takes longer. On this busy computer some 2.0 s holds took back six or seven moves of eight.

Worth knowing: `adb shell input` goes round TalkBack, so it says nothing about its gestures. Send `event mouse x y 0 1` to the emulator's console, in the pixels of the real display.
Not looked at: a real phone, how the hold feels in the hand, sound by ear, vibration, browsers other than Chromium, Android versions other than 15, opening the boards sheet with a second finger in the app (tested in code and seen in the browser).
Result: VERIFIED

## 005, 25 December 2026

Reviewer: fresh. A helper that had not seen the author's reasons, with a copy of the project to try things in.
Looked at: the whole change, the code round it and all tests. It ran every web test, `light.js all`, `make_motion.js` and `make_outlook.js` in its copy, counted late answers in its own way, and put in 28 faults. Kotlin by reading only. No Gradle, emulator or browser.
Findings, none a "must":

| Grade | What | What became of it |
|---|---|---|
| Should | On the web the ring was missing if time was moved on without a picture, as `__lab.step` and then `__lab.paint` do | Fixed in `view.js`. Has a test |
| Should | No test noticed if the ring was never drawn | Fixed: a canvas that writes down its circles. The Compose drawing is seen on the emulator only |
| Should | The time limit per frame had no test, and the clock was looked at only every 256 positions, so 3 ms became 4.3 in the middle case | Fixed: every 64, in both languages, with 256 a frame as the least. Has a test |
| Should | Counts, stills and timings were not in the copy | They are in R13 and below |
| Could | In the app every answer made the buttons be worked out again | Fixed: only one that brings the ring |
| Could | Two tests could not fail, three faults had none | Fixed: another board's answer, the first picture, an old ring on a new board, asking twice |
| Could | A comment in `make_motion.js` had lost its line, one in `light.js` gave a wrong time | Fixed |
| Could | In the app a restart does not stop the search for an answer nobody wants. The answer is thrown away | Left: at most 20,000 positions, off the main thread |
| Could | A question can be asked while Compose is still putting the screen together, when a board is opened again | Left: it only starts work on another thread. Opening again was seen many times |
| Could | With the developer switch `sign` off, nothing takes the ring's place when no move is left | Left. Only for comparing |
| Could | `EVIDENCE.md` still says the sign comes late | Left: it is the report of 22 December |

It found no way for the light or the ring to say "lost" on a board that can be finished, and none for an answer to change a move.
Of its 28 faults the tests caught 18. Of the 10 missed, 3 make no difference by reading, and the other 7 are caught by the tests added since, each put in again. Eight more faults were put into the Kotlin code and all were caught.
The fixes made after the review were checked by both test commands and on the emulator, not by the reviewer again.

How each "accepted when" line was seen:

1. The recorded run `p90` and `light.js`: always the tallest, lost at move 5 of 8. The light stays at 4 of 8 instead of rising to 7 of 8. Seen in the browser and on the emulator.
2. `node tests/light.js all`: 714 random games on all 119 boards, 26,273 lost positions, against a full search of its own: never "lost" when it could be finished. 5 were not noticed, because the search gave up. `LightTest` does the same with fewer games.
3. Tests in both languages with answers at once, late, never, unknown, in any order, and about moves that are gone. The stones are compared with the rules each time.
4. Stills in both lights at 390 x 844 and 320 x 568 (browser) and 411 x 914 and 320 x 568 (emulator), the browser's in grey too. Lowest contrast read from the emulator's pixels: 3.49 to 1.
5. The app has no switch, so the `speed` build was compared with the same build never asking, on the hardest stored question, 72 times each. Frames of the lake later than 25 ms: 0.66% with asking, 1.0% without; 0.53% and 0.47% without the first round of each. `gfxinfo`, which sees only the buttons, is also the same in both. Details in R13. Emulator only.

Checks in section 12:

- **Stills** of open, held, ring and stuck: both lights, both sizes, in the browser and on the emulator.
- **Brightness** over a lost board, the ring, "no move left" and a hold back to open, every second frame, before the review's fixes (which do not touch the light): largest step 0.28% at dawn and 0.43% by the moon, flicker at most 0.32% of the screen.
- **A lost board opened again:** a real reload in the browser, `am force-stop` on the emulator. Same light, ring back.
- **Undo held from lost to open:** browser with the page's clock stepped by hand, emulator by touch. The ring went, and nothing else changed.
- **Screen reader:** read from the emulator's accessibility tree, not heard. Undo says nothing at 5 moves, "This cannot be finished from here" at 6 and on the way back at 5, nothing at 4, "No move is left" at 7. With less motion the same.
- **The switch** `honest`, turned off and on in the notes sheet in the middle of a lost board: the light rose and the ring went, and both came back.

Not looked at: a real phone, whether a player notices the light holding, TalkBack's voice, browsers other than Chromium, Android versions other than 15, late answers counted in the app itself, the flat version without WebGL2 by eye.
Result: VERIFIED

## 006, 25 December 2026

Reviewer: fresh. A helper that had not seen the author's reasons, with a copy of the project to try things in.
Looked at: the whole change and the code round it. It ran `run.js` and `make_motion.js` in its copy, wrote its own copy of the rules to check the sums, played 110,000 frames of random touches, and put in 23 faults. Kotlin by reading only. No Gradle, emulator, browser or stills.
Findings, none a "must":

| Grade | What | What became of it |
|---|---|---|
| Should | On the plain board the sums did not fade after "Next", so they would have stood over the evening picture | Fixed in `BoardPicture.kt`. Seen on the emulator: they come in with their rings |
| Should | The held pile's own count could jump 0.47 of a cell to and fro while the pile was pulled down (320 x 568, 10 of 104 pulls) | Fixed in both languages, see D-008 in the change log. Has tests |
| Could | Eight of its faults were not caught by `ahead.js`. Six of those change `picture.json`, one was caught by nothing, one makes no difference | Seven have tests now |
| Could | The plain board measures the text of a number the first time it is shown, now up to four in one frame | Left, in the tracker |
| Could | A pile picked while a board rises shows sums at piles still under water, as the rings always did | Left, in the tracker |
| Could | No test covers `BoardPicture.kt` | Left, in the tracker |

The first fix for the jumping count was wrong: it moved the count onto its neighbour's on `e52`, by up to 12 px. Counting the overlaps again on all stored boards showed it, and the rule was changed. After that ten faults were put into `view.js`, the seven above and three against the new rule, and all were caught. Two were put into `Numbers.kt`, the last column and the pull down, and both were caught.
The fixes made after the review were checked by both test commands, the count in R14, the browser and the emulator, not by the reviewer again.

How each "accepted when" line was seen:

1. `ahead.js`: all 16 path boards, at every position of the stored answer and of four random games, every pile picked and aimed four ways, at both sizes. The sum is compared with the height after the move. `AheadTest` does the same with fewer games. The reviewer's own rules agree: 245,565 pictures, 0 wrong. Not every position a board can reach.
2. Counted, not only looked at: 0 overlaps in 716,072 pictures at each of 320 x 568, 390 x 844 and 411 x 914, on all 119 stored boards. Stills of the five fullest path boards (`p10`, `p12` to `p15`) at the first two sizes, in both lights.
3. Tests in both languages at all four diagonals, from both sides. Also with real pointer events in the browser and a real touch on the emulator, let go at 49.8 degrees: the first direction, no extra tick.
4. `make_motion.js`: `motion.json` is the same to the byte.

Checks in section 12:

- **`picture.json`:** 54 of 390 pictures changed, only in numbers over landings.
- **Stills** held and picked, both lights: browser at 320 x 568 and 390 x 844, the latter in grey too, and emulator at 411 x 914 and 320 x 568. After the review's fixes only two boards were looked at again, `p13` and `d20270113`.
- **Contrast** of the sums at 0.68, read from the browser's pixels: at least 4.68 to 1.
- **In play, with real pointer events and touches sent by a script:** `p12`, `p13` and `p15` played through in the browser with every sum compared, `p13` on the emulator by touch. Undo while picked and leaving the app while held both bring the counts back and make no move.
- **The plain board** was forced with a temporary build, held, picked and after "Next". `TarnApp.kt` was put back.

Not looked at: a real phone, how the aim feels in the hand, whether the sums are used, late frames for this change, sound by ear, vibration, TalkBack, browsers other than Chromium, Android versions other than 15.
Result: VERIFIED

## 003, 25 December 2026

Reviewer: fresh. A helper that had not seen the author's reasons, with a copy of the project to try things in.
Looked at: the whole change and the code round it. It made 1,041 boards in both languages and compared them, answers and all; compared 700 random charts, with limits from 0 to 20,000, and 40,000 damaged saves; remade all stored data in its copy (the same to the byte); and put in 25 faults. Kotlin was run from the classes already compiled. No Gradle, emulator, browser or stills.
Findings, none a "must":

| Grade | What | What became of it |
|---|---|---|
| Should | `make_data.js` kept the old lost games in `golden.json` when a rule changed, though it says to run it then | Fixed: they are made again when one no longer ends as it is written. Tried with the quartz rule taken out |
| Should | `makeBoard` could return another board after `goOn` had said no, 19 times in 2,142. Nothing in the app says no today, so no player could meet it | Fixed in `Generator.kt`: once stopped, always null. `GoldenTest` stops `e16` at every moment |
| Should | `tests/boards.js` took its limits from the maker it judges, and did not see it if moss or spires were never given | Fixed: its own limits, and a least number of boards with each piece |
| Should or could | The class `Maker` in `TarnApp.kt` (waiting, forgetting, a late board) has no test. Read through, no fault found | Left, in the tracker. Seen by hand on the emulator, below |
| Could | The 4 ms a frame on the web was not guarded by a test | Fixed in `phases.js`, with a clock that goes on each time it is read |
| Could | The way out when nothing can be counted was never used by any board or test | Tested on the web on four boards. In Kotlin only read |
| Could | In the app the sound switch starts afresh with the new store | Left. Nothing is released; in `DECISIONS.md` |
| Could | Bonus board 2,147,483,647 differs between the languages | Left. Nobody gets there |

Of its 25 faults the tests caught 16. Two of the other nine change no stored board. The remaining seven come down to what the table says; the fixes were tried against three of them (4,000 ms a frame, a chart never put down, a saved `ends` not judged) and all three were caught. "No spires", "no moss" and "0 instead of 0.1" were not put in again.
The fixes made after the review were checked by both test commands and the three faults, not by the reviewer again, and not on the emulator: they change no board and nothing the app does.

How each "accepted when" line was seen:

1. `tests/boards.js`: all 103. 18 of the 86 boards without moss have one place, where 28 are allowed.
2. `run.js` and `GoldenTest` against the same file, and the reviewer's 1,041 boards.
3. Every stored board's answer is played. Its end line is asked for each number of places found and compared with a full search. In Kotlin the count is compared on all 103, the sentence on examples.
4. `GoldenTest`, 1 to 200, with sizes and every fifth.
5. Emulator, `speed` build: the slowest of 103 boards took 931 ms cold, off the main thread (R15). Opening the app on a saved made board makes nothing: `SavedBoardTest` and `phases.js`, where making fails the test. On the emulator, another board put into the save was the one that opened.
6. "Again" and opening: the same tests. Next: on the emulator it opened a board already made. Other tiles: with a build in which every board took 3 s longer, the tile stayed dimmed, the sheet went on scrolling, and a second tile did nothing. A tile tapped just before the sheet was closed did not open afterwards; that was tried once, and nobody saw the tap arrive.

Checks in section 12:

- **Played by touch, sent by a script:** `e1`, `e4`, `e11`, `e31` and the daily of 25 December 2026 in the browser at 390 x 844; `e31`, `e32` and `e33` to the end on the emulator, going on with Next. End lines were right each time.
- **Were the spires in the way?** On the stored answers of these boards, no. In the daily a pile of two could not go up past a spire after the first move. In random games a spire closes a move in 48% of games. See R15: whether a player feels it is a question for 009.
- **Undo, restart, a kill and a new start** on made boards: the same move came back, in the browser and on the emulator. A damaged and a missing board were made again with the moves kept.
- **Numbers on each other,** as in R14: none in 207,424 pictures at each of three sizes.

Not seen: "Next" while its board is still being made. The next board was always ready first, even in the slow build; that part is only read. Not looked at: a real phone, how long a board takes there, sound by ear, TalkBack, late frames for this change, browsers other than Chromium, Android versions other than 15, iPhone.
Result: VERIFIED

## 007, 25 December 2026

Reviewer: fresh. A helper that had not seen the author's reasons, with a copy of the project to try things in.
Looked at: the whole change. It worked out 154 boards again (138 candidates and the path) with a program of its own in Python, on `tests/reference_port.py`: nothing differed in stones, moves, first moves, narrowest point, pieces, resting places, long moves, positions or exact chance. It tried odd ideas, and put in 31 faults.
Findings:

| Grade | What | What became of it |
|---|---|---|
| Must | "Always the tallest pile: fails" was untrue on 28 of 154 boards. It came from the maker's `easy`, which tries six games | Fixed: an exact chance with every tie followed. The reviewer's two values, 50% and 25%, come out |
| Should | 40 of 400 games won gave a hair less than 0.1, so `wins: [0.1, ...]` left such boards out | Fixed |
| Should | A ring that decides nothing was never judged | Fixed: refused unless asked for. In `DECISIONS.md` |
| Should | The 10% rule was barely held: `tests/boards.js` asked the code it was testing | Fixed: it compares the shares itself again, and the old boards 8 and 14 are fixed cases |
| Should | "When it loses" was tested only for "never" | Fixed: compared with the exact average |
| Should | The words and the picture on the sheet had no test | Fixed: one whole card and one whole picture |
| Should | Seeds that give no board cost no work, so an idea that hardly fits could run for minutes | Fixed: they count, and too many stones for the places are refused |
| Could | Work that ran out while spires were placed was called "no place" | Fixed |
| Could | Names such as `constructor`, and `aim` as text, were taken | Fixed |

Of its 31 faults the tests caught 12. After the fixes 24 faults were put in: 18 of the 19 that had slipped through, and six on the fixes. All 24 are caught, one of them (row and column changed over) only after another check was added. The nineteenth, ties in the answer broken another way, does no harm.
The fixes were checked by the author with these faults, the tests and the Python program, not by the reviewer again.

How each "accepted when" line was seen:

1. All five in `tools/ideas/`, side by side: 12 candidates each, in 2.7 to 13.7 s.
2. Each run twice: the same file. The reviewer also with another time zone and language.
3. `tests/workshop.js`, and `node tools/workshop.js`: `p7` is refused as the same as `p6`, and for a spire that changes 0% of positions.
4. Nine candidates by a Python program written for this, sharing nothing with the tool, and the reviewer's 154.

Section 8, the old boards in order: see R16. They rise, with 12 as the breather, by the exact chance and not by the three numbers alone.

Checks in section 12:

- `node tests/run.js`: 9,148 pass.
- **The sheet in the browser** (Chromium): opened from disk, light and dark, wide and 390 wide, with all pieces and with the answer unfolded. This was before the fixes, which change only the words "Always the tallest pile" and which boards are chosen.
- **One candidate played** through `__lab` with thumb paths: `two-spires`, seed 359. The spire refused the first move it should, the stored answer ended on the finished picture, "The only place it could rest".

Not looked at: whether the boards are lovely, which only playing can say; three spires on one board (none was found in 593 seeds); browsers other than Chromium; another version of Node.
Result: VERIFIED

## 008, 25 December 2026

Reviewer: fresh. A helper that had not seen the author's reasons, with a copy of the project to try things in.
Looked at: the whole change. It worked out the ten boards again with a program of its own, in exact fractions: every stored answer solves its board, every `ends` is right, and its chances are those of `tests/boards.js`. It put in 27 faults on the web and 21 in Kotlin.
Findings:

| Grade | What | What became of it |
|---|---|---|
| Should | No web test saw the ghost thumb being drawn. With the old number test left in `hint()` no board would show it, and all tests passed | Fixed: `tests/path.js` draws all 21 boards and looks where the thumb goes |
| Should | No test loads `shell.js`, so the new part of the sheet was not guarded | Fixed for the path: the list is `shores` in `kit.js`, and tested. The rest of `shell.js`, and all of `Sheet.kt`, still have no test |
| Should | On the web two tiles were called "1" for a screen reader | Fixed: "Board 1", "More boards, 1", and the words of the app for today and endless |
| Should | The sentence of `p110` was untrue: the tall pile is the one that must wait, not the one that must not grow | Fixed |
| Should | Nothing held "a key belongs to its board for ever" | Fixed: `data/keys.json`, see `DECISIONS.md` |
| Could | Two tests would fail when `p903` leaves or shore 2 comes, though nothing is wrong | Fixed |
| Could | The design notes named "about board 8", the old one | Fixed |
| Could | The hint on board 2 shows a pile of two setting off, not that it goes two places: the thumb travels 48 where a place is 84 | Left. The landing ring and the sum show where it goes. 009 will tell |
| Could | On board 2 there is one legal move at a time | Left, as the task asks: "one way to go" |
| Could | Whether a sentence is true cannot be tested, and Kotlin's copies of them are not compared | Left. They are for people who choose boards |

Of the 27 web faults the tests caught 19. Of the eight that slipped, five were about the thumb and the sheet. All five were put in again after the fixes and are caught, and so are two boards that exchange keys. The other three: two sentences changed over; the seeds of the lost games (harmless); a ring left out of `PathBoards.kt`, which by reading `GoldenTest` holds, though nobody ran it. All 21 Kotlin faults were caught.
The fixes were checked by the author, not by the reviewer again.

How each "accepted when" line was seen:

1. `tests/boards.js`. Old board 8 is refused for its spire, and its copy without the spire as a mirror of old board 7. The reviewer also really put it back.
2. `tests/path.js` and `PlayTest`: a board put in the middle and first, two changed over, one taken out.
3. `PlayTest`, all 21 boards on four sizes of screen.
4. `tests/boards.js` for the shape. Read by the author and the reviewer for the truth.
5. `run.js` holds `levels.js` to `levels.json`, `GoldenTest` holds Kotlin's list to it, with keys and shores.
6. `tests/boards.js`, with a case that fails. The tallest pile before a last move is five.

Checks in section 12:

- `node tests/run.js` 9,513 pass; `node tests/light.js all` 467; `:shared:jvmTest` 80; `python tests/reference_port.py` 1,089.
- **The ten in the browser** (Chromium, 375 x 812): each to the end by drag and by tap, in both lights, with touches sent by a script that wobble as a thumb does. 40 of 40 ended on the picture. Before that each was opened, looked at and tried by hand through the mouse, on 3, 4 and 5 with refused or losing moves too. The honest lines are in `TRACKER.md`.
- **All ten on the emulator** (Android 15), drag and tap in turn, going on with Next, which led to `p901`.
- **Regression, both:** the sheet, Next, a daily to the first unfinished board, a board left in the middle and opened again, an old save (`p5`) opening board 1. On the web also film mode.
- **Section 8.** Boards 1 to 5 against the test script: a first solve is two moves, the goal is shown on board 1, and boards 4 to 6 can be lost, so there is something to undo. No pile hides another on 9 and 10.

The sheet's list and its spoken names were changed after the emulator was closed. They were seen in the browser; in the app they did not change.
Not looked at: a real phone, people, sound by ear, vibration, TalkBack, browsers other than Chromium, Android versions other than 15.
Result: VERIFIED

## The play log of the web game (from 009, since closed), 25 December 2026

The owner closed 009: no test with other people. Its pages are gone, and what the review said about them is left out here. The changes to the play log stay.

Reviewer: fresh. A helper that had not seen the author's reasons, with a copy of the web game to try things in.
Looked at: the whole change, the log in a desktop Chrome, and 27 faults put into the log. No phone, emulator or Gradle.
Findings:

| Grade | What | What became of it |
|---|---|---|
| Must | After the back gesture a line could still be lost: a board opened and not touched | Fixed: a page that comes back is loaded anew. The same case on the emulator keeps the line |
| Should | `tests/log.js` caught 17 of 27 faults | Nine checks added, for the four named and for drag, tap, a damaged log and the limit of 400. The faults were not put in again |
| Could | A damaged log stopped the game from loading, and could grow past 400 lines | Fixed, with checks |
| Could | With full storage the open sitting is lost; several tabs can double a line | Left. It touches only the log, never a board |

The fixes were checked by the author with the tests and on the emulator, not by the reviewer again.

How it was seen, on an emulator (Android 15, Chrome 147) that opened the game by this computer's address on the Wi-Fi:

- **The way there:** the game opened by its address and played by touch.
- **The log:** board 1 solved, board 2 solved, then board 4 with one undo by tap and three by holding: 4 undos, 1 hold, `asked` "next" twice.
- **Copy:** the whole text pasted into another field and read there.
- **Leaving:** the back gesture, a closed tab, and Chrome ended in the background: nothing lost. Chrome stopped by force: the last seconds were gone, the game's own save too.

Not looked at: a real phone, a real Wi-Fi and firewall (the emulator sits on the same computer), browsers other than Chromium.
Result, for the play log: VERIFIED.

## 010, 25 December 2026

**By:** a fresh reviewer with a solver of its own, written from the rules text. Read only.

**Verdict:** no Must. All twenty boards are legal, finish, have the right number of resting places and the chance the tests claim. Every piece matters. No board is another one turned or mirrored. The new checks caught ten faults put in on purpose.

| Finding | Grade | Settled |
|---|---|---|
| Four sentences saying what a board is for were not true of it (`p304`, `p306`, `p308`, `p309`), two were loose (`p302`, `p305`) | Should | Mended. The sentence of `p310` was made plainer too. No test can see this: the next reviewer should read them against the boards again |
| `p910` to `p912` had no recorded dead end any more: thirty games were too few for 33 boards that can be lost | Should | Mended. `make_data.js` now records one for every board that can be lost, however many there are. `GoldenTest.kt` holds the list to that |
| The mixed-answers test in `tests/light.js` played moss on a board that cannot be lost | Could | Mended: it asks for the first moss board with six moves |
| No web test looked at the names of the second and third shore | Could | Mended in `tests/path.js` |
| `p301` and `p302`, the first two spire boards, ended the same way | Could | `p302` is another board, found by the same search: 25%, two resting places. It was never given to anybody under that key |
| "A tall pile standing" on boards 8 to 10 is a pile of two | Could | Left. The task asks for a pile that begins taller, and with one or two spires hardly anything else was found (R17) |
| An illegal stored answer stops `tests/boards.js` without naming the board | Could | Left. It is caught all the same |
| `PathBoard.OLD` stands only in comments | Could | Left for 011, which takes out the last old boards |
| Living first moves and the average losing move do not rise from board to board | Seen | Left. The chance of a random player does, and that is what is agreed |

**Not looked at by the reviewer:** a real browser, an emulator, how it looks and sounds, whether the boards are lovely.

## 011, 25 December 2026

**By:** a fresh reviewer with a solver of its own, written from the rules text. Read only.

**Verdict:** no Must. All twenty boards are legal, finish in the ring where there is one, and have the chance the tests claim. Every piece matters. Every ring board could also be finished outside the ring. Only the quartz can begin on `p401`. No answer has a pile behind a tall one. No board is another one turned or mirrored, among all 61 keys there have been. Fourteen faults put in on purpose were all caught.

| Finding | Grade | Settled |
|---|---|---|
| The sentence of `p408` was not true of it: nothing goes round | Should | Mended |
| A comment in `kit.js` still spoke of shore 9 | Should | Mended |
| The sentences of `p402`, `p503` and `p510` were loose | Could | Mended |
| `tests/boards.js` stopped with an error at an answer that is not legal, and did not name the board (found in 010 too) | Could | Mended: it says "cannot be played" and goes on. That showed that a made-up board in the same file never had a legal answer. It has one now |
| At 320 x 568 a pile of ten stands in front of the title | Could | In "Noticed", for 018 |

**Not looked at by the reviewer:** Kotlin while it runs, an emulator, playing by drag and tap, the choice among the five last boards. Found afterwards, by running them: two Kotlin tests relied on the old last board. Both are mended.

## 012, 25 December 2026

**By:** a fresh reviewer, read only. It broke the code on purpose in a copy, compared every recorded number with the version before, and drew all 40 boards of shores 2 to 5 in a browser of its own.

**Verdict:** no Must. The first shore is the same as before, value for value: hills, light and all 12 recorded runs. The five finished pictures side by side can be told apart in both lights, and it reads as one lake. Quartz and the first shore are the closest pair. Old and damaged pictures open.

| Finding | Grade | Settled |
|---|---|---|
| A board opened from the sheet in the middle of another: the stones came up while the hills were still changing | Should | Mended in both versions: a stone waits for the hills on every way. Tests for it on the web and in Kotlin |
| No web test noticed when the live lake lost its lean | Should | Mended: `tests/shores.js` compares the light the lake is given with its shore's, at rest and on the way, and looks at the flat version too |
| The end line on Quartz was a hair weaker over the brightest water: 4.33 to 4.26, 2.87 to 2.84 | Could | Mended: the sun of Quartz is whiter, but no brighter. Measured again: no spot worse. On The ring one single dot is half a percent brighter by the moon. Left |
| The leans stand in `Light.kt` by hand, and the test could not see an error of one step | Could | Mended: `picture.json` has them, and Kotlin compares exactly |
| New tests asked for boards by key and by place | Could | Mended: `kinds.js` and `Kinds.kt` know the first board of a shore |
| Comments that were not true: Moss "milky", what `walk` holds | Could | Mended |
| The flat version paints its background anew in each frame of a change that begins in play, 36 times | Could | Left. Coming back from a finished picture it has always done so |

**Not looked at by the reviewer:** an emulator or a phone, Kotlin while it runs, late frames, the flat and the plain version on a screen, how the change looks in motion.

## 018, 26 December 2026

**By:** a fresh reviewer, read only. It broke the code on purpose in a copy, drove the web game in a browser of its own with real touches, and looked at the author's pictures of the app.

**Verdict:** no Must. Every wide still looks like one picture: no band, seam, repeated hill or broken horizon. Board, waves, hills and shade agree on the web and in Kotlin. `motion.json` and `picture.json` come out the same to the byte.

| Finding | Grade | Settled |
|---|---|---|
| A finger that rests beside the board blocked the board, on the web and in the app. That is how many people hold a tablet | Should | Mended in both. Tried with two real fingers in Chromium and on a tablet emulator: the move counts while the other finger rests |
| Another window size while a sheet is open: on the web the lake beside it went black, in the app it would have been stretched | Should | Mended in both: drawn once more. Seen in Chromium and on the emulator, three sizes |
| The shade behind the end line could be seen as a dark oval at first light | Should | Mended as far as it goes: it now fades over 68 px instead of 29, and on a phone reaches past both edges. The darkness is the same, so are the numbers. In wide and low windows it can still be seen on bright water. The owner's eye decides |
| No test noticed when the shade, or the hills beside the board in the app, were taken out | Should | Mended: `tests/wide.js` works out the contrast over water as bright as the letters, on five shores in both lights, and `MotionTest` counts the hills at nine widths. Three faults put in on purpose were caught |
| `shell.js` has no test | Should | Left, as for the sheets: it needs a browser. `CLAUDE.md` says so now, and 013 works on it |
| Wider than high but under 640 wide, the end line covers the foot of the cairn | Could | Left: no room beside it. In `DECISIONS.md` |
| The number for how finely the lake is drawn could be saved under the wrong name, if the window grew at that very moment | Could | Mended: name and number are one object |
| Beyond 2,600 wide the hills go on level | Could | Left. In "Noticed" |
| One new piece of work on a thread of lowest priority after the first picture, on phones too: the hills beside the board | Could | Left. It runs once, 9 to 21 ms for each box on an emulator. Not timed on a phone: 019 |
| `Layout.endMiddle` is used by a test only | Could | Left. The app comes to the same place by aligning |

**Not looked at by the reviewer:** an emulator or a phone of its own, real folding, speed on a tablet, other browsers, the flat version on a screen, sound, TalkBack, a mouse or keyboard in the app.

## 013, 26 December 2026

**By:** a fresh reviewer, read only. It put 24 faults into a copy, drove the web game with 200 finished boards in a browser of its own, and read the Kotlin code.

**Verdict:** no Must. Days, weekdays, leap days and the change of year are right in eight time zones, all 360 days of the year so far can be made and finished, and no late or wrong board can be opened by `Maker`.

| Finding | Grade | Settled |
|---|---|---|
| The web: folding a shore silently ended the wait for a board | Should | Mended: the same page written anew goes on waiting |
| The web: all pictures went blank for a frame or two at each fold, change of light, and way back | Should | Mended: drawn pictures are kept until the sheet closes and are put into the new page. Seen in Chromium: none blank |
| Nothing noticed when the way to "all" boards came one board too late, which would have hidden one | Should | Mended: the way is there whenever something does not stand on the sheet, in both languages, and tests look at 0, 1, 9, 10 and 11 boards |
| A finished board saved without its places stopped the web's sheet from opening | Could | Mended |
| A damaged number of bonus boards could use up all memory | Could | Mended: nothing above 9,999 is listed, in both |
| The app: a sheet left open past midnight kept the old day | Could | Mended: it looks at the date every ten seconds and at each page turned |
| The web: in Portuguese the month's name took two lines at times, and the arrows moved | Could | Mended: always one line, smaller if need be. Seen at 320, 360 and 390 |
| The web: the keyboard lost its place on most steps | Could | Mended: it goes on from the page's heading, or from the button that led away |
| With the count of endless boards lost, "New" was a finished board | Could | Mended in both |
| Days before the first finished day can be opened, back to the 1st of its month | Could | Left: a month is shown whole. In `DECISIONS.md` |
| Two comments that were not true | Could | Mended |
| The app: boards nobody waits for any more are still made, many at once if one taps and leaves often | Could | Mended: two at a time |

Of the 24 faults the tests caught 18, and one made them run for ever. The five others were put in again, together with two new ones, after the tests were added to: all caught.

**Not looked at by the reviewer:** Kotlin while it runs, an emulator or a phone, TalkBack, late frames, other browsers, the flat version.

## 014, 26 December 2026

**By:** a fresh reviewer, read only. It put faults into a copy, drew boards with and without marks in a browser of its own and compared the dots, and read the Kotlin code. Before it, another reader who was told nothing looked at stills and said what they saw.

**Verdict:** no Must. The change of place, from the middle to the foot of the pile, is right. `rested` is taken at the same moment in both games, and undo, a held undo and a restart leave it alone.

| Finding | Grade | Settled |
|---|---|---|
| The flat web version: by the moon a mark was nearly gone, only its dark edge was left, like a faint ring | Should | Mended: the stone is 1.4 times as strong there. Seen in stills |
| The test that a mark can be seen passed for the wrong reason: it took the best of three waters | Should | Mended: on each water the stone or its edge must show, at every hour and on every shore |
| Films (`#auto`, `#clean`) showed the marks of whoever's save it was | Should | Mended: none there |
| No test ran the flat drawing | Could | Mended: a test holds its discs |
| Three faults were missed: a disc that does not fade (two), and one that is too small | Could | Mended |
| On a damaged save the web game stopped at the last move. Older than this task | Could | Mended: it can be finished, and what was found counts |
| In the last column a number that steps aside lies partly on a mark | Could | Left, with its reason in `DECISIONS.md` |
| From the reader who was told nothing: marks changed sides from board to board | Could | Mended: always on the left |
| From the same reader: with the pile gone a mark looks a little loose | Could | Left. It is still nearest to its own place, and a test holds that |

After the tests were added to, seven faults were put in, the four the reviewer had missed a test for among them: all caught.

**Not looked at by the reviewer:** Kotlin while it runs, an emulator, the whole of `tests/run.js`, the lake in grey, the release.

## 015, 26 December 2026

**By:** a fresh reviewer, read only, who put 11 faults into a copy and read Android's own sources.

**Verdict:** CHANGES_REQUESTED for one sentence, and VERIFIED once that and the "should" are mended, without a new review. No fault in the running code. The mended parts were looked at by the author only.

| Finding | Grade | Settled |
|---|---|---|
| `LOOK_MOTION_SOUND.md` said that no knock has more than three strengths. The tick had four, with the aim | Must | Mended, with the next one |
| The aim was a tick of 0.3, comes about one beat before the first skip (0.35), and would be counted with the skips | Should | Mended: a low tick. Where a phone has only the ready-made effects both are still the same; Q-10 a asks about it in real play |
| No test held the ready-made effects, the lengths of the pulses or the kind of the aim (three faults missed) | Could | Mended: `aSkipFeelsLikeNothingElseInItsMove`. The three faults were put in again, one at a time: all caught |
| While the desk is busy, as when the sounds are read at the start, touches come late and close together | Could | Left, older than this task. In the tracker, "Noticed" |
| `PORTING.md` claimed the phone's switch for every version, seen only on Android 15 | Could | Mended: it says so |

**Not looked at by the reviewer:** any phone or emulator, how anything feels, late frames, the debug page on a screen, the full test suites.

## 017, 26 December 2026

**By:** a fresh reviewer, read only, who put 24 faults into a copy, replayed boards there with an answer that comes late, and read Compose's own sources.

**Verdict:** CHANGES_REQUESTED for one sentence, and VERIFIED once that and the "should" are mended. No fault in the rules, the actions or touch. The mended parts were looked at by the author only: tests, and boards 1 to 3, a lost board opened again and a spire heard once more on the emulator.

| Finding | Grade | Settled |
|---|---|---|
| `GAME_SPEC.md` said the line keeps "This cannot be finished from here" for as long as it is true. It keeps it until the next move | Must | Mended |
| A lost board opened again: the answer comes a moment after the board, and took the place of the board's line before that was said | Should | Mended: it is added to the line |
| The test of that handed the answer over at once, which never happens in the app | Should | Mended: one reading after the other |
| Two taps on a spire or the empty ring went on to the board and could pick up a pile near by | Should | Mended: they read their words again |
| A restart after exactly one move is told like an undo, against two sentences | Could | The sentences are mended. The pile that comes back says itself, which is true |
| Two faults were missed: after an undo the wrong pile is named, and "cannot be finished" never comes | Could | Mended: a test for each. Both faults, and the late answer, were put in again: all caught |
| Three more missed faults change nothing a player could meet (a check that is never needed twice, and the ghost thumb coming early) | Could | Left |
| An action has no pick-up sound, touch or ripple | Could | Left. A tap on a ring has none either; only the pick before it has |

**Not looked at by the reviewer:** an emulator, a phone, TalkBack, the frames, a build of `ui`, the whole test suites.

## 016 part one, 26 December 2026

**By:** a fresh reviewer, read only, who mixed landings of 2 to 13 stones and cut the water loop in 2,000 places in scripts of its own.

**Verdict:** CHANGES_REQUESTED for one row of the listening list, and no fault in the mixer, the layer or the release. The mended parts were looked at by the author only.

| Finding | Grade | Settled |
|---|---|---|
| The list asked whether a tall landing loses its weight, and sent the owner to board 10. Its 8 stones lose 1.5 dB; the 10 dB are for 12 | Must | Mended: the page "Sounds" plays 2, 5 and 12. `EVIDENCE.md` and `LOOK_MOTION_SOUND.md` say from how many stones on |
| The test of the water's seam compared with the sharpest bend of all, and 98 in 100 random cuts passed it | Should | Mended: `make_trials.js` goes one step past the end and must get the first sample again. The reviewer's fault was put in: caught. `EVIDENCE.md` says how little the measurement alone proves |
| "Three places, landing on 2 stones" cannot happen in the game, and "landing on" could mean the pile below | Should | Mended: "One place, making 2 stones" and so on |
| "About 25 minutes" left out the trials | Should | Mended: 35 |
| The water is back sooner than the drone after the hush | Could | The sentences are mended. The water stays: a slow second start would be one more thing to judge |
| "Louder than the tick" named no measure; "leaves the softest sounds alone" was a judgement; the softest sound is the last of a held undo | Could | Mended |
| Leaving the page in "The end of a board" kept the release's drone | Could | Mended |
| Bluetooth headphones might hold the sound for longer than the page waits | Could | One line in the list says what to do if there is no drone |

**Not looked at by the reviewer:** any phone or emulator, how anything sounds, the comparison with the old mixer as it ran, the full test suites.

## Q-05 written anew, 26 December 2026

**By:** a fresh reviewer, read only, who opened the weightiest sources, compared the figures and did the sums again. No code was changed in this session, so there was none to review.

**Verdict:** four "must", ten "should". All settled the same day, by the author only. The recommendation itself changed.

| Finding | Grade | Settled |
|---|---|---|
| "Never during a board" stood beside a hint for an ad, which comes during a board. Task 020 had the same gap | Must | Mended: no ad comes by itself over a board. 020 names the line |
| More rules change than the three the owner was asked about | Must | Mended: the table lists them all, with the options that need them |
| Arrows and Meowdoku both run a banner. Q-05 did not say so and advised against one from taste | Must | Mended. Under the rule that revenue comes first the recommendation is now B+, with the case for B beside it |
| Meowdoku gives boosters and another try for an ad, not a hint | Must | Mended |
| 53% is the puzzle games' share of all ad money, not the ads' share of what puzzle games earn. In rich countries things to buy earn more | Should | Mended |
| Evidence against the recommendation was left out: Zach Gage, Threes with chosen ads only, a small game with 11% from ads between boards, Arrows seen with ads from about board 6 | Should | Mended: all are in Q-05 |
| 0.3% who pay is an educational app, and two payments were half the income of a small portfolio in 2026 | Should | Mended |
| "What it could bring" put players, downloads and different lengths of time into one line | Should | Mended: the cases stand as they are |
| B closes what is open in the app today | Should | Mended |
| A and C also need the network rule changed | Should | Mended |
| The address is shown to traders too, sold or not, and the declaration is due by 1 February 2027 | Should | Mended, in Q-08 too |
| Google's rule on ads after a tap was only in the research log | Should | Mended: named as a risk |
| "People feel stuck around board 8" is a guess in `EVIDENCE.md`, not a finding | Should | Taken out |
| The survey on bad ads was told wrongly | Should | Mended |
| B+ earns 10 to 15% more than B; two meanings of "light"; D is no rival of B; prices are from the US App Store; the 15% needs enrolling; and four more | Could | Mended |

**Not looked at by the reviewer:** the text after these changes, the tracker, the log and the next prompt, the original reports of Appodeal and PeopleFun, the App Store pages, the CodyCross film, the pages on billing versions, `app-ads.txt` and the consent form's setup.

## 020, the design of the free version, 26 December 2026

**By:** a fresh reviewer, read only, who compared the design with the owner's answer and with today's code, reckoned the banner table again for all 153 boards, and read the quoted pages of Google. No code was changed, so there was none to review.

**Verdict:** four "must", eight "should", five "could". All settled the same day, by the author only.

| Finding | Grade | Settled |
|---|---|---|
| 025 can only be finished with the Play Console, which comes with 021, which waits for 026 to 028, which wait for 025 | Must | `DEPENDENCIES.md`: 025 and 026 count as done when only the Play Console or AdMob is missing |
| "This phone cannot pay" was taken for "not bought". It can also mean an expired card, and would have taken a purchase away | Must | Only a complete list of purchases changes anything |
| An ad that was asked for could arrive late, over a board in play | Must | Whoever goes elsewhere no longer waits, and a late ad is never shown by itself |
| The consent form could arrive late, over the next board | Must | Loaded apart from being shown. Not there in time, it waits for the next picture |
| The state of the payment would travel in Android's backup | Should | A file of its own, left out of the backup |
| Arrows were missing in the table of states | Should | Added: a purchase can be found pending or already owned |
| The first finished board of each visit would hardly ever have an ad, and 120 seconds counted from the opening of the app too. The owner was not told | Should | One ad is loaded right after opening. The 120 seconds count only from the last ad, as Q-05 said |
| Q-14 made the banner's risk look smaller than Google does | Should | Google's own sentence stands there now |
| A bonus board that was earned could be lost while it is made | Should | Written down in the moment of the reward |
| A second tap on the hint would cost a second hint for the same move | Should | One hint belongs to one position |
| "Play without ads" could lead to a sheet without an offer | Should | Only shown when the offer is there |
| Two pages still said "no network" | Should | Mended |
| Five smaller ones: two sentences, the strip after a payment, hints before 026, and a trap in `Seeker` | Could | Mended |

**Not looked at by the reviewer:** the text after these changes, the test suites, how anything looks, the test cards, what comes with the payment library, the next prompt and the log.

## 023, offers and the states of the payment, 26 December 2026

**By:** a fresh reviewer, read only, who compared the code with section 13 of the blueprint arrow by arrow, looked for changes to the code that no test would notice, and ran `tests/album.js`. The full suites and the emulator were not theirs.

**Verdict:** no "must", three "should", seven "could". Settled the same day, by the author only.

| Finding | Grade | Settled |
|---|---|---|
| Whoever builds the payment was only told to confirm a purchase found in the list, not one that the window finished. Unconfirmed, Google gives the money back after three days | Should | Mended: `Till` says so for both. Google Play is still not asked again right after a purchase, because a list that lags behind would look like a refund; that is written down |
| Closing the app during an ad lost the 120 seconds, and a second ad could follow | Should | Mended: written when the ad begins. New test |
| No test held the switch to the game as it is shipped, only the constant and a hand-set "off" | Should | Mended: a test builds it as the app does |
| Somebody whose payment comes through in the 2.5 seconds before an ad would still see it | Could | Mended, with a test |
| A list from before a pending purchase, and a reward that comes after the end of the ad: right in the code, held by no test | Could | Two tests |
| Nothing tied the backup files to the name of the preferences | Could | A test reads the three files |
| A pending purchase that is finished when nobody asked had no way in | Could | `Till` says: call `look()` |
| Setting the light to Moonrise gives it for good, so an unguarded tap would give it away | Could | Right today. A trap named in 026 |
| `Stage.next()` and `Session.next()` were used by tests only | Could | Taken out. The tests open `following`, as the app does |
| A doubled "bought" after a refund opens everything until Google Play is asked again | In the first finding | Left: it would need an answer that comes again after the app came back and asked. The next look mends it |

**Not looked at by the reviewer:** the code after these changes, any emulator or browser, a real backup, the merged manifest, Google's libraries themselves.
