# 008. The first shore, and names that last

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P1 | L | NOT_STARTED | Level design | Architect, engagement |

## 2. Objective

Ten chosen boards that teach "height is distance" without a word, under keys that never change meaning. Fixes F4, F5 for the first shore, and T2 of `technical-architecture.md`.

## 3. Design to follow

Blueprint section 4, the first shore. D-002, D-003, D-004. `progression-level-design.md`, D. `player-engagement.md`, proposal 1. `art-direction.md`, proposal 3 (tall piles in front).

## 4. Depends on

001, 003, 007 COMPLETE. Q-07 default in use.

## 5. Code (check before relying on it)

- Web: `levels.js` (`TARN_LEVELS`, a list), `game.js` (`levels`, `hero: 6`), `kit.js` `specOf`, `start` (`'p0'`), `after`, `nextPath`, `hint` (`+this.key.slice(1) > 1`), `bot` (film mode counts through the list by number); `shell.js` `boards()` (`def.levels.map`); `gesture` in `view.js`; `tests/run.js` (`+p.key.slice(1)`).
- Kotlin: `PathBoards.kt` (written by hand today), `Session` (`"p0"`, `after`, `album`, `boardOf`), `Stage.hint` and `hints`, `Sheet.kt` (labels), `GoldenTest`, `MotionTest`, `PlayTest`.
- `tools/make_data.js` (003), `make_motion.js` (uses `p0`, `p1`, `p2`, `p5`, `p6`, `p15`), `make_outlook.js`, `tests/reference_port.py`.

## 6. Steps

1. **Keys.** The path becomes an ordered list of entries: key, board, and the sentence saying what it is for. `p101` to `p110` are shore 1. The sentence is for makers, never shown. Everything that today counts with an index walks this list: next, first unfinished, the sheet, tests. A tile shows shore and place through the list, not by cutting the key.
2. **The old boards** 5 to 16 stay for now behind the first shore, as `p901` to `p912`, except old board 8. They are only a stop-gap: 010 and 011 take them out. They need not pass the quality rules, and `tests/boards.js` lists them by key as excused, so the excuse goes when they go.
3. **Kotlin's list is written by a tool.** `make_data.js` writes `PathBoards.kt` too, with a first line saying so. Add it to the "never edit by hand" line in `CLAUDE.md`.
4. **Choose ten boards** with the workshop. What each must do:

   | # | It is for | Stones, about |
   |---|---|---|
   | 1 | One move of one place, one of two. Cannot go wrong | 3 |
   | 2 | A pile of two is already standing. The first move is two places | 4 |
   | 3 | The pile you land on becomes the next one to move | 4 to 5 |
   | 4 | The first board that is easily lost, in few moves, so it is easy to see why | 5 |
   | 5 | A tall pile can be too tall to go anywhere | 5 to 6 |
   | 6 | Two rows: turning a corner | 6 |
   | 7 | A rest. Several ways, two or more resting places | 6 |
   | 8 | Leave a stone behind on purpose, to land on later | 6 to 7 |
   | 9 | A long first move | 7 |
   | 10 | Choose which pile to grow. The hardest here, easier than old board 9 | 7 to 8 |

   No special pieces. Four or more of the ten begin with a taller pile. Over the ten, half the moves of the stored answers go further than one place.
5. Difficulty: random play wins about 100% on 1, 70% or more on 2 and 3, 40% to 50% on 4, then falls to about 8% on 10, with 7 easier than 6 and 8.
6. Play each one, on the web, by thumb-sized touches, both lights. Write one honest line about each in the tracker. Replace any that is only correct.
7. The wordless hints move to the first two boards of the list, in `kit.js` `hint` and `Stage.hints`. Film mode walks the list. On board 2 the hint shows a two-place move.
8. Pick a new `hero` for the picture on the film page.
9. Make the data again: `make_data.js` (with new dead ends, 30 random games by a written seed), `make_outlook.js`, `make_motion.js` with its runs moved to boards of the same kind. Say in the script which kind each run needs, and let it find the board by that kind (the first with moss, the last on the path), so that 010 and 011 can change the list. Do the same for the keys in `PlayTest` (`p4`, `p5`, `p10`, `p14`, `p15` and others).

## 7. States

A save that names an unknown key opens the first board of the path. After the last path board comes endless, as now. "Next" from a daily goes to the first unfinished path board in list order.

## 8. Work with

Engagement: read the first five minutes in the test script against boards 1 to 5. Art: board 9 and 10 must not hide a pile behind a tall one.

## 9. Look up

Nothing outside the project.

## 10. Questions

Q-07, default in use. Q-02 is not needed yet.

## 11. Accepted when

1. All ten pass `tests/boards.js`, and putting old board 8 back makes it fail.
2. A test adds a made-up board in the middle of the list and finds that no found place or picture has moved to another board.
3. All ten can be solved by drag and by tap in `PlayTest`.
4. Every board has its sentence.
5. The two languages hold the same list.
6. On `p101` to `p110` no stored answer needs a pile of six or more standing in front of a pile that must be read.

## 12. Checks

Both test commands, `python tests/reference_port.py`. Play all ten in the browser and boards 1, 2, 5 and 10 on an emulator. Regression: sheet, next, daily to path, resume.

## 13. When done

Update `GAME_SPEC.md` (the path), `PORTING.md`, `CLAUDE.md` (example keys, generated file). Take out `make_levels.js`. Follow "Ending a session".
