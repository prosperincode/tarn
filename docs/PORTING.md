# Tarn: moving it to a phone

Written 23 December 2026. Versions move; check them again when you start.

## Which platform

**For the best performance: Kotlin Multiplatform with Compose Multiplatform.** Its Android side is ordinary Jetpack Compose, so an Android-only first release loses nothing.

**For the quickest real test: Capacitor.** It needs no port at all. Use it to find out whether people like the game before spending time on a native version.

**React Native is the poorest fit for this game,** even though its drawing library is excellent. The reason is the engine that runs the JavaScript. These games calculate their own water, foam and grass every frame. A web view compiles hot code while it runs. React Native's engine, Hermes, does not: a developer who built the exact version React Native 0.88 ships found that its run-time compiler is switched off.

I measured how much that matters by running this game's simulation in the same engine with run-time compiling on and off:

| Tarn, simulation only, per frame | Compiling on | Compiling off | Slower by |
|---|---|---|---|
| Desktop, Node | 0.13 ms | 2.3 ms | about 18× |

This is a stand-in. It is V8 with its compiler switched off, not Hermes, and a desktop, not a phone. It is probably kind to React Native: in that developer's two closest tests, Hermes was a further 13% and about 2 times slower than this stand-in. Trust the direction, not the exact number.

| | Capacitor | React Native with Skia | KMP with Compose |
|---|---|---|---|
| Work to get there | None, it is wrapped already | Rewrite drawing, rewrite the hot loops in C++ or Kotlin | Rewrite everything |
| Simulation speed | Good, compiled at run time | Weak in plain JavaScript | Best, compiled ahead |
| Drawing | The web view's canvas | Skia on Vulkan and Metal | Skia, native on Android |
| 120 Hz on Android | If a frame fits in 8.3 ms | If a frame fits in 8.3 ms | If a frame fits in 8.3 ms, which is likeliest here |
| 120 Hz on iPhone | Web views in apps have been held to 60 | Possible | Possible |
| Start-up and memory | Carries a web view | Middle | Lightest |

**Since this was written the drawing moved to WebGL2** and was measured on a real phone; see `EVIDENCE.md`. The figures here are for the first, flat version.

**What the web build measured:** drawing plus simulation took **3.6 / 9.2 ms** (mean / slowest 5%) while playing and 4.0 / 5.9 ms in the release, in desktop Chrome slowed four times. A 60 Hz frame is 16.7 ms and a 120 Hz frame is 8.3 ms. This leaves out the phone's graphics work, so only a real phone can settle it.

### The order I would do it in

1. Wrap it with Capacitor and put it on your own phone.
2. The owner plays it on it.
3. If the owner is content, look at the frame times. If the wrapped version is smooth on a cheap Android phone, ship that.
4. If it is not smooth, or the game has earned more care, port it to KMP.

Translating the code is quick now. Matching the feel is not, because someone has to hold the phone and notice. That is what the golden data and the reference film are for.

## Capacitor

`package.json` and `capacitor.config.json` are ready. The steps are in the README.

- Capacitor 9 needs Node 24 for its command-line tool, and its Android template starts at Android 8 (API 26).
- `native.js` is the only file that knows about Capacitor. It handles vibration and the back button. I tested it against a stand-in, not a phone.
- If a 120 Hz phone runs warm or uneven, set `maxFps: 60` in `game/js/app.js`.
- Lock it to portrait: `android:screenOrientation="portrait"` on the activity in `AndroidManifest.xml`, and the orientation list in Xcode. On screens 600 dp and wider Android heeds that only for a game: `android:appCategory="game"` on `<application>`.
- The application ID `com.prosperincode.tarn` is a placeholder. Change it before the first upload; Play does not let you change it later.

## Kotlin Multiplatform

- Rules, springs and the water step go in `commonMain` as plain Kotlin with `FloatArray`.
- The lake is now drawn by three small shader programs in `lake.js`, plus one that makes noise at start-up. On Android they port almost unchanged to OpenGL ES 3 in a `GLSurfaceView` or `TextureView` under the Compose layer. On iOS they need rewriting in Metal.
- The flat version in `view.js` and `art.js` is the simpler port, but the light now changes during play and each stone has to be repainted as it does.
- Water: the 112-column field goes to the graphics chip as a small texture of slopes.
- Draw in one `Canvas` that reads a frame counter from `withFrameNanos`. Keep game state out of Compose state, so a frame redraws and never recomposes.
- Create nothing inside the frame loop: no lists, no paths, no strings, no colours.
- Storage: `SharedPreferences` on Android and `NSUserDefaults` on iOS, or the Multiplatform Settings library.
- Sound: `SoundPool` on Android and `AVAudioEngine` on iOS, using the WAV files.
- Android's own runtime shaders need Android 13. OpenGL ES 3 does not.

## React Native, if you choose it anyway

- Use React Native Skia's picture recorder inside a worklet on the UI thread. Do not build a component per object.
- Version 3 is published as `react-native-skia` and draws through Vulkan and Metal. Expo's SDK 58 page still names `@shopify/react-native-skia`. Check which one your Expo version supports.
- Put the simulation in a small C++ or Kotlin/Swift module. Do not run it as plain JavaScript each frame.

### Where the Android app differs from the web game, on purpose

- The picture has Save and Share buttons, because pressing and holding a picture only works in a browser.
- The light in use has a tick as well as its colour.
- What is felt has names (`Touch.kt`) and not milliseconds, and each skip can be felt. See "Touches in the Android app" in `LOOK_MOTION_SOUND.md`.
- With a screen reader on, every pile is an item with its moves as actions (`Reading.kt`, `BoardItems.kt`). The web game has only its buttons and its spoken lines. See "Without seeing" in `GAME_SPEC.md`.
- With the phone's text size turned up, a word that no longer fits its button gets smaller.
- A board finished before pictures were kept shows a small cairn mark. Finish it again and it gets its picture. If it is the board that was left open, it gets it when the app opens.
- A phone that cannot draw the lake, and an iPhone for now, shows a plain board, a plain release and plain pictures.

## Things that go wrong in a port

1. **The seed.** `seed * 2654435761` is done in 64-bit floating point and then cut to 32 bits. Above 2^53 it rounds, and that rounding is part of the answer. Kotlin: `(seed.toDouble() * 2654435761.0).toLong().toInt()`, use 1 if that is 0, and use `ushr` for the right shift. Read the state as unsigned before dividing by 4294967296, for example `(s.toLong() and 0xFFFFFFFFL) / 4294967296.0`.
2. **Range.** `r.int(a, b)` never returns `b`. The shuffle runs from the last item down.
3. **Rounding.** `| 0` cuts towards zero. `Math.floor` does not.
4. **Time.** Springs use the real time step. Anything that says "per call" must run 60 times a second whatever the screen does.
5. **Sorting.** The code relies on equal items keeping their order.
6. **The daily.** The code builds it from the date with whole-number rules, so every platform should get the same board. Check with `data/boards.json`. How much work a board may be is counted in positions, so both the order of the search and the counting must be the same.
7. **Making a board takes time.** Up to a second on a slow phone the first time. The port makes boards on another thread and saves the open one whole. In the Kotlin search a position is two numbers in flat arrays: with an object for each position the slowest board took several times as long, because the phone was busy collecting them (R15 in `game-overhaul/RESEARCH_LOG.md`).

## How to know the port is done

Ticked for the Android app, 24 December 2026. See `EVIDENCE.md`.

- [x] The random numbers, every board of the path and all dead ends in `golden.json` match. The path is an ordered list with keys that never change meaning (`GAME_SPEC.md`): `GoldenTest` holds `PathBoards.kt` to it, key by key and in order, and `PlayTest` puts a board in the middle and looks at what was found. `tests/reference_port.py` shows how to read the file.
- [x] Every daily, endless and bonus board in `boards.json` is solved by its `sol`. If you ported the generator, it makes the same boards. `tests/boards.js` holds them to the rules of quality, `OutlookTest` and `GoldenTest` in the port.
- [x] Side by side with `reference/film_one_board_30fps.mp4`, the moves, the pause and the release take the same time.
- [x] The stills match in both lights, on a small phone (320 wide) and a tall one.
- [x] In a wide window the lake is one picture, and another window size in any phase of a board loses nothing. `tests/wide.js` checks it on the web, `MotionTest` (from `wide.json`) and `PlayTest` in the port.
- [x] Undo after every kind of move, 50 times in a row, leaves the board as it was. Holding undo does the same, and stops the moment it is let go.
- [x] The light holds once a board is lost, and going on brings the ring round undo. `tests/light.js` checks it on the web, `LightTest` in the port. Working it out never makes a frame wait.
- [x] While a pile is held or picked, every landing shows the height after the move, no number lies on another, and a thumb near a diagonal keeps its direction. `tests/ahead.js` checks it on the web, `AheadTest` in the port.
- [x] Killing the app in the middle of a board brings back the same position. Killing it at any moment after the last move brings back the finished picture. `tests/phases.js` does this to the web game, `PlayTest` to the port. Opening it on a made board makes no board: `SavedBoardTest`.
- [x] Every finished board can be found on the sheet or a page behind it, and every day from the first to today, but none after it. `tests/album.js` checks it on the web, `AlbumTest` in the port, with the calendar held to Java's.
- [x] A finished board that is played again shows where its cairn has rested, and any other board looks as if there were no such marks. `tests/rested.js` checks it on the web, `RestedTest` and `MotionTest` in the port.
- [x] Every touch is asked for in the same call as its sound, each skip has one, and a phone gets the best way its motor has. `MotionTest` holds them to the milliseconds of the web game, `TouchTest` holds the rest. With the phone's touch vibration off nothing vibrates (seen on Android 15; before Android 13 the app reads the setting itself, which has not been seen).
- [ ] The touches have been felt by a person. An emulator cannot shake.
- [x] Drag and tap both work. Reduced motion shortens the release.
- [ ] No frame over 16.7 ms in a minute of play on the cheapest phone you own. Android, on a Note 10 Lite: about one frame in 700 is late.

`golden.json`: `rng` has the first numbers for six seeds. `paths` has, for each board, the state before the first move and after each one, with the number of legal moves. `deadEnds` has random games that ended with no move left. `boards.json` has the first 31 days of 2027, 60 endless and 12 bonus boards. `node tools/make_data.js` writes these files. `outlook.json`: `asked` has positions as a board's key and the moves played, whether they can still be finished (`null`: not known after 20,000 positions) and how many positions that took; `charts` has every resting place of every stored board; `own` is a board that is only in this file, because it is too large to search to the end.

## Before you ship

- [ ] Play it on real phones, including a cheap one. It has only been tested by script.
- [ ] Listen to it, on a phone speaker and on headphones, with `docs/game-overhaul/LISTENING_LIST.md`. The sound was written, timed and measured (`EVIDENCE.md`), never checked by ear.
- [ ] Take out the trial sounds of task 016, or make those that were chosen part of the game.
- [ ] The owner has tested it and is content.
- [ ] Set `dev: false` in `app.js`.
- [ ] Replace or remove the **AD** buttons. Today they give their reward for nothing. In the Android app both lights and the bonus boards are simply open, with no AD mark. The owner's plan (24 December 2026) is a free game supported by ads, with one payment that removes them. Two rules in `CLAUDE.md` need the owner's word before that is built: "no network calls", and what an ad may stand between or give.
- [ ] Give "Picture" a real share button (done in the Android app). Pressing and holding the picture is a browser feature and probably will not work inside an app. Capacitor's Share and Filesystem plugins do this.
- [ ] Check the name, make a real icon, and swap in the original font files.
- [x] Check the sheets with the phone's text size turned up.
- [ ] On iPhone, move saves from `localStorage` to Capacitor's Preferences plugin, because the system may clear web storage when space is low.

## A prompt to start a port with

> This folder is Tarn, a finished web prototype. Read CLAUDE.md, then docs/GAME_SPEC.md, docs/LOOK_MOTION_SOUND.md and docs/PORTING.md. Port it to Kotlin Multiplatform with Compose Multiplatform, Android first. Work in this order and stop for me after each step: (1) the random numbers and rules in commonMain, with a test that reads data/golden.json and data/boards.json; (2) a plain board I can play, with undo and saving; (3) the motion; (4) the drawing, compared with reference/; (5) sound and vibration; (6) the release, the picture and the boards sheet. Do not change any rule, timing or colour without asking.

## Sources

- [Tests of the Hermes version in React Native 0.88](https://dev.to/remdore/what-hermes-is-fast-at-and-what-it-isnt-39gn), and [React Native 0.82 on what Hermes V1 did not include](https://reactnative.dev/blog/2025/10/08/react-native-0.82)
- [React Native Skia versions](https://bestofjs.org/projects/react-native-skia) and [Expo's Skia page](https://docs.expo.dev/versions/v58.0.0/sdk/skia.md)
- [Compose for iOS declared stable, May 2025](https://blog.jetbrains.com/kotlin/2025/05/compose-multiplatform-1-8-0-released-compose-multiplatform-for-ios-is-stable-and-production-ready/)
- [Android runtime shaders need Android 13](https://developer.android.com/develop/ui/views/graphics/agsl)
- [WebKit request for 120 Hz in app web views](https://bugs.webkit.org/show_bug.cgi?id=294338)
