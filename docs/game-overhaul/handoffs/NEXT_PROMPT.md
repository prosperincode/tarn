# Next prompt

**For:** the owner's answers to `LISTENING_LIST.md` (Q-04 and Q-10): complete 015, then 016 part two. **No task is READY without them.** **Written:** 26 December 2026, after 016 part one. Do the list first, fill in the answers, then paste the text in the box into a new conversation in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn. These are my answers from docs/game-overhaul/LISTENING_LIST.md:

Sound, rows 1 to 10 (what I do not name is fine):
Trials: A water: ... B octave of the drone: ... C octave of the refused tone: ...
Touch: a. can I count the skips: ... b. tiring: ... c. missing: ...

You have no memory of earlier conversations. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/015-touch-feedback.md, implementation/016-sound-by-ear.md and what they name, docs/LOOK_MOTION_SOUND.md, and "Sound, measured" in docs/EVIDENCE.md. If this prompt and the tracker disagree, the tracker wins: tell me.

Before changing anything, follow "Starting a session" in the README. Everything is committed and pushed, so git status should be clean: if not, tell me what is there. Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected: 15,020 checks and 133 tests, all passing.

Write my answers into QUESTIONS.md first. Then:
1. If the touch answers are there: change the strengths in Touch.kt if I ask for it, and complete 015.
2. If the sound answers are there: do part two of 016, steps 5 to 7. Change what must change, leave what is fine, make the trials I chose part of the game (web first, then the app) and take the rest of the trials out, with their page, files and tests.
3. If I left all of it empty: do not guess and do not build. Tell me that everything waits for me, and use the session to look again at Q-05, how the free version earns. Its recommendation is older than my rule that revenue comes first. Research what comparable puzzle games do and earn, with sources, and write the options and your recommendation into QUESTIONS.md for me to decide. Change no code.

You cannot hear or feel. Never write that something sounds or feels good: write what was measured and what I said.

I am the only user and the only tester. Never suggest or plan a test with other people. Use emulators you started yourself, not my phone. Work on the current branch and make no other.

Finish with "Ending a session" in the README: checks, a fresh review, tracker, session log, documents and a new handoffs/NEXT_PROMPT.md. Then commit and push. Say plainly what was not checked, and give me the next prompt in the chat, ready to paste. Do not offer to start sessions for me.
```

**Waiting for the owner:** Q-04 and Q-10, one sitting of about 35 minutes with `LISTENING_LIST.md` (frees 015, 016, 022 and then 019). Q-05, the free version (frees 020). Q-08, the store (021). Q-13, turning sideways on a tablet, has a default and stops nothing.
