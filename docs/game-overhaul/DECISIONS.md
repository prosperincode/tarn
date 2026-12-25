# Decisions

**Status:** *Standing* was decided before this plan by the owner or the project. *Decided by the owner* is an answer from `QUESTIONS.md`; only the owner changes it. *Planned* is approved within the plan; the owner may overrule it. *Needs the owner* may not be built until answered.

To change one: add a new row in the change log at the bottom, change the entry, then every task that names it.

| ID | Decision | Why | Turned down | Reports | Touches | Status |
|---|---|---|---|---|---|---|
| D-001 | Web first for rules, boards and motion; Kotlin follows with recorded data. Phone-only things in Kotlin only | Fastest trying-out, best safety net | Kotlin leads and the web is frozen | technical-architecture | All | Standing (`CLAUDE.md`) |
| D-002 | Fix what is known, build one shore, then build the rest. The owner is the only tester: they play the app on their own phone, and after that it is made ready for the Play Store | The owner's word | A test with other people | game-direction | Order of tasks | Decided by the owner, 25 December 2026 (Q-11) |
| D-003 | Lasting keys: `p101` to `p510`. The path is a list of keys. Saves from before are dropped | A place in a list cannot be a name | Keep `p0` upwards; write a conversion | technical-architecture | Saves, sheet, tests | Planned, see Q-07 |
| D-004 | Every board passes the quality rules in the blueprint, section 4 | F3, F4, F13 | Pick by feel alone | progression-level-design, qa-reliability | Generator, tests, all made boards | Planned |
| D-005 | A finished board reopens on its finished picture until the player leaves it. "Finished" is worked out from the moves | F6, F7 | Open the next board (today); only add `density` | state-machine-audit | `Session`, `Stage`, `kit.js`, `shell.js`, three tests | Planned, see Q-06. Built in 001 |
| D-006 | Honest light, with a thin ring round undo after the second lost move | F1, F2 | As today; undo warms at once; mist or darkness | gameplay, art-direction, animation-vfx | `Stage`, `view.js`, undo | Decided by the owner, 24 December 2026 (Q-01, A) |
| D-007 | Undo can be held: 0.35 s, then every 0.22 s | About five taps are needed today | A jump to the last good position (gives the answer away) | gameplay, game-feel | Undo, `motion.json` | Planned |
| D-008 | Show the sum at each landing while a pile is held or picked | Removes adding, keeps thinking | Show the second move ahead | gameplay | `LakePen`, `view.js` | Planned |
| D-009 | The aim holds until the other axis is 1.2 times as long | Direction flickers near a diagonal | None | game-feel | `Thumb`, `view.js` | Planned |
| D-010 | End lines are true. Made boards store how many resting places they have, or 0 for not known, which says "Resting places found: *n*" | F13 | Drop the line | player-engagement | Generator, `endLine`, `line()` | Planned |
| D-011 | Found resting places carry a flat mark when a board is played again | Gives replay a purpose | A list in the sheet | gameplay | `LakePen`, `view.js` | Planned |
| D-012 | Each shore has its own hills and a small lean in the hour | Variety within one lake | One look for all; one for each board | art-direction | `art.js`, `lake.js`, `Hills.kt`, `Light.kt`, `Keepsake` | Decided by the owner, 25 December 2026 (Q-03, A). Built in 012 |
| D-013 | Mark the app as a game. On wide screens the lake fills the screen | F9, R1 | Rely on the portrait lock | ui-ux, mobile-performance | Manifest, `TarnApp`, `LakePainter` | Planned |
| D-014 | Piles are items for a screen reader, with their moves as actions | F8 | A separate text mode | ui-ux | `TarnApp`, new file | Planned |
| D-015 | Named touches made with Android's primitives, with fallbacks | F11, R2 | Longer one-shots | game-feel | `Senses`, `Score`, `Motor` | Planned |
| D-016 | No state-machine library, no other new library before payment | Nothing needs one | XState and the like | state-machine-audit | All | Planned |
| D-017 | `Outlook` has a limit; "do not know" counts as "can be finished" | A wrong "lost" would be a lie | Wait for the full answer | technical-architecture, mobile-performance | `Outlook` | Planned |
| D-021 | Work on made boards is limited by positions looked at, not by time. A made board in play is saved whole and read back | R9; both languages must stop at the same place, and the app opens saved boards on the main thread | A time limit; making it again | technical-architecture, mobile-performance | Generator, saves | Planned |
| D-018 | Work on the current branch. No branches or worktrees with branches | The owner's global rule | The planning brief's "dedicated branches" | None | All sessions | Standing |
| D-019 | iPhone is out of scope | The owner, 24 December 2026 | None | None | All | Standing |
| D-020 | Name, theme, price and launch order are the owner's. No task chooses them | `CLAUDE.md` | None | None | 020, 021 | Standing |

## Change control

When a task finds that something here is wrong: stop that part, write down what was seen, check it, list the tasks and decisions it touches, and choose the smallest sound change. Changes to a *Needs the owner* or *Standing* entry, to the vision, or to the architecture in section 10 go to `QUESTIONS.md` first. Smaller ones are made and logged.

| Date | Decision | Change | Why |
|---|---|---|---|
| 2026-12-24 | All | First version | Planning |
| 2026-12-24 | D-006 | The owner chose A: the light holds at once, the ring comes after the second lost move | Q-01 answered |
| 2026-12-24 | D-021 | Added after the trial in R9 | Spires on 10 or 11 stones took seconds |
| 2026-12-25 | D-005 | One exception: the web's `#clean` screen, a tool for filming, opens the next board instead | It has no buttons, so a finished picture could not be left |
| 2026-12-25 | D-005 | Added: a finished board that is opened without its record or picture gets it then, once | On Android "Picture" stopped the game when there was none, as in a save from an older build |
| 2026-12-25 | None. Baseline F13, tasks 002 and 003 | 89 made boards have one resting place, not 90; without moss 72 of 86, not 73 | The old position key hid a finish on `e49`. Counted three ways, see R11 |
| 2026-12-25 | D-017 | The limit stays at 20,000. It now counts each position once, so 0.06% of answers are unknown instead of 0.6% | Measured in 002, R11 |
| 2026-12-25 | D-007 | In the app the button keeps `clickable`. An inner `pointerInput` takes the touch first | The task asked to rebuild focus, keys and `onClick` by hand. This way they are the platform's own and cannot be lost |
| 2026-12-25 | D-007 | On the web a touch that is taken away (page hidden, sheet opened, `pointercancel`) is no longer sent as a move | Noted for 004 in the tracker. The app already did so, and a hold must end the same way |
| 2026-12-25 | D-007 | A finished board does not go on to its release while undo is pressed. The task said a change of phase ends the hold | Found in review: undo pressed just before everything held still was lost, against section 7 of the same task. The longest wait is 0.35 s |
| 2026-12-25 | D-006 | The test board is old board 13 (index 12), not 12 (index 11) | The task says "always the tallest" ends with 1 and 8 stones. Index 11 has 8 stones and ends with 1 and 7. Index 12 has 9 and ends with 1 and 8, at 87.5% of the old light. Both are in the tests; the recorded run is on index 12 |
| 2026-12-25 | D-006 | The ring stays until the board can be finished again, also at the first lost move on the way back | The task gives two rules: it stands from the second lost move, and it fades when the board can be finished again. Going back one move at a time, the ring would have left one move too early and said "enough" when it was not |
| 2026-12-25 | D-006 | Questions are asked in the order of the moves. A newer move does not stop an older question; an undo past it, a restart or another board does | The light needs to know which move lost the board first. Each question is small, and the order gives that without asking again |
| 2026-12-25 | D-006 | A board opened again stands in its own light at once if the answers are there before the first picture, and otherwise eases to it | The task only says to ask about each position. Seen on a lost board: no jump |
| 2026-12-25 | D-006 | `later()` and its key are gone, not only the key | The switch `early` was their only user |
| 2026-12-25 | D-006 | The switch `honest` is on the web only | The app has no developer switches, and none was asked for |
| 2026-12-25 | D-008 | The step-aside rule holds for every count, not only for sums, and the last skip number may sit lower on a very tall pile | Measured before any change, on all 119 stored boards: 5,103 times in 716,072 pictures at 320 x 568 a skip number and a count, or two skip numbers, lay on each other, by up to 13 px. No sum ever touched anything. "No number lies on another" could not be true without this. See R14 |
| 2026-12-25 | D-008 | A number steps aside when a figure would be covered, not when two discs meet at the rim | With the stricter rule counts hopped aside and back while aiming, where there was nothing wrong to see |
| 2026-12-25 | D-008 | In the app one class, `Numbers.kt`, places the numbers for the lake and for the plain board | The rule was written twice before, and it has grown |
| 2026-12-25 | D-008 | The place of a held pile's own count depends on the aim, not on how far the thumb has gone. Pulled down, it stops short of the first skip number instead of moving to the side | Found in review: chosen from where the pile was drawn, it jumped 0.47 of a cell to and fro while the thumb moved a pixel or two |
| 2026-12-25 | D-004 | Each spire by itself must change the moves in 10% of positions, not the spires together | The blueprint says "each special piece". One spire could have carried two idle ones |
| 2026-12-25 | D-021 | With quartz and spires a board has at most 10 stones. The task named only "spires alone: 9" | With 11 stones no try could be counted within the limit, and an uncounted plain board came out |
| 2026-12-25 | D-021 | A try whose plain board cannot have more places than the best so far is skipped before spires are placed. If spires were wanted and none could stand, the best counted board without them is taken before an uncounted one | A spire never adds a place. It saves work, and in 200 endless boards and the 103 stored ones no board is uncounted |
| 2026-12-25 | D-021 | Finding a new answer after a spire closed the old one may look at 1,000 positions, counted in the limit | `solve` has no limit of its own in the task. 1,000 was enough every time |
| 2026-12-25 | D-021 | Bonus board *n* is as large as endless 19 + *n* | "Bonus as endless from 20" can be read in two ways |
| 2026-12-25 | D-017 | In the app the search keeps a position as two numbers in flat arrays, for the honest light too. Same positions, same order, same answers | The slowest board took 6.8 s cold. The task allows a lower limit on work, but this kept the better boards. See R15 |
| 2026-12-25 | D-010 | A save without its board, or with a damaged one, is made again on another thread before the screen is set | The task says "make it again", and that `Session.init` runs on the main thread. Until then the window is plain water. A board that needs this is rare |
| 2026-12-25 | D-010 | In the app "Next" also waits, dimmed, if its board is not there yet | The task names only the tiles. Without it a fast tap would have made a board on the main thread |
| 2026-12-25 | Q-07 | The new store holds everything, so the chosen light and the switch for sound start afresh in the app too | Default A in use, and nothing is released. The web keeps sound, which has a key of its own |
| 2026-12-25 | D-004 | Difficulty is one number for sorting and asking: the exact chance that a player who moves at random finishes. The three numbers of rule 3 are still worked out and shown | The three together put old board 12, the breather, above 11 and about level with 13. The exact chance puts it below both, and does not stop at 0 on large boards as 400 games do. See R16 |
| 2026-12-25 | D-004 | The workshop also refuses a ring that decides nothing (the cairn could stand nowhere else), unless the idea asks for it with `show.rests` | Found in review. The blueprint judges pieces by the moves they change, and a ring changes none |
| 2026-12-25 | D-004 | "Always building the tallest pile" is an exact chance in the workshop, with every tie followed. The maker keeps its six games | Found in review: "fails" was untrue on 28 of 154 boards. Changing the maker would change every made board |
| 2026-12-25 | None. Task 007 | The workshop takes a board further apart than `make` does with `start` | `make` stops as soon as no pile is too tall. Boards with one tall pile among single stones hardly ever came out |
| 2026-12-25 | D-021 | The workshop's work is counted in positions too: 1,000,000 for an idea, which the idea may change. A path board has at most 20,000 | Same idea, same sheet, on any computer. 20,000 is where the light gives up, so on a path board it always knows |
| 2026-12-25 | None. Task 007 | `measure.js` walks the positions itself instead of asking `Outlook` | It needs the chance and the best answer of every position, which `Outlook` does not keep. The tests compare the two |
| 2026-12-25 | D-003 | Eleven old boards stay for now, as `p901` to `p912` without `p904`, on a "shore" 9 of their own. The sheet shows them under "More boards" | They are stop-gaps until 010 and 011. With the first shore's ten under "The path", a tile number means the place on the shore, which is what 013 will build on |
| 2026-12-25 | D-003 | What was found on `p0` to `p15` stays in the store under its old key and is not read | Q-07, default A. Taking it out would need code that runs for nobody: nothing is released |
| 2026-12-25 | None. Task 008 | Tests, recordings and Kotlin's tests ask for a board by its kind (`tools/kinds.js`, `Kinds.kt`) or bring their own board | Eleven boards will leave the path in 010 and 011. A test that names a key would break each time, or worse, go on with a board that no longer shows what it is about |
| 2026-12-25 | D-003 | `data/keys.json` remembers every key with its board. `make_data.js` writes nothing if a key has got another board, and `tests/boards.js` checks it | Found in review: nothing held "a key belongs to its board for ever". Before a release a line may still be taken out by hand, as long as no player has had that board |
| 2026-12-25 | D-002 | No test with other people, now or later. 009 is closed, and 010 waits for 008 and Q-02 only. The script, its limits, the pages and the server made for it are taken out. The faults mended in the play log stay mended | The owner is the only user and the only tester |
| 2026-12-25 | D-004 | The path has 50 boards in five shores of ten | The owner's answer to Q-02 |
| 2026-12-25 | D-004 | Shores two and three are chosen by a search of its own and judged by `tools/measure.js`, not by an idea for the workshop | The workshop cannot ask for moss inside a board or at its edge, for a mirrored shape, or for a spire that closes a move on the way of the stored answer. The same measures and tests decide in the end. How it searched is in R17 |
| 2026-12-25 | None. Task 010 | `p903`, `p905` and `p908` left the path too, not only the two old boards with moss | They have no piece at all. After ten boards of spires they would have come as a step back. Six old boards stay, all with quartz or a ring, until 011 |
| 2026-12-25 | None. Task 010 | The boards sheet names the shores already: Open water, Moss, Spires. 013 was to do it | With three shores there would have been three headings "The path", each beginning again at 1, and a screen reader could not tell the tiles apart |
| 2026-12-25 | D-004 | "Everything together" on the last board means spire, quartz and ring, without moss | With moss the last pile always stands on the moss, so a ring decides nothing. Rule 1 says every piece has to matter |
| 2026-12-25 | None. Task 011 | "Keep the quartz free until the end" is held by a test as: the quartz pile moves once in the stored answer, and that is the last move | Nothing can land on quartz, so its pile makes the last move on every board. What a board can ask is how often it moves before that |
| 2026-12-25 | D-018 | Commit and push at the end of each task, still on the current branch and never on a new one. The next prompt is given in the chat | The owner asked for it |
| 2026-12-25 | D-012 | Five shores, on the web and in the app | The owner's answer to Q-03 |
| 2026-12-25 | D-012 | A lean changes the hue and not the reading: sky, mist and water are never brighter than on the first shore, the sun never darker, and hardly brighter | All marks are light on darker water. This way no mark had to be changed. The numbers are in `EVIDENCE.md` |
| 2026-12-25 | D-012 | The clouds are the same on every shore. In the pictures of the trial each shore had others | Clouds would have to jump or slide while one shore turns into another. The hills and the light carry the difference |
| 2026-12-25 | D-012 | A stone waits until the hills have changed on every way to another shore, also from the sheet in the middle of a board, where stones used to rise at once. On the same shore nothing is different | Step 4 of the task. Found in review |
| 2026-12-25 | None. Task 012 | The dial `shore` knows `'five'` and `'same'`. `'each'`, hills for every single board, is gone | It was turned down with D-012, and it would have needed hills made during play |
