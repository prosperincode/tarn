# 002. Outlook: can this still be finished?

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P1 | M | READY | Technical architect | Level design, performance |

## 2. Objective

One small module beside the rules, in both languages, that answers three questions about a position: can it still be finished, where can the cairn rest, and does each special piece matter. Nothing the player sees changes yet.

## 3. Design to follow

Blueprint section 10 and 11. D-017, D-021. `technical-architecture.md`, proposal 3. Baseline F1, F3, F13. Research R8, R9.

## 4. Depends on

Nothing.

## 5. Code (check before relying on it)

- `kit.js` `canFinish(sim, cap)`, used by `commit` when the developer switch `early` is on.
- `rules.js` `Sim`, `solve`, `key`; Kotlin `Sim.key()` makes a `List<Int>`, `Solver.kt`.
- `tools/load.js` returns the objects tests can use. `GoldenTest.kt` shows how recorded data is read.
- New: `game/js/outlook.js` (loaded after `rules.js` in `index.html` and in `tools/load.js`), `kmp/shared/.../rules/Outlook.kt`, `tools/make_outlook.js`, `data/outlook.json`, `OutlookTest.kt`.

## 6. Steps

1. `canFinish(sim, cap = 20000)` gives yes, no or unknown (`true`, `false`, `null`; in Kotlin `Boolean?`). It looks deep first, remembers positions, and stops at the first finish. Never answer no when any part was cut off by the limit.
2. `chart(board, cap)` visits every reachable position and gives: the sorted cells where the cairn can rest, the number of positions, the share of unfinished positions in which each kind of piece (spires, moss, quartz) changes the list of legal moves, and `full` (false if the limit was reached). Compare whole lists of moves, not only their number.
3. A share is measured by taking that piece away in a copy and comparing `moves()`.
4. A compact key. At most 30 cells of 0 to 15 stones is 120 bits, and the quartz cell needs 5 more: two `Long` values in Kotlin. In JavaScript a short string is enough. `require` at most 15 stones and 30 cells, and say so in the comment. Note that JavaScript's present `key()` joins numbers without a mark between them, so 1,1 and 11 look the same: do not copy that.
5. Use a loop with its own stack, not recursion, so a deep board cannot overflow a phone's thread.
6. The order of moves must be the same in both languages, because with a limit the order decides the answer.
7. Let both functions be stopped from outside (Kotlin: check a passed `isActive`-like function every 256 positions).
8. Move the web's `early` switch to the new function and delete the old one.
9. `make_outlook.js` records about 300 positions: the path boards, 30 made boards, positions along random games, and at least five where the limit is reached. Record answer and positions looked at.
10. Kotlin test: same answers, same number of positions. Web test in `run.js`: the recorded answers, and for boards under 3,000 positions agreement with `solve()` asked for each cell.

## 7. States

None kept. `Outlook` answers questions and changes nothing. Unknown always counts as "can be finished" (D-017).

## 8. Work with

Level design uses `chart` in 003 and 007. Gameplay uses `canFinish` in 005.

## 9. Look up

Nothing outside the project.

## 10. Questions

None.

## 11. Accepted when

1. Both languages give the same answers and counts for every recorded position.
2. `chart` gives the `ends` of all 16 path boards, one resting place for 89 of the 103 stored boards (planned as 90, see R11), and no use for the spires of path board 8 (`p7`).
3. With a limit of 20,000, unknown answers stay near 0.6% of positions in random games (R8).
4. No screen, sound or timing changes: `make_motion.js` gives the same files.

## 12. Checks

Both test commands. Time `canFinish` in the `speed` build on the emulator or the owner's phone if offered, by a temporary log that is removed after: write the median, the 95th in 100 and the slowest in the tracker. If 95 in 100 take more than 0.5 s, lower the limit and record the new share of unknowns.

## 13. When done

Add the file and its tool to the lists in `README.md` (project) and `CLAUDE.md`. Follow "Ending a session".
