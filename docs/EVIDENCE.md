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

### Readability on the five shores, 25 December 2026

Every mark on all 40 boards of shores 2 to 5, once on its own shore and once, in the same place, on the first shore's lake: at the start, with one pile left, and on the finished picture. Both lights, 390 × 844, and at the start 320 × 568 too. On a computer, in the web game, by script. This is another way of measuring than the table above, so the two cannot be compared.

**No mark is harder to read than on the first shore**, in the middle value or the lowest: empty places, rings, counts, sums, skip numbers, undo and its ring, the title, the end line and its buttons. At the start of a board, first shore's lake to own shore:

| | Moss | Spires | Quartz | The ring |
|---|---|---|---|---|
| Empty place, first light | 3.75 to 3.84 | 3.55 to 3.65 | 3.74 to 3.99 | 3.83 to 3.88 |
| Empty place, moonrise | 7.11 to 7.26 | 6.94 to 7.11 | 6.94 to 7.43 | 7.24 to 7.46 |
| Title, first light | 4.64 to 4.74 | 4.64 to 4.79 | 4.64 to 4.72 | 4.64 to 4.71 |
| End line, first light, over the average of the water behind it | 5.46 to 5.54 | 5.19 to 5.26 | 5.20 to 5.25 | 4.93 to 4.97 |

- **The end line over the brightest water.** The sun's path lies behind the end line, and there it was far less clear, on every shore and also before: over the brightest twentieth of the water 2.4 to 1 on the worst boards at first light, over the brightest glint 1.7. The five shores do not make that worse, apart from the single brightest dot by the moon on a few boards of The ring, by half a percent. Mended on 26 December, see below.
- **Pieces, which are not marks:** stones 1.79 to 1.84 (Moss), 1.95 to 1.96 (Spires), 2.01 to 2.01 (Quartz) and 1.78 to 1.79 (The ring) at first light. The dark spires lose 1% there: 1.80 to 1.78, 1.66 to 1.64, 2.92 to 2.89. On the smallest screen so do the stones on Quartz: 1.88 to 1.86.
- **Time:** the five sets of hills together take 6 to 23 ms in Chromium on this computer, once.

### The end line, 26 December 2026

All 50 boards on their finished picture, both lights, nine window sizes, two moments each: 1,800 pictures, in Chromium, by script. The words against the water behind them, over the brightest twentieth of its dots and over its one brightest dot. The lowest of all boards:

| Window | First light, without the shade | with it | Moon, with it |
|---|---|---|---|
| Phones, 320 x 568 to 412 x 915 | 1.8, dot 1.3 | **5.74, dot 5.10** | 8.67, dot 7.16 |
| 673 x 841, 800 x 1280, 1280 x 800 | 1.9, dot 1.4 | **5.86, dot 5.28** | 9.17, dot 8.03 |
| 800 x 360, 915 x 412 | 1.2, dot 1.0 | **5.06, dot 4.63** | 7.96, dot 7.13 |

So it is 4.5 or more everywhere, even over a single dot.

### Wide windows, 26 December 2026

- **On a phone nothing changed.** Old and new web game side by side, four phone sizes, both lights, six moments: of 48 pictures of the lake none differs by more than one step of 255, in at most 18 of over a million values; two runs of the old game differ as much. The layer above it is the same but for the shade behind the end line. All recorded runs and pictures are the same to the byte.
- **The app is the web game:** two more recorded boards in wide and changing windows, 729 frames and 95 pictures, lie within 0.003 dp in every place, and the hills beside the board within 0.000002.
- **On a tablet emulator** (Android 16, 2560 x 1600): upright the lake fills the screen. Sideways Android keeps the game upright, 600 dp wide between two black fields of its own. With "Full screen" chosen in Settings, Apps, Tarn, Aspect ratio, the lake fills the screen sideways too.
- **Ten other sizes in the middle of one board** on that emulator, with a pile held, one just let go, in the release and on the finished picture: no move lost, no restart.
- **Time:** the hills of one more box take 9 to 21 ms on that emulator, once.

### Flashing

Every second frame of a whole board and its release, in both lights. The whole screen's brightness never moved by more than 0.6% of full white between two of them (2.0% before). The share of the screen going light-dark-light three times in one second was at most 2.3%, all of it ripples and moving stones (3.1% before). The common limit is 25%.

### Play

All 16 boards solve by drag and by tap, in the lake and in the flat version. Fifty undos in a row on four boards, undo during the winning move, closing in the middle of a dawn, random touches, and losing the graphics in mid-flight all kept the right position.

### Blind comparison

Filmstrips of one move, old and new, unlabelled and in both orders. AI readers, so a first filter and nothing more. They were working inside this project, so at least one had read the rule; ignore their guesses about it.

- **Round one, four readers: a 2–2 tie.** All four found the new one more beautiful, but two would rather play the old one because its counts and empty places were clearer. Those marks were then made stronger.
- **Round two, four new readers: 4–0 for the new one.** Legibility 7.3 against 5.5, beauty 7.8 against 6.3, calmness 7.5 against 8.0.
- The old one still scored slightly calmer, mostly because the new ripples are busier when they overlap. The owner can judge this on the phone.
- Both have one weakness: a tall pile reaches into the row behind it.
- After round two the last skip number moved on top of the pile it reaches, because two readers thought it pointed one place too far. That change has not been blind-tested.

### Sources for how water and stones behave

- Skipping stones keep their speed while the path flattens: Bocquet and Clanet, *The mystery of the skipping stone*, Physics World, 2006; Rosellini and others, *Skipping stones*, Journal of Fluid Mechanics 543, 2005
- Ripples have a slowest speed, about 23 cm/s: Behroozi and Perkins, American Journal of Physics, 2006
- Wet surfaces look darker: Lekner and Dorf, 1988; Twomey, Bohren and Mergenthaler, 1986

## Not tested

- **A cheap phone, an iPhone, or the app build.** Speed was measured on one Android phone, in Chrome. Touch delay, vibration, heat and battery were not measured.
- **How it feels to play.** Whether any of this is calming, or fun after ten minutes, is for the owner to say. The new look has only been judged by AI readers from still frames.
- **Sound by ear.** I wrote and timed it, but have not heard it. Listen on headphones and on the phone speaker.
- **Saving a picture on your phone.** The page asks you to press and hold the picture. Check that works where you open it.
- **A 20-second first solve.** A script finishes board 1 of Tarn in 3.3 s.

### A full album, 26 December 2026

A save with 200 finished boards (24 of the path, 66 days, 90 endless, 20 bonus), written by `tools/fill_album.js`.

- **The app, `speed` build, emulator (Android 15), four flings down and four up**, before and after this work on the same emulator, on a quiet computer: 3 or 4 late frames of about 130 in both, 99 in 100 within 18 to 31 ms. The list of 90 endless boards: 2 to 4 of about 157. While the computer was busy with something else both were far worse, so the first run after each start was left out. An emulator says nothing about a phone's speed, only that the two versions are alike.
- **The web, Chromium, 390 x 844:** making a past day's board takes slices of 15.4 ms at most on a quiet computer, and the board stands 0.02 to 0.45 s after the tap. A picture takes about 3 ms. The very first one of a visit takes up to 1 s, because the lake for pictures is set up then. It was so before.
- **Sizes, 320 wide:** tiles 50 x 63 dp or more. A day in a month is 42 x 50, because seven of 48 do not fit in 320. From 360 on they are 48 wide.
- **Text at twice the size, 320 dp:** nothing is cut, and no day's number breaks.

### Where the cairn has rested, 26 December 2026

All 13 boards of the path with more than one resting place, with every pile's place marked, which is more than a player can ever see. Chromium, 375 x 812, both lights, at the start of the dawn, halfway and at its end: 78 pictures, by script. Each picture was taken with and without the marks, then with and without the rings of the empty places, then with and without the piles. The number is the contrast of the strongest twentieth of the dots that changed. Two boards have no empty place.

| | First light | Moonrise |
|---|---|---|
| The mark | 1.63 to 1.96 | 1.85 to 2.01 |
| Ring of an empty place | 3.02 to 5.52 | 6.99 to 9.68 |
| Pile | 3.06 to 5.80 | 3.79 to 8.43 |

- **On the same picture** the ring is at least 1.7 times as strong as the mark by first light and 3.7 times by the moon, and the pile at least 1.8 times.
- **The flat web version:** the inside of a mark was 1.00 to 1.65 to 1 against the same water without it by the moon, so on some water only its edge was left. The stone is stronger there now, and stills show it. Not measured again at the final strength.
- **On the emulator (API 35):** the lake in both lights, and the plain board, which a build made for it had to force. One mark after the first finish and "Again", two after the second, none on the finished picture.
- **A reader who was told nothing** saw stills of boards with marks, in colour and in grey, 320 wide, and did not take a mark for a pile, a ring, a number or a place to land. That was an AI, not a person.

### Touches in the app, 26 December 2026

**Nobody has felt them.** An emulator cannot shake, but Android writes down what it is asked for (`dumpsys vibrator_manager`). All of this on an emulator of its own, Android 15, whose motor says it can do every primitive.

- **Board 3 of the path, played with real drags** (moves of 1, 2, 3 and 4 places, one undo, the release): exactly the touches of the table, each once. In the move of 4 places: tick 0.35, 0.5, 0.7 and thud 0.6, 156 to 213 ms after one another (a skip is 185). The release: thud 0.5, then thud 0.8 after 90 ms.
- **The other two ways, each in a build that forced it:** the ready-made one asks for tick, click and heavy click, and all were played. The old one asks for 14, 18 and 24 ms at landings and for nothing else.
- **With touch vibration off in the phone's settings** the same game asked 25 times, and Android ignored all 25 ("ignored_for_settings").
- **Android 8 (API 26):** the app starts, a whole board and the page of touches work, without a crash. That image has no motor, so the way for old phones has never run on a phone that is old.
- **The page with the touches** is in the debug build. The `speed` build has neither its class, nor its words, nor the entry in the icon's menu, and its touches are the same.
- **Late frames could not be settled on the emulator.** `speed` build, board 1 solved three times, two runs each: more than 25 ms in 376 of 978 and 257 of 1,285 frames with touches, 202 of 1,190 and 207 of 1,214 without. The runs of one build differ as much as the two builds. On the game's own thread a touch is one message left for another thread, as before. For task 019, on a phone.

### Sound, measured, 26 December 2026

**Nobody has heard it.** All numbers are of what the app's own mixer hands to Android (48,000 samples a second), from `TrialTest`, which prints them. They say how strong something is, never how it sounds. Loudness is that of the loudest 0.4 s, by ITU-R BS.1770, so a sound much shorter than that gets a low number. The last column leaves out what lies below 200 Hz, 24 dB for each octave. That is a rough stand-in for a phone's own speaker: no real one was measured.

| | Peak, dB | Loudness, LUFS | Of its energy below 200 Hz | Loudness above 200 Hz |
|---|---|---|---|---|
| Press, pile of 1 | -30.8 | -49.0 | 0% | -49.0 |
| Aim | -39.4 | -58.5 | 0% | -58.5 |
| Skip, first of three, on water | -25.6 | -39.1 | 0% | -39.1 |
| Landing, 2 stones | -15.1 | -27.7 | 0% | -27.7 |
| Landing, 5 stones | -12.6 | -27.2 | 17% | -28.0 |
| Landing, 12 stones | -13.3 | -28.3 | 91% | **-38.1** |
| Undo; the eighth of a held one | -36.7; -42.7 | -53.3; -59.3 | 0% | the same |
| Refused | -27.8 | -47.3 | 99% | **-65.7** |
| Drone in play | -28.2 | -37.3 | 99% | **-56.8** |
| Drone in the release | -26.1 | -35.9 | 96% | -48.6 |
| Release, 9 landings | -15.0 | -24.3 | 58% | -28.9 |
| *Trial:* water | -41.8 | -53.0 | 7% | -53.2 |
| *Trial:* water after a landing of 4 or more | -39.9 | -50.6 | 8% | -50.9 |
| *Trial:* octave above the drone in play | -36.8 | -43.7 | 64% | -48.0 |
| *Trial:* octave above the refused tone | -33.3 | -52.3 | 49% | -55.2 |

- **On a small speaker two things nearly go,** the drone and the refused tone. And the landing of 12 stones, which with everything there is like the others, falls 10 dB behind that of 2, so the tallest pile may sound the weakest. It begins late: 8 stones lose 1.5 dB, 10 lose 5, 12 and 13 lose 10, and only the last board of the path gets to 12. The owner is asked about all three.
- **The octave does not bring the refused tone back in full.** At half strength, as the task asks, it lies at 208 falling to 166 Hz, so half of it is still below 200. Above 200 Hz it adds about 10 dB, and stays 16 dB below a skip.
- **Everything together:** drone, water, octaves and twelve quick notes peak at -10.6 dB; the busiest play a thumb can manage, all three trials on, at -7.4. Nothing reaches 0, so nothing distorts. Nothing is created while it plays.
- **The water goes round every 64 s.** The tool goes on past the end and gets the first samples again, so there is no cut. Where the end meets the beginning the line bends by 3,835, against 10,777 or less in 999 of 1,000 other places, and the tenths of a second there lie within its own range. That measurement alone would not prove much: in noise a real cut can hardly be told from the noise. Its coming and going is never more like itself again within a minute than 0.20, where 1 would be the same.
- **The water stays under the softest sounds at their own pitch:** there the aim's tick is 13.1 dB and the last of a held undo 12.0 dB above it, and 5.7 and 5.0 above the loudest tenth of a second of water just after a big landing.
- **Without the switches:** the mixer gives sample for sample what it gave before this change. The old mixer, taken from git, and the new one, alone and with the trials there but off, were played side by side for a minute of random play at 44,100 and at 48,000: every sample the same. `TrialTest` holds the second half of that for good.

**On an emulator of its own (API 35), without a speaker:**

- **Android writes down how strong the sound is that it plays** (`dumpsys media.audio_flinger`, "Signal power history"). On the page "Sounds" the drone alone was at about -39 dB, with its octave at -35. After "home" and after a tap on the game's sound button everything was gone within about 0.15 s.
- **The switches are off** when the app is new, are kept, and hold in the game.
- **Straight from the game to the page** the page took the game's last moment of sound for another app's music and left out its drone. Mended in the page. Then the game and the page each had the sound to themselves four times out of four, both ways.
- **A ringing phone did not stop the game's sound there.** That emulator's telephone app had crashed. Nothing in `Speaker` that listens to other apps was changed. Not settled.
- **The `speed` build,** which is made as the release is, has the game's 54 sounds, and no file, class or word of the trials.

### Played without seeing, 26 December 2026

An emulator of its own, Android 15, with TalkBack 15.0. A script played by ear: it touched the screen only with TalkBack's own gestures (swipes to the next item, swipes through the actions, two taps) and knew the board only from what TalkBack gave to the voice, read from its log. **How the voice sounds has been heard by nobody.**

- **Boards 1, 2 and 3 of the path finished,** in 2, 2 and 4 moves. After each move the made pile was said once and kept the reader's focus. The end line came by itself; after it stood Again, Next, Picture and "Picture of a cairn of 3 stones".
- **A lost board (`p104`):** "This cannot be finished from here" and "No move is left" were each said once, and undo carried them. Three undos each said the pile that came back.
- **The same board opened again:** "Board, 3 piles. Bring all stones to one pile. This cannot be finished from here.", once.
- **Two taps on a spire (`p305`)** read it again and pick nothing up. While its words are still being spoken, TalkBack leaves the repetition out.
- **Touching the screen instead of swiping** finds the piles where they stand; empty water says nothing.
- **Moss (`p201`), the ring (`p501`), and spires, quartz and the ring together (`p510`):** each item and word where it belongs. Board 1 played again: "rested here before".
- **TalkBack turned off and on in the middle of a board:** the items came back and the board's line was said.
- **The sheet and the picture** read in order. The picture's heading is said twice as it opens, once by Android for the window and once as the first item. It was so before.
- **The screen's description** (`uiautomator dump`) lists every pile with its height. That the actions are the legal moves is held by `ReadingTest`, in random play on every path board and five made ones.
- **With no screen reader** a drag, an undo and a tap look the same as with another listening service on, when the items are there. Late frames, `speed` build, eight moves and undos a run, before and after this work in turns: more than 25 ms in 17.9, 22.1 and 22.9% of the lake's frames before, 20.3, 20.7 and 23.1% after; of the buttons' frames 2.5, 3.5 and 2.3% before, 2.2, 1.5 and 1.9% after. An emulator says only that the two are alike. Measured before the last changes from the review, which touch only what the items say.
