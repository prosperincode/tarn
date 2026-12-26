# 017. Play without seeing

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | M | NOT_STARTED | UI and UX | QA |

## 2. Objective

The board can be played with TalkBack. Fixes F8.

## 3. Design to follow

Blueprint section 7. D-014. `ui-ux.md`, proposal 1. Research R5.

## 4. Depends on

001, 005 and 006 COMPLETE.

## 5. Code (check before relying on it)

`TarnApp.kt` (`Touch`, `Lake`, `Undo`, `End`, and the box that hides the game from a screen reader under a sheet); `Layout.kt` (places in dp); `Stage` (`turn`, `phase`), `Session`, `Sim.land`. New: `BoardItems.kt` in `ui`, and the sentences as plain functions in `shared` so they can be tested.

## 6. Steps

1. Over the lake, one invisible item for each standing pile, placed from `Layout`, at least 48 dp each way or as large as the place allows, in reading order: rows from the back to the front, left to right.
2. It says: "3 stones, row 2, column 4", then "mossy, stays where it is", "quartz on top, nothing can land on it", "in the ring", and, on a place that is marked, "rested here before" (moved here from 014; the places are `rested` in `Session`, taken when the board opens). Spires and the empty ring place are items too, without actions.
3. Its custom actions are its legal moves: "Skip right to a pile of 2, making 5". A pile with none says "cannot move now". A plain activate on a pile does nothing but read its moves again.
4. Playing an action uses the same way in as a tap: `Stage.send`. No second road into the rules.
5. After a move, one polite spoken line: "5 stones, row 2, column 1." After the last: the end line. When undo gets its ring or its glow: the words from 005 or "No move is left".
6. After a move the reader's focus goes to the pile that was made.
7. The items change only when `turn` changes. They take no touches: check that dragging still works with TalkBack off, and that frames do not recompose.
8. In release, nothing to focus. In keep: the end line first, then the buttons, then "Picture of a cairn of 9 stones".
9. Board start: "Board, *n* piles. Bring all stones to one pile." once.

## 7. States

Items exist only in play. During a flight the rules are already ahead, so the items show the new position at once.

## 8. Work with

Gameplay for the words: they say what is, never what to do.

## 9. Look up

`customActions`, `traversalIndex`, `liveRegion` and moving accessibility focus in the Compose version used here. The last has changed before: check it.

## 10. Questions

None.

## 11. Accepted when

1. The first three path boards can be finished with TalkBack and the screen covered. With TalkBack on an emulator, driven by its own gestures; by the owner if they wish. The tracker says which.
2. The accessibility dump lists every pile with its height, and its actions equal `Sim.moves()`.
3. No change in frames or touch with TalkBack off.
4. The sheet, the picture and the buttons read sensibly in order.

## 12. Checks

Both test commands, with tests of the sentences for each kind of pile. `adb shell uiautomator dump`. `gfxinfo` before and after.

## 13. When done

Update `PORTING.md` and `EVIDENCE.md`. Follow "Ending a session".
