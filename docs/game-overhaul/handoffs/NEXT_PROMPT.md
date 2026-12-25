# Next prompt

**For:** task 012 from step 3. **Written:** 25 December 2026, after the pictures. Fill in the answer on the second line, then paste the text in the box into a new conversation in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn with task 012, "Each shore its own place". Steps 1 and 2, a trial and a page of pictures (reference/choices/4_one_lake_or_five_shores.html), are done.
My answer to Q-03 (five shores / one lake / five shores, but change ...):
If I left that empty, ask me first and wait.

- Five shores: do steps 3 to 8, on the web and in the Android app.
- One lake: take the trial out, close the task as not wanted, and go on with the next READY task in the tracker's order.

You have no memory of earlier conversations. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/012-each-shore-its-own-place.md and what that file names, and docs/LOOK_MOTION_SOUND.md. If this prompt and the tracker disagree, the tracker wins: tell me.

Before changing anything, follow "Starting a session" in the README. Everything is committed and pushed, so git status should be clean: if not, tell me what is there. Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected: 11,362 checks and 80 tests, all passing.

What must hold: shore 1 stays exactly as it is, value for value. No mark is harder to read than today; the task file says where the trial is a little worse. Old finished pictures still open. The app looks the same as the web game.

I am the only user and the only tester. Never suggest or plan a test with other people. Use an emulator you started yourself, not my phone. Work on the current branch and make no other.

Finish with "Ending a session" in the README: checks, a fresh review, tracker, session log, documents and a new handoffs/NEXT_PROMPT.md. Then commit and push. Say plainly what was not checked, and give me the next prompt in the chat, ready to paste. Do not offer to start sessions for me.
```
