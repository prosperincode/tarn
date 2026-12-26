# Next prompt

**For:** the owner's answers: how the free version earns (Q-05, one line), and `LISTENING_LIST.md` (Q-04 and Q-10, about 35 minutes with the phone). **No task is READY without one of them.** **Written:** 26 December 2026, after Q-05 was looked at again. Fill in what you have, leave the rest empty, then paste the text in the box into a new conversation in `C:\rn\GAMES\Tarn`. If you have neither, there is nothing to paste yet.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn. These are my answers:

Q-05, how the free version earns (docs/game-overhaul/QUESTIONS.md):
Option A, B, B+ or C: ... Rules in its table that must not change: ... Price: ...

From docs/game-overhaul/LISTENING_LIST.md:
Sound, rows 1 to 10 (what I do not name is fine):
Trials: A water: ... B octave of the drone: ... C octave of the refused tone: ...
Touch: a. can I count the skips: ... b. tiring: ... c. missing: ...

You have no memory of earlier conversations. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, QUESTIONS.md, and the file of the task that my answers free, with what it names. If this prompt and the tracker disagree, the tracker wins: tell me.

Before changing anything, follow "Starting a session" in the README. Everything is committed and pushed, so git status should be clean: if not, tell me what is there. Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected: 15,020 checks and 133 tests, all passing.

An answer that is empty or only "..." is no answer: do not guess it. Write the answers I gave into QUESTIONS.md first. Then take the first of these that I answered, finish it, and leave the others for the next session:
1. Touch: change the strengths in Touch.kt if I ask for it, and complete 015 (implementation/015-touch-feedback.md). This is small: go on with 2 or 3 afterwards.
2. Sound: part two of 016, steps 5 to 7 (implementation/016-sound-by-ear.md; docs/LOOK_MOTION_SOUND.md; "Sound, measured" in docs/EVIDENCE.md). Change what must change, leave what is fine, make the trials I chose part of the game (web first, then the app) and take the rest of the trials out, with their page, files and tests.
3. Q-05: steps 1 and 2 of 020 only (implementation/020-free-version.md; R4 and R25 in RESEARCH_LOG.md). Change the rules that the chosen option needs and I did not refuse, write the design into the blueprint through change control, with every sentence the player reads and the table of payment states, and split the rest into smaller tasks in the tracker. Add no library and no permission yet: I read the design first.
4. If I left everything empty: change nothing, tell me that everything waits for me, and stop.

You cannot hear or feel. Never write that something sounds or feels good: write what was measured and what I said.

I am the only user and the only tester. Never suggest or plan a test with other people. Use emulators you started yourself, not my phone. Work on the current branch and make no other.

Finish with "Ending a session" in the README: checks, a fresh review, tracker, session log, documents and a new handoffs/NEXT_PROMPT.md. Then commit and push. Say plainly what was not checked, and give me the next prompt in the chat, ready to paste. Do not offer to start sessions for me.
```

**Waiting for the owner:** Q-05, the free version (frees 020). Q-04 and Q-10, one sitting of about 35 minutes with `LISTENING_LIST.md` (frees 015, 016, 022 and then 019). Q-08, the store (021). Q-13, turning sideways on a tablet, has a default and stops nothing.
