# Next prompt

**For:** task 005, first session. **Written:** 25 December 2026, after 004 was completed. Paste the text in the box into a fresh session in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn. This session builds task 005, "Honest light", and nothing else.

You have no memory of earlier sessions. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/005-honest-light.md, and what that file names: sections 3, 8 and 16 of MASTER_BLUEPRINT.md, D-006 and D-017 in DECISIONS.md, and in specialist-reports proposal 1 of gameplay.md, proposal 1 of art-direction.md, proposals 2 and 3 of animation-vfx.md, and I3 and I5 of state-machine-audit.md. Also R8 and R11 in RESEARCH_LOG.md, for how long an answer takes, and docs/LOOK_MOTION_SOUND.md.

Before changing anything:
- Follow "Starting a session" in the README. Look at git status and explain any work you did not make. Task 004 may still be uncommitted: handoffs/session-log.md lists every file. Keep them.
- Check that TRACKER.md also names 005 as next and shows it READY. If not, the tracker wins: tell me.
- Read the code the task names. Trust the code over the plan where they differ.
- Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected before any change: 5,994 checks and 54 tests, all passing.

Then do the steps of the task in order. Use the approved decisions. Q-01 is answered, A: the light and then the ring. If something only I can decide comes up, write it in QUESTIONS.md and ask me.

It is done only when every line under "Accepted when" has been seen to be true, the checks in section 12 have been run in the browser and on an emulator you started yourself, and the review in reviews/phase-reviews.md is written. Say plainly what was not checked.

Work on the current branch and make no other. Do not commit unless I ask.

Finish with "Ending a session" in the README: tracker, session log, documents, and a new handoffs/NEXT_PROMPT.md. If 005 is COMPLETE, that prompt is for 006. If not, it is for 005 again, with the exact step, the changed files and the state of the tests.
```
