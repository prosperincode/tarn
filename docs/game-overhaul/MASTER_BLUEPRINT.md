# Tarn: master blueprint

The one plan. Where a specialist report says something else, this page wins. Changes go through `DECISIONS.md`.

Items marked **[owner]** wait for an answer in `QUESTIONS.md`. Everything else is approved within this plan, and the owner can overrule any of it.

## 1. Vision

**A quiet lake that answers you honestly.** Each pile's height tells you what it can do. The light tells you how the board stands. Finishing is worth looking at.

**For:** people who like a small puzzle in the evening, on one thumb, without being chased.

**Design rules, in order:**

1. Never say anything untrue: not in words, not in light, not with a piece that does nothing.
2. Never punish. No clocks, lives, streaks, lost progress, flashing or shaking.
3. Teach with boards, not text.
4. The player works things out. The game shows what is, never what to do.
5. The simplest thing that does it.

## 2. What stays exactly as it is

The rule and its five parts. Drag and tap. Rules ahead of animation. The look of stones and water. The release. Free, endless undo. No network in the game itself. Web first, then Kotlin, with recorded data between them. No new library except for payment.

## 3. Play

| Change | In short | Decision |
|---|---|---|
| Honest light (chosen by the owner) | The sunrise follows joins only while the board can still be finished. After a second lost move, a still, thin ring round undo. No move left: undo warms, as today | D-006 |
| Hold undo | A tap takes back one move. Held 0.35 s, it goes on every 0.22 s until let go | D-007 |
| Count ahead | While a pile is held or picked, each landing shows the height the joined pile would have | D-008 |
| Aim that holds | The other axis must be 1.2 times as long to take over | D-009 |
| True end lines | The number of resting places is counted for made boards. If not known, only what was found is said | D-010 |
| Places found | Earlier resting places carry a small flat mark, at the foot of the pile there, on a board played again | D-011 |

## 4. Boards

**Five shores of ten [owner: how many]:** Open water, Moss, Spires, Quartz, The ring. Details in `specialist-reports/progression-level-design.md`, D.

**Every board, path or made (D-004):**

- each special piece changes the possible moves in at least 10% of reachable positions (30% on the board that introduces it);
- no path board is another one turned or mirrored;
- made boards without moss or a ring have two resting places or more when one can be found in the tries allowed; otherwise the best one found is used;
- spires are placed where some reachable move really skips across.

**Path boards also:** a third or more begin with a taller pile; on average half the moves of the stored answer go further than one place; each has a sentence saying what it is for.

**Endless** grows from 7 or 8 stones (boards 1 to 10) to 11 at most, easier every fifth. **Daily** 8 to 10. **Bonus** as endless from board 20. Spires without quartz only on 9 stones or fewer. Making a board has a limit counted in positions (D-021).

**Keys (D-003):** path boards are `p` and shore times 100 plus place: `p101` to `p510`. The path is an ordered list of keys.

## 5. Returning

Today's board, a month of days that can all be opened, shores that fill with pictures, an album that keeps everything, places still to find. No notifications, streaks or percentages.

## 6. Picture

One lake, five places to stand on it **[owner]**: own hills and a small lean in the hour for each shore (D-012). Two lights as now. On wide screens the lake fills the screen and the board stays in the middle (D-013). No colour is the only sign of anything.

## 7. Screens

The board, the boards sheet, the picture. No start screen, no menu. The sheet shows the path as shores, one row or two of small tiles each, folded beyond the furthest shore reached; folded shores can be opened, so nothing is locked. The end line keeps a contrast of 4.5 or more. Touch areas 48 dp or more. Text at twice the size fits at 320 dp.

**Without seeing (D-014):** every pile is an item with its height, place, kind and legal moves as actions.

## 8. Motion

As in `docs/LOOK_MOTION_SOUND.md`, plus: rewind (0.22 s a pile, low arc, at most three in the air), the ring round undo (fades in over 0.6 s, then still). Held light uses the sunrise's own easing. With reduced motion, rewinding does not glide.

## 9. Sound and touch

- Listen first **[owner]**, then change. Likely: a quiet water bed, an octave for small speakers. A lost board makes no sound.
- Touches (D-015): pick up, aim, skip, land in three strengths, undo, release. Made with Android's primitives where the phone has them, its predefined effects where not, and today's landing buzz before that. The phone's own touch setting rules.

## 10. Architecture

- The same layers. One new module beside the rules, `Outlook`: can this position still be finished, and how many resting places are there. It has a limit, and "do not know" always counts as "yes, it can".
- Who owns what: `Session` owns moves and saving. `Stage` owns phases and time. `Outlook` answers questions and changes nothing. Compose owns only sheets and buttons.
- A saved board is finished when its moves solve it. A finished board reopens on its finished picture until the player leaves it (D-005).
- A made board in play is saved whole, so opening the app never makes one (D-021).
- `golden.json`, `boards.json`, `levels.json` and the Kotlin path list come from one tool (F14).
- No state-machine library.

## 11. Speed

On the Galaxy Note 10 Lite with the `speed` build: at most one late frame in 700, never two together; open in 0.3 s or less; no thermal warning in ten minutes. `Outlook` never runs on the main thread and answers 95 times in 100 within 0.5 s. Nothing is made during play that is not made today.

## 12. Platforms

Android 8 and later, phones first, tablets and folding phones well behaved. The web build is the workshop. iPhone is out of scope until the owner brings it up.

## 13. The free version **[owner]**

The owner's plan is free with ads and one payment that removes them. It needs answers to Q-05 before any design. What already holds: offers sit between boards, are optional, may give a light or a bonus board, and never a hint, a move or a way past a board.

## 14. Testing standard

`node tests/run.js` and `./gradlew :shared:jvmTest` pass after every task. A task that regenerates recorded data says which numbers were meant to change. What can be seen is looked at in the browser and on an emulator. What must be felt or heard is marked "not checked" until the owner has done it.

## 15. Turned down or put off

| Idea | Answer | Why |
|---|---|---|
| Show the best move, or warn before a losing one | No | Plays for the player |
| Show where a joined pile could go next | Later, if the owner finds counting is the trouble | Count ahead may be enough |
| Stars, scores, streaks, timers, power-ups | No | Against the calm rules |
| A new kind of piece | No | Four pieces are not yet used well |
| A moving 3D camera, a game engine, React Native | No | The present picture is better than a rewrite would reach |
| Darken or mist over a lost board | No | Feels like blame. Holding still is enough |
| A separate vibration switch | No | The phone has one |
| Own hills for every single board | No | Five shores give variety and keep one lake |
| Start with a rewrite of state handling | No | Two small fixes are all it needs |
| A lower frame rate when still | Only if measured heat or battery asks for it | May show as a hitch |
| iPhone | Out of scope | The owner's word |

## 16. How the conflicts were settled

| Between | Conflict | Settled |
|---|---|---|
| Gameplay and engagement; puzzle depth | Telling early saves people from wasted moves, but can turn the puzzle into trial and error | Two steps: quiet light at once, plain ring after the second lost move. The owner chose this on 24 December 2026, and judges it by playing |
| Art and calm | Variety for fifty boards against one restful lake | Five shores, small shifts, stills shown before building |
| Level design and speed | A full count of a board can take seconds | Limits on stones and on positions looked at; done ahead, in the background |
| Animation and speed | Rewind could put twelve piles in the air | Three at most |
| UI and the rule that nothing is locked | Fifty tiles are a wall | Folded, never locked |
| Game feel and audio | A tick for every skip and a note for every skip | Same instant, soft; the owner judges by hand and ear |
| Direction and level design | Fifty boards at once, or in steps | Ten, then the rest |
| Architecture | Two copies of everything against speed of work | Keep both: the recorded data has already caught many mistakes. Phone-only things are written once |
