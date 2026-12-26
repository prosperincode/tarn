# 027. Ads between boards

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | M | BLOCKED (Q-14) | Architect | UI, QA |

## 2. Objective

After ten finished boards a full-screen ad comes now and then on the finished picture, before its buttons, and never anywhere else.

## 3. Design to follow

Blueprint 13.3, 13.8 and 13.9. D-022, D-005.

## 4. Depends on

026. A task that is IMPLEMENTED and lacks nothing but the Play Console or AdMob counts as done here (`DEPENDENCIES.md`).

## 5. Code (check before relying on it)

`Stage.kt` (`KEEP`, `phaseTime`, `SHOWN`), `End` in `TarnApp.kt`, `Offers.kt`, `BoardItems.kt`.

## 6. Steps

1. Read Google's two pages on full-screen ads again on the day.
2. Whether an ad is due is asked once, when the finished picture begins. "An ad comes next" stands where the buttons will be.
3. At 2.5 s the ad, if nobody has left the picture. Afterwards the buttons, with their wait.
4. "Play without ads" under the buttons, right after an ad (if the owner agreed to point 3 of Q-14).
5. The consent form of 13.2 in the same place, at the tenth board. Loaded apart from being shown: not there within 2.5 s, it waits for the next picture, and never comes over a board.
6. Ads are loaded while a picture or a sheet stands, and one right after the app opens, on another thread. Never otherwise during play.

## 7. States

Left by the bar at the top, by "home", by a call, by the back gesture, in each of the 2.5 seconds. The app ended during the ad. A finished board opened again. A tap that jumps to the end of the sunrise. Less motion.

## 8. Work with

UI, QA. The owner for every sentence that differs from 13.8.

## 9. Look up

Google's ads policy and AdMob's pages on full-screen ads (R25, R26). How long a loaded one may be kept.

## 10. Questions

Q-14, before starting.

## 11. Accepted when

1. Each condition of 13.3 alone holds the ad back, seen in a test and once on an emulator.
2. Without an ad the finished picture is the same as before, to the frame, in the recorded data.
3. Never two within 120 s, never on opening, on undo or on "Again".
4. A film of an emulator shows no frame of the next board, and no button, before the ad.

## 12. Checks

Both test commands. `make_motion.js` gives the same files.

## 13. When done

Update `GAME_SPEC.md` ("One board from start to finish") and `LOOK_MOTION_SOUND.md`. Follow "Ending a session".
