# Gameplay

Role: senior gameplay designer.

## A. Assessment

The rule makes real decisions. The measured problem is time spent playing a lost board (F1), and the likely problem is the load of counting.

## B. Today

Pick a pile and one of four directions. A stone count is shown under piles of two or more. While a pile is held, reachable landings get rings and skips get numbers.

## C. Weaknesses

| # | Weakness | Severity |
|---|---|---|
| G1 | A mistake at move 2 shows at move 6 to 8. The player cannot connect the two, so they do not learn | High |
| G2 | Undoing back to a good position takes about five separate taps, with nothing to say when to stop | High |
| G3 | To look ahead, the player must add two heights and count from the landing. The game shows neither | Medium |
| G4 | Spires that do nothing (F3) | High |
| G5 | Finding another resting place is the replay idea, but nothing shows which were found | Medium |

## D. Proposals

1. **Honest light (G1).** While the board can be finished, the sunrise follows the joins as today. After a move that loses it, the sunrise holds where it was. After the *second* lost move a thin still ring appears round undo. When nothing can move, undo warms as today. The light is a gentle sign for those who look. The ring is the plain one, and it comes late enough that trying every move and watching for it is slow work.
2. **Hold undo (G2).** One tap takes back one move, as now. Held for 0.35 s, it goes on taking back a move every 0.22 s. With proposal 1 the light starts moving again when the board is alive.
3. **Count ahead (G3).** While a pile is held or picked, each place it can land shows the height the joined pile would have. The player still has to work out where that pile could go.
4. **Pieces that matter (G4).** A piece is only on a board if it changes the possible moves in at least 10% of the positions that can be reached.
5. **Marks of earlier finishes (G5).** On a board finished before, each place where its cairn has rested carries a small flat mark.

Not proposed: showing the second move ahead (does the puzzle for the player), a hint button, a "this move loses" warning before the move.

## E. Considerations

`Outlook` (tasks 002, 005); `Stage.goal`, `view.js goal()`; `LakePen.kt`, `count()` and `reach()`.

## F. Risks

- With proposal 1, trial and error becomes a way to play. For a calm game that may be right; for a puzzle lover it may spoil the point. Test it, and keep a switch in the developer build.
- Sums and skip numbers together may crowd a small board.

## G. Depends on

Art and animation (how held light looks), UI (undo), level design (4).

## H. Questions

Q-01.

## I. Accepted when

In the five-person test, median undos on boards 4 to 6 are 1 to 8 and nobody quits straight after a run of undos (the limits fixed in `docs/EVIDENCE.md`).

## J. Priority and confidence

2 and 4: highest, confident. 1: highest, medium confidence. 3: high, medium. 5: medium, confident.
