# Next prompt

**For:** task 017, Play without seeing. **Written:** 26 December 2026, after 015 was built. Paste the text in the box into a new conversation in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn with task 017, "Play without seeing".

You have no memory of earlier conversations. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/017-play-without-seeing.md and what that file names, and docs/GAME_SPEC.md. If this prompt and the tracker disagree, the tracker wins: tell me.

Before changing anything, follow "Starting a session" in the README. Everything is committed and pushed, so git status should be clean: if not, tell me what is there. Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected: 15,020 checks and 110 tests, all passing.

If I have written answers about the touches (Q-10) here or in QUESTIONS.md, settle those first: change the strengths in Touch.kt if I ask for it, and complete 015. If not, leave 015 as it is and do not wait for me.

What must hold: with TalkBack every pile is an item that says its height, its place and what is special about it, and its actions are exactly its legal moves. An action goes the same way into the game as a tap (Stage.send). The words say what is, never what to do. "Rested here before" belongs here too: it was moved from 014, and the places are in rested in Session. With TalkBack off nothing changes in touch, drawing or speed. The sentences are plain functions in shared, with tests.

Look up how the Compose version used here moves a screen reader's focus and reads live regions before building on it. Accepted when the first three boards can be finished with TalkBack on an emulator, driven by its own gestures. An emulator's voice cannot be judged by script: say so.

I am the only user and the only tester. Never suggest or plan a test with other people. Use emulators you started yourself, not my phone. Work on the current branch and make no other.

Finish with "Ending a session" in the README: checks, a fresh review, tracker, session log, documents and a new handoffs/NEXT_PROMPT.md. Then commit and push. Say plainly what was not checked, and give me the next prompt in the chat, ready to paste. Do not offer to start sessions for me.
```

**Waiting for the owner, but stopping nothing:** Q-10 in `QUESTIONS.md`, five minutes with the phone, completes 015.
