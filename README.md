# Tarn

A pile of river stones skips exactly as many places as it is tall and must land on another pile. Finish with one cairn.

**Status:** a complete, playable web prototype. Ranked last of the three, and my advice was to stop here. The code and documents are complete anyway, in case you want to twist it further. I have only run it by script in a desktop browser. The owner tests it on their own phone. Tarn is a working title; store and trademark clashes are not checked.

## Play it now

Open `game/index.html` in a browser. No install, no server, no network.

- Add `#film` to the address and it plays itself with a clean screen. `#clean` hides the interface while you play.
- Tap the game's name three times for the play log.

## Turn it into an Android app

You need Node 24 or newer and Android Studio.

```
npm install
npx cap add android
npm run icons
npx cap sync
npx cap open android
```

I ran every step but the last here, and the project was created with the game inside it. I could not compile it or run it on a device. Read the "Before you ship" list in `docs/PORTING.md` first.

## What is in this folder

| Path | What it is |
|---|---|
| `game/` | The whole game. Also the folder Capacitor puts in the app |
| `game/js/` | `app.js` (settings), `native.js` (phone bridge), `core.js` (sound, storage, helpers), `kit.js` (undo, saving, boards, the end of a board), `rules.js` (rules only, no drawing), `outlook.js` (can a position still be finished, and where can the cairn rest), `art.js` (colours, piles and the flat pictures), `lake.js` (the lake, drawn with WebGL2), `view.js` (touch, motion, drawing), `levels.js`, `game.js` (this game's settings and text), `album.js` (what the boards sheet, a month and the lists of all boards show), `shell.js` (page, bar, and opening these sheets) |
| `kmp/` | The native port, in Kotlin Multiplatform. `shared/` has the rules, boards, undo, saving, touch, motion, water, and what is heard and when, with tests and no drawing. `ui/` draws, `androidApp/` starts it and has the speaker, the vibration motor and the way to the phone's gallery. On Android the whole game is there: every board on the living lake, the sunrise release, the finished pictures, and the boards sheet with every day, the endless and bonus boards and both lights. It has no ads yet. An iPhone still shows a plain board, a plain release and plain pictures, and is silent, because the lake needs rewriting in Metal and the sound needs a player of its own |
| `data/levels.json` | The path: its boards in order, each with its key and what it is for |
| `data/keys.json` | Every key a board of the path has ever had, so that none is given to another board |
| `data/boards.json` | 31 daily, 60 endless and 12 bonus boards, already made |
| `data/golden.json` | Every step of every board, for checking a port |
| `data/motion.json` | How everything moves in the web game, recorded frame by frame from the first touch to the end of the release, with the light, the water, and every sound and vibration, for checking a port |
| `data/picture.json` | What the web game asks the lake to draw at 390 moments, and for three finished pictures, for checking a port |
| `data/wide.json` | The same as these two for windows wider than a phone and for a window that changes its size, with the hills beside the board, for checking a port |
| `data/outlook.json` | Whether 300 positions can still be finished, and where the cairn can rest on every stored board, for checking a port |
| `docs/GAME_SPEC.md` | Rules, boards, touch, saving, every line of text |
| `docs/LOOK_MOTION_SOUND.md` | Colours, layout, timings, drawing order, sound and vibration |
| `docs/PORTING.md` | Which platform, how, what goes wrong, and how to know it is done |
| `docs/EVIDENCE.md` | What was tested, and what was not |
| `CLAUDE.md` | Short brief for an AI working in this folder |
| `sounds/` | Every sound as a WAV, with `sounds.json` saying what plays when. The Android app plays these. The web game makes the same sounds in code |
| `reference/` | Eleven stills and a film of one board, to compare a port against. The film has no sound. `before_after.mp4` compares it with the first version, and `choices/` shows the three matters of taste |
| `fonts/` | Marcellus and Instrument Sans as TTF, with their licences |
| `assets/` | Placeholder icon and splash, drawn by the game |
| `tests/` | `node tests/run.js` checks the rules, that the path and the made boards are worth playing and tell the truth at the end, what can still be finished, that closing the game never loses a board or its ending, undo by tap and by hold, that the light never rises on a lost board, the sums and the aim while a pile is held, the five shores and the way from one to another, that the album shows every finished board and every day but none after today, that the places where a cairn has rested are marked and only those, the play log, and the numbers by which path boards are chosen. `reference_port.py` is the rules in a second language |
| `tools/` | `workshop.js` turns an idea in `tools/ideas/` into a sheet of 12 path boards to choose from, and `measure.js` holds what a board is judged by. `keys.js` keeps a key with its board for ever. `kinds.js` finds a board of the path by what it is, for tests and recordings. `make_data.js` writes `data/levels.json` and the same list for Kotlin, `data/boards.json` and `data/golden.json` again; run it first, then the next two. `make_motion.js` records `data/motion.json`, `data/picture.json` and `data/wide.json` again. `make_outlook.js` records `data/outlook.json` again. `make_shaders.js` copies the shaders from `lake.js` into the Android app. `make_sounds.js` copies the list in `sounds.json` into it. `make_trials.js` makes the trial sounds that only debug builds have (task 016). `fill_album.js` finishes 200 boards by script and writes them down as a save for the web and one for the app, to look at a full album; neither is part of the game |

## Licences

The code and pictures were made for you in this project and use no third-party code. The fonts are under the SIL Open Font License; keep the licence files with them. The TTFs were converted from Fontsource's Latin subset, and Marcellus reserves its name for unmodified versions, so take the original files from Google Fonts for a release.
