# 010. Shores two and three: moss and spires

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | L | BLOCKED (Q-02) | Level design | QA |

## 2. Objective

Two more shores of chosen boards. Moss teaches a pile that waits. Spires teach lines that are closed.

## 3. Design to follow

Blueprint section 4. D-004. `progression-level-design.md`, D. What 009 found.

## 4. Depends on

009 COMPLETE with a pass. Q-02 answered (it says how many boards a shore has; ten is written below).

## 5. Code (check before relying on it)

The path list in `levels.js`, `tools/workshop.js`, `make_data.js`, `tests/boards.js`. `make_motion.js` and the tests pick boards by kind since 008: check that this is so for every run and test before taking old boards out. No other code should need to change.

## 6. Steps

1. Moss, `p201` to `p210`. 1: moss in the middle of a small board, every way works. 2 and 3: bring piles of the right height to it. 4 to 6: moss at an edge. 7: a rest. 8 to 10: a pile must stop on the way to be the right height. Six to nine stones.
2. Spires, `p301` to `p310`. 1: a spire blocks the obvious skip, and the board is small enough to see that. The spire changes the moves in at least 30% of positions there, and one of them is the first position. 2 to 4: one spire. 5 and 6: two. 7: a rest. 8 to 10: two or three, with a tall pile standing. Seven to nine stones.
3. Each shore starts easier than the last board of the shore before, rises, and rests at 7.
4. A third or more start with a taller pile. Half the moves of the stored answers go further than one place.
5. Each board gets its sentence. If nobody can write it, take another board.
6. Play all twenty. One honest line for each in the tracker.
7. Take out the old boards `p901` onwards that teach moss or spires, and their excuses.
8. Make the data again. The recorded runs with moss and spires now play other boards, so they change as a whole. Before that, run the Kotlin tests on the old data: they must pass.

## 7. States

Finished boards of the old kind keep their data, but no tile. Nothing reads them.

## 8. Work with

Art, about tall piles in front. Engagement, about where the shore ends.

## 9. Look up

Nothing outside the project.

## 10. Questions

Q-02.

## 11. Accepted when

1. All boards pass `tests/boards.js` without excuse.
2. No two boards on the path are the same turned or mirrored.
3. By the workshop's numbers difficulty rises within a shore and falls at the start of the next.
4. All can be solved by drag and tap.

## 12. Checks

Both test commands. Play in the browser, and the first and last board of each shore on an emulator.

## 13. When done

Update `GAME_SPEC.md`. If this cannot be done well in one session, stop after shore two, and say so. Follow "Ending a session".
