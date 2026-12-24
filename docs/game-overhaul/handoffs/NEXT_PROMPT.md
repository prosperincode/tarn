# Next prompt

**For:** task 004, first session. **Written:** 25 December 2026, after 002 was completed. Paste the text in the box into a fresh session in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn. This session builds task 004, "Hold undo to go back", and nothing else.

You have no memory of earlier sessions. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md (also "Noticed, not done", which has a line for 004), implementation/004-hold-undo.md, and what that file names: sections 3 and 8 of MASTER_BLUEPRINT.md, D-007 in DECISIONS.md, and in specialist-reports proposal 2 of gameplay.md, proposal 3 of game-feel.md and proposal 1 of animation-vfx.md. Also docs/LOOK_MOTION_SOUND.md.

Before changing anything:
- Follow "Starting a session" in the README. Look at git status and explain any work you did not make. Task 002 may still be uncommitted: handoffs/session-log.md lists every file. Keep them.
- Check that TRACKER.md also names 004 as next and shows it READY. If not, the tracker wins: tell me.
- Read the code the task names. Trust the code over the plan where they differ.
- Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected before any change: 4,478 checks and 46 tests, all passing.

Then do the steps of the task in order. Use the approved decisions. If something only I can decide comes up, write it in QUESTIONS.md and ask me.

It is done only when every line under "Accepted when" has been seen to be true, the checks in section 12 have been run in the browser and on an emulator you started yourself, and the review in reviews/phase-reviews.md is written. Say plainly what was not checked.

Work on the current branch and make no other. Do not commit unless I ask.

Finish with "Ending a session" in the README: tracker, session log, documents, and a new handoffs/NEXT_PROMPT.md. If 004 is COMPLETE, that prompt is for 005. If not, it is for 004 again, with the exact step, the changed files and the state of the tests.
```
