# Tarn: look, motion and sound

Compare against `reference/`. All sizes are in CSS pixels, which equal Android dp and iOS points. The board area on the reference phone is 390 × 794.

## Layout

The canvas is as wide as the screen up to 520 and as tall as what is left under a 50-high bar. Drawing is done at up to twice that resolution.

`u` is the cell width: `min(W / (w + 0.62), H * 0.6 / (h * 0.8 + 0.4), 104)`, then limited again by the room between the horizon and the undo button. Rows are squashed by `sq` (0.78 to 1.08) so the lake looks seen from above. The horizon sits at 13.5% of the height during play and drops to 40% in the release.

The undo button is a circle of radius 25, centred 46 above the bottom edge in the middle. Its touch area is 60 × 60. The three end buttons are 52 high, starting 98 above the bottom edge.

Fonts: Marcellus for the title, end line and numbers. Instrument Sans for the sheets.

## Colours

| Name in code | First light (`dawn`) | Moonrise (`moon`) |
|---|---|---|
| `sky0` | `#8fa3b8` | `#0f1a30` |
| `sky1` | `#d9c9c3` | `#283a5a` |
| `sky2` | `#f7dcb9` | `#6d7fa0` |
| `sun` | `#fff3dc` | `#f4f6ff` |
| `hill` | `#a3abbc` `#7f8ca2` `#5b6b83` | `#33466a` `#22324f` `#142036` |
| `near` | `#e9cfb6` | `#7f93b5` |
| `mid` | `#93a4b4` | `#2c4164` |
| `deep` | `#2f4658` | `#0b1426` |
| `mist` | `#f0dfd0` | `#8fa3c6` |
| `rim` | `#ffe9c9` | `#dfe9ff` |
| `ink` | `#22323f` | `#e6edfb` |
| `ui` | `#fdf5ea` | same as `ink` |

Interface: panel `#22323f`, text `#fbf3e8`, accent `#f7dcb9` with `#22323f` on it.

## Motion

| Thing | Values |
|---|---|
| One skip | 0.185 s (0.30 s with the long-settle switch). Height of the arc: `sin(t·π) · u · (0.44 + 0.02n)` |
| Landing bounce | Spring: stiffness 330, damping 21. The pile gets a downward kick of 130 px/s |
| Lean after landing | Spring: stiffness `210 / (1 + 0.06n)`, damping 10. Kick `2.6 + 0.1n` in the direction of travel |
| Held pile | Follows the thumb by 32% of the drag, up to 70 px. The mossy pile only 6% |
| Water | Height field 72 columns wide, stepped at a fixed 60 Hz: `v = (v + laplacian · 0.2) · 0.965; h = (h + v) · 0.985`. Drawn as light and dark from its slope, stretched over the lake |
| Ripple strength | Skip 1.0, over a pile 0.4, landing `1.4 + 0.12n`, last ring 2.2 |
| Marks where it touched | Fade over 1.3 s |
| Release | 4.2 s (2.2 s reduced motion). The camera drop takes 2.7 s, eased in and out, while the sun rises from 12% to 100% |

The simulation caps one frame at 0.05 s, so a stall never makes things jump.

## Drawing order

1. Sky, hills, water and mist, as one still picture during play
2. Water light from the height field
3. Empty-cell rings, the target ring, touch marks, reach marks
4. Reflections of every pile
5. Spires and piles from top row to bottom, with height counts
6. Flying pile, slotted in by its row
7. Glints on the water, then the undo button

## What costs time to draw

Cheap everywhere. Stones are painted once and kept as bitmaps (`TarnArt.stone`), the scene behind them is one bitmap, and the water is a 72-column bitmap stretched up. On any native target, paint the stones to bitmaps at start-up exactly as here and draw bitmaps from then on. The water step is about 5,000 cells and needs a plain float array, not boxed numbers.

## Sound and vibration

| Event | Sound | Buzz (ms) |
|---|---|---|
| Press a pile | stone, pitch from its height, very quiet | 5 |
| Aim at a legal landing | pure 659 Hz tick | 4 |
| Each skip | drop on water or stone on a pile, rising one step per skip | – |
| Land | stone with `note` as pitch, plus a click; piles over 3 add a pure note an octave down | 8 + 2n, at most 24 |
| Refused | refuse | – |
| Undo | stone, soft | 6 |
| Release | deep 73.5 Hz, then the player's own landings replayed 0.17 s apart, then a four-note chord | 12, 60 off, 18 |

Under everything is a very quiet drone during play, and a slightly fuller one in the release.

- Pitches come from a five-note scale, so any run of notes sounds right: steps 0, 2, 4, 7, 9 semitones, then up an octave. `Sfx.note(step, base)` in `core.js` has the formula.
- `sounds/` has 54 files covering every pitch and length the 16 boards use. All are at the same peak level; `playAtGain` in `sounds.json` is the level to play each one at. The reverb is already in them.
- For a pitch that has no file, play the nearest one a little faster or slower.
- I have checked these files by measurement, not by ear. Listen before you commit to them.
