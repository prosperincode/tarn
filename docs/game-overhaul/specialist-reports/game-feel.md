# Game feel

Role: game feel and interaction specialist. From the code, the browser and an emulator. Nothing was felt in the hand.

## A. Assessment

Excellent on paper and on screen: rules first, animation after; even skips that can be counted; heavier piles settle deeper. Vibration is the weak part, and aiming has one rough edge.

## B. Today

Drag from 14 px, send past 16 px, tap under 12 px. Skip 0.185 s. Springs for bob and lean. Vibration 4 to 24 ms, one-shot.

## C. Weaknesses

| # | Weakness | Severity |
|---|---|---|
| H1 | One-shot vibrations are what Android advises against (R2). At 4 and 5 ms many motors may give nothing | Medium |
| H2 | Skips are the thing being counted, and they cannot be felt | Medium |
| H3 | Near a diagonal, the aimed direction flips with the smallest movement, each flip with a tick | Medium |
| H4 | Undo is one tap per move | High, see gameplay |

## D. Proposals

1. **A small language of touches:** pick up (low tick, soft), aim (tick), each skip (tick, a little stronger each time), land (thud, by height in three strengths), undo (tick), release (two thuds). Phones without these primitives get the predefined click and tick; phones without those keep today's landing buzz and nothing else.
2. **Aim that holds:** once a direction is chosen, the other axis must be 1.2 times as long to take over.
3. **Hold undo,** with a tick for each move taken back.

## E. Considerations

`Senses.buzz(ms)` becomes a named touch; `Score.kt` decides, `Motor.kt` performs. `motion.json` records milliseconds, so `MotionTest` compares through a small table. The web keeps milliseconds. H3 is in `Thumb.kt` and `view.js drag()`.

## F. Risks

A tick on every skip of a five-place move may be too busy. The vibration must stop with the phone's own touch setting, as now.

## G. Depends on

Audio (ticks and notes at the same instant), performance (the desk thread does the work, as now).

## H. Questions

Q-10 (the owner's hands are needed).

## I. Accepted when

With the screen covered, the owner can count the skips of a three-place move by touch. A drag at 45 degrees does not flicker between directions.

## J. Priority and confidence

2 and 3: high. 1: medium until felt.
