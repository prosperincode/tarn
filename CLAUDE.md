# Tarn: brief for an AI working in this folder

A pile of river stones skips exactly as many places as it is tall and must land on another pile. Finish with one cairn.

Read `docs/GAME_SPEC.md` before touching rules, `docs/LOOK_MOTION_SOUND.md` before touching anything visible or audible, and `docs/PORTING.md` before starting a port.

## Rules that always hold

- Calm: no clocks, lives, streaks, lost progress or punishment. Nothing flashes or shakes.
- Undo is free and endless. Every move is saved.
- One thumb, portrait. Drag and tap must both work.
- Colour is never the only difference between two things.
- Reduced motion is respected.
- Rules stay separate from drawing. `rules.js` must run with no screen.
- No network calls. Fonts are bundled.
- Ads, if any, are optional and sit between boards. They may give a palette or a bonus board, never a hint, a move or a way past a board.
- Do not choose the final name, theme, price or launch order. Those are the owner's.

## How to work

- `node tests/run.js` must pass after any change to `rules.js`, `outlook.js`, `kit.js`, `view.js`, `levels.js`, `maker.js` or `game.js`. It also runs `tests/boards.js`, which holds the path and every made board to the rules of quality and every end line to the truth, `tests/path.js`, which puts boards into the path and looks at whether anything a player found has moved, `tests/outlook.js`, `tests/phases.js`, which closes and reopens the game in every phase of a board, `tests/undo.js`, which taps and holds undo, `tests/light.js`, which checks that the light and the ring round undo never say more or less than the truth, `tests/ahead.js`, which checks the sums at the landings, that no number lies on another, and the aim, `tests/shores.js`, which holds the first shore to what it was and looks at the change from one shore to another, `tests/log.js`, which holds the play log to what a person did, and `tests/workshop.js`, which finds the workshop's numbers again in another way. `node tests/light.js all` does that on every stored board and takes about a minute.
- In the browser, `window.__lab` drives the open game: `__lab.game.start('p105')`, `__lab.step(60)` to move time on by 60 frames, `__lab.paint()` to draw. Set `window.__hold = 1` before loading to stop the normal clock.
- The owner is the only user and the only tester. Never suggest or plan a test with other people. What must be felt, heard or judged is judged by the owner, on their own phone.
- At the end of each task: all tests pass, commit, push to `origin` on the current branch, and give the owner the next prompt to paste into a new conversation. Do not offer to start sessions.
- `__lab.game.gesture(move)` returns the thumb path for a move, so a script can play with real touches.
- The files in `game/js` are plain scripts loaded in order by `index.html`. There is no build step.
- `kmp/` is the Kotlin Multiplatform port. From that folder, `./gradlew :shared:jvmTest` must pass after any change to `shared/`. `./gradlew :androidApp:installDebug` puts the app on a connected phone; use `installSpeed` to judge smoothness. If a rule changes in `game/js`, change it there too. If a timing or spring in `view.js` changes, run `node tools/make_motion.js` and change `Stage.kt` to match. If a size or colour in `art.js` or `paintLake()` changes, do the same with `LakePainter.kt` and `Light.kt`. If `PLACES` in `lake.js` or `LEAN` in `art.js` changes, do the same with `Hills.kt` and `Light.kt`: a lean never makes the water brighter or the sun darker. If a shader in `lake.js` changes, run `node tools/make_shaders.js`; never edit `Shaders.kt`. If a sound or vibration in `view.js` or `kit.js` changes, run `node tools/make_motion.js` and change `Score.kt` to match. If a file in `sounds/` or its `playAtGain` changes, run `node tools/make_sounds.js`; never edit `SoundFiles.kt`.
- The recorder plays whole boards, release included. `Keepsake.kt` is what is saved of a finished board, `LakePen.kt` puts its stones on the lake, and `Studio.android.kt` makes the picture on a thread and an EGL context of its own, so it never holds up a frame. If the picture in `view.js` changes, change `LakePen.kt` too.
- `outlook.js` and `Outlook.kt` say whether a position can still be finished and what can happen on a board. They change nothing. "Not known" always counts as "it can". In the app, never ask on the main thread: `Stage` asks through `Oracle`, `Hope.kt` keeps the answers, and `TarnApp.kt` works them out on another thread. On the web the question is put down and taken up again, a few milliseconds a frame. An answer counts only for the board and the moves it was asked about. If a rule, the order of moves, `outlook.js` or a stored board changes, run `node tools/make_outlook.js`; both must give the same answers after the same number of positions.
- `node tools/workshop.js tools/ideas/two-spires.json` turns an idea for a path board into a sheet of 12 candidates with their numbers, in `tools/sheets/` (not in git). Without an idea it prints the numbers of the path and which boards it would refuse.
- The path is the ordered list in `game/js/levels.js`. A key such as `p105` belongs to its board for ever and says nothing about its place: walk the list, never count with the number in a key, and never use a key again (`data/keys.json` remembers them, and `make_data.js` refuses). After changing the list run `make_data.js`, `make_outlook.js` and `make_motion.js`. The first writes `PathBoards.kt`; never edit it. Tests and recordings ask for a board by its kind (`tools/kinds.js`, `Kinds.kt`), not by its key.
- What a board is judged by is in `tools/measure.js`, for the workshop and `tests/boards.js` alike. Numbers find fair boards, not lovely ones: play a board before you choose it.
- `maker.js` and `Generator.kt` make the daily, endless and bonus boards, and must make the same ones. If a board, a rule or the way boards are made changes, run `node tools/make_data.js`, then `make_outlook.js`, then `make_motion.js`. The first says which boards changed; no others should. `tests/ahead.js` and `AheadTest.kt` name made boards that show certain things: if those change, find others.
- In the app a made board is never made on the main thread. `Session` takes it from the save, or from whoever hands it over with `prepared`; `Maker` in `TarnApp.kt` makes it on another thread. The open board is saved whole beside its moves (`Board.text`).
- `Numbers.kt` says where every count, sum and skip number stands, for the lake (`LakePainter.kt`) and the plain board (`BoardPicture.kt`) alike. If `label()`, `taken()` or `stepAt()` in `view.js` changes, change it there.
- `Sheet.kt` is the boards sheet and album. Anything the free version offers goes in its "Something extra" section.
- In the app, `Score.kt` decides what is heard and felt, `Mixer.kt` adds it together, and `Speaker.kt` plays it. Nothing may load, be created or wait during play.
