# Testing and reliability

Role: QA, testing and reliability specialist.

## A. Assessment

Above average. The rules and motion are pinned by recorded data in two languages, and random touches are tested. The gaps are at the edges: leaving and returning, the quality of boards, the real screen, and people.

## B. Today

1,253 checks in Node. 37 Kotlin tests: rules, play, motion, picture data, mixing, drawing size. Manual records in `docs/EVIDENCE.md`. No continuous integration, no screen tests.

## C. Weaknesses

| # | Gap | Severity |
|---|---|---|
| Q1 | The web's saving and phases have no test (F6 got through) | High |
| Q2 | No test closes the game in every phase and looks at what comes back | High |
| Q3 | Nothing checks that boards are good or different (F3, F4) | High |
| Q4 | Nothing checks the screen reader's view | Medium |
| Q5 | The Kotlin run takes about a minute and a half | Low |

## D. Proposals

1. `tests/phases.js`: the web game with a store that remembers, hidden, closed and reopened in each phase.
2. The same table in `PlayTest`.
3. `tests/boards.js`: the board quality rules of `progression-level-design.md`, for the path and all stored boards.
4. A script, `tools/phone_check.sh`, that installs the app on an emulator, plays one board with real touches, lists what a screen reader would find, and takes pictures. An aid, not a gate.
5. `node tests/run.js` runs 1 and 3 as well, so the project rule in `CLAUDE.md` still names one command.

No continuous integration for now: one person, one machine, two commands.

## E. Considerations

Test classes can run side by side in Gradle (`maxParallelForks`) if the time becomes a nuisance.

## F. Risks

Regenerating recorded data can hide a mistake: the new data is made by the code being tested. Every task that regenerates must say which numbers were meant to change, and look at the difference.

## G. Depends on

State audit, level design.

## H. Questions

Q-09, Q-10.

## I. Accepted when

Removing the fix for F6 makes a test fail. Putting the old board 8 back makes a test fail.

## J. Priority and confidence

1 to 3: with their tasks, high. 4: medium.
