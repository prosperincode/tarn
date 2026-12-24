# 011. Shores four and five: quartz and the ring

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | L | BLOCKED (Q-02) | Level design | QA |

## 2. Objective

The last two shores. Quartz teaches a pile nobody can land on. The ring teaches where, not only how.

## 3. Design to follow

Blueprint section 4. D-004. `progression-level-design.md`, D.

## 4. Depends on

010 COMPLETE. Q-02. If the owner chose five shores of six, the numbers below shrink in proportion. If 100, this task is split first, by adding tasks to the tracker.

## 5. Code (check before relying on it)

As 010.

## 6. Steps

1. Quartz, `p401` to `p410`. 1: quartz that must move first, and little else to do. 2 to 5: it moves in time. 6: a rest. 7 to 10: keep it free until the end, one or two spires allowed. Seven to ten stones.
2. The ring, `p501` to `p510`. 1: two easy finishes, only one of them in the ring. 2 to 5: the ring alone. 6: a rest. 7 to 9: the ring with one other piece. 10: everything together, 12 stones, the hardest on the path. Seven to twelve stones.
3. The rules of 010, steps 3 to 6, hold here too. A ring board has one resting place, by its nature.
4. The ring "matters" if, without it, the board could also be finished somewhere else. Measure it that way in `tests/boards.js`.
5. The final board should be a fine ending: play the best five candidates and say why the winner won.
6. Take out the last old boards and the list of excuses.
7. Make the data again, with the care of 010, step 8. The run that goes from the last path board to endless follows the new last board.

## 7. States

After the last board comes endless, as now.

## 8. Work with

Engagement: what the last board's end line says is unchanged. No banner, no "completed".

## 9. Look up

Nothing outside the project.

## 10. Questions

Q-02.

## 11. Accepted when

As 010, and: no `p9…` key is left anywhere, `tests/boards.js` has no excuses, and the last board can be solved from its first position in the picture at 320 x 568 without a hidden pile.

## 12. Checks

As 010. Also time `Outlook` on the last board: 12 stones.

## 13. When done

Update `GAME_SPEC.md` and the board count in the documents. Follow "Ending a session".
