# Mobile performance

Role: performance and rendering engineer. No new phone measurements were made for this report: the owner's phone was in use. Numbers are from `docs/EVIDENCE.md`.

## A. Assessment

Very good on the one phone tested. The unknowns are 120 Hz, a cheap phone, heat and battery.

## B. Today

OpenGL ES 3 at up to 2 dots per dp, stretched by the display hardware. Three frames go round so nobody waits. Coarser steps at 1.6, 1.3 and 1. About one late frame in 700 at 60 Hz. The picture room has its own low-priority context.

## C. Weaknesses

| # | Weakness | Severity |
|---|---|---|
| P1 | The lake is drawn at the full rate for as long as the game is open, even when nobody touches it. A puzzle player thinks for long stretches. Cost in battery and heat unknown | Medium |
| P2 | `Pacing` compares with 19.5 ms, which is a 60 Hz idea. A 120 Hz phone that manages only 60 never steps down | Medium, unmeasured |
| P3 | Not run on a cheap phone. The older flat version is there but plainer | Medium |
| P4 | Background work is about to be added (`Outlook`) | To watch |

## D. Proposals

1. Measure first: ten minutes of play and ten of stillness on the Note 10 Lite, and the same on a 120 Hz and a cheap phone if they can be borrowed.
2. If stillness costs much, ask for 30 frames a second after 20 s without a touch, when no flight, spring or ripple is alive, and full rate at the first touch. The glitter is slow enough to allow it.
3. Make the limit in `Pacing` follow the display's rate.
4. `Outlook` runs on one background thread, stops when the position changes, and is capped.

## E. Considerations

`Clock.run`, `Pacing.kt`, `LakeSurface.android.kt`. Judge only with the `speed` build.

## F. Risks

Changing rate can itself make a visible hitch. If the change can be seen, leave it out.

## G. Depends on

All picture changes (012, 018) and touch feedback (015) come first, so that the final game is what gets measured.

## H. Questions

Q-09 (which phones can be borrowed).

## I. Accepted when

On the Note 10 Lite, boards 15 and 16 or their successors: at most one late frame in 700 and never two together, with `Outlook` running. No thermal warning in ten minutes. App open within 0.3 s.

## J. Priority and confidence

Measuring: high. Proposal 2: only if the numbers ask for it. Confidence in 3: high.
