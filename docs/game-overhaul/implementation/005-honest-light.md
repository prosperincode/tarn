# 005. Honest light

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P1 | M | NOT_STARTED | Gameplay | Art, animation, performance |

## 2. Objective

The sunrise moves on only while the board can still be finished. A player who goes on in vain gets a second, plain, quiet sign. Fixes F1 and F2.

## 3. Design to follow

Blueprint sections 3, 8 and 16. D-006, D-017. `gameplay.md` proposal 1, `art-direction.md` proposal 1, `animation-vfx.md` proposals 2 and 3, `state-machine-audit.md` I3 and I5.

## 4. Depends on

002 and 004 COMPLETE. Nothing from the owner: Q-01 was answered on 24 December 2026 with A, the light and then the ring. Build everything below.

## 5. Code (check before relying on it)

- Web: `view.js` `goal`, `start`, `tick`, `takeBack`; `kit.js` `undo`, `rewind`, `takeBack`, `commit`, `later`, `stuck`, `glowU`, `bottom`; `shell.js` `EXP` (the switches `sign` and `early`).
- Kotlin: `Stage.goal`, `progress`, `glow`, `tick`, `takeBack`, `rewind` (since 004 a move is taken back in these two places); `Session.stuck`; `TarnApp.kt` `Undo`, `MakeAhead` (how background work is started).
- `Outlook` from 002.

## 6. Steps

1. The stage keeps `lostAt`: how many moves had been made when the board first became unwinnable, or none. It is worked out from answers, never saved.
2. After each move, if `lostAt` is none, ask `Outlook.canFinish` in the background about the new position. Every question carries the board and its moves. When the answer comes, throw it away unless both still match. "Unknown" and "yes" leave `lostAt` as it is. "No" sets it. An undo or restart to before `lostAt` clears it. When a board is opened again with moves already made, ask about each position from the first move until one is lost.
3. `goal()` counts joins up to the last position that could still be finished: `min(moves, lostAt - 1)`. The sun eases to that value with today's curve. It holds. It does not darken or change colour, and does not go back except as in step 4.
4. So that the sun does not climb and then come back, it waits for the answer before moving on, for 0.5 s at most. **A late "no"** (after 0.5 s, on the hardest boards) sets `lostAt` all the same, and the sun eases back to its place with the same curve. That is the one case where it goes back without an undo. Count how often it happens over random play on all stored boards; if more than 1 move in 100, answer faster before going on.
5. From the second lost move on (`moves - lostAt >= 1`) and while a move is still possible, a thin ring stands round the undo button: 1.5 dp, the button's own ink at 0.55, 5 dp outside the disc, fading in over 0.6 s, then still. It fades out in 0.3 s when the board can be finished again. When no move is left, the present warm glow takes over and the ring goes.
6. Nothing else says it: no sound, no vibration, no text on the screen. For a screen reader, undo's state says "This cannot be finished from here" with the ring, and "No move is left" as today.
7. Web: the worker is the game's own loop, a few hundred positions a frame, so nothing stalls. (From 002: `walk` in `outlook.js` can be stopped but not gone on with, so asking again starts from nothing. Make it keep its `seen` and `todo` between frames first, without changing its order or counts.) Kotlin: one background thread, one question at a time, cancelled when a newer one comes. Give it `sim.copy()`, made on the main thread: `Session.sim` changes in place. The stage receives the answer through a function it is given, so tests can answer at once, late or never.
8. Replace the developer switch `early` with one switch for this behaviour, on by default, so the owner can compare. Take out the unused key in `later()`.
9. `make_motion.js`: answers arrive after a fixed six frames. **This moves the dawn in every recorded run,** by the same few frames: `progress` in `motion.json`, and the light in `picture.json`. Nothing else in them may change. Write a script line that shows it. Add a run on the board of step 10 in which the light holds, the ring comes, and undoing brings the light on.
10. The test board: before starting, copy old board 12 (index 11 of `levels.js` at commit `b7ca4c0`) into the tests as a board of its own, because 008 may have moved it. "Always the tallest" loses on it with 1 and 8 stones left.

## 7. States

A new state beside play, never shown as text: open, lost, unknown. It never blocks a move. A late answer has no effect. The winning move always gives the full light. In hush, release and keep it is ignored.

## 8. Work with

Art looks at stills of held light and the ring in both lights. Performance checks step 7 on the phone build.

## 9. Look up

Cancelling a running computation in Kotlin coroutines (`isActive`, `ensureActive`).

## 10. Questions

None open. Q-01 is answered: A. Do not ask it again.

## 11. Accepted when

1. On the test board of step 10, building the tallest pile every time no longer raises the sun after the board is lost.
2. No sun and no ring says "lost" on a board that can be finished: checked over all stored boards with random play and full charts.
3. A late, missing or unknown answer never changes a move, and never leaves the light wrong once the next answer comes.
4. The ring can be seen in both lights with the colours taken away, contrast at least 3 to 1 against the water behind it.
5. No late frames caused by asking (compare `gfxinfo` with the switch on and off, `speed` build).

## 12. Checks

Both test commands, with a new test for stale answers. Stills: open, held, ring, stuck, in both lights at 390 x 844 and 320 x 568. The brightness check of `EVIDENCE.md`. Regression: resume a lost board; undo by holding from lost to open.

## 13. When done

Update `LOOK_MOTION_SOUND.md`, `GAME_SPEC.md` ("The sign that you are stuck") and the worry in `game.js` notes. Follow "Ending a session".
