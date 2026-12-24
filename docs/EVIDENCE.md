# Tarn: evidence

Taken from the Calm lab report of 22 December 2026 and cut down to this game. Bots, scripts and AI readers, no people.

## Where it came from

- **Idea:** Drag a pile and it skips as far as it is tall. The last landing brings up the sun. Depth: every move changes how far a pile goes.
- **Closest relatives:** [Stack hop puzzle](https://playntools.com/games/board-card/stack-hop-puzzle/) (one row of coins) and [Jumping Frogs](https://mathcommunities.org/frogs-stack/)
- The jumping frogs puzzle by Gord Hamilton (MathPickle), and the stacking rule in the board games Focus and DVONN. This version adds a two-dimensional board, spires, a mossy stone and a quartz stone.
- **What worries me:** It asks for counting. A player who does not enjoy looking three skips ahead will feel stuck rather than calm by about board 8, and the sign that you are stuck comes late.

## Depth

1,000 random boards each. The control is plain match-3, where planning ahead beat greedy play on 77.6% of boards.

|Rules, 1,000 seeds|Lookahead beats greedy, 3 moves ahead|Lookahead beats greedy, to the end|Boards solved: random / greedy / planner|Verdict|
|---|---|---|---|---|
|Tarn, 10 stones|75.8%|94.1%|1% / 3% / 77%|Pass, narrowly under the bar at 3 moves|
|Match-3 control|77.6%|not comparable|–|Reference|

Always taking the biggest gain first fails at board 4 (7% solved).

## Touch and pace

- A casual bot reached a dead end on 94% of plays. The board had been lost for 3 to 4 moves by then and took 4 to 5 undos to rescue. That is why the undo button warms.
- Short settle: 0.50 s a move against 0.85 s. Recommended.
- With a simulated 12 px thumb wobble the right move landed 95% by drag and 98% by tap.

Snapping notes to a beat adds 78–86 ms on average, so notes play at once.

## Cold reads

Three fresh AI readers saw eight frames covering about three seconds, with no name or explanation.

- **What they said happened:** A pile hops onto another; collect everything into one tower
- **How sure of the rule:** 60–70% that height sets distance
- **Want to see it again:** 3 out of 5, from all three

Most said the board shown looked too easy to be a puzzle. A clip should show a middle move with a visible choice, not the easy last one.

## Checks that passed

- All 16 path boards solve through scripted press, drag and release.
- Undo, resume, daily, endless and bonus boards work. 4,000 random touches raised no error.
- Every state still differs by shape or count in simulated colour blindness and in greyscale.
- No network calls.
- After this folder was split out of the lab, every one of the 475 frames compared across the three games matched the original. One Zephyr frame needed the old launcher's leftover image in memory to match.

## The living lake, 23 December 2026

The drawing and motion were rebuilt. Rules, boards and saves are unchanged. `reference/before_after.mp4` shows the same board in both.

### Speed on a real phone

Samsung Galaxy Note 10 Lite (SM-N770F, 2020, Android 13, 60 Hz), in Chrome, playing itself for 60 seconds. Frame times come from Android's own frame statistics, not from the page. It is an older mid-range phone, not a cheap one.

| One minute of | Frames | On time (15–19 ms) | Late (30–33 ms) | Dropped by Android |
|---|---|---|---|---|
| The finished game, first run | 3,584 | 3,576 | 8 | 0 |
| The finished game, second run | 3,588 | 3,582 | 6 | 0 |
| A nearly blank page, for comparison | 3,588 | 3,584 | 4 | 0 |

**The goal was no late frames at all, and this misses it.** About one frame in 500 comes late. Most of that is Chrome and the phone, since a nearly blank page shows it too. The game's own script never took more than 15 ms in a frame and usually takes 2.3 ms. The page is ready about 0.4 s after opening.

### Speed of the Kotlin app

The same phone, slightly warm, with its graphics chip held at its slowest speed (260 MHz of 572). Optimised build, full sharpness, the two hardest boards (15 and 16), played with real touches. Counted by Android's display system.

| | Frames | Late |
|---|---|---|
| Before the shaders were lightened, board 15 | 1,682 | 842 |
| After, boards 15 and 16 | 2,660 | 2 |

The first version needed about 18 ms a picture on board 15. The shaders now skip work that cannot show, such as clouds that have faded out and the faces of a spire worked out again for every dot. Old and new pictures were compared in both lights, from the first move to the end of the release: no more than 1 step in 255 apart, apart from three values in one frame.

### The Kotlin app, final checks, 24 December 2026

On an emulator, with real touches: all 16 path boards (drag and tap in turn), a daily, an endless and a bonus board. Undo, closing in the middle of a board and closing during the release kept the right position. Reduced motion shortens the release. The stills were compared by eye at 390 x 844 and 320 x 568 in both lights, and the sheets with text at twice the size. One difference was found and put right: the glow round undo when no move is left was cut off at the edge of the button.

On the Galaxy Note 10 Lite, optimised builds, boards 15 and 16 with real touches, the same afternoon and at 24 degrees. Counted by Android's display system:

| | Frames | Late (30-33 ms) |
|---|---|---|
| Before the release and boards sheet (b38e017) | 3,417 | 12 |
| With them (1fbf7f4), the release included | 5,474 | 8 |

Never more than one frame missed at a time. The goal of no late frames at all is still missed, by about one frame in 700. The app opens in 0.22 s in both builds.

- **Coarser picture:** a test build was made to step down from 2 to 1 dots for each dp, and filmed twice. No edge went dark in 1,200 frames.
- **The film side by side:** the horizon comes down along the same curve as in `reference/film_one_board_30fps.mp4`, within about 0.05 s.

### Readability

Contrast against the water beside it, middle value across all pieces of that kind, at the start of a board. Higher is clearer.

| | Before, first light | Now | Before, moonrise | Now |
|---|---|---|---|---|
| Empty place | 2.1 | 5.6 | 4.0 | 8.4 |
| Last-pile ring | 1.9 | 4.3 | 6.1 | 7.2 |
| Stones | 1.3 | 2.3 | 3.0 | 3.1 |
| Spires | 4.3 | 4.4 | 2.2 | 3.5 |

Single dark stones can still sit close to the water's brightness, as before. Their pale edge and reflection carry them. In greyscale and simulated colour blindness, piles, counts, spires, quartz, rings and reachable landings still differ by shape or number.

### Flashing

Every second frame of a whole board and its release, in both lights. The whole screen's brightness never moved by more than 0.6% of full white between two of them (2.0% before). The share of the screen going light-dark-light three times in one second was at most 2.3%, all of it ripples and moving stones (3.1% before). The common limit is 25%.

### Play

All 16 boards solve by drag and by tap, in the lake and in the flat version. Fifty undos in a row on four boards, undo during the winning move, closing in the middle of a dawn, random touches, and losing the graphics in mid-flight all kept the right position.

### Blind comparison

Filmstrips of one move, old and new, unlabelled and in both orders. AI readers, so a first filter and nothing more. They were working inside this project, so at least one had read the rule; ignore their guesses about it.

- **Round one, four readers: a 2–2 tie.** All four found the new one more beautiful, but two would rather play the old one because its counts and empty places were clearer. Those marks were then made stronger.
- **Round two, four new readers: 4–0 for the new one.** Legibility 7.3 against 5.5, beauty 7.8 against 6.3, calmness 7.5 against 8.0.
- The old one still scored slightly calmer, mostly because the new ripples are busier when they overlap. Watch for this in the five-person test.
- Both have one weakness: a tall pile reaches into the row behind it.
- After round two the last skip number moved on top of the pile it reaches, because two readers thought it pointed one place too far. That change has not been blind-tested.

### Sources for how water and stones behave

- Skipping stones keep their speed while the path flattens: Bocquet and Clanet, *The mystery of the skipping stone*, Physics World, 2006; Rosellini and others, *Skipping stones*, Journal of Fluid Mechanics 543, 2005
- Ripples have a slowest speed, about 23 cm/s: Behroozi and Perkins, American Journal of Physics, 2006
- Wet surfaces look darker: Lekner and Dorf, 1988; Twomey, Bohren and Mergenthaler, 1986

## Five-person test script

Allow 20 minutes a person, one at a time, on your phone. Choose people who have not seen any of this. These numbers are fixed now, before any data.
- Before each person, tap the game’s name three times and press Start again to clear the log. Clear the page’s site data in the browser too, so the path starts at board 1.
- Hand over the phone with the game open. Say only: “Play this. I can’t answer questions, but say what you’re thinking.”
- Stay quiet for five minutes. Note the first sigh, smile, frown or “oh”, and which board it was on.
- Put the phone face up on the table and say “I need two minutes to write something down.” Watch whether they pick it up again.
- Ask three questions: “What were you trying to do?” “Would you open it tonight in bed?” “Would you send that picture to someone?”
- Tap the game’s name three times, press Copy and send the log to yourself.

|Measure|Where it comes from|Pass|Kill|
|---|---|---|---|
|First move, board 1|first in the log|4 of 5 under 8 s|2 or more over 15 s|
|First solve, board 1|solve in the log|4 of 5 under 20 s|2 or more over 40 s|
|Can say the goal|Question 1|4 of 5|2 or fewer|
|Reaches board 5 in five minutes|Boards marked solved|3 of 5|0 or 1|
|Starts another board without a prompt|asked is “next” or “again”|4 of 5, twice or more|2 or fewer|
|Undos on boards 4 to 6|undos in the log|Median 1 to 8|Median over 15, or any quit straight after an undo run|
|Picks the phone up in the pause|You watch|2 of 5|Nobody|
|Would open it tonight|Question 2|2 of 5 say yes|Nobody does|

It goes forward with six or more passes and no kills. Two kills end it.

Five people can show you a broken game. They cannot tell you retention.

## Not tested

- **A cheap phone, an iPhone, or the app build.** Speed was measured on one Android phone, in Chrome. Touch delay, vibration, heat and battery were not measured.
- **People.** Whether any of this is calming, or fun after ten minutes. The new look has only been judged by AI readers from still frames.
- **Sound by ear.** I wrote and timed it, but have not heard it. Listen on headphones and on the phone speaker.
- **Saving a picture on your phone.** The page asks you to press and hold the picture. Check that works where you open it.
- **A 20-second first solve.** A script finishes board 1 of Tarn in 3.3 s. A new player is what the log is for.
