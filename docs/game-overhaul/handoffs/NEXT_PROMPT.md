# Next prompt

**For:** task 007, first session. **Written:** 25 December 2026, after 003 was completed. Paste the text in the box into a fresh session in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn. This session builds task 007, "The board workshop", and nothing else.

You have no memory of earlier sessions. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/007-board-workshop.md, and what that file names: section 4 of MASTER_BLUEPRINT.md, D-004 in DECISIONS.md with its lines in the change control table, and rules 1 to 6 in specialist-reports/progression-level-design.md. Also R9, R11 and R15 in RESEARCH_LOG.md, and docs/GAME_SPEC.md (rules, "Random numbers and new boards").

Before changing anything:
- Follow "Starting a session" in the README. Look at git status and explain any work you did not make. Task 003 may still be uncommitted: handoffs/session-log.md lists every file. Keep them.
- Check that TRACKER.md also names 007 as next and shows it READY. If not, the tracker wins: tell me.
- Read the code the task names, and also game/js/maker.js and tests/boards.js, which 003 made: the placing of spires and some of the measures are there already. Trust the code over the plan where they differ.
- Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected before any change: 8,281 checks and 78 tests, all passing.

Then do the steps of the task in order. This is a tool for making path boards: it changes no board, no rule and nothing a player sees. After any change to a file in game/js, run node tools/make_data.js: it must say that 0 boards changed. If the task does not fit in one session, stop after a finished step and say so. Use the approved decisions. If something only I can decide comes up, write it in QUESTIONS.md and ask me.

It is done only when every line under "Accepted when" has been seen to be true, the checks in section 12 have been run, and the review in reviews/phase-reviews.md is written. Say plainly what was not checked.

Work on the current branch and make no other. Do not commit unless I ask.

Finish with "Ending a session" in the README: tracker, session log, documents, and a new handoffs/NEXT_PROMPT.md. If 007 is COMPLETE, that prompt is for the next READY task in the tracker's order, which should be 008. If not, it is for 007 again, with the exact step, the changed files and the state of the tests.
```
