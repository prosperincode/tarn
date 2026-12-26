# Tarn: game specification

A pile of river stones skips exactly as many places as it is tall and must land on another pile. Finish with one cairn.

This describes what the game does. The code in `game/js` is the final word wherever the two differ.

## Boards

| Field | Meaning |
|---|---|
| `w`, `h` | Columns and rows |
| `c` | Stones on each cell, left to right, top to bottom. 0 is open water |
| `rock` | Cells with a spire. A pile cannot skip across one. No stones stand on them |
| `root` | Cell of the mossy pile. It never moves, but others may land on it |
| `white` | Cell of the pile whose top stone is quartz. Nothing may land on it. The quartz travels with its pile |
| `ring` | The only cell where the final cairn may stand |
| `sol` | One stored answer, as moves |
| `ends` | How many different cells the cairn can finish on, or 0 if nobody has counted them. Used by the end line |

Missing fields mean the board does not have that thing.

Cells are numbered from 0. Boards have a key: `p101` is a board of the path, `d20270104` is the daily for that date, `e1` upwards are endless, `b1` upwards are bonus boards.

## The path

The path is an ordered list in `game/js/levels.js`. Each entry has a `key`, a `shore` (the part of the path it belongs to), `for` (what the board is for, in one sentence, for whoever chooses boards and never shown) and the `board`.

**A key belongs to its board for ever.** What a player finds is kept under it. It does not say where the board stands: next, the first unfinished board, the hints, the sheet and film mode all walk the list. So a board can be put in, taken out or moved, and everything that was found stays with the board it was found on. A key is never used again for another board: `data/keys.json` remembers every key there has been, `make_data.js` refuses one that has got another board, and `tests/boards.js` checks it.

| Keys | What they are |
|---|---|
| `p101` to `p110` | The first shore. They teach that height is distance, without a word: one stone and then two, a pile of two already standing, a pile that moves again and again, the first board that is easily lost, a pile too tall to go anywhere, a corner, a rest, a stone left behind on purpose, a long first move, and which pile to grow |
| `p201` to `p210` | The second shore: moss, a pile that waits. It begins with moss inside a small board where nothing can go wrong, then asks for piles of the right height, puts the moss at an edge, rests on board 7, and ends with a skip of five places onto the moss |
| `p301` to `p310` | The third shore: spires, lines that are closed. In its first position a spire already closes the obvious skip of the pile of three. One spire on the first four boards, then two, with a rest on board 7 |
| `p401` to `p410` | The fourth shore: quartz, a pile nobody can land on. So the quartz always makes the last move. On the first board it has to make the first one too, and gathers everything on its way. On boards 2 to 5 it moves in time, board 6 is a rest, and on 7 to 10 it is kept free until the end, on the last three beside a spire or two |
| `p501` to `p510` | The fifth shore: the ring, where and not only how. On the first board a cairn always comes about, but it can stand in two places and only one of them is the ring. Then the ring alone, a rest on board 6, the ring with a spire or with quartz, and at the end spire, quartz and ring with twelve stones, the hardest board of the path |

`tests/boards.js` holds the path to its rules: every piece changes the moves in a tenth of the positions or more, no board is another one turned or mirrored, a third or more begin with a taller pile, half of the moves of the stored answers go further than one place, each says what it is for, and no stored answer needs a pile of six or more in front of a pile that must be read. The `p9…` boards are excused by name.

## Rules

A **move** is `[cell, direction]`. Directions: 0 right, 1 down, 2 left, 3 up.

1. A pile of *n* stones moves exactly *n* cells in a straight line.
2. It must land inside the board, on a cell that already holds stones, and not on the quartz pile.
3. It may skip over water and other piles. It may not skip over a spire.
4. The mossy pile cannot move.
5. The moving pile goes on top. Stones keep their order. If the moving pile carried the quartz, the joined pile now does.

**Solved:** one pile is left, and it stands on `ring` if the board has one.
**Stuck:** not solved and no legal move.
**`note`:** `12 - min(12, height of the joined pile)`. It sets the pitch, so taller is lower.
**`way()`:** the cell the cairn stands on. The game counts how many different ones a player has found.

`tests/reference_port.py` is these rules in about 60 lines.

## Touch

- **Drag:** press a pile (nearest within 0.66 of a cell), drag more than 14 px, and the longer axis picks the direction. Let go past 16 px to send it.
- **The aim holds:** once there is a direction, the other axis takes over only when it is at least 1.2 times as long, so a thumb near a diagonal does not flicker. Turning round on the same axis is at once. Back within 14 px there is no direction, and none is remembered.
- **Tap:** a press that moves less than 12 px selects the pile. Tap a ring to send it there.
- While a pile is held or selected, every reachable landing shows a ring and every skip a mark. Skips are numbered along the direction being aimed.
- Each of those landings also shows **how tall the two piles would be together**, in place of its own count. The held pile keeps its own count. The rules decide the sum, so it is right even while stones are still in the air. When the pile is put down, the normal counts are back in the same frame.
- A move that cannot land leans that way and comes back, with a soft low tone. Nothing is lost.
- **A touch that is taken away** (the game is hidden, a sheet opens, the phone cancels it) is not a move and not an undo. The pile goes back to its place.

## One board from start to finish

| State | What happens | Leaves when |
|---|---|---|
| `play` | The player moves. Undo is under the thumb | The last move solves the board, everything has come to rest and undo is not pressed |
| `hush` | Everything holds still, 0.45 s (0.3 s with reduced motion) | Time is up |
| `release` | The big moment. A tap after 1.2 s jumps straight to the end of it, with no easing (the owner's choice, 24 December 2026) | Its own length, see `LOOK_MOTION_SOUND.md` |
| `keep` | The finished picture, one line of text, and Again, Next, Picture | The player chooses |

- **Next** goes to the following board of the path, then to endless. After a daily it returns to the first unfinished board of the path, in the order of the list.
- **Undo** removes the last move and replays the rest from the start of the board, so what is on screen always matches the rules.
  - **A tap** takes back one move, when it is let go.
  - **Held,** it takes back the first move after 0.35 s and another every 0.22 s, until it is let go or no move is left. Eight moves take 1.9 s.
  - A hold ends by itself when the thumb is 24 px or more off the button's touch area, when the touch is taken away, and when the phase or the board changes. The thumb must come down again to go on.
  - While undo is pressed, piles cannot be. While a pile is held, undo cannot be pressed.
  - The winning move can be taken back by tap or by hold until everything holds still. If undo is pressed just before that, the board waits until it is let go.
  - A key (Z, U or Backspace on the web, Enter or Space on Android) and a screen reader take back one move at a time.
- **Restart** (the round arrow in the bar) takes back every move.
- **Closing the game** loses nothing, at any moment. An unfinished board opens again at the same move. A finished one, even if its last pile was still in the air, opens on its finished picture, silent and with its buttons at once, and waits there until the player chooses. Nothing is counted twice.
- **Lost, but moves remain:** some moves leave a board that can no longer be finished. The light then stops rising (see `LOOK_MOTION_SOUND.md`). Nothing else says so. If the player goes on, a thin still ring comes round undo. It goes when enough moves are taken back that the board can be finished again. No move is refused and nothing is written on the screen. A screen reader hears "This cannot be finished from here" on undo.
  - "Lost" is only said when it is certain. `outlook.js` stops after 20,000 positions, and not knowing counts as "it can be finished".
  - It is worked out again each time a board is opened, and never saved.
- **No move left:** the undo button warms and slowly pulses, in place of the ring. Nothing else happens.
- **The first two boards of the path:** a ghost thumb shows the next stored move after 1.1 s without a touch, or 3.2 s once the player has started. It stops for good if the player leaves the stored answer.
- **A board that was finished before** shows where its cairn has rested: a small flat stone just under the water, at the foot of the pile that stands there (see `LOOK_MOTION_SOUND.md`). So finding another place is a clear aim.
  - The marks are taken once, when the board opens, and stay as they are until it opens again. A place that has just been found is marked the next time. Undo and restart leave them alone. A board opened again in the middle of its moves shows the same ones.
  - A board with one resting place has none, because a mark there would say nothing. A board nobody has counted (`ends` is 0) has them. Path, daily, endless and bonus boards are alike in this.
  - Nothing says how many places are left. The finished picture never shows a mark, and neither does a film (`#auto`, `#clean`).
  - A cairn can only rest where a pile stood at the start, because a pile only ever lands on another. So a mark always has a pile beside it when the board opens.

### The end line

| When | Text |
|---|---|
| `ends` is 1 | The only place it could rest |
| All found | Every resting place found: *N* |
| Some found | Resting places found: *n* of *N* |
| `ends` is 0: nobody has counted | Resting places found: *n* |

### Without seeing, in the app

While a screen reader is on, the board can be heard and played. The words are in `Reading.kt`. They say what is, never what to do.

- **Each standing pile is an item,** row by row from the back to the front, left to right. It says its height and place, and then what is special: "3 stones, row 2, column 4", "mossy, stays where it is", "quartz on top, nothing can land on it", "in the ring", "rested here before". A pile without a move says "cannot move now", unless moss says so already.
- **Its actions are its legal moves:** "Skip right to a pile of 2, making 5". Two taps on it only read them out. An action plays the move as a drag does, and is refused whenever a drag would be.
- **Spires and the empty ring place** are items without actions. Two taps read them again. Other empty places are not items.
- **A line at the top** says "Board, 6 piles. Bring all stones to one pile.", with "in the ring" on a board that has one. It is spoken when a board opens, and when more than one move is taken back at once.
- **After a move** the reader stays with the pile that moved, and that pile says itself once. After an undo the pile that came back does.
- **"This cannot be finished from here" and "No move is left"** are spoken once, when undo gets its ring or its glow. The line keeps them until the next move, and undo for as long as they are true. A board that opens lost says so after its own line.
- **At the end** the end line is spoken. Then come the buttons, and "Picture of a cairn of 9 stones".

## The boards sheet

Today's board and the days before it, the path, endless boards, two lights (colour sets) and bonus boards. Finished boards show their picture, so the sheet is also the album, and every finished board can be found again. Nothing is locked, and nothing says or marks what is missing: no count, no streak, no mark on a day that was not played.

- **Tiles** stand five in a row at every width. Of the days, the endless and the bonus boards the sheet shows two rows, the newest first. Behind a wide button lies the rest: "All days" always, "All endless boards" and "All bonus boards" only when there are more than two rows.
- **The path** stands under the name of each shore: Open water, Moss, Spires, Quartz and The ring. The names say what a shore is about and nothing more; the owner may choose others. A tile says how far along its shore the board stands. The shores are open up to the one with the board after the furthest finished one, or with the open board if that is further. A later shore shows only its name. A tap opens it, another one folds it up again, and it is forgotten when the sheet closes. So a new player sees one open shore and four names.
- **All days** opens a month: the month of the open board if that is a daily, else this one. Seven columns, each day under its weekday, and the week begins as the phone says. A finished day has its picture, any other is a plain number, and a day still to come is not there. Two arrows go a month back or on. The first month is January 2026, or that of the first finished day if it is earlier; at either end the arrow is gone. The page is always six weeks high, so the arrows stay where they are.
- **Back**, by key, gesture or the button at the bottom, is one step: from a month or a list to the sheet, which stands where it was left, and from there to the game. A tap beside the sheet goes to the game at once.
- **A screen reader** hears the shore, the place and the state: "Moss, 3, finished, 2 of 3 resting places found". For a made board it is only how many were found, because how many there are is known when the board is made.

The daily uses the phone's own date. The sheet says "The same board for everyone. A day you miss is only a day you missed." A day that was finished while the phone's clock was wrong, and lies after today, is not shown until its day comes. It is not lost.

In the app, a board that is not there yet is made while the sheet stays: its tile is a little dimmed and a second tap on any tile changes nothing. "Next" waits in the same way. Going elsewhere ends the wait. Today's board, the next endless and the next bonus board are made as soon as the sheet opens, and the board after this one as soon as the finished picture stands. On the web the next board is made in the same moment, 4 ms a frame, and a board that was asked for from the sheet 12 ms a frame, while its tile waits in the same way.

Both lights and every bonus board are simply open, on the web and in the app. "Next" goes from the path along the path and then to endless, from a daily board to the first unfinished board of the path, and from an endless or bonus board to the one after it.

**The free version** is decided and being built: `docs/game-overhaul/MASTER_BLUEPRINT.md`, section 13. The web game never has ads or a payment. In the app `Offers.kt` already knows what is open, the states of the payment and when an ad is due, behind one switch, `OFFERS`, which is off. While it is off nothing of it can be seen. When it goes on (task 026), "Next" after a bonus board goes where it goes after a daily one, unless the player has paid.

## The picture

A finished board can be saved as a 1080 × 1350 picture, redrawn from a few saved numbers.

## What is saved

`localStorage`, each value as JSON. Everything is wrapped so the game still runs if storage is blocked.

| Key | Value |
|---|---|
| `calm.tarn2.now` | `{key, hist, over, board}`: the open board and its moves. Written after every move. `board` is there for daily, endless and bonus boards only: the whole board as it was made, so that opening the game or playing it again never makes it anew. If it is missing or damaged, the board is made from its key. `over` is only a note: whether a board is finished is always worked out from its moves. A key that names no board opens the first path board |
| `calm.tarn2.done` | For each finished board: `ways` (every different finish found), `keep` (the numbers that redraw its picture), `best`, `fresh` |
| `calm.tarn2.far` | Highest endless board finished |
| `calm.tarn2.light` | Light in use |
| `calm.tarn2.bonus` | Highest bonus board opened |
| `calm.muted`, `calm.prefs` | Sound, the four switches |
| `calm.log`, `calm.sitting` | The play log: one line for each sitting with a board that is over, and the one that goes on, written after every move. If the phone ends the page, the next one puts it into the log |

The 2 in `tarn2`: since December 2026 made boards are other boards. What was saved under `calm.tarn.` belongs to the old ones. It is left where it is and not read. Path boards that were finished before the keys changed (`p0` to `p15`, December 2026) stay in `done` and are not read either, and a save that names one opens the first board. In the app the preferences are called `tarn2` for the same reason, and `now` is one line: `key, 0 or 1, the board, the moves`.

Only in the app: `own.moon`, 1 once Moonrise was used, so that whoever has it keeps it. `hints`, how many good moves are left without an ad, and `ad`, when the last full-screen ad was closed, are written only once the switch is on; a damaged number of hints counts as three. `paid`, 1 or 0, stands alone in preferences of the same name, which Android's backup and a move to a new phone leave out (`backup.xml`, `moving.xml`). If it is missing or damaged, nobody knows whether the player has paid until Google Play says so.

## Switches

These are experiments, shown only when `APP.dev` is true. The defaults are what I recommend.

| Switch | Default | On |
|---|---|---|
| `sign` | on | Undo warms when no move is left |
| `honest` | on | The light stops rising once the board is lost, and going on brings a ring round undo. Off: the light rises with every move |
| `snap` | off | Notes wait for the next sixteenth at 84 beats a minute |
| `long` | off | Things take longer to settle |

## Random numbers and new boards

`seeded(seed)` in `kit.js` is a 32-bit xorshift. `maker.js` makes a daily, endless or bonus board from its number, the same on every device (`game.make(kind, n)`).

**Sizes, in stones.** Daily: 8 to 10. Endless: 7 or 8 up to board 10, up to 9 until 20, up to 10 until 30, up to 11 from there. Every fifth endless board has 7 or 8. Bonus board *n* is as large as endless board 19 + *n*. With spires at most 9, with spires and quartz at most 10.

**Pieces.** The number also decides the kind: plain, mossy pile, quartz, spires (three wanted), or quartz with spires (two wanted).

**A board is taken when all of this is true,** tried in this order, up to 24 tries:

1. It can be finished: it is made by taking a finished cairn apart.
2. Always building the tallest pile fails.
3. Everything that can happen on it has been looked at, within 20,000 positions.
4. Each piece changes the moves in at least a tenth of the positions. This holds for each spire by itself.
5. Without moss, the cairn can rest in two places or more.

If no try passes the fifth, the one with most places is taken. **Spires** come last, one at a time, on empty cells that some pile can skip across; one that does not matter enough, or makes the board impossible, is taken away again. If none can stand, the board goes without.

**The work has a limit** of 60,000 positions for one board. It is counted, never timed, so a slow phone makes the same board as a fast one. `tests/boards.js` holds every stored board to these rules.
