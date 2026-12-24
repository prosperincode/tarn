# 004. Hold undo to go back

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P1 | M | NOT_STARTED | Game feel | Animation, audio |

## 2. Objective

A tap takes back one move, as now. Holding goes on taking moves back, one after the other, until the thumb lets go.

## 3. Design to follow

Blueprint sections 3 and 8. D-007. `gameplay.md` proposal 2, `game-feel.md` proposal 3, `animation-vfx.md` proposal 1.

## 4. Depends on

001 COMPLETE (it changes the same functions).

## 5. Code (check before relying on it)

- Web: `kit.js` `undo`, `rebuild`, `bottom` (draws the button and adds `undo` to `btns`), the press handling that reads `btns`; `view.js` `undo`; `shell.js` keyboard undo.
- Kotlin: `Stage.undo`, `tick`, `cancel`, `Flight`; `TarnApp.kt` `Undo` (a `clickable` canvas); `Score.undo`.
- `tools/make_motion.js` `record`, `MotionTest.kt`.

## 6. Steps

1. Give both stages `undoDown()` and `undoUp()`, on the game's own clock. `undoDown` starts counting. If `undoUp` comes before 0.35 s, one move is taken back, at that moment. In the app this is what a tap does today. On the web undo comes when the button is pressed (`down()` calls `button(id)`), so there it now comes when it is let go: a small, meant change. If 0.35 s pass, the first move is taken back then, and another every 0.22 s until `undoUp`, or until no move is left.
2. In a rewind each pile glides home in 0.22 s with a low arc, so the next leaves as it lands. A single undo keeps today's glide. Never more than three piles in the air: finish the oldest at once if there would be a fourth.
3. With less motion, moves change every 0.22 s without gliding.
4. Letting go stops it at once. A glide already started may land.
5. The rewind ends by itself when: the thumb slides 24 dp or more off the button, the game is covered or hidden, the phase changes, the board changes.
6. Sound: the present undo sound each step, a little softer each time, never under half. Vibration: the present undo buzz each step.
7. The dawn follows `goal()` as now, so it goes back by itself.
8. Kotlin button: `pointerInput` for down, up and cancel, with a semantics `onClick` that takes back one move, for TalkBack. Focus and the Enter and Space keys come from `clickable` and would be lost: add `focusable()` and `onKeyEvent` for them. Keep `enabled` (no moves, no undo) for all three ways. Keep the ripple-free look and the 60 dp size.
9. The web's play log counts every move taken back as one undo, as today, and counts holds in a field of their own.
10. Add a run to `make_motion.js`: eight moves, hold until five are taken back, let go in the middle of a glide, tap once, play on. Replay it in `MotionTest`.

## 7. States

One small machine: idle, waiting (0 to 0.35 s), rewinding. It lives in the stage, not in the button. Allowed only in play. Pressing a pile while rewinding is ignored. Undo from a second pointer is ignored. The winning move can still be taken back until everything holds still, by tap or by hold.

## 8. Work with

Audio for step 6. UI for the touch area.

## 9. Look up

Compose `pointerInput` with `awaitEachGesture`, and how focus, keys and semantics `onClick` are given to an element without `clickable`.

## 10. Questions

None.

## 11. Accepted when

1. A tap takes back one move when it is let go. In the app that is as before, frame by frame. On the web only the moment differs.
2. Holding on board 16 with eight moves empties it in about 1.9 s, and letting go stops it within one frame.
3. Rules and picture agree after any mix of holding, tapping, dragging and hiding: extend the random test.
4. TalkBack's activate gesture, and Enter and Space with undo in focus, take back one move.
5. Web and Kotlin match frame by frame in the new run.

## 12. Checks

Both test commands. In the browser and on an emulator, hold with a real long touch (`adb shell input swipe x y x y 2000`). Repeat the brightness check of `EVIDENCE.md` over a full rewind: no flashing. Regression: undo in flight, restart, undo of the winning move.

## 13. When done

Update `LOOK_MOTION_SOUND.md` and `GAME_SPEC.md` (undo). Write in the tracker which runs in `motion.json` changed. The recorder calls `undo()` directly, so only the new run should. Follow "Ending a session".
