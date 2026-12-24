# 007. The board workshop

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P1 | M | NOT_STARTED | Level design | QA |

## 2. Objective

A tool that turns one idea ("two spires, 7 stones, a tall pile standing") into a short sheet of good candidates with their numbers and a picture of each, so that a person or an agent can choose.

## 3. Design to follow

Blueprint section 4. D-004. `progression-level-design.md`, rules 1 to 6.

## 4. Depends on

002 and 003 COMPLETE.

## 5. Code (check before relying on it)

- `tools/make_levels.js` (`rate`, `ends`, the plan of 16 slots). It stays as history until 008 replaces the boards, then goes.
- `rules.js` `make` with `start` (tallest pile that may stand at the beginning, piles over it are taken apart), `trim`, `solve`; `outlook.js` `chart`; the spire placing from 003.
- New: `tools/workshop.js`, and a shared file for the measures if `tests/boards.js` needs them too.

## 6. Steps

1. Command: `node tools/workshop.js idea.json`. The idea gives size, stones, pieces, tallest starting pile, wanted difficulty, seed range and what the board must show.
2. For each candidate work out:
   - *how early a random player loses* (400 games, seeded), and how often they win;
   - *how many first moves keep the board alive,* out of how many;
   - *the narrowest point:* the smallest share of living moves along the stored answer;
   - the share of positions each piece changes;
   - the number of resting places, how many moves of the stored answer go further than one place, the tallest starting pile, positions in all.
3. Drop candidates that break rule 1 (idle pieces) or rule 2 (the same as an existing board when turned or mirrored). Rules 4 and 5 are about a whole set, so print their numbers for each candidate, and for the path so far. Compare without spires, so a board that differs only by spires is refused too (that was board 8).
4. The stored answer: choose, among the answers found, one with many long moves, because it is what hints and tests play.
5. Write one HTML sheet, outside `game/`, with the best 12: a small top view, the numbers, and the text of the board to paste. It opens from disk without a network.
6. Move the checks shared with `tests/boards.js` to one place.
7. Try it on the first ideas of shore 1 and on one spire idea. Keep the command, not the output, in git.

## 7. States

None.

## 8. Work with

Level design tells whether the numbers put known boards in a sensible order: the 16 old boards, sorted by the difficulty measure, should rise roughly as they do now, with board 12 as the breather.

## 9. Look up

Nothing outside the project.

## 10. Questions

None.

## 11. Accepted when

1. For five different ideas the tool finds 12 candidates each in under a minute an idea.
2. Same idea and seeds, same sheet.
3. It refuses the old boards 7 and 8 as a pair, and the old board 8 for its idle spire.
4. The numbers of three candidates have been checked by hand or by a second method.

## 12. Checks

`node tests/run.js`. Look at the sheet in the browser. Play one candidate through `__lab`.

## 13. When done

Describe the tool in `CLAUDE.md` in two lines. Follow "Ending a session".
