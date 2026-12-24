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
