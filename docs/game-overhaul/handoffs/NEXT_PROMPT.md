# Next prompt

**For:** task 009, first part. **Written:** 25 December 2026, after 008 was completed. Paste the text in the box into a fresh session in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn. This session does the first part of task 009, "Five people", steps 1 to 5, and nothing else. The test itself is mine to run.

You have no memory of earlier sessions. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md with "The first shore, played" and "Noticed, not done", implementation/009-five-person-test.md and what that file names, Q-11 and Q-02 in QUESTIONS.md, and the five-person test script in docs/EVIDENCE.md.

Before changing anything:
- Follow "Starting a session" in the README. Look at git status and explain any work you did not make. Task 008 may still be uncommitted: handoffs/session-log.md lists every file. Keep them.
- Check that TRACKER.md also names 009 as next and shows it READY. If not, the tracker wins: tell me.
- Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected before any change: 9,513 checks and 80 tests, all passing.

Then do steps 1 to 5 in order. The pass and kill limits in EVIDENCE.md were fixed before any data: do not change them. Write the steps for getting the web game onto my phone so that I can follow them without help, and try them on an emulator you started yourself, not on my phone. Publish nothing. Fix only what is broken in the log. If something only I can decide comes up, write it in QUESTIONS.md and ask me.

Work on the current branch and make no other. Do not commit unless I ask.

Finish with "Ending a session" in the README: tracker, session log, documents, the review, and a new handoffs/NEXT_PROMPT.md. 009 is then BLOCKED and waits for my results. Ask me Q-11. The next prompt is for part two, when I have the results, and it may name another READY task from the tracker's order for the time until then. Say plainly what was not checked.
```
