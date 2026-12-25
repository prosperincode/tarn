# Next prompt

**For:** task 018, Wide screens. **Written:** 25 December 2026, after 012. Paste the text in the box into a new conversation in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn with task 018, "Wide screens".

You have no memory of earlier conversations. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/018-wide-screens.md and what that file names, and docs/LOOK_MOTION_SOUND.md. If this prompt and the tracker disagree, the tracker wins: tell me.

Before changing anything, follow "Starting a session" in the README. Everything is committed and pushed, so git status should be clean: if not, tell me what is there. Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected: 12,012 checks and 82 tests, all passing.

What must hold: on a phone nothing changes, every recorded picture stays the same. Changing size in any phase of a board loses nothing. The app and the web game look the same. Step 8 asks whether the end line can be read everywhere: measure it over the brightest water behind the words, not over the average (R19 in RESEARCH_LOG.md). Look at "Noticed, not done" in the tracker too, some of it is meant for 018.

I am the only user and the only tester. Never suggest or plan a test with other people. Use emulators you started yourself, not my phone. Work on the current branch and make no other.

Finish with "Ending a session" in the README: checks, a fresh review, tracker, session log, documents and a new handoffs/NEXT_PROMPT.md. Then commit and push. Say plainly what was not checked, and give me the next prompt in the chat, ready to paste. Do not offer to start sessions for me.
```
