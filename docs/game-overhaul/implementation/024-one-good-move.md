# 024. One good move, when asked

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | M | BLOCKED (Q-14) | Gameplay | UI, architect |

## 2. Objective

A button beside undo shows one move after which the board can still be finished. Without ads so far: three free ones in the app, and no limit on the web.

## 3. Design to follow

Blueprint 13.5 and the sentences in 13.8. D-022, D-017, D-014.

## 4. Depends on

023.

## 5. Code (check before relying on it)

`Outlook.kt` and `outlook.js`; `Stage.hint()`, `Oracle`, `Hope.kt`, `Seeker` in `TarnApp.kt` (**a trap:** it drops the older question when a new one comes, and `Hope` does not ask the same position again. A hint needs its own way to ask, or it silences the honest light); `hint()` in `kit.js`; `Undo` in `TarnApp.kt`; `Reading.kt`.

## 6. Steps

1. In both languages: which move to show. The stored answer while the player is on it, else the first move with a certain yes. The web first, then Kotlin, held together by `outlook.json`.
2. In the app it is worked out on another thread, in slices on the web, and is forgotten when the board or the moves change.
3. The ghost thumb takes a move to show, not only the stored answer.
4. The button, right of undo. Look at 320 x 568, at twice the text size, in both lights, and in wide windows with the end line aside.
5. The three answers that cost nothing: lost, no move left, not known.
6. `Offers.kt` has `hints` and `takeHint()`. That one hint belongs to one position, also after the app was closed, is not there yet. The free hints are counted down, and an earned one is written down before it is shown. While the switch of 023 is off, which it is until 026, nothing is counted and every hint is free.
7. A screen reader hears the move as `Reading.kt` words it.

## 7. States

Asked while a pile is in the air, while undo is held, in the hush: the button does nothing. Asked twice: one answer. Asked again in the same position, also after the app was closed: the same thumb, and nothing is spent. Closed while it is worked out: nothing was spent.

## 8. Work with

UI, architect. The owner for every sentence that differs from 13.8.

## 9. Look up

Nothing outside the project.

## 10. Questions

Q-14, answered 26 December 2026: yes to all.

## 11. Accepted when

1. On every stored board, from random positions, the move shown leaves a board that can still be finished, or none is shown.
2. Undo stands where it stood. No number, pile or ring is covered at 320 x 568.
3. No frame waits for the answer.
4. Nothing is spent when no move is shown.

## 12. Checks

Both test commands. The new button seen in the browser and on an emulator.

## 13. When done

Update `GAME_SPEC.md`, `PORTING.md`, `LOOK_MOTION_SOUND.md`, and `CLAUDE.md` if a tool changed. Follow "Ending a session".
