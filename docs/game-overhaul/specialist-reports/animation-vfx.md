# Animation and effects

Role: animation and effects specialist.

## A. Assessment

Very good. Motion has reasons (skips keep their pace because real ones do), and reduced motion is respected. Little to add; a few new moments need to match.

## B. Today

Flights, bob, lean, ripples from a real wave equation, beads of water, marks that fade in 1.3 s, a 4.2 s release.

## C. Weaknesses

| # | Weakness | Severity |
|---|---|---|
| V1 | Undoing several moves restarts the glide each time; held undo will show this | Medium |
| V2 | Overlapping rings can look busy, noted by the blind readers | Low |
| V3 | The release is always the same length, also on the fortieth board. A tap skips it after 1.2 s | Low |

## D. Proposals

1. **Rewind (V1):** while undo is held, each pile glides home in 0.22 s with a low arc, and the next leaves as it lands. With reduced motion the piles change places without gliding.
2. **Held light:** the sunrise eases to a stop with the same curve it moves on. No separate effect.
3. **The ring round undo:** fades in over 0.6 s and stays still. Pulsing is kept for "no move left".
4. **Sums while aiming:** the number appears with the ring it belongs to, without a movement of its own.
5. **Marks of earlier finishes:** a small flat stone just under the surface, still, bent by ripples like everything else.

V2 and V3 stay as they are until the five-person test says something about them.

## E. Considerations

`Stage.undo`, `view.js undo()`; `motion.json` must gain a run with held undo. At most three piles may be in the air during a rewind.

## F. Risks

Rewinding twelve moves takes 2.6 s. That is meant to be watchable; letting go must stop it at once.

## G. Depends on

Game feel (hold time), art (held light), audio (one soft tick for each step).

## H. Questions

None.

## I. Accepted when

Frame by frame, web and Kotlin agree on a held undo. Nothing flashes: the brightness check in `docs/EVIDENCE.md` is repeated for a full rewind.

## J. Priority and confidence

1 to 3 high, with their tasks. 4 and 5 medium.
