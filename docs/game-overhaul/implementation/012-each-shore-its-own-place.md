# 012. Each shore its own place

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | L | NOT_STARTED. The owner chooses (Q-03) after step 2 | Art | Performance, architect |

## 2. Objective

One lake, five places to stand on it: own hills and a small lean in the hour, so that an album of fifty does not look alike.

## 3. Design to follow

Blueprint section 6. D-012. The table in `art-direction.md`, proposal 2.

## 4. Depends on

009 and 011 COMPLETE: all five shores exist and no `p9…` board is left. **Q-03 answered after seeing stills.** So: do steps 1 and 2 first, show them, set BLOCKED, and wait. If the answer is B, take the trial out and close the task as not wanted.

## 5. Code (check before relying on it)

- Web: `lake.js` `shore(seed)`; `view.js` `shoreOf()` and `LOOK.shore`; `art.js` `LIGHTS`, `LOOK`; `keepData()`.
- Kotlin: `Hills.kt` `hills()` (no seed today), `Light.kt` (moments), `LakePainter.kt`, `LakeChip.kt` (sends the hills to the graphics chip), `Keepsake.kt` (text form), `Studio.android.kt`.
- `make_motion.js` records the hills of `shore(0)`.

## 6. Steps

1. Web first, behind a switch: five sets of hill numbers (height, steepness, near wood, gap at the sun) and five leans. A lean is a small shift of the existing colours at each of the three moments, at most 6% in any channel, plus mist. Shore 1 is exactly today's.
2. Make stills: five shores, both lights, at the start, the middle and the finished picture, side by side on one page. Show the owner. Ask Q-03.
3. After a yes: the shore comes from the board's key (`p2xx` is 2). Daily, endless and bonus are shore 1.
4. The hills are changed while the new board's stones are still under water, in the moment the view comes back up. No hard cut: fade the hills over 0.6 s. With less motion, change at once.
5. `Keepsake` gains the shore. A picture without one is shore 1. The album draws each picture with its own.
6. Kotlin: hills by shore, made ahead on the drawing thread, all five at start if it takes under 30 ms, else when "Next" is shown. Nothing is made during play.
7. Contrast of every mark (counts, rings, words, undo) on every shore and light: no worse than today's figures in `EVIDENCE.md`. If one is, reduce the lean, not the mark.
8. `picture.json` gets the hills of all five shores and one picture for each.

## 7. States

Which shore is shown is a property of the board, never saved on its own.

## 8. Work with

Performance: time and memory of five hill pictures. Audio: 022 uses the same shore number.

## 9. Look up

Nothing outside the project.

## 10. Questions

Q-03.

## 11. Accepted when

1. Five finished pictures side by side can be told apart, and a fresh reader says it is one lake.
2. Shore 1 is the same as before, value for value.
3. Old pictures still open.
4. No late frame at the change of shore, `speed` build.
5. Contrast as in step 7, written down.

## 12. Checks

Both test commands, contrast script, stills in both lights, `gfxinfo` over ten changes of board. Regression: saving and sharing a picture, lost graphics (turn the screen off and on).

## 13. When done

Update `LOOK_MOTION_SOUND.md`. Follow "Ending a session".
