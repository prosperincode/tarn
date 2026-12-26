# Next prompt

**For:** task 013, An album that keeps everything, days, and the path as shores. **Written:** 26 December 2026, after 018. Paste the text in the box into a new conversation in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn with task 013, "An album that keeps everything, days, and the path as shores".

You have no memory of earlier conversations. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/013-album-and-path-sheet.md and what that file names, and docs/LOOK_MOTION_SOUND.md. If this prompt and the tracker disagree, the tracker wins: tell me.

Before changing anything, follow "Starting a session" in the README. Everything is committed and pushed, so git status should be clean: if not, tell me what is there. Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected: 13,805 checks and 87 tests, all passing.

What must hold: every finished board can be found again and any past day can be played, but no day after today. Nothing on the sheet counts what is missing: no streak, no mark on a missed day, nothing locked. Some steps are partly there already: since 010 the sheet names the shores, and the p9 boards the task speaks of are gone. The sheet is at most 520 wide and has the lake beside it in a wide window. No board is made on the main thread. Look at "Noticed, not done" in the tracker too, some of it is meant for 013.

I am the only user and the only tester. Never suggest or plan a test with other people. Use emulators you started yourself, not my phone. Work on the current branch and make no other.

Finish with "Ending a session" in the README: checks, a fresh review, tracker, session log, documents and a new handoffs/NEXT_PROMPT.md. Then commit and push. Say plainly what was not checked, and give me the next prompt in the chat, ready to paste. Do not offer to start sessions for me.
```
