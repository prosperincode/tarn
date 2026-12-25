# Next prompt

**For:** task 003, first session. **Written:** 25 December 2026, after 006 was completed. Paste the text in the box into a fresh session in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn. This session builds task 003, "Pieces that matter, and end lines that are true", and nothing else.

You have no memory of earlier sessions. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/003-boards-worth-playing.md, and what that file names: sections 3 and 4 of MASTER_BLUEPRINT.md, D-004, D-010 and D-021 in DECISIONS.md, R9 and R11 in RESEARCH_LOG.md, Q-07 in QUESTIONS.md, and in specialist-reports "Endless that grows" in progression-level-design.md and proposal 2 of player-engagement.md. Also docs/GAME_SPEC.md (made boards, end lines).

Before changing anything:
- Follow "Starting a session" in the README. Look at git status and explain any work you did not make. Task 006 may still be uncommitted: handoffs/session-log.md lists every file. Keep them.
- Check that TRACKER.md also names 003 as next and shows it READY. If not, the tracker wins: tell me.
- Read the code the task names. Trust the code over the plan where they differ.
- Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected before any change: 7,567 checks and 68 tests, all passing.

Then do the steps of the task in order. The first is a tool that writes the stored data and gives exactly what is in git; go on only when it does. The task is large: if it does not fit in one session, stop after a finished step and say so. Use the approved decisions. If something only I can decide comes up, write it in QUESTIONS.md and ask me.

One thing left by 006: tests/ahead.js and AheadTest.kt name made boards that this task makes again. "Noticed, not done" in the tracker says what the new ones must show. Also check on the new boards that no number lies on another, as in R14.

It is done only when every line under "Accepted when" has been seen to be true, the checks in section 12 have been run in the browser and on an emulator you started yourself, and the review in reviews/phase-reviews.md is written. Say plainly what was not checked.

Work on the current branch and make no other. Do not commit unless I ask.

Finish with "Ending a session" in the README: tracker, session log, documents, and a new handoffs/NEXT_PROMPT.md. If 003 is COMPLETE, that prompt is for the next READY task in the tracker's order, which should be 007. If not, it is for 003 again, with the exact step, the changed files and the state of the tests.
```
