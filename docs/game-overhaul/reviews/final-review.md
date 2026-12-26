# Final review

**Not run yet.** It starts when every task in `TRACKER.md` is COMPLETE. It is not a formality: that tasks are marked COMPLETE proves nothing. Look at the game itself.

**Who:** a fresh reviewer who built none of it. If that is not possible, write so in the result.

## What to compare

`PROJECT_BASELINE.md`, `MASTER_BLUEPRINT.md`, `DECISIONS.md`, all task files, the code since `b7ca4c0`, the recorded data, the pictures, the tests, the numbers for speed, and the game played by hand.

## Steps

1. Both test commands, from a clean build.
2. Each finding F1 to F14: is it gone? See it, do not read it.
3. Each row in the blueprint, sections 3 to 13: done, changed by a decision, or missing?
4. The regression list below, on the web, on a phone emulator with the oldest and newest Android, on a tablet emulator, and on a real phone if there is one.
5. The 18 questions in `phase-reviews.md`, for the whole game.
6. Take three fixes out, one at a time, and see that a test fails for each. Put them back.
7. Read the documents as somebody new: can the game be understood, built and changed from them?

## Regression list

- First start: hint, first move by drag, by tap, wrong move, board 1 finished.
- Undo: tap, hold, let go half way, undo in flight, undo of the winning move.
- Lost board: light, ring, no move left, undo back to an open board.
- Every kind of piece, first and last board of every shore.
- Release in full, skipped early, skipped late, with less motion.
- Picture: seen, saved, shared. Album: oldest picture found again.
- Daily, a past day, endless 1 and 31, bonus.
- Both lights. Sound off, touch off. A call, headphones out, another app playing.
- Closing, killing, turning, folding, new text size, new display size, in each phase.
- TalkBack through one board. Text at twice the size at 320 dp.
- Without a network. Everything works but ads, their form and the payment.
- What the free version offers, in every state of payment.

## Result

One of two, with date and reviewer:

- **APPROVED:** no "must" is open, and every "should" is fixed or accepted by the owner in words. Overall status: COMPLETE.
- **CHANGES REQUIRED:** each open finding becomes a task with the next free number, its file, its row in the tracker and in `DEPENDENCIES.md`. Overall status: REMEDIATION. When they are COMPLETE, this review is done again for what they touched and for the regression list.

What nobody has felt, heard or tried is listed under the result, also when it is APPROVED.

## Findings

None yet.
