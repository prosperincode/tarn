# 006. Count ahead, and an aim that holds

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | S | READY | Gameplay | Game feel, art |

## 2. Objective

While a pile is held or picked, every place it can land shows how tall the joined pile would be. A thumb near a diagonal no longer flickers between two directions.

## 3. Design to follow

Blueprint section 3. D-008, D-009. `gameplay.md` proposal 3, `game-feel.md` proposal 2, `animation-vfx.md` proposal 4.

## 4. Depends on

Nothing. It touches the same files as 004 and 005, so do not start it while one of them is unfinished.

## 5. Code (check before relying on it)

- Web `view.js`: `drag`, `release`, `label`, `count`, `reach`, `step`, and where the standing counts are drawn before `reach`.
- Kotlin: `Thumb.drag`, `LakePen.kt` (counts, rings, step numbers), `BoardPicture.kt` (the plain board).
- `picture.json` holds what is drawn, `motion.json` the aim.

## 6. Steps

1. At each legal landing of the held or picked pile, draw the sum in place of that pile's own count, at the same spot (`label()`), with the same dark disc. A landing pile of one stone has no count today: it gets one while it is a landing.
2. The sum uses the count's size and ink, with the ring's brightness: full for the aimed one, 0.68 for the others. It comes and goes with the ring, with no movement of its own. When the pile is put down, the normal counts are back in the same frame.
3. The held pile keeps its own count.
4. If a sum and a step number would touch on a small board, the step number wins and the sum goes to the side place `label()` already knows. Check on 320 x 568 with a board five wide.
5. Aim: with no direction yet, the longer axis wins, as now. Once there is a direction, the other axis takes over only when it is at least 1.2 times as long. Turning round on the same axis is at once. Closer than 14, no direction.
6. The tick for a new aim comes only when the direction changes, as now.
7. Do the same in Kotlin, and in the plain board (`BoardPicture.kt`) for the sum.

## 7. States

None new. The aim depends on the previous aim, so it must be cleared with the hold.

## 8. Work with

Art: look at the stills. Accessibility: the sum is the number 017 will speak.

## 9. Look up

Nothing outside the project.

## 10. Questions

None.

## 11. Accepted when

1. Every shown sum equals the height after the move, for all legal moves on all path boards.
2. No number lies on another at 320 x 568 and 390 x 844, in the stills of the five fullest boards.
3. A thumb circling at 45 degrees with a wobble of 5 degrees either way keeps its direction. (New test in both languages.)
4. All straight drags in `motion.json` give the same moves as before.

## 12. Checks

Both test commands. `make_motion.js`: `picture.json` changes only in numbers over landings, `motion.json` only if a run drags near a diagonal. Stills held and picked, both lights. Read them in grey as well.

## 13. When done

Update `GAME_SPEC.md` (touch) and `LOOK_MOTION_SOUND.md` (numbers). Follow "Ending a session".
