# Technical architecture

Role: principal technical architect.

## A. Assessment

Strong. Rules, motion, picture and sound are separate and each is held to recorded data. The biggest cost is not a flaw in the code but its shape: every change to play is made twice, in JavaScript and in Kotlin.

## B. Today

See `PROJECT_BASELINE.md`. The web game leads, tools record it, and Kotlin tests compare.

## C. Weaknesses

| # | Weakness | Why it matters | Severity |
|---|---|---|---|
| T1 | Two implementations of everything | Doubles the work of each play change and invites drift | Medium |
| T2 | A path board's key is its place in a list (`p7`) | Inserting a board would attach old pictures and found places to other boards | High once the path grows |
| T3 | Boards carry no proof of quality. The generator checks only that a greedy player fails | F3 and F4 got through | High |
| T4 | `node tests/run.js` checks rules, not the web's saving or phases | F6 got through | Medium |

## D. Proposals

1. **Keep web first** for rules, boards, motion and timing. It is the fastest place to try an idea, and the recorded data is the best safety net in the project. Features that only a phone has (vibration, screen reader, wide screens, payment) are Kotlin only.
2. **Lasting keys for path boards:** shore times 100 plus place, so `p101` is the first board of the first shore. The path becomes an ordered list of keys. The parser already accepts these keys.
3. **`Outlook`**, one small module beside the rules that knows, for a position, whether it can still be finished. The light, the board workshop and the end line all use it, so it is written once per language.
4. **A quality check for boards** in `tests/run.js`: no two path boards alike when turned or mirrored, and every special piece changes the possible moves in at least 10% of positions.
5. **A web phase test** in Node, using the loader in `tools/load.js` with a stub store that remembers.

## E. Considerations

`Outlook` needs a compact key: Kotlin builds a `List<Int>` for each position, which is slow for tens of thousands. Pack a position into a string or a pair of longs. No new library.

## F. Risks

Changing the generator changes every daily, endless and bonus board, and `golden.json`, `boards.json` and `motion.json` with them. Harmless now because nothing is released. It must be finished before release and then never changed again without a version number in the key.

## G. Depends on

Level design (keys, quality limits), QA (new checks).

## H. Questions

Q-07 (test saves may be dropped).

## I. Accepted when

A board can be inserted in the path without disturbing any saved picture; the quality check fails on today's boards 7 and 8 and passes on the new ones; both languages give the same answers on recorded positions.

## J. Priority and confidence

2, 3 and 4 high, confidence high. 5 high, small. 1 is a standing rule.
