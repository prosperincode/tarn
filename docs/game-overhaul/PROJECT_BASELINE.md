# Tarn: baseline before the overhaul

Written 24 December 2026 at commit `b7ca4c0`. Everything later is measured against this page.

How to read it: **Seen** means run and observed. **Measured** means counted by a script. **Read** means taken from the code or the older documents and not checked again.

## The game

A pile of river stones skips exactly as many places as it is tall and must land on another pile. Finish with one cairn.

- **Kind of game:** a calm, turn-based, one-thumb logic puzzle. Portrait. No clock, score, lives or enemies.
- **Core loop:** look at the board, send a pile, see the distances change, undo when it goes wrong, finish, watch the sunrise, keep the picture, go on.
- **Relatives:** the jumping frogs puzzle (MathPickle), peg solitaire, and the stacking rule in Focus and DVONN.

## What exists

| Part | State |
|---|---|
| Web game (`game/js`, plain scripts, no build step) | Complete. It is the reference for rules, timing and sound |
| Android app (`kmp/`, Kotlin Multiplatform with Compose and OpenGL ES 3) | Complete apart from ads, payment and release setup |
| iPhone | A plain board only. Out of scope by the owner's word, 24 December 2026 |
| Path | 16 boards, all open from the start |
| Daily, endless, bonus | Made from a number by a generator. 103 stored in `data/boards.json` for tests |
| Pieces | Mossy pile (never moves), quartz (nothing lands on it), spire (cannot be skipped over), ring (the only place to finish) |
| Finished pictures | Kept, shown in the boards sheet, saved or shared at 1080 x 1350 |
| Lights | First light and Moonrise |

## Versions (read from `kmp/gradle/libs.versions.toml` and the wrapper)

Kotlin 2.5.0, Android Gradle Plugin 9.5.3, Compose Multiplatform 1.13.0, Activity 1.13.1, Gradle 9.8.2, compile and target SDK 37, minimum SDK 26. No dependency injection, navigation, database or network library. The web game has no dependencies. Capacitor files exist but the Kotlin app has overtaken them.

## Architecture

| Layer | Where | Notes |
|---|---|---|
| Rules | `rules.js`; `shared/.../rules` | No screen needed. Held together by `data/golden.json` and `data/boards.json` |
| One player at one board | `kit.js` (`Show`); `Session.kt` | Moves, undo, saving |
| Motion and phases | `view.js`; `Stage.kt`, `Thumb.kt`, `Water.kt`, `Layout.kt` | Held together by `data/motion.json` |
| Picture | `art.js`, `lake.js`; `LakePainter.kt`, `LakePen.kt`, `LakeChip.kt`, `Shaders.kt` | Held together by `data/picture.json` |
| Sound and touch feedback | `core.js`; `Score.kt`, `Mixer.kt`, `Speaker.kt`, `Motor.kt` | One stream, mixed in the app |
| Screen | `shell.js`; `TarnApp.kt`, `Sheet.kt` | Buttons and sheets |

The game lives outside Compose. Compose reads a frame counter and a "buttons may have changed" counter. This is a good design and should stay.

## Checks run for this baseline

| Check | Result |
|---|---|
| `node tests/run.js` | All 1,253 checks pass |
| `./gradlew :shared:jvmTest --rerun` | 37 tests, no failures, 1 min 32 s |
| Debug and `speed` builds | Both build |
| 16 KB memory pages, `zipalign -c -P 16` on the `speed` build | Passes |
| Web game played at 390 x 844 | Seen: boards 1, 12, 13 and 16, the stuck sign, the finished picture, the sheet |
| Android app on an emulator (Android 15, 1080 x 2400) | Seen: board 1 by drag, the finished picture, the sheet |
| Android app on a tablet emulator (Android 16) | Seen: board 1, upright and sideways |

Not run for this baseline: a real phone (another app was in use on it), sound by ear, vibration by hand, TalkBack itself, anything with people.

## What works well, and must be kept

1. The rule. One sentence, and every move changes what the next one can do.
2. The lake, the stones and the light. This is far above the usual level for the genre and is the game's face.
3. The release: one unbroken sunrise, with the player's own landings played back.
4. Responsiveness. The rules are always ahead of the animation, so nothing makes the player wait.
5. Undo that replays from the start, so the picture and the rules cannot part.
6. Test data shared between two languages.
7. Tone: nothing punishes, nothing begs.

## Findings

Severity: **high** harms most players, **medium** harms some or harms trust, **low** is polish.

### F1. A board is usually lost by the second move, and the game says so four to six moves later (high, measured)

Random play, 400 games a board, checked against every position that can be reached:

| Board | Stones | Solved at random | Lost after move | Moves played after it was lost |
|---|---|---|---|---|
| 4 | 6 | 16% | 2.1 | 1.6 |
| 9 | 8 | 2% | 1.9 | 3.5 |
| 13 | 9 | 1% | 1.4 | 4.4 |
| 16 | 12 | 0% | 1.5 | 6.3 |

These are averages over lost games. People will do better than random, but the shape matters: the mistake comes early and the sign comes last. `docs/EVIDENCE.md` already named this as the main worry.

### F2. The sunrise rewards moves on a board that is already lost (high, seen and measured)

The dawn follows the number of joins (`goal()` in `view.js`, `Stage.goal()` in Kotlin). On board 12, always building the tallest pile ends with 1 and 8 stones and no move left, while the sunrise stands at 87.5% of its playing range. The most beautiful signal in the game says "nearly there" about a position that cannot be finished.

### F3. Most spires do nothing (high, measured)

A spire only matters if it blocks a skip. Checked in every position that can be reached:

| Boards with a spire | Total | Never blocks anything |
|---|---|---|
| Path | 4 | 1 |
| Daily, endless and bonus in `data/boards.json` | 38 | 26 |

- **Board 8, which introduces the spire, is one where it never blocks a move.** Players are taught that spires are scenery.
- On board 15 the three spires matter in 2% of positions.
- Board 9 was meant to have four; trimming cut them all away. The same happened to `d20270115`, `e22` and `e29`.
- The cause is in `make()`: spires go on free cells that the stored answer does not cross, and nothing checks that they are in the way of anything.
- Moss does nothing on 1 of 17 made boards (`d20270127`). Quartz always matters.

### F4. Board 8 is board 7 in a mirror (medium, measured)

Same stones, same number of solutions (345) and positions (291). With F3, board 8 adds nothing at all.

### F5. The path is short and teaches unevenly (high, read and measured)

16 boards. Random play solves 100%, 52%, 41%, 16% on boards 1 to 4, then 2% by board 9. Every board, in every mode, starts with single stones only, so the first move is always one place. On boards 3 and 4 the stored answer skips further than one place only once or twice. The rule that makes the game special arrives late and quietly.

### F6. Leaving during the winning move breaks the ending on the web (medium, seen)

Hide the page while the last pile is in the air and open it again: the board returns finished, in `play`, with no sunrise and no way on except undo or the sheet. `commit()` saves `over: true`, then the hide handler in `shell.js` saves again with `over: false`, and `start()` never looks whether the resumed board is solved.

### F7. The Android app drops the finished picture when it is restarted (medium, seen)

Changing the phone's display size on the finished screen recreated the activity and opened board 2 instead. `density` is missing from `configChanges`, and `Session` opens the next board whenever the saved one is finished. A phone that clears the app from memory during the release does the same (read).

### F8. The board cannot be played with a screen reader (high for those it affects, seen)

The accessibility tree on Android holds five things: the title, three bar buttons and undo. The stones are not in it.

### F9. On a wide screen the portrait lock is ignored, and the sides look unfinished (medium, seen)

On a tablet emulator (Android 16, 2560 x 1600) the app opened sideways in spite of `screenOrientation="portrait"`. It works, but the lake is a 520 dp strip between two plain bands whose bright line does not meet the horizon. The manifest has no `android:appCategory`, which is what lets a game keep its orientation. See `RESEARCH_LOG.md`, R1.

### F10. The album forgets (medium, read)

`Album.OLDER` is 11. The twelfth older daily, endless or bonus picture is still saved but can no longer be seen.

### F11. Vibration uses the kind Android advises against (medium, read)

Every buzz is a one-shot of 4 to 24 ms. Android's guidance is to avoid these for touch feedback. Skips have no vibration, although they are the thing being counted. Nobody has felt any of it.

### F12. Nothing has met a person (high, read)

No play test, no listening, no second phone. The five-person test in `docs/EVIDENCE.md` is written and unused.

### F13. The game sends players to look for something that is not there (high, measured)

After a daily, endless or bonus board the end line says "Come back and rest it somewhere else". Every finish of all 103 stored boards was counted: **89 have only one resting place.** 12 have two and 2 have three. (First written as 90 and 11. Corrected in 002, see R11.) With a mossy pile there can never be more than one, because it does not move. The numbers on the 16 path boards are all right.

### F14. Nothing can remake the recorded board data (medium, read)

`data/golden.json`, `boards.json` and `levels.json` have been there since the first commit, but no tool in the project writes them. `tools/make_motion.js` makes only `motion.json` and `picture.json`. Any change to the boards needs such a tool first.

## Performance (read, from `docs/EVIDENCE.md`)

Galaxy Note 10 Lite, 60 Hz, optimised build: 8 late frames in 5,474 on the two hardest boards, never two in a row, app open in 0.22 s. Not measured: 120 Hz, a cheap phone, heat, battery.

## Files that matter most

`game/js/rules.js`, `kit.js`, `view.js`, `game.js`, `levels.js`, `shell.js`; `kmp/shared/.../game/Session.kt`, `Stage.kt`, `Thumb.kt`; `kmp/ui/.../TarnApp.kt`, `Sheet.kt`; `tools/make_levels.js`; `data/*.json`.

## Still to find out

Whether people like it; what it sounds and feels like; how it runs at 120 Hz and on a cheap phone; whether TalkBack reads the sheets well.
