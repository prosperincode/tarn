# Session log

Newest first. One entry for each session: date, task, what was done, checks with numbers, what was not done or not checked, changed files, next.

## 24 and 25 December 2026: 001, endings are never lost

- **Did:** all ten steps. A finished board comes back on its finished picture on the web and on Android. The review's findings were settled the same night.
- **Checks:** before: 1,253 and 37. After: `node tests/run.js` 3,142 pass, `:shared:jvmTest` 40 pass, 0 failed. `make_motion.js` gives the same files. Browser: 20 of 20 closings, a real reload, real presses on Picture and Next. An emulator of its own (Medium_Phone, Android 15, port 5600): see `reviews/phase-reviews.md`.
- **Not checked:** a real phone, sound by ear, vibration, TalkBack, other browsers, other Android versions.
- **Changed, not committed:** `game/js/kit.js`, `shell.js`, `view.js`; `tools/load.js`; `tests/run.js`, new `tests/phases.js`; in `kmp`: `Session.kt`, `Stage.kt`, `PlayTest.kt`, `TarnApp.kt`, `LakeSurface.android.kt`, `AndroidManifest.xml`; `CLAUDE.md`, `README.md`, `docs/GAME_SPEC.md`, `docs/PORTING.md`; all of `docs/game-overhaul/`, which was never committed either.
- **Good to know:** the emulator is slow while the Play Store updates itself: put it in aeroplane mode first. In Git Bash set `MSYS_NO_PATHCONV=1` before `adb shell` with a path. Python's simple web server drops files when a page is reloaded many times a second; the game is then missing, and it is not the game's fault. `phases.js` uses a coarse water field, or it takes minutes.
- **Left on the machine:** nothing running. The emulator was started read-only, so nothing in it was kept.
- **Next:** 002.

## 24 December 2026: planning

- **Did:** examined the game on the web, on a phone emulator and on a tablet emulator; read all of its code; measured boards and positions by script; read official pages on Android 17, touch feedback and the Play Store; wrote this folder.
- **Who:** one model did the work of all thirteen specialists, so the reports are points of view, not independent opinions. One helper read five web pages. Another, fresh, reviewed the finished plan and found 14 faults, all fixed (see `reviews/phase-reviews.md`).
- **Checks:** `node tests/run.js` 1,253 pass; `:shared:jvmTest` 37 pass; debug and `speed` builds build; `zipalign` for 16 KB passes.
- **Not checked:** a real phone, sound, vibration, TalkBack, people. Prices, names and the market were not looked into, because they are the owner's.
- **Changed:** only `docs/game-overhaul/`. Not committed. No code.
- **Left on the machine:** nothing running.
- **Afterwards:** the owner answered Q-01 with A, light and then ring. 005 is no longer stopped.
- **Next:** 001. Nothing from the owner is needed before 009.
