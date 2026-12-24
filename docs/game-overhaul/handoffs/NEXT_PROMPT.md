# Next prompt

**For:** task 002, first session. **Written:** 25 December 2026, after 001 was completed. Paste the text in the box into a fresh session in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn. This session builds task 002, "Outlook", and nothing else.

You have no memory of earlier sessions. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/002-outlook.md, and what that file names: sections 10 and 11 of MASTER_BLUEPRINT.md, D-017 and D-021 in DECISIONS.md, proposal 3 in specialist-reports/technical-architecture.md, F1, F3 and F13 in PROJECT_BASELINE.md, R8 and R9 in RESEARCH_LOG.md.

Before changing anything:
- Follow "Starting a session" in the README. Look at git status and explain any work you did not make. Task 001 and docs/game-overhaul may still be uncommitted: handoffs/session-log.md lists every file. Keep them.
- Check that TRACKER.md also names 002 as next and shows it READY. If not, the tracker wins: tell me.
- Read the code the task names. Trust the code over the plan where they differ. 001 changed kit.js and tools/load.js.
- Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected before any change: 3,142 checks and 40 tests, all passing.

Then do the steps of the task in order. Use the approved decisions. Nothing the player sees or hears may change. If something only I can decide comes up, write it in QUESTIONS.md and ask me.

It is done only when every line under "Accepted when" has been seen to be true, the checks in section 12 have been run, timing included, on an emulator you started yourself, and the review in reviews/phase-reviews.md is written. Say plainly what was not checked.

Work on the current branch and make no other. Do not commit unless I ask.

Finish with "Ending a session" in the README: tracker, session log, documents, and a new handoffs/NEXT_PROMPT.md. If 002 is COMPLETE, that prompt is for 004. If not, it is for 002 again, with the exact step, the changed files and the state of the tests.
```
