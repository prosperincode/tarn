# 001. Endings are never lost

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P1 | M | READY | Technical architect | QA, UI |

The live status is in `TRACKER.md`.

## 2. Objective

Whatever happens to the app, a finished board comes back on its finished picture, and no solved board is ever stuck in play. Fixes F6 and F7.

## 3. Design to follow

Blueprint section 10. Decision D-005. `state-machine-audit.md`, M2 and I1, I2. `qa-reliability.md`, proposals 1 and 2.

## 4. Depends on

Nothing. Q-06 is not blocking: its default is "yes, wait on the picture". If the owner has answered B, do only steps 1, 2, 6 and 7, and keep opening the next board.

## 5. Code (check before relying on it)

- Web: `kit.js` `start`, `save`, `commit`, `record`, `hush`, `later`, `dispose`; `view.js` `start`, `mood`; `shell.js`, the `visibilitychange`, `pagehide` and `appBack` handlers, each with `inst.save(inst.state !== 'play')`.
- Kotlin: `Session.init`, `save`, `solved`; `Stage.open`, `enter`; `TarnApp.kt` `End`, `MakeAhead`.
- `kmp/androidApp/src/main/AndroidManifest.xml`, `configChanges`.
- Tests: `PlayTest.aFinishedBoardIsKeptAndTheNextOneOpens`, `closingDuringTheReleaseLosesNothing`, `theWinningMoveCanBeTakenBackUntilEverythingHoldsStill`. New: `tests/phases.js`. `tools/load.js` has a stub store that forgets.

## 6. Steps

1. Write `tests/phases.js` first and see it fail. Let `load()` take an optional store that remembers. Copying what `shell.js` does when hidden is not a test of `shell.js`: move the shared part into one method of `Show`, for example `leave()`, and call it from all three handlers and from `dispose`.
2. Web: give `save()` no argument. `over` is `this.sim.solved()`, always. On reading, ignore the stored flag and work it out from the moves.
3. Web `start()` without a key: replay the saved moves whatever the flag says. If the board is then solved, go straight to `keep`: state `keep`, `stateT` past the fade-in, piles settled, no sound, no second `record()`, no new log entry of a solve.
4. Kotlin `Session.init`: always `start(saved, replay)`. `Stage.open`: if `session.solved`, open in `Phase.KEEP` with `phaseTime` past 1.15 s, `rise = 1`, `come = 0`, `progress = 1`. Opening the next board by `next()` still sets `come` as today.
5. If the saved board is finished but its key is no longer known, open the first path board, as any damaged save does today (`Session.init`, `saved == null`).
6. Add `density` to `configChanges`. Correct the comment there, which gives the old reason.
7. Three Kotlin tests hold the old behaviour. Rewrite `aFinishedBoardIsKeptAndTheNextOneOpens` and `closingDuringTheReleaseLosesNothing`, and the last line of `theWinningMoveCanBeTakenBackUntilEverythingHoldsStill` (it expects `p1`, and must expect `p0`, finished). Then look for others, and add a table test: for each of play, last pile in the air, hush, release, keep, make a new `Session` and `Stage` from the same store and check phase, moves and picture.
8. Add a random test in both languages: at least 10,000 steps of move, undo, restart, hide, reopen, next. After each, a solved board is not in play unless a pile is in the air or still settling.
9. Make `tests/run.js` run `phases.js`.
10. Run `node tools/make_motion.js`. `motion.json` and `picture.json` must not change. If they do, something else was touched.

## 7. States

M1 gains one way in: start to keep, when the saved moves solve the board. M2 loses its separate opinion: finished is worked out. Forbidden: solved, in play, nothing in the air. A second `record()` for the same visit must not happen. `waysFound` must not grow on reopening.

## 8. Work with

UI: "Again", "Next" and "Picture" must work at once after reopening. Audio: nothing is played on reopening.

## 9. Look up

Android's list of `configChanges` values for `density` on the current SDK.

## 10. Questions

Q-06, default in use.

## 11. Accepted when

1. Web: hiding the page while the winning pile is in the air, then reopening, shows the finished picture with its buttons.
2. Android: closing in hush, release or keep, and changing display size in keep, all come back to the finished picture of the same board.
3. "Next" from there opens the following board. The found places and the picture are not counted twice.
4. Taking out the fix makes `phases.js` fail.
5. An unfinished board still comes back at the same move, on both.

## 12. Checks

Both test commands. In the browser: finish board 1, reload in each phase. On an emulator: the same with `adb shell am force-stop` and `adb shell wm density`, then `wm density reset`. Look at the first frame after reopening: no flash of the board before the picture. Regression: resume in the middle of a board, daily, endless.

## 13. When done

Update `GAME_SPEC.md` (saving) and the matching line in `PORTING.md` if it says the next board opens. Follow "Ending a session" in `README.md`.
