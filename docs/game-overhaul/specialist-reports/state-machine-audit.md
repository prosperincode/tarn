# State-machine audit

Role: principal technical architect. Method: every file that holds state in `game/js` and `kmp` was read. Lines marked **seen** were reproduced.

## A. Assessment

The main machine is already explicit in Kotlin (`Phase`) and close to it on the web (`state`). It is small, runs on the game's own clock, and is well tested. There is no case for a state-machine library or a rewrite. The faults are at one edge: what happens when the app goes away between the winning move and the player's choice.

## B. The machines

| # | Machine | Owner | States | Explicit? |
|---|---|---|---|---|
| M1 | A board's phases | `Stage.phase`; `Show.state` plus `over` | play, hush, release, keep | Yes in Kotlin, half on the web |
| M2 | The saved position | `Session` `now`; `calm.tarn.now` | open, finished | A flag |
| M3 | The thumb | `Thumb`; `hold`, `pick` in `view.js` | idle, held, aiming, picked | Implied by three numbers |
| M4 | A flight | `Flight` | skip 1 to n, landed; or gliding home | By counters |
| M5 | What covers the game | `Over` in `TarnApp.kt`; `sheetWrap.hidden` | nothing, boards, picture | Yes |
| M6 | The lake surface | `Glass.Is` | starting, drawing, missing | Yes |
| M7 | Who may be heard | `Speaker.Focus` with `shown`, `wanted` | unasked, ours, shared, theirs | Yes |
| M8 | Drawing size | `Pacing` | watching, trying coarser, done | Implied |
| M9 | The picture room | `DarkRoom` | unused, ready, failed | Implied, fine |
| M10 | Arriving at a board | `come`, `rise` | eye rising, stones rising, there | Two numbers, fine |

### M1. A board's phases

| From | Event | To | Side effects |
|---|---|---|---|
| any | `start(key)` | play | New rules, piles, save |
| play | solved, no flights, last pile at rest | hush | Drone fades |
| hush | 0.45 s (0.3 reduced) | release | Music, vibration, sunrise |
| release | 4.2 s (2.2 reduced), or a tap after 1.2 s | keep | Buttons |
| keep | Next, Again, a board from the sheet | play | |
| play | undo or restart before the pile is at rest | play | The win is taken back; the kept picture and the found place stay |

Not allowed, and rightly refused: undo, or picking up a pile, in hush, release or keep.

### M2. The saved position, and where it breaks

`open` becomes `finished` on the winning move, not when the picture has been seen. On the next start `finished` means "open the following board".

| Event | Web | Android |
|---|---|---|
| Closed in keep | Next board | Next board |
| Closed in hush or release | Next board, sunrise never seen | Same |
| Hidden while the last pile is in the air | **Saved as open though solved. Comes back stuck in play (seen, F6)** | Next board |
| Activity recreated in keep, such as by a new display size | Not applicable | **Next board without asking (seen, F7)** |

## C. Weaknesses

| # | Weakness | Severity |
|---|---|---|
| S1 | Web: `over` is written by two owners. `commit()` says true, the hide and leave handlers in `shell.js` work it out again from `state` and say false | High |
| S2 | Web: `start()` does not check whether the moves it replays already solve the board, so `play` can hold a solved board for ever | High |
| S3 | Both: the finished picture is only a phase in memory. Anything that restarts the screen skips it | Medium |
| S4 | Android: `density` is not in `configChanges`, so one more common setting recreates the activity | Medium |
| S5 | Both: "lost" has no state. The rules know `solved` and `stuck`; the long stretch between is invisible to every other system, including the light (F2) | High, a design matter |
| S6 | Web: `later()` stores which board asked but never compares it. `start()` empties the queue, so nothing goes wrong today | Low |
| S7 | M3 is implied by `held`, `picked`, `aim`. All changes go through `clear()`, and random-touch tests pass | None today |

Looked for and not found: double solving, two boards' flights mixing, notes after closing, animation and rules parting, vibration or sound left running.

## D. Improvements

| # | Change | When |
|---|---|---|
| I1 | One owner for "finished". A saved board is finished when its moves solve it; nobody stores a separate opinion. Fixes S1 and S2 | Before gameplay changes: task 001 |
| I2 | A finished board reopens in `keep`, with its picture and buttons, until the player leaves it. Fixes S3 and makes S4 harmless | Task 001 |
| I3 | Add an `Outlook` beside the rules: open, lost or unknown. It is worked out in the background from the current moves, and an answer for older moves is thrown away | With the light change: tasks 002 and 005 |
| I4 | Give `Undo` a small "being held" state on the game's clock | Task 004 |
| I5 | Remove the unused key from `later()`, or compare it, when that code is next touched | Task 005 |

**Left alone on purpose:** M3 to M10. A sealed class for the thumb would look tidier and change nothing a player feels. No XState or other library.

## E. Considerations

`Session.init`, `Session.save`, `Stage.open`, `kit.js start/save/commit`, `shell.js` hide and leave handlers. The save format does not change: `finished` stays in the text for old saves and is ignored when it disagrees with the moves.

## F. Risks

Two tests describe today's behaviour on purpose: `aFinishedBoardIsKeptAndTheNextOneOpens` and `closingDuringTheReleaseLosesNothing`. Changing them changes a decision, so it is recorded as D-005 and Q-06, not slipped in. `Outlook` runs beside the game: a late answer must never touch the board.

## G. Depends on

Gameplay (D-006 decides what lost looks like), UI (what reopening shows), performance (background work).

## H. Questions

Q-01, Q-06.

## I. Accepted when

1. For every phase, closing and reopening gives either the same playable position or the finished picture, on web and Android.
2. No sequence of start, move, undo, restart, hide and reopen leaves a solved board in `play` with nothing in the air. Checked by a random test of at least 10,000 steps.
3. An `Outlook` answer that arrives after the moves have changed has no effect.

Tests needed: a table test over M1 x (hide, kill, recreate); the random test above; a stale-answer test.

## J. Priority and confidence

I1 and I2: first, small, high confidence. I3: high, medium effort, medium confidence because the design needs people. I4: high, small. I5: low.
