# Next prompt

**For:** task 016, Sound by ear, part one, and before it the owner's answers about the touches (Q-10), if they are there. **Written:** 26 December 2026, after 017. Paste the text in the box into a new conversation in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn with task 016, "Sound, judged by ear", part one only.

You have no memory of earlier conversations. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/016-sound-by-ear.md and what that file names, and docs/LOOK_MOTION_SOUND.md. If this prompt and the tracker disagree, the tracker wins: tell me.

Before changing anything, follow "Starting a session" in the README. Everything is committed and pushed, so git status should be clean: if not, tell me what is there. Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected: 15,020 checks and 125 tests, all passing.

My answers about the touches (Q-10), if I have any:
a. Can I count the skips without looking?
b. Is anything tiring?
c. Is anything missing?
If they are filled in here or in QUESTIONS.md, settle them first: change the strengths in Touch.kt if I ask for it, and complete 015. If not, leave 015 as it is and do not wait for me.

Part one is steps 1 to 4 of the task: a listening list of one page, the trial sounds on a page of the debug build, off by default, and the measurements that need no ears. What must hold: without the trial switches the game sounds exactly as it does now, and the recorded data stays the same. Nothing loads or is made during play. The release build has nothing of the trials. The debug build already has a page for the touches (TouchPage.kt), so I can judge both in one sitting. End with 016 BLOCKED on Q-04, and with one short list for me that covers Q-04 and Q-10 together.

You cannot hear. Never write that something sounds good: write what was measured.

I am the only user and the only tester. Never suggest or plan a test with other people. Use emulators you started yourself, not my phone. Work on the current branch and make no other.

Finish with "Ending a session" in the README: checks, a fresh review, tracker, session log, documents and a new handoffs/NEXT_PROMPT.md. Then commit and push. Say plainly what was not checked, and give me the next prompt in the chat, ready to paste. Do not offer to start sessions for me.
```

**Waiting for the owner, but stopping nothing yet:** Q-10 in `QUESTIONS.md`, five minutes with the phone, completes 015. After 016 part one everything that is left waits for the owner: Q-04 (sound), Q-05 (the free version), Q-08 (the store).
