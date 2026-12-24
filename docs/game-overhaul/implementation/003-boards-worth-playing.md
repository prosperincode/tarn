# 003. Pieces that matter, and end lines that are true

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P1 | L | NOT_STARTED | Level design | Technical architect, QA |

## 2. Objective

Every daily, endless and bonus board has pieces that change play, more than one resting place where possible, a fair size, and a true sentence at the end. Fixes F3, F13 and F14 for made boards.

## 3. Design to follow

Blueprint sections 3 ("True end lines") and 4. D-004, D-010, D-021. `progression-level-design.md`, "Endless that grows". `player-engagement.md`, proposal 2. Research R9.

## 4. Depends on

002 COMPLETE. Q-07 is not blocking: its default is that old saves may be dropped. If it was answered B, this task also writes the conversion: stop and size it first.

## 5. Code (check before relying on it)

- `game.js` `make(k, n)`; `rules.js` `make`, `trim`; Kotlin `Generator.kt` (`makeBoard`, `unplay`, `greedyWins`, `trim`, `Recipe`, `Kind`).
- `view.js` `line()`; `Session.endLine()`.
- `kit.js` `start`, `save`, `specOf`; `Session.init`, `boardOf`, `prepared`; `MainActivity.kt` `getSharedPreferences("tarn", …)`; `core.js` `Store`.
- `data/golden.json`, `boards.json`, `levels.json`. **No tool writes them (F14).**
- `tests/run.js`, `GoldenTest.kt`, `tools/make_motion.js` (its runs `d20270104` and `b2`, and `next` after the last path board).

## 6. Steps

1. **First, a tool for the data.** Write `tools/make_data.js`, which writes `boards.json` and `levels.json` and the `paths` and `rng` parts of `golden.json`. Run it before changing anything: the result must equal the files in git, byte for byte or value for value. Only then go on. `deadEnds` came from random games whose seeds are not known: leave them as they are now, and write a new maker for them that runs when the path changes (008).
2. **Sizes.** Endless: 7 or 8 stones for boards 1 to 10, up to 9 for 11 to 20, up to 10 for 21 to 30, up to 11 from 31. Every fifth board has 7 or 8. Daily 8 to 10. Bonus as endless from 20. Spires alone: 9 stones at most.
3. **Spires.** Make the plain board first. Take its chart. A spire may stand on an empty cell that some reachable move skips across. (From 002: `chart` does not give these cells yet. Add them to it in both languages.) Put them one at a time in seeded order, trying at most four cells for each, and keep one only if the board can still be finished and the spires change the moves in at least 10% of positions. Fewer spires than wanted is fine. None at all means: next try. **A spire can close the stored answer**, because today's rule against that (`!cross.has(i)`) goes. After placing, replay `sol`. If it is no longer legal, take the answer from `solve`, whose order of search is the same in both languages, and count its positions in the limit. `sol` feeds hints, film mode and the tests.
4. **Trim first, then place spires,** so none is cut away later. `trim` must keep a spire that lies inside the board.
5. **Choosing.** Up to 24 tries. In this order, cheapest first: the board exists; always building the tallest pile fails; the chart is full at 20,000 positions; each piece changes the moves in at least 10%; without moss, two resting places or more. The first board that passes everything wins. Otherwise the one with most places among those that pass all but the last.
6. **A limit on work:** 60,000 positions for one board, over all tries, counted the same in both languages. When it runs out, use the best so far. If there is none, make a plain board with the same number of stones, choosing by "building the tallest fails" only.
7. **`ends`** on every made board: the number of places from the full chart, or 0 if it is not full.
8. **End lines,** both languages. `ends` 0: "Resting places found: *n*". `ends` 1: "The only place it could rest". All found: "Every resting place found: *n*". Otherwise "Resting places found: *n* of *m*". The sentence "Come back and rest it somewhere else" goes.
9. **No made board is ever made on the main thread in the app.** Today `Session.start` falls back to `boardOf`, and only the next board, today's, the first endless and the next bonus are made ahead.
   - Save the board whole beside the moves, in play and on the finished picture, and read it back when the app opens. If it cannot be read, make it again. `Session.init` runs on the main thread.
   - "Again" uses the board that is open.
   - Any other tile in the sheet: make the board on another thread, then open it. The sheet stays until it is there, the tile a little dimmed, and a second tap changes nothing. 013 uses the same way for past days.
   - Web: no second thread, and pages opened from a file cannot start one. Make the next board in small steps, 4 ms a frame, while the finished picture stands. (From 002: `outlook.js` can be stopped but not gone on with. It must keep its place between frames.) "Again" uses the open board. Opening another tile may pause the web page; measure it and write it down.
10. **A new store.** Old pictures of made boards belong to other boards now. Use a new preferences name on Android (`tarn2`) and a new key prefix or a version number on the web. Old data is left where it is, not deleted.
11. **`tests/boards.js`,** run by `run.js`: the rules of step 5 for all stored boards, with the count of boards that have only one place printed. Path boards are only reported for now: 007 and 008 make them pass.
12. Make the data again: `make_data.js`, then `make_outlook.js`, then `make_motion.js`. Only made boards may change in `boards.json`, and only the runs with made boards in `motion.json` and `picture.json`. Look at the differences and write them down.

## 7. States

Saving a made board gives `now` one more part. A save without it (made elsewhere) must still open. If the saved board and its moves disagree, the moves are cut at the first illegal one, as now.

## 8. Work with

Engagement for the sentences. Performance for step 6.

## 9. Look up

Nothing outside the project.

## 10. Questions

Q-07, default in use.

## 11. Accepted when

1. All 103 stored boards pass `tests/boards.js`. At most a third of those without moss have only one resting place. (Today: 72 of 86.)
2. Both languages make the same 103 boards.
3. The stored answer of every board is legal and finishes it. No end line is false: checked against a full chart for every stored board.
4. Endless 1 to 200 exist, no board has more than 11 stones, and every fifth has 7 or 8.
5. On the emulator's `speed` build no board takes more than 2 s to make, off the main thread, and opening the app on a saved made board makes nothing. (From 002: one chart with a limit of 20,000 took up to 1.4 s there, see R11, so several tries on a large board may not fit. Measure early, and lower the limit on work if needed.)
6. "Next", "Again" and the tiles made ahead open as quickly as today. Any other tile keeps the picture moving while its board is made. A test shows that `boardOf` is not called for "Again" or on opening the app.

## 12. Checks

Both test commands. Play endless 1, 4, 11 and 31 and one daily in the browser, and say in the tracker whether the spires were in the way. On an emulator, open the app on a saved daily. Regression: undo and restart on a made board after reopening.

## 13. When done

Update `GAME_SPEC.md` (made boards, end lines), `PORTING.md`, `CLAUDE.md` (the new tool: "if a board changes, run `make_data.js`"). Follow "Ending a session".
