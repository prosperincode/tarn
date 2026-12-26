# Next prompt

**For:** task 014, Marks where the cairn has rested. **Written:** 26 December 2026, after 013. Paste the text in the box into a new conversation in `C:\rn\GAMES\Tarn`.

```text
Continue the overhaul of Tarn in C:\rn\GAMES\Tarn with task 014, "Marks where the cairn has rested".

You have no memory of earlier conversations. The memory is in docs/game-overhaul. Read, in this order: CLAUDE.md, docs/game-overhaul/README.md, TRACKER.md, implementation/014-places-found.md and what that file names, and docs/LOOK_MOTION_SOUND.md. If this prompt and the tracker disagree, the tracker wins: tell me.

Before changing anything, follow "Starting a session" in the README. Everything is committed and pushed, so git status should be clean: if not, tell me what is there. Run node tests/run.js, and ./gradlew :shared:jvmTest from kmp. Expected: 14,912 checks and 100 tests, all passing.

What must hold: when a finished board is played again, the places where its cairn has rested are marked, weaker than any pile, ring or number, and never to be taken for one of them, in both lights and in grey. The marks are taken once, when the board opens, and do not change during it. A board with one resting place, and one that was never finished, looks exactly as before, value for value in picture.json. The finished picture never shows them. The web game and the app show the same. No mark counts what is missing.

I am the only user and the only tester. Never suggest or plan a test with other people. Use emulators you started yourself, not my phone. Work on the current branch and make no other.

Finish with "Ending a session" in the README: checks, a fresh review, tracker, session log, documents and a new handoffs/NEXT_PROMPT.md. Then commit and push. Say plainly what was not checked, and give me the next prompt in the chat, ready to paste. Do not offer to start sessions for me.
```
