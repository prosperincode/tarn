# Tarn: look, motion and sound

Compare against `reference/`. All sizes are in CSS pixels, which equal Android dp and iOS points. The reference phone is 390 × 844.

## Layout

The lake fills the whole window. The board stands in a box in the middle, as wide as the window but never wider than 520, and everything on the lake has its size by that box. So on a phone nothing is beside it, and in a wider window the board, its hills and its sun look exactly as on a phone 520 wide. The bar, the sheets and the finished cairn keep to the box too. See "Wide windows". The bar has no background: the title and buttons sit on the sky, which is darker at the top so they stay readable. Drawing is done at up to twice that resolution. If frames run late it steps down to 1.6, 1.3 and then 1, and remembers the choice. A window of more than 700,000 square px, such as a tablet's, begins at 1.3 and has a memory of its own.

`u` is the cell width: `min(W / (w + 0.62), H * 0.6 / (h * 0.8 + 0.4), 104)`, then limited again by the room between the horizon and the undo button. Rows are squashed by `sq` (0.78 to 1.08) so the lake looks seen from above. The horizon sits near the top during play and drops to 40% of the height in the release. There is no line between sky and water: mist covers the join.

The undo button is a circle of radius 25, centred 46 above the bottom edge in the middle. Its touch area is 60 × 60. The three end buttons are 52 high, starting 98 above the bottom edge. In a window that is wider than high, at least 640 wide and with less than 640 of usable height, the end line and its buttons stand at the right, beside the cairn, 22 from the edge and at the same height.

**The end line has a shade.** The sun's path lies behind the words, and over its brightest glints they could hardly be read. So the picture's own dark (`deep`) lies over the water there at 0.76: an ellipse that is all dark behind the letters and fades out round them, without an edge. It reaches 90 up and down, 0.24 of that all dark, and as far to the sides as the words ask, which on a phone is past both edges: it looks like deeper water. In the app it grows with the phone's text size. It fades in with the words, and a saved picture does not have it. The numbers are in `EVIDENCE.md`.

### Wide windows

- **Hills beside the board:** two more boxes on each side, from the same sums, so they join without a seam. There the three far ridges are now and then lower, up to 0.55 of their height and each in its own places, or the same tops would come back at even steps. The nearest has trees of its own. Beyond 2,600 wide the last point goes on. A phone never draws them.
- **Ripples** live in the box, on the same 112 columns. If there is lake beside it they fade out over up to 24% of the box at each side. Two cells were too few: the edge could be seen.
- **Touch:** beside the box nothing answers, and a hand that rests there is not in the way of the one that plays. A thumb that began on the board may end anywhere.
- **A sheet** is as wide as the box. The lake stands still beside it, and is drawn once more if the window gets another size.
- **Another size in the middle of something** loses nothing. A move counts when the thumb lets go, so a pile in the air is put down where it was going, a held pile goes back to its place, and a held undo ends. Every other phase goes on.
- **A mouse and a finger together:** on the web the first one has the board until it is let go. In the app Android decides: the second one makes the first put its pile back.

Fonts: Marcellus for the title, end line and numbers. Instrument Sans for the sheets.

## Colours

Each light has three moments: before the board is touched (0), nearly solved (0.55), and the sun or moon up (1). `TarnArt.light(name, p)` in `art.js` blends between them, and everything in the picture uses the result. The full table is `LIGHTS` in `art.js`; it is the only copy.

`p` follows the board. Each pile that joins another moves it on, up to 0.55 when one pile is left, and an undo eases it back. The release takes it from there to 1 in one unbroken move.

**The light never rises on a board that is lost.** A move counts towards `p` once it is known that the board can still be finished from there, or after 0.5 s if there is no answer yet. "Not known" counts as "it can". When the answer is no, the light stays where the last good move left it, and goes back there if it had already moved on. Taking moves back until the board can be finished lets it go on. It always moves with the sunrise's own easing, so nothing marks the moment.

### Five shores

One lake, five places to stand on it. Each shore of the path has its own hills and its own lean in the light. The first shore is the lake as it always was, and so are the daily, endless and bonus boards.

| Shore | Hills | Light |
|---|---|---|
| 1, Open water | As before | As before |
| 2, Moss | Low and round, with a line of trees near the water | Green in the shade and in the mist |
| 3, Spires | Steep and pointed | Cool and clear |
| 4, Quartz | Almost none: a low, pale, far line | Paler hills, a whiter sun |
| 5, The ring | Tall at the sides, open at the sun | Deeper gold |

`PLACES` in `lake.js` holds the hills, `LEAN` in `art.js` the light, and `Hills.kt` and `Light.kt` hold both again for the app. A lean is added to the colours of all three moments and both lights alike, and is never more than 15 of 255. The clouds are the same on every shore. No hill is taller than .205 of the width, because the shader stops looking at .21.

**A lean changes the hue, never the reading.** All marks are light on darker water. So sky, mist and water may never get brighter than on the first shore, and the sun, whose colour the rings have, never darker. The sun may hardly get brighter either: its path lies behind the end line. `tests/shores.js` holds the first two. The rest was measured, see `EVIDENCE.md`.

A finished picture remembers its shore, and the album draws it there. A picture without one is on the first shore. The flat version and the plain Android board take the light, but keep one set of hills.

Counts are near-white on a dark disc. Empty places are a ring in the colour of the light with a dark edge, so they show on bright and dark water. The number of each skip is dark on a light disc, and the last one sits on top of the pile it reaches.

**Sums.** While a pile is held or picked, each place it can land shows the height of the joined pile where its count would be, in the same size, ink and disc. The sum is as strong as its ring: full for the one being aimed at, 0.68 for the others. It comes and goes with the ring and does not move or pulse. At 0.68 it is still at least 4.6 to 1 against its disc, in both lights.

**Where the cairn has rested.** On a board that is played again, a small flat stone lies just under the water at each place where its cairn has come to rest, at the front left foot of the pile that stands there. Not in the middle of the place: a pile stands on every such place when the board opens and would hide it. Its middle is 0.3 of a cell to the left and 0.28 down. It is two discs: an edge in `cDeep`, 0.19 of a cell in radius, squashed to 0.46, at 0.65, lying 0.02 lower, and on it the stone in `cAmb`, 0.18, 0.44, at 0.4. It has no ring, no glow and no shadow, ripples bend it like the other marks, and it never moves or pulses. It goes with the other marks of the board in the release. It is always on the left, so it looks the same everywhere. It is weaker than any pile, ring or number: at most 2.0 to 1 against the water, where an empty place has at least 3.0 and a pile 3.1 (`EVIDENCE.md`). In the flat web version the stone is at 0.56, because the plainer water there is as bright as the stone would be. `BED` in `view.js` and `bedX`, `bedY` and `BED` in `Layout.kt` hold where it lies and how large it is.

**No number lies on another.** A count or a sum stands in the water under its pile, 0.45 of a cell down. If a tall pile in front would cover it, or the number of a skip is there, it moves to the side (0.47 across, 0.12 down), and to the other side if that is taken too. The number of a skip never gives way, with one exception: aimed down the screen at a very tall pile, the last one sits lower on that pile, 0.4 of a cell under the number before it. Discs may meet at the rim, but no disc covers a figure. The count of a pile that is being pulled does not jump about: its side is chosen once for each aim, from where the pile rests and how far it can be pulled, and pulled down it stays under its pile and stops short of the first skip number. `label()`, `taken()`, `stepAt()` and `PULL` in `view.js`, `Numbers.kt` in the port.

Interface: panel `#22323f`, text `#fbf3e8`, accent `#f7dcb9` with `#22323f` on it.

### Three dials that are a matter of taste

`LOOK` at the top of `art.js`. Stills of each are in `reference/choices/`.

| Dial | Now | Other values |
|---|---|---|
| `dawn` | `0.55` | How far the sunrise goes during play: `0` keeps it all for the release, `1` spends it all on the way |
| `paint` | `0` | `1` breaks the edges up like paint |
| `shore` | `'five'` | Each shore of the path has its own hills and light. `'same'` gives all of them the first shore's. Only in the web game: the app has the five |

## Motion

| Thing | Values |
|---|---|
| One skip | 0.185 s (0.30 s with the long-settle switch), the same for every skip. The first arc rises `0.5u`, and each later one 80% of the one before. Tall piles fly a little lower |
| Landing bounce | Spring: stiffness 330, damping 21. The pile gets a downward kick of 130 px/s |
| Lean after landing | Spring: stiffness `210 / (1 + 0.06n)`, damping 10. Kick `2.6 + 0.1n` in the direction of travel |
| Held pile | Follows the thumb by 32% of the drag, up to 70 px. The mossy pile only 6% |
| Undo | The pile glides back to where it came from in 0.3 s, `0.42u` high in the middle |
| Undo, held | From 0.35 s on, one pile every 0.22 s. Each glides home in 0.22 s and lower, `0.31u`, so the next leaves as it lands. Piles still in the air from quick moves stay there, three at most: a fourth brings the oldest down at once. The piles at rest go on bobbing. With reduced motion the piles change places without gliding |
| Ring round undo | Comes when the player goes on after the board is lost. In over 0.6 s, out over 0.3 s, evenly, and still in between. It stays until the board can be finished again, or until no move is left and undo warms instead. The same with reduced motion |
| New board | The stones rise out of the lake, one after another |
| Another shore | The hills and the light of one shore turn into those of the other over 0.6 s, slow at both ends, in 0.2 s while a thumb is on the lake. After a finished picture this happens while the eye comes back up. No stone rises before it is done. Another board chosen on the way goes on from where the picture is. At once with reduced motion, and when the game opens |
| Water | Height field 112 columns wide, stepped at a fixed 60 Hz: `v = (v + laplacian · 0.32) · 0.988; h = (h + v) · 0.993`. Waves break around spires and fade before the edge. Its slope bends every reflection |
| Marks where it touched | Fade over 1.3 s |
| Release | 4.2 s (2.2 s reduced motion). The camera drops, the sun finishes rising and the board marks fade, all on one curve |

**Why the skips are evenly timed.** A real skipping stone keeps its forward speed while its path gets flatter, so equal places take equal time and only the height falls. Shortening each skip was tried: a six-skip move took 0.86 s instead of 1.11 s, but its last two touches came 0.11 s apart (0.07 s for ten skips), which is too quick to count.

The simulation caps one frame at 0.05 s, so a stall never makes things jump.

## Drawing order

`lake.js` draws with WebGL2, on the `#gl` canvas:

1. Sky, clouds, four rows of hills, and the water, which looks up the same sky and hills upside down through its own ripples. Then the sun's path and the mist
2. Soft shadows on the water
3. Reflections of every stone and spire, bent by the ripples and fading with depth
4. The places where the cairn has rested, and over them rings, empty places and touch marks
5. Spires and stones, back to front, each with a wet, darker band at the waterline
6. Counts, sums and skip numbers

The ring round undo is a line 1.5 wide at a radius of 30, five outside the button, in the button's own ink at 0.55. Against the water behind it that is at least 3.4 to 1 at first light and 4.9 to 1 by the moon, all through play.

The undo button, its ring, hint thumb and end buttons are on the `#cv` canvas above it, which is only redrawn when they change.

**The flat version.** With no WebGL2, or if the phone takes the graphics away mid-board, `view.js` paints the same board on `#cv` with ordinary canvas calls and goes back when it can. The rules and moves never notice.

## What costs time to draw

Measured on a Galaxy Note 10 Lite (see `EVIDENCE.md`). The script part of a frame takes about 2 ms, half of it the ripples.

- Make nothing new while playing. Allocating the water for each board cost a late frame every time, so the arrays are kept.
- The hills of all five shores are worked out once, before the first picture. Those beside the board are worked out when a window is wide for the first time; the app does it on a thread of its own after the first picture, so that unfolding a phone does not wait for them. While one shore turns into another, only the 1024 numbers that say how high the hills are go to the graphics chip, from arrays that are kept.
- Stones are lit live. Painting them once and keeping bitmaps, as before, costs about 1.4 ms a stone every time the light moves, which with a changing dawn means a dropped frame.
- 72, 112 and 176 columns of water were compared. 72 looks lumpy; 176 looks the same as 112 and takes about 1.5 times the script time.

## Sound and vibration

| Event | Sound | Buzz in the web game (ms) |
|---|---|---|
| Press a pile | stone, pitch from its height, very quiet | 5 |
| Aim at a legal landing | pure 659 Hz tick | 4 |
| Each skip | drop on water or stone on a pile, rising one step per skip | – |
| Land | stone with `note` as pitch, plus a click; piles over 3 add a pure note an octave down | 8 + 2n, at most 24 |
| Refused | refuse | – |
| Undo | stone, soft. Held, each is 0.9 times as loud as the one before, never under half | 6 for each move |
| Release | deep 73.5 Hz, then the player's own landings replayed 0.17 s apart, then a four-note chord | 12, 60 off, 18 |

Under everything is a very quiet drone during play, and a slightly fuller one in the release.

- Pitches come from a five-note scale, so any run of notes sounds right: steps 0, 2, 4, 7, 9 semitones, then up an octave. `Sfx.note(step, base)` in `core.js` has the formula.
- `sounds/` has 54 files covering every pitch and length the first sixteen boards used. Newer boards use the same lengths, and now and then a pitch between two files. All are at the same peak level; `playAtGain` in `sounds.json` is the level to play each one at. The reverb is already in them.
- For a pitch that has no file, play the nearest one a little faster or slower.
- I have checked these files by measurement, not by ear. Listen before you commit to them. The numbers are in `EVIDENCE.md`: on a speaker that plays nothing below 200 Hz the drone and the refused tone nearly go, and a landing of 12 stones falls 10 dB behind a small one (one of 8 only 1.5).

**Three trials, not part of the game.** Task 016 made them for the owner to judge. They are in debug builds of the app only, all off until somebody turns them on: a long press on Tarn's icon, "Sounds". The switches hold in the game too.

| Trial | What it is |
|---|---|
| Water | Filtered noise in three soft bands round 320, 640 and 1,250 Hz, each coming and going every 2 to 11 s, a loop of 64 s. After a landing of 4 or more it is nearly 4 dB louder for two seconds, and back a second later |
| Octave of the drone | Each of its pitches an octave higher, half as strong, swelling at the same pace. In the release too |
| Octave of the refused tone | 208 Hz falling to 166, the same envelope, half as strong |

Water and octave are there when the drone is: they come in over 4 s with a board, go in the hush, come back with the release, and are not there while another app has music on. The hush is short, so the water never quite goes in it and is back before the drone. A lost board has no sound. `Trial.kt` holds how loud each is, and `tools/make_trials.js` makes the files in `kmp/androidApp/src/debug/assets/trial`.

### Touches in the Android app

A phone's motor can do better than a buzz of so many milliseconds, so the app asks for touches by name, always in the same call as the sound. A skip can be felt too: the skips are what is being counted. `Touch.kt` is the only copy of this table. **Nobody has felt any of it yet**: the strengths are first values.

| Touch | When | Fine touches | Android's ready-made ones | Landings only (ms) |
|---|---|---|---|---|
| AIM | The aim changes to a place it can land | low tick 0.3 | tick | – |
| PICK_UP | A pile is pressed | low tick 0.4 | tick | – |
| SKIP_1, SKIP_2, SKIP_3 | Each skip but the last. SKIP_3 for the third and all later ones | tick 0.35, 0.5, 0.7 | tick | – |
| UNDO | One move is taken back | tick 0.5 | tick | – |
| LAND_SOFT | A landing makes 2 or 3 stones | thud 0.4 | click | 14 |
| LAND | 4 to 6 | thud 0.6 | click | 18 |
| LAND_DEEP | 7 or more | thud 0.85 | heavy click | 24 |
| RELEASE | The sun lifts | thud 0.5, 90 ms of rest, thud 0.8 | heavy click | – |

- **Which column a phone gets** is settled once, when the app starts. Fine touches (Android's primitives) need Android 12 and a motor that can do the low tick, the tick and the thud: a touch with one it cannot do would not be felt at all. Otherwise the ready-made ones, from Android 10 on, unless the motor says it cannot do the tick or the click. Otherwise landings only.
- **Two touches less than 50 ms apart** feel like a blur, so only the stronger is felt. The table has the weakest first.
- **Skips and landings have three strengths each**, every one about 1.4 times the one before. Android's advice: less, or more than three, cannot be told apart.
- **Among the fine touches only a skip and an undo are a plain tick.** The aim often comes one beat before the first skip, and as a tick it would be counted with them. The ready-made effects have only one light one, so there the pick-up, the aim and the skips feel the same.
- **The only switch is the phone's own** setting for touch vibration. The game's sound button does not change it.
- **In a debug build** a long press on Tarn's icon offers "Touches", a page that plays each one by name.
