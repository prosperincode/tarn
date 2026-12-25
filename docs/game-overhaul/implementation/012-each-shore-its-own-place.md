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

011 COMPLETE: all five shores exist and no `p9…` board is left. **Q-03 answered after seeing stills.** So: do steps 1 and 2 first, show them, set BLOCKED, and wait. If the answer is B, take the trial out and close the task as not wanted.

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

**Done on 25 December 2026: steps 1 and 2.** The trial is on with `LOOK.shore = 'five'`, and off as the game stands.

- `lake.js` `PLACES`: the hills of shores 2 to 5. `hills()` is the old code and still makes shore 1. No hill is taller than .205, because the shader stops looking for hills at .21.
- `art.js` `LEAN`: how far each colour leans, the same at all three moments and in both lights. `light(name, p, shore)`. The most is 15 of 255.
- `view.js` `bank()`: 0 to 4, from the `shore` of the path entry, not from the digits of the key. Not `place()`: `kit.js` has that name already, and taking it opens the wrong boards. `keepData()` adds `shore`, but not for shore 1.
- The shaders are unchanged, so Quartz has no higher clouds than the others, and Moss has a greener mist but not more of it. Both would need a new number in the shader.
- The flat version (no WebGL) takes the lean but not the hills.
- Readability at the start of one board for each shore, the same places measured on today's lake and in the trial. The counts are the same within 0.1. Empty places, middle value, first light: Moss 3.6 to 3.4, Spires 3.9 to 4.0, Quartz 4.1 to 3.9, The ring 3.9 to 3.8. Moonrise: Moss 6.6 to 6.4, Spires 6.9 the same, Quartz 7.0 to 6.8, The ring 6.9 to 6.6. **Step 7 asks for no worse than today, so after a yes the lean of the water has to be a little less.** Measured in another way than the figures in `EVIDENCE.md`, so the two cannot be compared.

**Done on 25 December 2026, after the owner's yes: steps 3 to 8**, on the web and in the app. What is now true is in `LOOK_MOTION_SOUND.md`, "Five shores". Where it differs from the steps or from the trial above:

- The picture keeps five parts, one for each shore, that add up to 1. Hills and colours are the sum of the parts, and one shore alone goes through untouched. So an interrupted change goes on from what is on screen. `parts` in `view.js`, `shores` in `Stage.kt`.
- A stone waits for the hills on every way to another shore, not only after Next.
- The clouds are the same on every shore. In the trial they were not.
- The hills are made once, on the drawing thread, before the first picture, all five.
- A picture stores the number of its shore as the path has it, 2 to 5. Text in the app: `dawn:3 ...`.
- The leans are the trial's with light taken away until nothing is harder to read (R19). `PLACES` is unchanged.
- `picture.json` has the hills of all five, the leans and one finished picture for each.

Of section 11: 1 to 3 and 5 are met. **4 was not shown.** On an emulator, `speed` build: ten changes of shore and then ten boards on the same shore had 170 late frames of 887 and 109 of 946. Taken in turn, three of each before the computer got busy again, they had 39 of 281 and 44 of 280. So there is no clear cost, but an emulator is always late now and then, and only a phone can show "none". That is in 019, step 2.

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
