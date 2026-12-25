# Next prompt

**For:** task 006, first session. **Written:** 25 December 2026, after 005 was completed. Paste the text in the box into a fresh session in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn. This session builds task 006, "Count ahead, and an aim that holds", and nothing else.

You have no memory of earlier sessions. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/006-count-ahead.md, and what that file names: section 3 of MASTER_BLUEPRINT.md, D-008 and D-009 in DECISIONS.md, and in specialist-reports proposal 3 of gameplay.md, proposal 2 of game-feel.md and proposal 4 of animation-vfx.md. Also docs/GAME_SPEC.md (touch) and docs/LOOK_MOTION_SOUND.md.

Before changing anything:
- Follow "Starting a session" in the README. Look at git status and explain any work you did not make. Task 005 may still be uncommitted: handoffs/session-log.md lists every file. Keep them.
- Check that TRACKER.md also names 006 as next and shows it READY. If not, the tracker wins: tell me.
- Read the code the task names. Trust the code over the plan where they differ.
- Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected before any change: 6,509 checks and 62 tests, all passing.

Then do the steps of the task in order. Use the approved decisions. If something only I can decide comes up, write it in QUESTIONS.md and ask me.

It is done only when every line under "Accepted when" has been seen to be true, the checks in section 12 have been run in the browser and on an emulator you started yourself, and the review in reviews/phase-reviews.md is written. Say plainly what was not checked.

Work on the current branch and make no other. Do not commit unless I ask.

Finish with "Ending a session" in the README: tracker, session log, documents, and a new handoffs/NEXT_PROMPT.md. If 006 is COMPLETE, that prompt is for the next READY task in the tracker's order, which should be 003. If not, it is for 006 again, with the exact step, the changed files and the state of the tests.
```
