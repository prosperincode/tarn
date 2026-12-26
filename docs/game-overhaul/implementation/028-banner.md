# 028. The banner

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | M | BLOCKED (Q-14) | UI | Architect, QA |

## 2. Objective

A strip with an ad under the lake, from the eleventh board on, where the board keeps its size. It can be taken out with one switch.

## 3. Design to follow

Blueprint 13.4 and 13.9. D-022. Point 1 of Q-14: if the owner said no, this task is closed as not wanted.

## 4. Depends on

027. A task that is IMPLEMENTED and lacks nothing but the Play Console or AdMob counts as done here (`DEPENDENCIES.md`).

## 5. Code (check before relying on it)

`TarnApp.kt` (the outer `BoxWithConstraints`, `foot`), `LakeSurface.android.kt`, `Layout.kt` (not to be changed), `Sheet.kt`.

## 6. Steps

1. Read Google's pages on banners again on the day, and which sizes the library offers.
2. The strip as a neighbour of the game's window, not on top of it. The game gets the rest of the window as its size.
3. Whether there is one is decided when a board opens, by one function that is tested: loaded, eleventh board, not paid, and a place 48 dp wide or more on a board six rows high.
4. It goes at once when the payment comes through.
5. How often Google renews it is set in AdMob: a line for the owner, with the longest time on offer as a start.
6. Late frames, ten minutes with and without it, in the `speed` build. An emulator tells little: the rest is for 019.

## 7. States

It loads in the middle of a board: it waits for the next one. The window changes its size: folded, split. The network goes. A sheet is open.

## 8. Work with

Architect, QA. The owner for every sentence that differs from 13.8.

## 9. Look up

Banner sizes in GMA Next-Gen and the lowest height they may have. Google's advice on banners in games (R26).

## 10. Questions

Q-14, before starting.

## 11. Accepted when

1. Undo and the ad lie 32 dp apart or more, measured in a picture.
2. Nothing moves during a board, seen in a film, except when a payment comes through.
3. At 320 x 568 there is no strip. At 360 x 640 no place is under 48 dp.
4. With the switch off there is no trace of it.

## 12. Checks

Both test commands. Pictures at 320 x 568, 360 x 640, 360 x 800, 412 x 915 and a tablet, in both lights.

## 13. When done

Update `GAME_SPEC.md` and `LOOK_MOTION_SOUND.md`. Follow "Ending a session".
