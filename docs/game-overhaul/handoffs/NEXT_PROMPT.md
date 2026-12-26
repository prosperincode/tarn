# Next prompt

**For:** task 015, A small language of touches. **Written:** 26 December 2026, after 014. Paste the text in the box into a new conversation in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn with task 015, "A small language of touches".

You have no memory of earlier conversations. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/015-touch-feedback.md and what that file names, and docs/LOOK_MOTION_SOUND.md. If this prompt and the tracker disagree, the tracker wins: tell me.

Before changing anything, follow "Starting a session" in the README. Everything is committed and pushed, so git status should be clean: if not, tell me what is there. Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected: 15,020 checks and 104 tests, all passing.

What must hold: pick up, aim, each skip, landing, undo and the release each have their own touch in the Android app, asked for in the same call as their sound. The way to make them is chosen once, when the app starts: Android's primitives, its ready-made effects, or on older phones only today's landing pulse. Nothing is made or loaded during play. With touch vibration off in the phone's settings nothing vibrates. The web game keeps its milliseconds, and motion.json does not change. The page that plays each touch by name is in debug builds only.

The task needs my hands (Q-10) to be COMPLETE. An emulator cannot vibrate. So build and check all of it, set it to IMPLEMENTED, write "never felt" in the tracker, and tell me in plain steps how to put the app on my phone, how to open the page with the touches, and which three questions to answer. Then name the next READY task in the next prompt, so that nothing waits for me.

I am the only user and the only tester. Never suggest or plan a test with other people. Use emulators you started yourself, not my phone. Work on the current branch and make no other.

Finish with "Ending a session" in the README: checks, a fresh review, tracker, session log, documents and a new handoffs/NEXT_PROMPT.md. Then commit and push. Say plainly what was not checked, and give me the next prompt in the chat, ready to paste. Do not offer to start sessions for me.
```
