# Research log

Checked 24 December 2026 unless a line says otherwise. **Page read** means a helper read the official page and reported it. **Search summary** means only a search result was seen: read the page itself before building on it.

## R1. Wide screens in Android 17

- **Source:** [Restrictions on orientation and resizability are ignored](https://developer.android.com/about/versions/17/changes/ff-restrictions-ignored). Page read.
- **Version:** apps that target API 37. Tarn does.
- **Finding:** on screens 600 dp and wider, `screenOrientation`, `resizeableActivity` and the aspect ratio limits are ignored. The temporary way out from Android 16 is gone. Games are exempt, "based on the android:appCategory flag". The page warns that rotation recreates activities more often and can lose state.
- **Seen here:** the tablet emulator (Android 16) opened Tarn sideways.
- **Use:** task 018 marks the app as a game and also makes the wide layout good, because a user can still choose to resize it. Task 001 makes a recreated activity harmless.
- **Uncertain:** the page does not spell out the value. `android:appCategory="game"` is the value in the manifest reference; check it on a tablet, not only in the file.

## R2. Touch feedback

- **Sources:** [Haptics design principles](https://developer.android.com/develop/ui/views/haptics/haptics-principles), [Custom haptic effects](https://developer.android.com/develop/ui/views/haptics/custom-haptic-effects), [VibrationEffect.Composition](https://developer.android.com/reference/android/os/VibrationEffect.Composition). Pages read; the second was partly cut off.
- **Finding:** avoid `createOneShot` for touch feedback. Prefer the system's constants, then predefined effects and composition primitives. `PRIMITIVE_CLICK` and `PRIMITIVE_TICK` need API 30, `PRIMITIVE_LOW_TICK` and `PRIMITIVE_THUD` API 31. A composition with one unsupported primitive does not play at all, so ask `areAllPrimitivesSupported` first. Strengths should differ by 1.4 times or more. Two pulses need about 50 ms between them to feel like two. "Given the choice of buzzy haptics or no haptics for touch feedback, choose no haptics."
- **Effect on Tarn:** one skip takes 185 ms, so a tick per skip can be felt separately. Minimum SDK 26 needs a fallback.
- **Use:** task 015.

## R3. Play Store rules

- **Sources:** [Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en) (page read), [Testing requirements for new personal accounts](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en) and [16 KB page sizes](https://developer.android.com/guide/practices/page-sizes) (search summaries).
- **Finding:** new apps must target API 36 or higher since 31 August 2026. Tarn targets 37. Updates must support 16 KB pages from 1 February 2027; the `speed` build passes `zipalign -c -P 16`. A personal account opened after 13 November 2023 needs a closed test with at least 12 people for 14 days without a break before it can publish.
- **Use:** task 021. **Uncertain:** which kind of account the owner has (Q-08).

## R4. Payment library

- **Sources:** [Billing Library deprecation](https://developer.android.com/google/play/billing/deprecation-faq), [release notes](https://developer.android.com/google/play/billing/release-notes). Search summaries.
- **Finding:** version 8 or later is required since 31 August 2026; 9.1.0 was the newest seen. Two Google pages did not agree on dates.
- **Use:** only task 020, which must check again on the day.

## R5. Making a drawn board usable with a screen reader

- **Source:** [Semantics in Compose](https://developer.android.com/develop/ui/compose/accessibility/semantics). Search summary.
- **Finding:** a canvas says nothing by itself. Give each item its own semantics, use `customActions` for anything that is not a plain tap, and `traversalIndex` for order. No official example covers a game board.
- **Use:** task 017.

## R6. Other games

- **Sources:** store pages and reviews of [Hook](https://apps.apple.com/gb/app/hook/id956794130) and [Klocki](https://apps.apple.com/gb/app/klocki/id1105390093), [Klocki's announcement](https://www.pocketgamer.com/articles/070089/r/), [Turning road noise into music in Mini Motorways](https://gamasutra.com/design/turning-road-noise-into-music-mini-motorways), [The Monte Carlo Player](https://www.electrondance.com/the-monte-carlo-player/) and [a talk with the maker of Patrick's Parabox](https://gamedeveloper.com/design/patrick-s-parabox-). Search summaries.
- **What they show:** small wordless puzzle games of this kind ship about 50 (Hook) to 100 (Klocki) hand-picked boards. New ideas come in tiny boards first. Undo is a basic part of the form, and restarting belongs in it too. Too heavy a price for a mistake causes stress, too light a one makes the game dull. Music that answers what the player does ties a plain picture together.
- **Use:** the size and shape of the path (tasks 008, 010, 011), and the caution about telling the player too much (task 005).
- **A search for the same rule** (a pile moves as far as it is tall, all into one, on a grid, on a phone) found no phone game that has it. That is one search, not proof.

## R7. Library versions

No upgrade is proposed. Nothing in this plan needs a newer version than the ones in `libs.versions.toml`, and no new library is needed before task 020. Compose and Android calls new to this project (`VibrationEffect.Composition`, `customActions`) must be checked in current documents when their task starts.

## R8. Measurements made for this plan

- **Boards:** see `PROJECT_BASELINE.md` F1 to F5. Every reachable position was visited, so these are counts, not estimates, except random play (400 games a board).
- **Can a board still be finished?** The web game's own `canFinish` was asked about 14,973 positions. With its limit of 3,000 it could not tell in 817 (5.5%). With 20,000 it could not tell in 94 (0.6%), and the slowest answer took 141 ms on a fast desktop. A phone will be several times slower, so it must run off the main thread.
- **A full map of a board:** over 28 endless boards, 2,159 positions in the middle case, 20,710 for the 95th in 100, 62,889 at most (13 stones, about 3 to 7 s in plain JavaScript). Too much to do whole when a board opens; fine for a tool, and fine step by step in the background.
- **Spires that matter:** of 40 plain boards, 20 could take one spire that keeps the board solvable and changes the moves in at least 10% of positions (18% in the middle case). So a better generator is possible with a few more tries.
- **Boards that begin with taller piles:** `make()` already supports them through `start`; 60 of 60 tries worked.

## R9. Can the new board rules be kept while the game runs?

A trial script outside the project made 150 boards by the rules in the blueprint, section 4 (at most 24 tries a board, on a fast desktop, in plain JavaScript).

| Boards | Positions looked at, middle and most | Tries, middle | Result |
|---|---|---|---|
| Moss, 7 to 11 stones | 466 to 2,736; 14,160 | 1 to 2 | Always found (one place, as moss must) |
| Quartz, 7 to 11 | 147 to 3,210; 17,087 | 1 to 3 | Two places or more every time |
| Plain, 7 to 9 | 880 to 2,614; 14,563 | 2 | Two places or more every time |
| Plain, 10 or 11 | 15,152 to 34,329; 95,112 | 4 to 11 | Two or more in most |
| Spires, 7 or 8 | 4,066; 23,404 | 4 | Two or more every time |
| Spires, 9 | 41,682; 88,218 | 11 | Two or more in 6 of 9 |
| **Spires alone, 10 or 11** | **409,150 to 710,982; 774,432** | 24 | **3 to 10 s each. Too slow** |

- **So:** made boards need a limit on work, counted in positions and not in time, so that both languages stop at the same place. Spires alone are for boards of 9 stones or fewer. A saved made board must be read back, not made again, because `Session` opens it on the main thread.
- **Why today's boards have so few places (F13):** of 8-stone candidates about half have two or more, of 9-stone ones about a fifth, and nothing chooses between them.
- F13 was counted again by a second method (the game's own solver asked for each cell): 73 boards compared before the time ran out, no disagreement.
- **Not measured:** the same work on a phone.

## R10. Phone settings that restart an activity

- **Sources:** [`<activity>`, `android:configChanges`](https://developer.android.com/guide/topics/manifest/activity-element) and [Handle configuration changes](https://developer.android.com/guide/topics/resources/runtime-changes). Pages read by a helper, 24 December 2026. Neither shows a date.
- **Version:** Tarn is built against and targets API 37; its minimum is 26.
- **Finding:** `density` is a value of `configChanges` since API 24. It covers a new display scale or another display becoming the active one. An activity that does not list a change is stopped and created again. From API 37 the system no longer restarts for keyboard, navigation, touchscreen or colour mode changes unless the app asks for it with `recreateOnConfigChanges`.
- **Seen here:** on an emulator (API 35) a new display size reports density, screen size and smallest screen size together (`configuration_changed: 7168`). With `density` listed the activity is not created again. A change that cannot be listed at all, such as another navigation bar style, still creates it again, so a finished board must survive that too, and now does.
- **How to check:** `adb logcat -b events` and look for `wm_on_create_called` and `wm_on_destroy_called`. The `ActivityRecord` in `dumpsys` stays the same through a restart and proves nothing.
- **Use:** task 001, and 018 when the window can change size.

## R11. What `Outlook` measured (task 002)

25 December 2026, by script. No outside source.

- **One of the plan's numbers was wrong by one.** F13 said 90 made boards have one resting place. It is 89, with 12 that have two and 2 that have three. The old `key()` in `rules.js` joined the heights without a mark between them, so on `e49` (11 stones) a finished cairn, `11,0`, looked like an unfinished position, `1,10`, and place 20 was never counted. With the old key the count is 90, 11 and 2 again. A separate counter in Python agrees with the new one on all 103 boards, in places and in positions, and the answer that ends on 20 is legal under the untouched old rules. The second method in R9 used the same key, so it could not see this. `key()` is now sound, for `solve()` too.
- **Unknown answers:** over 11,106 positions from random games on all 119 stored boards, 7 (0.06%) with the limit of 20,000. The old `canFinish` could not tell in 77 (0.7%) of the same positions, near R8's 0.6%. The difference: the old one counted every visit, the new one counts each position once. The two never disagreed where both knew.
- **Largest board:** `e53`, 163,298 positions. All 8 recorded unknown answers are on it, after its first move.
- **Pieces, as a share of unfinished positions:** spires 0 on `p7`, 0.02 on `p14`, 0.18 on `p13`, 0.16 on `p15`. 26 of 38 made boards have spires that never matter, moss 1 of 17, quartz 0 of 46: as in F3.
- **Time in the `speed` build,** emulator (Android 15, x86_64, 4 cores), 735 to 751 questions a round, off the main thread:

| | Middle | 95th in 100 | Slowest |
|---|---|---|---|
| Healthy emulator, first round, cold | under 0.1 ms | 22 ms | 1,554 ms (143 ms of processor time) |
| The same, second and third round | under 0.1 ms | 4 and 3 ms | 1,184 and 321 ms |
| Computer 83% busy, three rounds | under 0.1 ms | 25, 9 and 9 ms | 2,573, 2,254 and 816 ms |
| The hardest position (20,000 looked at), healthy, then busy | 82 ms, 509 ms | | 151 ms, 1,820 ms |

- **So the limit stays at 20,000.** The slow ones are mostly waits for a processor. For 005: on a starved phone the few hardest positions can take longer than 0.5 s, so a late "no" will happen.
- **A run that was thrown away:** with graphics drawn in software and the emulator's memory full, single answers took up to 10 s, and the 95th in 100 was still 27 ms. That was the emulator, not the code. Start it with `-gpu host -memory 4096`.
- **For 003:** a whole chart with a limit of 20,000 took 25 ms in the middle case, 898 ms for the 95th in 100 and 1,418 ms at most over all 119 boards, on the healthy emulator. Several tries for one board will not fit in 2 s on the largest ones.
- **Not measured:** any real phone.

## R12. A button that is pressed, held and still a button (task 004)

25 December 2026. Android's guide to gestures and focus in Compose, and the source of `Clickable.kt` in Compose Foundation 1.10.5.

- **What was asked:** the task expected that `clickable` had to go, and focus, keys and `onClick` be built by hand, because an outer `clickable` would also act when a hold ends.
- **What the source says:** `clickable` waits for a press that nobody has consumed. An inner `pointerInput` is asked first, so if it consumes the press, `clickable` never sees a touch. Keys and `onClick` for screen readers do not come through touch, so they still reach `clickable`. It acts when the key is let go.
- **Seen here:** a touch takes back one move, never two. Enter, Space and TalkBack's double tap take back one each.
- **The press ripple** has to be given by hand: one `MutableInteractionSource` shared by both.
- **Use:** 004. The same way serves any other button that must know when it is held.

## R13. Asking in the background, and what the honest light measured (task 005)

25 December 2026. The guide to kotlinx.coroutines (cancellation, `withContext`, `limitedParallelism`), read through Context7, and scripts of our own.

- **Cancelling:** it is cooperative. Work that only computes goes on unless it looks at `isActive` itself, so `Outlook.canFinish` is given `{ isActive }` as its "go on?".
- **An answer that was cancelled never arrives:** `withContext` promises to throw instead of handing over its result when the caller was cancelled meanwhile. So a stale answer is stopped twice: here, and by the board and moves it carries.
- **One at a time:** `Dispatchers.Default.limitedParallelism(1)` runs one task after another without a thread of its own to close.
- **Late "no" on the web:** 14,917 random moves on all 119 stored boards, 256 positions a frame at 60 frames a second. 0.30% of the moves were found lost only after 0.5 s (limit in the task: 1%). With 512 a frame 0.03%, with 768 none. The game does at least 256 a frame and more while 3 ms are not used up. The slowest "no" took 285 ms of work on this desktop.
- **Late "no" in the app:** not counted there. From R11: on a phone with no processor to spare a few answers can take longer than 0.5 s. The sun then eases back.
- **Ring against the water** (at 0.55, worst point round the circle). Worked out from the water's colours, whole of play: at least 3.4 to 1 at first light and 5.0 by the moon, at 320 x 568 and 390 x 844. Read from the emulator's own pixels at half light: 3.63 and 5.01 at 411 x 914, 3.49 and 4.92 at 320 x 568.
- **Truth:** `node tests/light.js all`, 714 random games on all 119 boards, 26,273 lost positions, checked against a full search of its own. The light and the ring never said "lost" on a board that could be finished. 5 lost positions were not noticed, because the limit was reached.
- **Late frames in the app:** `speed` build, emulator (Android 15), board `e28`, whose first move takes the longest "no" of all stored boards to find (18,922 positions). Made and taken back 12 times a round, six rounds in turns with a build that never asks. `gfxinfo` sees only the buttons, since the lake has a surface of its own: 144 of 158 frames "janky" with asking, 145 of 162 without. So the lake's frames were read from SurfaceFlinger. Later than 25 ms: 24 of 3,613 (0.66%) with asking, 36 of 3,536 (1.0%) without. Leaving out the first round of each, when the emulator was still settling: 16 of 3,006 (0.53%) and 14 of 2,995 (0.47%). The late ones are spread evenly over the move, not gathered where the search runs. An earlier try while other work kept the computer busy gave 3.6% and 1.9%, in bursts, and is not used.

## R14. Do the numbers on a board lie on each other? (task 006)

25 December 2026. A script of our own on the web game: all 119 stored boards, the stored answer and eight random games each, every pile picked, held still, and pulled 15, 52 and 90 px in four directions. 716,072 pictures a screen, 743,554 sums. "Lies on" means that the disc of one covers part of a figure of the other.

| Overlapping pairs | 320 x 568 | 390 x 844 | 411 x 914 |
|---|---|---|---|
| Before 006 | 5,103 | 2,328 | 2,213 |
| Now | 0 | 0 | 0 |

- **No sum was ever in the way,** at any size. What overlapped before was the number of a skip with a count, or with the skip before it on a very tall pile.
- **Not ruled out on boards made later:** two piles next to each other in the last two columns, both with a very tall pile in front. Their counts would step into the same gap. It happens nowhere on the stored boards. Whoever makes new boards (003, 008, 010, 011) should count again.
- **Contrast of the sums that are not aimed at** (0.68), read from the browser's pixels, 796 sums on the path boards: at least 4.68 to 1 at first light and 6.65 by the moon at 320 x 568, 4.98 and 6.84 at 390 x 844.

## R15. Boards made by the new rules, and how long that takes (task 003)

25 December 2026. Scripts of our own, the web game in Chromium, and the `speed` build on an emulator (Android 15, x86_64, 4 cores). The computer was busy with other people's work the whole time (two more emulators, 1 to 2 GB of memory free), so the times are on the slow side.

| 103 stored made boards | Before | Now |
|---|---|---|
| One resting place | 89 | 35, of which 17 have moss |
| One resting place, of the 86 without moss | 72 | 18 |
| Two, three, four places | 12, 2, 0 | 62, 5, 1 |
| Spires that never matter | on 26 of 38 boards | none: each changes the moves in at least 10% of positions |
| Boards with one, two, three spires | 13, 20, 5 | 35, 4, 0 |
| Most positions on one board | 163,298 | 9,590 |

- **What changed:** 102 of the 103 boards. `b2` is the same: a plain board whose first try already passed every rule.
- **How often a player meets a spire.** In random games on the 39 stored boards with spires and the daily of 25 December 2026, one closes a move in 48% of games (26% on the least, 94% on the most). Along the stored answer it does so on only 2 of these 40 boards. So whoever plays the stored answer by luck may never notice why the spire stands there. The rule of 10% is met; whether it is enough for a player to feel is for people to say (009).
- **Making a board in the app, cold, off the main thread, all 103 one after another.** First, with an object for each position: slowest 6,833 ms, all together 34.3 s. A compiler run had just ended, so part of that is waiting. Then with a position as two numbers in flat arrays, looking at the same positions in the same order: slowest 931 ms, all together 2.8 s; with the game drawing at the same time, slowest 521 ms in the first round and 862 ms in the second. **So the limit of 60,000 positions stays.**
- **On the web,** all at once: 18 ms in the middle, 488 ms for the 95th in 100, 993 ms at most (`e32`). This is how long the page stands still when another tile is opened. In steps of 4 ms: 4 frames in the middle, 102 at most, and no step is longer than about 8 ms by itself (Node; in the starved browser single steps took up to 162 ms, on a board where Node shows 5).
- **Numbers lying on each other,** as in R14 but with four random games a board and without the path: 0 in 207,424 pictures at each of 320 x 568, 390 x 844 and 411 x 914. With the step-aside rule switched off the same script finds 85 in 99,050.
- **Not measured:** any real phone.

## R16. What the board workshop measured (task 007)

25 December 2026, by script. No outside source.

- **Old path, by the exact chance of a random player (1 in ...):** 1.0, 1.8, 2.6, 6.6, 6.0, 5.8, 9.9, 9.9, 33.5, 41.7, 125.4, 55.6, 317.1, 38.8, 139.2, 1,891.7. Sorted: 1 2 3 6 5 4 7 8 9 14 10 12 11 15 13 16. It rises, with 12 easier than 11 and 13. Board 14 is far easier than its place.
- **By the three numbers of rule 3** (share of the way a random player gets, living first moves, narrowest point) board 12 is about as hard as 13 and harder than 11.
- **What stands wrong on the old path:** 8 is 7 in a mirror, and its spire never matters. 14, 15 and 16 have spires that hardly matter (the least of them 0%). On 14 and 16 the ring decides nothing. No board begins with a taller pile (wanted: a third). 37% of the moves of the stored answers go further than one place (wanted: half).
- **Spires need room.** Boards on which each spire changes enough positions, a tall pile allowed (up to 3):

| Stones | Spires | Least share | Found |
|---|---|---|---|
| 7, a tall pile standing | 2 | 10% | 2 boards in about 17,000 seeds, on each of four sizes of board |
| 8, a tall pile standing | 2 | 10% | 14 in 6,036 |
| 9, a tall pile standing | 2 | 10% | 28 in 1,987 |
| 5 | 1 | 30% | 0 in 30,000 |
| 6 | 1 | 30% | 1 in 30,000 |
| 7 | 1 | 30% | 1 in 30,000 |
| 7 | 1 | 20% | 94 in 22,066 |
| 8 | 1 | 30% | 10 in 2,341 |
| 9 | 1 | 30% | 1 in 627 |

- **Everything together** (12 stones, quartz, ring, two spires, before idle rings were refused): 3 boards in 69 seeds, for the whole million positions. Such an idea needs a larger `work`.
- **Time for an idea:** 3 to 14 s with all five running at once.

## R17. How the boards of shores two and three were found (task 010)

25 December 2026, by script. No outside source.

- **How:** about half of the layouts are mirrored ones, filled by chance, the others a cairn taken apart. Moss is tried on every pile. A spire is tried only on an empty place with stones on both sides in a line. One walk through all positions gives the chance of a random player, the resting places, and how often each spire closes a move. Only what passes is measured again with `tools/measure.js`.
- **It is worth it:** asking `Outlook` for every candidate looked at about 6,000 layouts in 50 s and found one spire board. The single walk looked at 16,000 layouts and 42,000 places for spires in the same time, and found 111 to 163 on each of twelve processes.
- **Spires that show themselves:** 27 boards of 8 or 9 stones on which one spire changes 30% of positions and closes a move in the first one. So the 30% of D-004 could stay for the board that introduces the piece.
- **Two spires, a tall pile, and a random player who wins less than 1 in 18:** about 30 boards, many of them the same one turned, or with one stone more.
- **For quartz and the ring (011):** the same way of searching will do. Ask that the piece closes a move on the way of the stored answer, or a player who plays it by luck never meets it.

## R18. How the boards of shores four and five were found (task 011)

25 December 2026, by script. No outside source.

- **Quartz alone, the ring alone, both together:** filling layouts by chance is enough. In one minute on one process: about 1,400 boards with quartz, 780 with a ring, 490 with both.
- **As soon as a spire has to matter too, chance is not enough:** 5 to 15 in a minute, and none with twelve stones in about 3,900.
- **What works then:** build the board backwards from the finished cairn, so that it can surely be finished. Then change a few of the last cuts or move a spire, and keep what is no worse. The measure is how near each piece is to changing 10% of the positions, plus whether the cairn could stand somewhere else.
- **Twelve stones with spire, quartz and ring:** still rare, about 40 in 35 minutes of one process. Ten piles instead of twelve make a spire matter more and keep the number of positions small (590 on the last board).
- **"Is the ring worth asking for":** compare the chance of a random player to build a cairn at all with the chance to build it in the ring. On the last board 2.1% and 0.4%.

## R19. How the light of the five shores was measured (task 012)

25 December 2026, by script, in the web game. No outside source.

- **How:** each board is drawn twice with everything in the same place, once with the light and hills of the first shore and once with its own. The picture is read back, and each mark is compared with the water round it. So a difference is the lean and nothing else.
- **The trial was worse in places:** on Quartz the title went from 4.64 to 4.01 and the end line from 4.21 to 3.74, on Moss everything lost 1 to 3%.
- **What helped was one rule:** choose the hue, then take light away until sky, mist and water are no brighter than on the first shore at any of the three moments in either light. The look hardly changed.
- **An average hides glints.** Over the average of the water the end line on Quartz was better than before, over the brightest dots 1 to 2% worse, because its sun was 5% brighter and its path lies behind the words. The reviewer found it. A sun of the same brightness and another hue mended it.
- **For 018:** the end line over the brightest twentieth of the water is 2.4 to 1 on the worst boards at first light, on every shore and also before 012. Measure it that way when the shade behind the words is decided.

## R20. Wide screens again, and the end line (task 018)

- **Sources:** Android's pages [Restrictions on orientation and resizability are ignored](https://developer.android.com/about/versions/17/changes/ff-restrictions-ignored), [`<application>`](https://developer.android.com/guide/topics/manifest/application-element) and [Behaviour changes in Android 16](https://developer.android.com/about/versions/16/behavior-changes-16). Read 25 December 2026. None gives a date of its own.
- **Read:** for apps that target API 37, displays with a smallest width of 600 dp or more ignore `screenOrientation`, `resizeableActivity`, the aspect ratio limits and `setRequestedOrientation()`. Exempt are games, by `android:appCategory`, screens under 600 dp, and users who choose the app's own behaviour in the aspect ratio settings. `appCategory` knows accessibility, audio, game, image, maps, news, productivity, social and video. `android:isGame` is something else and exempts nothing.
- **Seen** on a tablet emulator, Android 16, 1280 x 800 dp, the app targeting 37 and marked as a game: held upright, the app fills the screen. Held sideways, the lock counts: the app stands upright, 600 x 800 dp, in the middle, black on both sides, and Android says "Double-tap to move this app". Settings, Apps, Tarn, Aspect ratio offers "App default" and "Full screen". "Full screen" lifts the lock, and the lake fills all 1280 x 800. Without the marking (planning, R1) the app opened sideways.
- **Not seen:** Android 17. There is no image for it on this computer.
- **The end line:** measured over the brightest twentieth and the brightest dot of the water behind the words, as R19 asks. Without a shade 1.2 to 2.5 at first light, so step 8 asks for one. The table is in `EVIDENCE.md`.
- **A window's new size is waited for:** `GLSurfaceView` holds the main thread until the lake is drawn once in the new size. So the hills beside the board are made beforehand.

## R21. Lazy lists and going back, in Compose (task 013)

- **Sources:** Android's pages [Lists and grids](https://developer.android.com/develop/ui/compose/lists) and [`BackHandler`](https://developer.android.com/reference/kotlin/androidx/activity/compose/package-summary). Read 26 December 2026. Neither gives a date of its own.
- **Read:** a lazy list composes only what can be seen, and `contentType` lets it use a row again for one of the same kind. Of several enabled `BackHandler`s the one composed last is asked. It should be called always and switched with `enabled`, not called only now and then.
- **So:** each page has one handler of its own, and the list's state is kept outside the page, which is why the sheet stands where it was left.
- **Not settled:** what Compose Multiplatform 1.13 itself says about `BackHandler` was not found. It works on Android 15 and 16.
- **A row that is used again keeps what it remembers.** So each tile has a `key`, or it could show another board's picture until its own is there. This follows from how `remember` works; the fault itself was not filmed.
- **How long a day takes to make:** every day from 1 January to 26 December 2026 was made and finished by its own answer, by script. The slowest took 0.73 s on this computer.

## R22. Touch feedback again, and what a motor says about itself (task 015)

- **Sources:** the three pages of R2, and the references of [`Vibrator`](https://developer.android.com/reference/android/os/Vibrator) and [`VibrationEffect`](https://developer.android.com/reference/android/os/VibrationEffect). Read 26 December 2026; their own dates are 26 October to 23 December 2026. Signatures checked in the SDK used here, 37.1.
- **Still true:** 50 ms or more between two knocks, steps of 1.4 times or more, a composition with one missing primitive plays nothing at all. **New to us:** not more than three strengths of one primitive, because more cannot be told apart. `delay` counts from the end of the primitive before, not from its beginning.
- **`areAllEffectsSupported` has three answers:** yes, no and "unknown", for phones that do not say. `createPredefined` has a pattern of Android's own to fall back on.
- **Seen on the emulator (API 35):** its motor lists the click and the tick but no heavy click. Asked with a fallback, as `createPredefined` does, a heavy click is played ("finished"). Without one it is "ignored_unsupported". So a missing heavy click must not cost a phone its skips.
- **An emulator cannot shake, but it writes down what it is asked for:** `adb shell dumpsys vibrator_manager`, under "Recent vibrations": each effect with its strengths, its time, and whether it was played, cut short by the next, or "ignored_for_settings". The image of API 26 has no motor at all.
- **`VibrationEffect.Builder`** (Android 16 of late 2026) has fallbacks of its own. Not used: too few phones have it.

## R23. What Compose tells a screen reader (task 017)

- **Sources:** the published sources of `androidx.compose.ui` 1.13.0, which Compose Multiplatform 1.13.0 brings along (`AndroidComposeViewAccessibilityDelegateCompat` and `SemanticsProperties`); Android's page [Semantics in Compose](https://developer.android.com/develop/ui/compose/accessibility/semantics). Read 26 December 2026. Then tried with TalkBack 15.0 on an emulator (API 35).
- **There is no public way to move a reader's focus.** `requestFocus` moves the keyboard's focus only. But the focus belongs to a node's number, and stays as long as that node lives. So the item of a pile follows the pile, and nothing has to be moved.
- **A new node says nothing.** Changes are only reported for nodes that were there before, so a live region that appears with its text already in it is silent. The text has to come later. Changes are gathered for 100 ms.
- **TalkBack reads the item in focus again when its description changes,** live region or not. If that item is a live region too, it is read once. A second live region with the same news would be a second voice.
- **In a loop, an `if` around `key(...)` makes the nodes count by place,** and they are built anew when one goes. The focus is lost. Filter the list first.
- **TalkBack keeps what it knows of an item until that item sends a change.** An item that vanished and another in its place left the order wrong ("what comes after Sound"), so the line keeps its node from the start of a board to its end.
- **An item without an action of its own passes two taps on to the board as a touch.**
- **For testing:** `uiautomator` turns TalkBack off while it looks, and counts as a listening service itself. TalkBack's log, at its most talkative, holds what it gives to the voice. Gestures sent through the emulator's console reach TalkBack; `adb shell input` goes past it. Two taps come too far apart while the computer is busy: build first, then play.

## R24. Measuring sound without ears (task 016)

- **Source:** none was read; the task needs nothing from outside. The filter numbers for loudness (ITU-R BS.1770, at 48,000 samples a second) are known ones, and were checked by the standard's own test: a full tone of 997 Hz must read -3.01 LUFS, and does. 26 December 2026.
- **Loudness treats low notes as if everybody could hear them.** The drone reads -37 LUFS and lies 99% below 200 Hz. So a second number leaves out what is below 200 Hz. That limit is a guess at a phone's speaker, not a measurement of one.
- **The refused tone can be made again exactly:** the sums of `Sfx.tone` give `refuse.wav` to within 0.0014 of full scale. So its octave is made by the same sums.
- **The drone already has its root's octave in it** (146.83 Hz, weaker). The trial raises all of its pitches.
- **On an emulator** `dumpsys media.audio_flinger` has a "Signal power history", every 50 ms: the strength of what is really sent to the speaker, after the volume. `-no-audio` keeps the emulator from being heard, and the history is still there.
- **`AudioManager.isMusicActive` is true for a moment after one's own sound was stopped.** Two speakers in one app must not follow each other within some tenths of a second, or the second takes the first for another app.

## R25. What puzzle games earn, and how (Q-05)

Read 26 December 2026. **Read** means the page's text was read. **Extract** means only passages of it were seen. Nearly every figure comes from somebody who estimates, or who sells ads.

| Finding | Source | How far to trust it |
|---|---|---|
| Puzzle games take 53% of ad money in mobile games. In the US ads are 22% of all game income, in India 70%. The best games with things to buy earn several times more than the best that live on ads | [Sensor Tower, reported July 2026](https://gamedevreports.substack.com/p/sensor-tower-mobile-game-ad-monetization?open=false), [the same](https://gameworldobserver.com/2026/07/06/in-2025-mobile-game-advertising-revenue-exceeded-12-billion-analytics). Read | Estimates, 19 countries |
| A puzzle player on Android in the US saw 72.5 full-screen ads, 23.4 chosen ones and 241.5 banners. $2.10 of ad money a player | Appodeal, June 2024 to January 2025: [ads, read](https://appdevelopermagazine.com/mobile-casual-benchmarks-report-2025/), [money, extract](https://gameindustrylibrary.com/documents/mobile-casual-benchmarks-report-2025) | Its own network. Over how long a player was followed is not said |
| Price of 1,000 ads on Android, full-screen, chosen, banner: $9.60, 9.00, 0.50 (North America, Appodeal); 12.30, 13.20 (US, Appodeal); 16.15, 30.25, 1.18 (US, Tenjin). In Latin America full-screen $1.30, Middle East $1.60 | [Playio's collection, October 2026](https://blog.playio.co/mobile-game-ecpm-benchmarks-2026). Read | From 2024. Sources differ by up to four times |
| **Our sum:** full-screen 68, 67 or 54% of ad money, chosen 20, 23 or 33%, banner 12, 9 or 13% | The two rows above multiplied, for each price list. The middle one has no US price for banners, so it uses North America's | The shares hold together. The totals ($1.03 to $2.16) only roughly match the $2.10 |
| Arrows: ads between boards every second board from 17, or from 16; hints for an ad; a banner from about board 3; removal of ads hidden in the settings | [F. Braberg, October 2025](https://felixbraberg.substack.com/p/lessmores-first-release-under-miniclip), read; [another player's look](https://friendlygamedev.com/game-reviews/arrows-puzzle-escape/), extract; [Google Play](https://play.google.com/store/apps/details?id=com.ecffri.arrows), read | Seen by playing it. [A third report](https://gameindustrylibrary.com/documents/simple-arrow-design-ftw-you-don-t-need-super-high-polished-art-to-make-250k-day) (extract) saw ads after every board from about 6, so it is changed often or differs from player to player. That some ads remain after paying is from reviews in the App Store, seen only in a search summary |
| Meowdoku: no payments, ads between boards from 10, 120 s apart, after a week 90 s; a banner after 10; another try and boosters for an ad | [F. Braberg, June 2026](https://felixbraberg.substack.com/p/meowdoku-segments-users-ad-experience). Read | Timed by one person |
| Crowns, one developer: a change of when the ads come doubled his income "without hurting player retention". Over $10,000 a month, about 30,000 monthly players over all his games, no paid advertising. 115,000 downloads on iOS, 30,000 on Android | [Google's own story, 2026](https://www.google.com/ads/publisher/stories/spark_and_spiral_software/). Read | An advertisement for AdMob, and a rare success |
| Starlight X-2, one developer: 10,890 downloads in six months, €1,852 from ads (72.5%), €423 from payments (16.6%), €279 from subscriptions (10.9%). €0.23 a download. €2,100 of bought advertising did not pay | [The developer's own figures, 2020](https://www.gamedeveloper.com/business/revenue-expenses-and-statistics-of-starlight-x-2-a-mobile-puzzle-game). Read | True numbers, but old |
| Small games of 2026: $0.88 from 596 users in 28 days, mostly in India, with ads in only 20 of them: 55% from chosen ads, 28% banners, 11% between games, 6% on opening the app; $12.46 from 573 downloads in three weeks; seventeen games together about A$22 in six months, half of it from two payments to remove ads. A$200 of bought advertising for one of them returned A$0.42 | [One](https://www.nasimreza.com/blog/admob-revenue-ga4-mobile-game/), [two](https://reddlx.com/author/Eztraaaa), [three](https://uyllii.com/blog/six-months-of-indie-android-games-numbers/). Extracts | True numbers, single cases |
| Who pays to remove ads: 0.08% (Breakout Ninja, 2017), about 0.3% (an educational app, 2014; its developer had about 1% on Amazon with a game). One payment to open the whole game: 0.7%, in the US 2%, $261 in about a year (Tetra, a board game for two on iPhone, 2014; its developer also lost money on advertising) | [One](https://toucharcade.com/2017/01/13/breakout-ninja-developer-shows-again-how-ad-removal-iaps-dont-make-much-money/), [two](https://forums.makingmoneywithandroid.com/t/remove-ads-iap-is-it-worth-it/8014?page=2), [three](https://www.gamedeveloper.com/business/my-ios-indie-game-numbers). Extracts | Old. No good figure of 2025 or 2026 was found |
| No ads, packs of levels to buy: about $500 in the first weeks (Thermometers Puzzles, 2016) | [The developer's own figures](https://www.gamedeveloper.com/business/sales-downloads-statistics-of-a-mobile-game). Extract | Old |
| **Against the recommendation:** for Zach Gage ads made only 20 to 50% of the income of most of his games, so payments made the rest. In the same interview: it is hard to run the business without ads. Knotwords has no ads and costs $11.99 once or $4.99 a year | [An interview, 2022](https://daringfireball.net/thetalkshow/2022/05/09/ep-346). Extract | A well-known maker, mostly on iPhone |
| **Against it too:** Threes, whose free version had chosen ads only, earned as much with it as with the paid one beside it | [2015](https://toucharcade.com/2015/07/21/threes-free-is-doing-as-well-as-the-paid-version/). Extract | One month, an already famous game |
| Subscriptions: 15 to 20% of income in CodyCross, in two rich countries, with new content all the time | [Google, 2018](https://www.youtube.com/watch?v=eaSC40Xhos8). Extract | Old, a big game |
| The first ad at level 25 instead of 11: on average 6% more players stay, over two weeks | [Wordscapes Solitaire, 2025](https://gameindustrylibrary.com/documents/live-service-games-summit-anatomy-of-a-hit-word-game-wordscapes-solitaire-postmortem). Extract of a summary | A test by a large studio |
| Hints: a tap on "hint" that goes straight to an ad raised what a player brings by 25%, compared with earning keys for hints first, not with having no hints. 34% of daily puzzle players watch a chosen ad; 26% of those who watch take hints, 21.5% things to look at | [Azur Games, 2022](https://azurgames.com/blog/developing-a-puzzle-game-we-decided-to-postpone-because-of-metrics/), [Unity, 2024](https://unity.com/resources/mobile-growth-monetization-report-2024). Extracts | One game; and games with over 1,000 daily players |
| Players who leave within a day of a full-screen ad on Android, three games: AdMob 0.2, 5.7 and 0.5%. Others mostly 2 to 9%, at worst 12.1% | [GameBiz, November 2025](https://www.gamebizconsulting.com/newsletter/admon-newsletter-7-how-ad-quality-impacts-churn). Extract; the reviewer read all of it | AdMob was hardly used in the game with 5.7% |
| Bad ads (hidden close buttons, forced jumps to a store) drive people off: one raises leaving by 6 to 7%, after several 52% say they would quit, one in five would give up a favourite game | [Deloitte with AdMob, 2025](https://www.deloitte.com/us/en/about/press-room/deloitte-improve-mobile-game-advertising.html). Extract | A survey, not behaviour |
| Prices for no ads, US App Store: Infinity Loop $1.99, Flow Free $4.99 with all packs, Arrows $9.99 and $16.99, Sudoku.com $14.99. Hook and Klocki now cost $2.99 with no ads | The five games' pages, and [Klocki](https://apps.apple.com/us/app/klocki/id1105390093). Extracts | Prices on Google Play may differ |

**Google's rules, for 020:**

- [Ads policy](https://support.google.com/googleplay/android-developer/answer/9857753?hl=en) and [its explanation](https://support.google.com/googleplay/android-developer/answer/12271244?hl=en), read. No full-screen ad at the beginning of a level or during one. "After the score screen" is allowed. An ad between a tap on a button and what the button does is named as a fault. **So the ad belongs to leaving the finished picture, and 020 must look at the exact moment:** a tap on "Next" that brings an ad could be read either way.
- [Consent](https://support.google.com/admob/answer/13554116?hl=en): in the EEA, the UK and Switzerland a certified consent form is needed for personalised ads. [Google's own](https://developers.google.com/admob/android/privacy) asks at every start whether a form is due.
- [`app-ads.txt`](https://support.google.com/admob/answer/9363762?hl=en) needs a website named in the store listing.
- [Fees](https://support.google.com/googleplay/android-developer/answer/112622?hl=en): in the US, the UK and the EEA 10% and 5% for billing on the first million dollars a year; elsewhere still 15%, for those who enrol.
- [What Google shows of a developer](https://support.google.com/googleplay/android-developer/answer/13628312?hl=en): the full address once the app sells something. [Traders](https://support.google.com/googleplay/android-developer/answer/17594752?hl=en): a declaration is due by 1 February 2027, and from 1 March 2027 address and phone number are shown everywhere. Extracts.
- [Billing Library](https://developer.android.com/google/play/billing/release-notes): 9.2.1 of 8 December 2026 is the newest. [Version 8 is accepted until 31 August 2027, version 9 until 31 August 2028](https://developer.android.com/google/play/billing/deprecation-faq). This settles the doubt in R4.

**Without a source, our own judgement:** that most players stop at a wall (C), and that more ad networks pay more.

**Not found:** how many buy the removal of ads in puzzle games today; what a banner costs in players; any figures for a game with Tarn's rule. **Not known:** how long a person takes for one of Tarn's boards, which decides how many ads two minutes apart really are.

## R26. Google's rules for ads and the payment, and what a banner takes from the board (task 020)

Read 26 December 2026, the pages' own text. None shows a date.

| Finding | Source |
|---|---|
| **Banners:** they should not stand next to buttons or "on a game play screen where users are continuously interacting with the app". That "can put your app or your account at risk if too many accidental clicks occur, and we recommend against such an implementation". The first page adds that some of what it discourages may not be against policy, and that not following it "may result in Google disabling ad serving to your app". An ad **over** content is against policy | [Guidance](https://support.google.com/admob/answer/6128877?hl=en), [discouraged](https://support.google.com/admob/answer/6275345?hl=en) |
| What it recommends instead: a border that takes no touch between ad and app, at the top or the bottom, and a fixed room, so that nothing jumps when the ad comes | [Recommended](https://support.google.com/admob/answer/6275335?hl=en) |
| **Full-screen ads:** "strongly recommended" before any "Continue" or "Next level" button; an ad after "Next" "can be surprising". Where people tap a lot, a pause after the level. Load it beforehand | [Recommended](https://support.google.com/admob/answer/6201350?hl=en) |
| Not on opening or leaving the app, at most one for every two actions, never two in a row | [Disallowed](https://support.google.com/admob/answer/6201362?hl=en) |
| Google Play calls an ad unexpected when somebody "clicked on a button expecting to start their user journey". The end of a level, and after the score screen, are allowed. Ads asked for are outside this rule | [Explained](https://support.google.com/googleplay/android-developer/answer/12271244?hl=en) |
| **Ads with a reward:** say before each one what must be done and what it gives. No words that push towards one choice. Something usable only in the app is allowed. A hint is not named; that it is allowed is our reading | [Policy](https://support.google.com/admob/answer/7313578?hl=en) |
| **Consent:** ask at every start of the app whether a form is due, and ask for no ad before `canRequestAds()`. A way back to the choices where Google requires it. The page does not say how late the first form may come, so "at the tenth board" is our reading too | [UMP](https://developers.google.com/admob/android/privacy) |
| **The old ads library is in maintenance.** The new one, GMA Next-Gen, is at 1.7.0, from Android 7 (API 24) on | [Next-Gen](https://developers.google.com/admob/android/next-gen/quick-start) |
| An app that says it is silent gets fewer video ads | [Settings](https://developers.google.com/admob/android/next-gen/global-settings) |
| Large banners are 50 to 150 dp high, at most a fifth of the screen. The lowest height of the ordinary kind was not found | [Banner](https://developers.google.com/admob/android/banner/anchored-adaptive) |
| **Payment:** open only what is `PURCHASED`; confirm within three days or it is given back; ask again whenever the app comes back. An app without a server may confirm by itself | [Integrate](https://developer.android.com/google/play/billing/integrate), [life of a purchase](https://developer.android.com/google/play/billing/lifecycle/one-time) |
| Test cards: approved, refused, slow and approved, slow and refused. In tests an unconfirmed purchase goes back after three minutes. To buy again, refund and revoke in the Play Console | [Test](https://developer.android.com/google/play/billing/test/one-time). Read by a helper |
| Billing 9.2.1 asks for `com.android.vending.BILLING` only, and for API 23 | The manifest inside the library's own file, from Google's Maven store. Not looked at: what it brings with it |
| A privacy policy must stand in the store entry **and in the app** | [User data](https://support.google.com/googleplay/android-developer/answer/10144311?hl=en) |

**Not found:** what the payment library answers without a network, and how soon it sees a refund. 025 tries both.

**What a strip at the bottom takes from the board.** The sums of `Layout.kt` for all 153 stored boards, with the strip (the ad and 16 dp above it) taken off the window. Width of a place on the smallest board, in dp, and the most a board shrinks:

| Window, phone's own strip | No banner | Ad 60 high | Ad 90 high |
|---|---|---|---|
| 320 x 568, 0 | 56.9 | 46.0, 19%; 45 boards under 48 | 40.4, 29% |
| 360 x 640, 48 | 59.8 | 50.5, 15% | 44.9, 25%; 45 boards under 48 |
| 360 x 740, 24 | 64.1 | 64.1, 12% | 61.2, 17% |
| 360 x 800, 24 | 64.1 | 64.1, 11% | 64.1, 15% |
| 412 x 915, 24 | 73.3 | 73.3, 9% | 73.3, 13% |
| 800 x 1280, 24 | 92.5 | 92.5, 0% | 92.5, 0% |

These are sums, not pictures. How it looks has been seen by nobody.
