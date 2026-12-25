# Next prompt

**For:** task 008, first session. **Written:** 25 December 2026, after 007 was completed. Paste the text in the box into a fresh session in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn. This session builds task 008, "The first shore, and names that last", and nothing else.

You have no memory of earlier sessions. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md with "Noticed, not done", implementation/008-first-shore.md, and what that file names: section 4 of MASTER_BLUEPRINT.md, D-002, D-003 and D-004 in DECISIONS.md with their lines in the change control table, and the parts of the specialist reports. Also Q-07 in QUESTIONS.md, R16 in RESEARCH_LOG.md, and docs/GAME_SPEC.md.

Before changing anything:
- Follow "Starting a session" in the README. Look at git status and explain any work you did not make. Task 007 may still be uncommitted: handoffs/session-log.md lists every file. Keep them.
- Check that TRACKER.md also names 008 as next and shows it READY. If not, the tracker wins: tell me.
- Read the code the task names, and tools/workshop.js, tools/measure.js and tools/ideas/, which 007 made. Trust the code over the plan where they differ.
- Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected before any change: 9,148 checks and 78 tests, all passing.

Then do the steps of the task in order. Say beforehand which boards, recorded runs and stored data should change, and look at the difference afterwards: the daily, endless and bonus boards must not change. Keep both languages alike. Choose the boards with the workshop, and play every one before you keep it: the numbers find fair boards, not lovely ones. If the task does not fit in one session, stop after a finished step and say so. Use the approved decisions. If something only I can decide comes up, write it in QUESTIONS.md and ask me.

It is done only when every line under "Accepted when" has been seen to be true, the checks in section 12 have been run, and the review in reviews/phase-reviews.md is written. Say plainly what was not checked. Use an emulator you started yourself, not my phone.

Work on the current branch and make no other. Do not commit unless I ask.

Finish with "Ending a session" in the README: tracker, session log, documents, and a new handoffs/NEXT_PROMPT.md. If 008 is COMPLETE, that prompt is for the next READY task in the tracker's order, which should be 009. If not, it is for 008 again, with the exact step, the changed files and the state of the tests.
```
