# UI and UX

Role: mobile UI and UX designer.

## A. Assessment

Quiet, clear and mostly right. One thumb reaches undo and the end buttons. The boards sheet works for 16 boards and will not for 50.

## B. Today

Three bar buttons at the top, undo at the bottom, a boards sheet, a picture sheet. Buttons 48 to 60 dp. Text grows with the phone's setting and shrinks to fit when it must.

## C. Weaknesses

| # | Weakness | Severity |
|---|---|---|
| U1 | A screen reader finds no stones (F8) | High for those affected |
| U2 | Older daily, endless and bonus pictures vanish from the album (F10) | Medium |
| U3 | A missed daily cannot be played, although the sheet says missing one does not matter | Low |
| U4 | Unfinished boards are empty tiles. With 50 they become a wall | Medium |
| U5 | The end line lies on the cairn's reflection, and its contrast changes with the picture | Low |
| U6 | Wide screens have plain bands at the sides (F9) | Medium |
| U7 | Sound can be turned off in the game; vibration only in the phone's settings | Low |

## D. Proposals

1. **Play without seeing (U1).** Each pile is an item: "3 stones, row 2, column 4. Mossy." Its actions are its legal moves: "Skip right to a pile of 2, making 5". After each move the result is spoken once. When a board is lost, stuck or finished, that is said too, following the same rules as the light.
2. **The path as shores (U4).** One row of ten small tiles per shore with its name. Shores the player has not reached are folded but can be opened: nothing is locked.
3. **An album that keeps everything (U2):** a "More" tile opens the full list, newest first.
4. **Days (U3):** a month at a time. Any past day can be played. No count of missed days, no streak.
5. **End line (U5):** a soft shade behind it when the measured contrast falls under 4.5.

U7 stays as it is: one more switch is one more thing to read. The phone's own setting is respected.

## E. Considerations

`Sheet.kt`, `Session.album`, `TarnApp.kt`. The board's items are invisible Compose boxes placed from `Layout`, changed only when `turn` changes, so frames still never recompose.

## F. Risks

Invisible items must not steal touches from the board. A month view can feel like a duty: keep it plain.

## G. Depends on

Shores (level design, art), count ahead (the spoken sum is the same number).

## H. Questions

None that block.

## I. Accepted when

Boards 1 to 3 of the first shore can be finished with TalkBack and the screen covered. Every finished board can be found again in the album. Everything fits at 320 dp wide with text at twice the size.

## J. Priority and confidence

1: high, confident in need, medium in detail. 2 and 3: high once the path grows. 4 and 5: medium.
