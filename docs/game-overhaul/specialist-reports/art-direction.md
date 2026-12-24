# Art direction

Role: art director.

## A. Assessment

The best part of the game. Stones, water and hour agree with each other, and the finished picture is worth keeping. The task is to protect it, spend it well, and stop it saying things that are not true.

## B. Today

Everything is drawn by shaders and code. Two lights, each with three moments. One lake for every board (`LOOK.shore = 'same'`, a matter of taste already looked at in `reference/choices/`).

## C. Weaknesses

| # | Weakness | Severity |
|---|---|---|
| A1 | The dawn tells of progress on a lost board (F2) | High |
| A2 | Fifty boards on one unchanging lake will wear thin; the light is the only variety | Medium |
| A3 | A tall pile covers the row behind it, a known weakness of the view | Medium |
| A4 | Wide screens show plain bands beside the lake (F9) | Medium |
| A5 | Finished pictures differ only by stones and light, so an album of fifty looks alike | Medium |

## D. Proposals

1. **Held light (A1):** when a board is lost, the sun simply stops climbing. Nothing darkens, nothing turns red. It must be shown with a second sign that is not colour: the thin ring round undo.
2. **Five shores (A2, A5):** one lake, five places to stand on it. Each has its own hills and its own small lean in the hour, inside the same three moments:

| Shore | Hills | Hour leans to |
|---|---|---|
| 1 Open water | Today's, low and wide | As today |
| 2 Moss | Closer, wooded | Greener shade in the near hill, more mist |
| 3 Spires | High and steep | Cooler, clear |
| 4 Quartz | Far and flat | Pale, high cloud |
| 5 The ring | A bowl of hills round the sun's place | Deepest gold |

   The web lake already takes a seed for its hills. Lean means at most a small shift in the existing colours, checked with the contrast script. Daily, endless and bonus boards keep shore 1.
3. **Tall piles (A3):** leave the view alone. The number already steps aside. When choosing boards, avoid those whose stored answer needs a pile of six or more in front of a pile the player must read.
4. **Wide screens (A4):** let the lake fill the screen and keep the board in the middle 520 dp.

No generated images are needed for the game. For the store icon and splash, the present ones are placeholders drawn by the game. Suggested brief if the owner wants alternatives later: "Three smooth river stones, dark, rust and pale, balanced on still water at first light; low sun behind; soft blue to peach sky; no text; simple enough to read at 48 px; square, subject inside the middle 66%". A render of the game's own cairn is likely to be truer.

## E. Considerations

`LIGHTS` and `LOOK` in `art.js`; `shore()` in `lake.js`; `Hills.kt`, `Light.kt`, `LakePen.kt`; `Keepsake` needs one more number for the shore, with a default for old ones.

## F. Risks

Shores can cost calm if they shout. The owner chose one shared lake before; five shores is a middle way and needs a new yes.

## G. Depends on

Level design (shores), animation (held light), performance (wide lake).

## H. Questions

Q-01, Q-03.

## I. Accepted when

Shown five finished pictures side by side, a person can tell the shores apart, and still says it is one lake. Contrast of every mark stays at or above today's figures in `docs/EVIDENCE.md`.

## J. Priority and confidence

1: highest. 2: high after the test, medium confidence. 4: medium. 3: a rule for choosing boards.
