# 015. A small language of touches

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | M | NOT_STARTED. The owner's hands (Q-10) are needed to finish | Game feel | Audio, performance |

## 2. Objective

Pick up, aim, each skip, landing, undo and the release each have their own touch, made the way Android advises. Fixes F11.

## 3. Design to follow

Blueprint section 9. D-015. `game-feel.md` proposal 1. Research R2.

## 4. Depends on

004 COMPLETE (the undo touch, one for each step of a rewind). Q-10 before it can be COMPLETE.

## 5. Code (check before relying on it)

- `Senses.kt` `buzz(ms)` and `buzz(on, off, again)`; `Score.kt` (who asks for it); `Motor.kt`; `Speaker.kt` (hands it to the "Tarn senses" thread); `Silence`.
- `MotionTest.kt`, which compares milliseconds with `motion.json`. The web keeps milliseconds: `buzz` in `core.js`.

## 6. Steps

1. In `Senses`, replace both `buzz` functions with `touch(t: Touch)`, where `Touch` is an enum: PICK_UP, AIM, SKIP_1, SKIP_2, SKIP_3, LAND_SOFT, LAND, LAND_DEEP, UNDO, RELEASE.
2. `Score` decides:

   | When | Touch | Milliseconds in the web's record |
   |---|---|---|
   | A pile is picked up | PICK_UP | 5 |
   | The aim changes to a place it can land | AIM | 4 |
   | Each skip but the last | SKIP_1, then SKIP_2, then SKIP_3 for all later ones | none (new) |
   | Landing makes 2 or 3 stones | LAND_SOFT | 12, 14 |
   | 4 to 6 | LAND | 16 to 20 |
   | 7 or more | LAND_DEEP | 22, 24 |
   | One move taken back | UNDO | 6 |
   | The sun lifts | RELEASE | 12, 60, 18 |

   Check the milliseconds against `motion.json`. The test maps them through this table. A skip touch is not in the web's record, so the test counts them against the flights.
3. `Motor` performs. Three ways, chosen once when the app starts:
   - **Primitives** (API 30 for TICK and CLICK, 31 for LOW_TICK and THUD), if the motor supports all that are used. First values to try: PICK_UP low tick 0.4; AIM tick 0.3; SKIP tick 0.35, 0.5, 0.7; LAND thud 0.4, 0.6, 0.85; UNDO tick 0.5; RELEASE thud 0.5, then after 90 ms thud 0.8.
   - **Predefined** (API 29): tick for PICK_UP, AIM, SKIP and UNDO, click for LAND, heavy click for LAND_DEEP and RELEASE.
   - **Older, or a motor that can do neither:** today's landing pulse, and nothing else.
4. Make every effect before play starts. Nothing is made while playing.
5. A sound and its touch start in the same call, as now.
6. Two touches less than 50 ms apart: keep the stronger. This can happen when two piles land together.
7. Keep the phone's own touch setting as the only switch, with `USAGE_TOUCH`, and the check of the old setting under API 33.
8. In debug builds only, a hidden page that plays each touch by name, for the owner's five minutes. It does not ship in the release.

## 7. States

None. Everything stops when the app is hidden, as now.

## 8. Work with

The owner judges. Offer three questions: can you count the skips; is anything tiring; is anything missing.

## 9. Look up

`VibrationEffect.Composition`, `areAllPrimitivesSupported`, `createPredefined`, on the current SDK. Read the pages in R2 again.

## 10. Questions

Q-10.

## 11. Accepted when

1. With the screen covered, the owner counts the skips of a three-place move by touch, and says nothing is tiring.
2. With touch vibration off in the phone's settings nothing vibrates.
3. On API 26, 29, 30 and 31 or later the right way is chosen (test the choice with a stand-in motor; emulators have none).
4. Nothing is made during play, and there are no new late frames.

If the owner cannot try it, the task stops at IMPLEMENTED, and the tracker says "never felt".

## 12. Checks

Both test commands. `adb shell dumpsys vibrator_manager` after a move, to see what was asked for.

## 13. When done

Update `LOOK_MOTION_SOUND.md` (touch), `PORTING.md`, `CLAUDE.md` if the rule about vibration changes. Follow "Ending a session".
