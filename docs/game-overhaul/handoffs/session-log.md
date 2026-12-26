# Session log

Newest first. One entry for each session: date, task, what was done, checks with numbers, what was not done or not checked, changed files, next.

## 26 December 2026, eighteenth session: 020 complete, 023 built but for one check

- **Did:** the owner first pasted the prompt with everything empty, and nothing was changed. Then they answered Q-14: "Yes to all". So 020 is COMPLETE and 023 was built: `Offers.kt` with the six states of the payment, what is open, the free hints and whether an ad is due; two doors, `Till` for Google Play and `Ads` for the ads, each with an empty version; "Next" after a bonus board; the state of the payment in a file that no backup takes along; the AD marks gone from the web game. One switch, `OFFERS`, is off and holds all of it back until 026.
- **Differs from the design, each in `DECISIONS.md`:** "Bought" can go straight to "Pending"; a board that is played again counts for the ten; a clock that was put back starts the two minutes anew; an ad's time is written when it begins too; Google Play is not asked again right after a purchase.
- **Not a line of it can be seen in the app.** No library, no permission: the app asks for `VIBRATE` and nothing more, as before.
- **Checks:** before: 15,020 and 133. After: `node tests/run.js` 15,024 pass, `:shared:jvmTest` 161 pass, 0 failed (28 of them in the new `OffersTest`). Six faults were put into `Offers.kt` at once, and the six tests meant for them failed, no other. The web sheet in the browser: no AD, Moonrise and bonus board 1 open at a tap. On an emulator the app opened a saved, finished bonus board 2 in Moonrise, and "Next" opened bonus board 3.
- **Review:** a fresh reader, no Must, three Should, seven Could, all settled but one, with its reason. In `reviews/phase-reviews.md`. The reader did not see the code after the changes.
- **Left open:** a backup and a restore. In the first try nothing came back, not even the ordinary save; the second never made a backup; the third was stopped when the owner ended the day. Why is not known. So 023 is IMPLEMENTED, not COMPLETE. The tries and how to go on are in its task file, "Left to do".
- **Not checked:** the sheet in the app on an emulator; how the app starts on a quiet computer (with memory short, its first two starts failed and the third worked); a real phone; Google Play and the ads library themselves, because nothing of them is there yet.
- **Changed:** `game/index.html`, `album.js`, `shell.js`; `tests/album.js`; in `kmp`: new `Offers.kt`, `OffersTest.kt`, `backup.xml`, `moving.xml`; `Session.kt`, `Settings.kt`, `Stage.kt`, `Store.kt`, `Sheet.kt`, `TarnApp.kt`, `MainActivity.kt`, the manifest, `shared/build.gradle.kts`, `PlayTest.kt`, `MotionTest.kt`; `CLAUDE.md`, `GAME_SPEC.md`, `PORTING.md`, and in this folder the tracker, decisions, questions, blueprint, tasks 023 to 029 and the review.
- **Good to know:** other programs used most of the computer that evening. The Kotlin tests themselves take seconds; the building took 2 to 15 minutes. Look at the free memory before starting an emulator.
- **Left on the machine:** nothing running.
- **Next:** the last check of 023, then 024.

## 26 December 2026, seventeenth session: 020, the design of the free version

- **Did:** the owner first pasted the prompt with everything empty, and nothing was changed. Then they answered Q-05: "B+, rules yes, $4.99". Steps 1 and 2 of 020: the rules in `CLAUDE.md` changed, the design written into section 13 of the blueprint (what is free, when ads begin, every sentence, the states of the payment, what happens without a network), and the building split into 023 to 029.
- **Found in Google's own pages (R26):** an ad between boards should come before the button "Next" and not after it, so it does in the design. A banner is advised against where people play, and may cost all ads in the app. Q-05 had not said that, so the owner is asked again. The old ads library only gets repairs now.
- **Asked:** Q-14, five points. Nothing is built before the owner has read the design.
- **No code changed,** nor any test, board or recorded file. No library, no permission.
- **Checks:** before and after: web 15,020 pass, `:shared:jvmTest` 133 pass, 0 failed. The room for a banner was reckoned for 153 boards in eight windows, and by the reviewer again.
- **Review:** a fresh reader, four Must, eight Should, all settled. In `reviews/phase-reviews.md`. The reader did not see the text after the changes.
- **Not checked:** how any of it looks, because nothing is built. What the payment library answers without a network, how soon it sees a refund, and what it says in a country without payments (025). That a hint counts as an allowed reward, and that the consent form may wait until the tenth board, are our reading of Google's pages, not Google's words.
- **Good to know:** `support.google.com` and `developers.google.com` can be read with `curl` and a browser's name. The web suites can run side by side, each with `run.js` and the others left out: 2 min 25 s instead of 5 min 31 s. The checks of `run.js` itself (2,768) are then counted once.
- **Left on the machine:** nothing running, apart from Gradle's own daemon.
- **Next:** the owner's answers: Q-14, and the listening list. Without one of them no task is READY.

## 26 December 2026, sixteenth session: Q-05, how the free version earns, looked at again

- **Did:** the owner's prompt came with the listening list empty, so 015 and 016 were left alone and nothing was guessed. As the prompt asked for that case, the session went to Q-05. What comparable puzzle games do and earn is in R25, with how far each source can be trusted. Q-05 is written anew: four options, what each earns and costs, a table of the rules each would change, and what is asked of the owner.
- **The recommendation changed** from A (ads only when asked for) to B+: after ten quiet boards, ads between boards and a banner; a hint for an ad; one payment that removes all ads. No rule was changed: they stand until the owner says yes.
- **Also:** Q-08 says that Google shows a developer's address, and when. Task 020 names the lines that change with B or B+.
- **No code changed,** nor any test, board or recorded file.
- **Checks:** before and after: web 15,020 pass, `:shared:jvmTest` 133 pass, 0 failed.
- **Review:** a fresh reader, four Must, ten Should, all settled. In `reviews/phase-reviews.md`. The reader did not see the text after the changes.
- **Not checked:** most figures are estimates or come from companies that sell ads. No good figure of 2025 or 2026 was found for how many buy the removal of ads, nor for what a banner costs in players. How long a person takes for a board of Tarn is not known. Prices on Google Play itself were not seen.
- **Good to know:** figures were taken from the pages' own text, and R25 says where only passages of a page, or a search summary, were seen. A store page of Google Play can be read as text, but shows no prices of what is sold inside. The web tests, four files at a time beside the Kotlin tests, took 159 s.
- **Left on the machine:** nothing running, apart from Gradle's own daemon.
- **Next:** the owner's answers. Q-05 needs one line. Without an answer no task is READY.

## 26 December 2026, fifteenth session: 016 part one, sound measured, and a list to listen by

- **Did:** steps 1 to 4. `LISTENING_LIST.md`, one page for Q-04 and Q-10 together. Three trial sounds, each with a switch that is off: water, the octave above the drone, the octave above the refused tone. They are on a page "Sounds" in debug builds (long press on Tarn's icon) and hold in the game too. Every sound of the game was measured. **Nobody has heard any of it.** 016 is BLOCKED on Q-04. Q-10 had no answer, so 015 is as it was.
- **How:** the mixer can take one more `Layer`; only a debug build has one (`Trial.kt`, put in by `TrialApp.kt`). `Score`, `Stage`, the web game and all recorded data are untouched.
- **Found:** on a speaker that plays nothing below 200 Hz the drone and the refused tone nearly go, and a landing of 12 stones falls 10 dB behind one of 2. The octave at half strength brings the refused tone back by about 10 dB only, because half of it still lies below 200 Hz. All in `EVIDENCE.md`.
- **Checks:** before: 15,020 and 125. After: web 15,020 pass, `:shared:jvmTest` 133 pass, 0 failed. New: `TrialTest` (8 tests). The old mixer from git and the new one gave the same samples through a minute of random play, at two rates. No file in `data/`, `game/` or `sounds/` changed. The `speed` build has nothing of the trials.
- **Seen on an emulator of its own (API 35, no speaker):** the page, the switches kept and holding, silence after "home" and after the sound button, the end of a board from the page. A fault of the page was found and mended: straight from the game it left out its drone.
- **Review:** a fresh reader, one Must (the list named a board that cannot show what it asked about), three Should, all mended. In `reviews/phase-reviews.md`.
- **Not checked:** how anything sounds; any real phone, speaker or headphones; a call that comes in (the emulator's telephone app had crashed); headphones pulled out; how long a real phone takes to load the sounds in a debug build. On the busy emulator it was once more than nine seconds after a fresh install; the trials are about a fifth of what is read. Late frames were not looked at.
- **Good to know:** the web tests, one file to a process and four at a time, took under 4 min; the Kotlin tests go faster with an init script that sets `maxParallelForks`. The computer had 1 to 3 GB of memory and 2 GB of disk free. What Android is sent can be read as numbers: R24.
- **Left on the machine:** nothing running, apart from Gradle's own daemon.
- **Next:** the owner's answers. Without them no task is READY.

## 26 December 2026, fourteenth session: 017, play without seeing

- **Did:** all nine steps, in the app only. `Reading.kt` puts the board into words, `BoardItems.kt` gives each pile, each spire and the empty ring an unseen place, `Stage.act` plays an action through `send`. After a move the reader stays with its pile, and that pile says itself. The items are there only while something on the phone listens.
- **Differs from the task, each in `DECISIONS.md`:** the last pile stays an item through the sunrise and becomes the picture; no separate line after a move; empty marked places are not items.
- **Checks:** before: 15,020 and 110. After: web 15,020 pass, `:shared:jvmTest` 125 pass, 0 failed. New: `ReadingTest` (15 tests), which holds the actions to the legal moves in random play on every path board and five made ones. No file in `data/` or `game/` changed.
- **Heard, by script:** an emulator of its own, API 35, TalkBack 15.0, driven only by its own gestures and by what it gave to the voice. Boards 1, 2 and 3 finished, an undo, a lost board, moss, spires, quartz, the ring, the sheet, the picture, TalkBack switched off and on in the middle of a board. With no reader on: drag, tap and undo as before, and late frames alike. Numbers in `EVIDENCE.md`.
- **Review:** a fresh reader, one Must (a sentence), three Should, all mended. In `reviews/phase-reviews.md`.
- **Not checked:** how the voice sounds and whether the game's sounds get in its way; any real phone; other versions of TalkBack and Android; other screen readers; hold on undo with TalkBack; the iPhone part, not compiled.
- **Good to know:** how to drive TalkBack by script is in R23. Build first and play afterwards: while Gradle runs, two taps come too far apart. The web tests ran one file to a process, four at a time, in 1 min 42 s.
- **Left on the machine:** nothing running, apart from Gradle's own daemon.
- **Next:** 016, part one.

## 26 December 2026, thirteenth session: 015, a small language of touches

- **Did:** all eight steps, in the app only. Ten touches with names, in `Touch.kt`: how each is made in three ways, which way a phone gets, and the 50 ms rule. `Score` asks for one in the same call as the sound, `Motor` makes all effects when the app starts. A page in debug builds plays each one: long press on Tarn's icon, "Touches". **Nobody has felt any of it,** so the task is IMPLEMENTED and not COMPLETE.
- **Differs from the task, each in `DECISIONS.md`:** the aim is a low tick; API 30 gets the ready-made effects; a missing heavy click does not cost a phone its skips; landings on old phones are 14, 18 and 24 ms; 017 comes before 016.
- **Checks:** before: 15,020 and 104. After: web 15,020 pass, `:shared:jvmTest` 110 pass, 0 failed. New: `TouchTest` (6 tests); `MotionTest` holds the touches to the web's milliseconds and the skips to the flights. No file in `data/` or `game/` changed.
- **Seen on emulators of its own:** API 35: a whole board with an undo and the release, and what Android was asked for; the other two ways in builds that forced them; with the phone's switch off all 25 requests ignored; the page opened from the icon. API 26: a whole board and the page, no crash, but that image has no motor. The `speed` build has the touches and not the page.
- **Review:** a fresh reader, one Must (a sentence), one Should (the aim could be counted as a skip), both mended. In `reviews/phase-reviews.md`.
- **Not checked:** how anything feels; any real phone; Android 9 to 14 and 16; late frames, which the emulator could not settle; the pulse on an old phone; the iPhone part, not compiled.
- **Good to know:** `adb shell dumpsys vibrator_manager` lists the last vibrations with their strengths and times. It keeps about twenty and does not print them in order: sort by time. An emulator for API 26 was made in a temporary folder with `ANDROID_AVD_HOME`, so none was added to the owner's. The tests were run in parts at the same time by a script outside the project: each file of `tests/` in a process of its own, 41 to 118 s instead of up to 5 min, the same 15,020 checks; and Gradle with six test processes.
- **Left on the machine:** nothing running, apart from Gradle's own daemon.
- **Next:** 017.

## 26 December 2026, twelfth session: 014, marks where the cairn has rested

- **Did:** steps 1 to 4 and 6, on the web and in the app. When a board that was finished before is played again, a small flat stone just under the water lies at each place where its cairn has rested. Taken once, when the board opens. Not on boards with one resting place, not on the finished picture, not in films.
- **Differs from the task, each in `DECISIONS.md`:** the mark lies at the foot of the pile and not in the middle of the place, where the pile would hide it; it is two discs; "rested here before" for a screen reader went to 017.
- **Checks:** before: 14,912 and 100. After: `node tests/run.js` 15,020 pass, `:shared:jvmTest` 104 pass, 0 failed. New: `tests/rested.js` (108 checks), `RestedTest`, and a run on `p107` with two marks in `motion.json` and `picture.json`. Said beforehand and then compared: beside the new run only the pictures of `p101` after "Again" changed, by the marks alone. `wide.json` is the same to the byte.
- **Seen:** in Chromium both lights, grey, 320 and 375 wide, the flat version. On an emulator of its own (API 35): one mark after the first finish and "Again", two after the second, none on the finished picture, the same after the app was closed in the middle, both lights, and the plain board in a build that forced it. Contrast on all 13 path boards that can have marks: in `EVIDENCE.md`.
- **Review:** a fresh reader, no Must, three Should, all mended. In `reviews/phase-reviews.md`.
- **Not checked:** any real phone, so also not whether the marks are too quiet or too clear in the hand; late frames; TalkBack; browsers other than Chromium; the iPhone part, not even compiled.
- **Good to know:** the emulator went black for a while: the computer was at 97% load, and Android's own system interface had stopped. Tarn had not. Its disk is nearly full too: uninstall Tarn before installing a second build. Tests in `tests/rested.js` find the marks in what is drawn, by colour and place, and not in what the game says.
- **Left on the machine:** nothing running, apart from Gradle's own daemon.
- **Next:** 015.

## 26 December 2026, eleventh session: 013, an album that keeps everything

- **Did:** all eight steps, on the web and in the app. The sheet shows two rows of days, endless and bonus boards; behind buttons lie a month to walk back through, to 1 January 2026, and lists of all endless and all bonus boards. Shores beyond the furthest one reached show only their name and open with a tap. Back is one step. A screen reader hears the shore, the place and what was found. On the web a board is made in small slices, no longer on the spot.
- **Differs from the task, each in `DECISIONS.md`:** the shore that stands open is that of the board after the furthest finished one; the month and the lists are pages of the sheet and not new values of `Over`; rows in a lazy column, not a grid.
- **Checks:** before: 13,805 and 87. After: `node tests/run.js` 14,912 pass, `:shared:jvmTest` 100 pass, 0 failed. New: `tests/album.js` (1,107 checks), `AlbumTest`, and `tools/fill_album.js`, which writes a save with 200 finished boards. No board, recording or generated file changed.
- **Seen:** with 200 finished boards on a phone emulator (API 35) and a tablet emulator (API 36), and in Chromium: both lights, 320 wide with text at twice the size, months back to January, past days played, both lists to their end, back step by step, "Next" after a sheet over a finished picture. Late frames in the `speed` build are as before, in `EVIDENCE.md`.
- **Review:** a fresh reader, no Must, three Should, nine Could. Eleven mended, one left with its reason.
- **Not checked:** any real phone, so also not how scrolling feels; TalkBack's voice (its texts were read from the screen's description); browsers other than Chromium; the iPhone part, not even compiled.
- **For the owner to think about, not urgent:** opening another board from the sheet drops the moves on the one that is open. It has always done so. In the tracker, "Noticed".
- **Good to know:** `uiautomator dump` fails on a busy computer and leaves the old file, so taps land in the wrong place: look at a screenshot. Turn banners off on a new emulator (`settings put global heads_up_notifications_enabled 0`). An image without the Play Store allows `adb root`, which the `speed` build needs to get a filled save. A quiet computer matters for every timing.
- **Left on the machine:** nothing running, apart from Gradle's own daemon.
- **Next:** 014.

## 26 December 2026, tenth session: 018, wide screens

- **Did:** all nine steps. The lake fills any window, on the web and in the app, and the board stands in a box of at most 520 in the middle. The app is marked as a game and keeps its portrait lock. On phones one thing is new: a soft dark behind the end line, which could hardly be read over the brightest water.
- **Differs from the task, each in `DECISIONS.md`:** when the lake is drawn coarser, how wide the ripples fade, from which height the end line stands aside.
- **Checks:** before: 12,012 and 82. After: `node tests/run.js` 13,805 pass, `:shared:jvmTest` 87 pass, 0 failed. New: `tests/wide.js`, 1,793 checks, and `data/wide.json`. `motion.json` and `picture.json` the same to the byte. The end line on all 50 boards, both lights, nine sizes: 5.06 or more over the brightest twentieth of the water, 4.63 over the brightest dot. Emulators of its own: a tablet (API 36) and a phone (API 35).
- **Seen, and worth knowing:** a game with a portrait lock that stands on a tablet held sideways gets black fields beside it, from Android. Q-13 asks the owner about it.
- **Review:** a fresh reader, no Must, five Should, four mended and one left with its reason. In `reviews/phase-reviews.md`.
- **Not checked:** any real tablet, folding phone or phone; Android 17; late frames on a real tablet; TalkBack; a mouse in the app; a window's edge dragged by hand (sizes were set by command); browsers other than Chromium.
- **Good to know:** `adb emu event send` plays two fingers at once on an emulator where `sendevent` is refused. `adb shell am compat enable OVERRIDE_ANY_ORIENTATION_TO_USER com.prosperincode.tarn` does what "Full screen" does in Android's settings, and `wm size` changes the window in the middle of a board. In Git Bash, give Node paths as `C:/...` when `MSYS_NO_PATHCONV` is set.
- **Left on the machine:** nothing running, apart from Gradle's own daemon.
- **Next:** 013.

## 25 December 2026, ninth session: 012, steps 3 to 8

- **Did:** the owner answered Q-03: five shores. Each shore of the path has its own hills and its own lean in the light, on the web and in the app. One turns into the other in 0.6 s, under water, before a stone rises. A finished picture remembers its shore. Shore 1, the daily, endless and bonus boards are as before.
- **Differs from the pictures the owner chose from, each in `DECISIONS.md`:** the clouds are the same on every shore, and the leans are a little darker in sky and water, so that nothing is harder to read.
- **Checks:** before: 11,362 and 80. After: `node tests/run.js` 12,012 pass, `:shared:jvmTest` 82 pass, 0 failed. New: `tests/shores.js`, 650 checks. `make_motion.js`: all 12 runs move as before, only the shore is new in them. Contrast of every mark on all 40 boards of shores 2 to 5, both lights, two screen sizes: none lower than on the first shore. Looked at: all five shores in both lights in the web game and on an emulator of its own (API 35), Next to another shore, a board from the sheet, a real last move, an album with new, old and damaged pictures, saving a picture, screen off and on, less motion.
- **Review:** a fresh reader, no Must, two Should, both mended. In `reviews/phase-reviews.md`.
- **Not shown:** "no late frame at the change of shore". On the emulator one count had more late frames with a change of shore than without, the next, taken in turn, had as many. The numbers are in the task file. A phone has to show it, in 019.
- **Not checked:** any real phone, browsers other than Chromium, the plain Android board on a phone without OpenGL ES 3, how it feels.
- **Good to know:** other work on the same computer took all of its processor and memory for a while. The emulator then said that its own launcher did not respond, and the first start of the app took a minute. `settings put global hide_error_dialogs 1` and switching off Google's own apps in the emulator helped.
- **Left on the machine:** nothing running, apart from Gradle's own daemon.
- **Next:** 018.

## 25 December 2026, eighth session, fourth part: 012, steps 1 and 2

- **Did:** a trial of five shores in the web game, behind a switch that is off, and a page with 60 pictures: five shores and one lake, both lights, start, halfway and finished. `reference/choices/4_one_lake_or_five_shores.html`, everything inside one file.
- **Checks:** `node tests/run.js` 11,362 pass with the trial in place and off. Hills and light of shore 1 are equal to the code before, value for value. Largest lean 15 of 255. Readability and what it means for step 7: in the task file.
- **A fault on the way:** the first pictures showed the wrong boards, because a new function took a name `kit.js` already used. Seen in the pictures, mended, and the picture script now checks its board.
- **Not checked:** a phone, the Android app (it has no part in the trial yet), how the change from one shore to the next looks, the flat version, small screens. No fresh reviewer: there is nothing final to review.
- **Committed and pushed** at the end of the session, with 009 to 011 and the mended play log. The owner asked for this at the end of every task from now on.
- **Left on the machine:** nothing running.
- **Next:** the owner answers Q-03.

## 25 December 2026, eighth session, third part: 011, quartz and the ring

- **Did:** all seven steps. Ten boards with quartz, `p401` to `p410`, ten with the ring, `p501` to `p510`. The last six old boards left the path, and with them the excuses in `tests/boards.js`, "More boards" on the sheet, and `PathBoard.OLD`. The path has 50 boards in five shores.
- **Differs from the task, each in `DECISIONS.md`:** the last board has no moss, because beside moss a ring decides nothing.
- **Checks:** before: 10,513 and 80. After: `node tests/run.js` 11,362 pass, `:shared:jvmTest` 80 pass, 0 failed, `reference_port.py` 2,288 pass. `make_data.js`: 20 boards new, none changed, 0 of 103 made boards changed. `make_motion.js`: 3 of 12 runs changed, the three on the board with everything together. The light needs about 10 ms to know that the last board can be finished (442 positions, web, this computer). Browser: all twenty by drag and by tap, at 390 x 844 and 320 x 568. Emulator, debug build: `p401`, `p410`, `p501` and `p510` finished by drag and tap and were saved, and the sheet shows the five shores with ten boards each. In the first try `p401` and `p501` did not get to the end: the computer was at 99% load with almost no free memory, Android said "Tarn isn't responding", and it said the same of several other apps and of itself in those minutes. Tarn's main thread was drawing an ordinary frame at that moment and had waited for the processor longer than it had run. The work of a late frame is capped. A few minutes later both boards finished without trouble. That "Next" after the last board leads to endless is held by a test, and was not tapped.
- **Review:** no Must, two Should, both settled. What was found is in `reviews/phase-reviews.md`.
- **Not checked:** a real phone, how the boards feel to play, sound by ear, vibration, TalkBack, browsers other than Chromium, other Android versions.
- **Changed, not committed:** what 010 lists, and `PathBoard.kt`, `Kinds.kt`, `tests/ahead.js`. `game/js/shell.js` and `tests/log.js` belong to the play log.
- **Good to know:** the aiming tests asked the richest board of the path for a pile that can go right and down. The new one has none, so `tools/kinds.js` and `Kinds.kt` have a new kind, `corner`. `OutlookTest.kt` counts 154 charts now. One Kotlin test waited for ever, because the new last board is finished after the nine moves it wanted to take back: it takes eight now, and `until` in `PlayTest.kt` gives up after a minute of game time. If the Kotlin tests seem to hang, `jstack` on the `GradleWorkerMain` process says where.
- **Left on the machine:** nothing running, apart from Gradle's own daemon.
- **Next:** 012, steps 1 and 2.

## 25 December 2026, eighth session, second part: 010, moss and spires

- **Did:** all eight steps, in the session that closed 009, because the owner said to go on and answered Q-02: 50 boards. Ten boards with moss, `p201` to `p210`, and ten with spires, `p301` to `p310`. `p901`, `p902`, `p903`, `p905` and `p908` left the path. The sheet names the shores, on the web and in the app.
- **Differs from the task, each in `DECISIONS.md`:** a search of its own instead of ideas for the workshop (R17); three old boards without any piece left too; the names of the shores came before 013.
- **Checks:** before: 9,538 and 80. After: `node tests/run.js` 10,513 pass, `:shared:jvmTest` 80 pass, 0 failed. `make_data.js`: 20 boards new, none changed, 0 of 103 made boards changed. `make_motion.js`: 2 of 12 runs changed, the one on the first moss board and the one that goes on to the board after `p110`. Browser: all twenty finished by drag and by tap. An emulator of its own (Medium_Phone, Android 15, port 5600): first and last board of each shore, by swipes and taps.
- **Review:** no Must, two Should, both settled. `p302` was exchanged afterwards; the new one was played by drag and by tap in the web game's code and looked at in the browser.
- **Not checked:** a real phone, how the boards feel to play, sound by ear, vibration, TalkBack, browsers other than Chromium, other Android versions.
- **Changed, not committed:** `game/js/levels.js`, `kit.js`; `tools/make_data.js`, `kinds.js`; `tests/light.js`; `data/golden.json`, `keys.json`, `levels.json`, `motion.json`, `outlook.json`, `picture.json`; `tests/boards.js`, `path.js`; in `kmp`: `PathBoards.kt`, `Session.kt`, `Sheet.kt`, `GoldenTest.kt`, `OutlookTest.kt`, `PlayTest.kt`, `AheadTest.kt`; `docs/GAME_SPEC.md`, `README.md`; in `docs/game-overhaul`: `TRACKER.md`, `DECISIONS.md`, `QUESTIONS.md`, `RESEARCH_LOG.md`, `reviews/phase-reviews.md`, both files in `handoffs`.
- **Good to know:** after a cold start the debug build on the emulator can show its splash for more than ten seconds, and touches sent before the stones have risen are lost. `OutlookTest.kt` holds two counts of recorded cases (300 and 140): they change with the number of path boards.
- **Left on the machine:** nothing running, apart from Gradle's own daemon. The emulator was read-only, so nothing in it was kept.
- **Next:** 011, in the same session.

## 25 December 2026, eighth session: the play log, and 009 closed

- **The owner's word:** no test with other people, now or later, in this project or any other. The owner is the only user and the only tester. After their own tests the app is made ready for the Play Store. Written into `CLAUDE.md`, `QUESTIONS.md` (Q-11), `DECISIONS.md` (D-002) and the owner's global instructions.
- **Did:** prepared the first part of 009, then took it out again: the script and its limits, the pages and the small server made for it, and every place in the plan that waited for it. 009 is closed. 010 waits for Q-02 only.
- **Stays:** faults mended in the web game's play log, each seen on an emulator first: Copy did nothing on `http://192.168…`; a finished board was called "open"; "Start again" kept the open sitting; that sitting was lost when Android ended Chrome; after the back gesture nothing was logged. A page that comes back from the browser's memory is loaded anew. `tests/log.js` holds it.
- **Checks:** before: 9,513 and 80. After: `node tests/run.js` 9,538 pass, `:shared:jvmTest` 80 pass, 0 failed (no Kotlin changed). Emulator of its own (Medium_Phone, Android 15, Chrome 147, port 5600).
- **Not checked:** a real phone, browsers other than Chromium.
- **Changed, not committed:** `game/js/kit.js`, `game/js/shell.js`; new `tests/log.js`, `tests/run.js`; `docs/EVIDENCE.md`, `GAME_SPEC.md`, `PORTING.md`, `CLAUDE.md`, `README.md`; in `docs/game-overhaul`: most pages, only where they spoke of the test.
- **Good to know:** 008 was committed as `7ff739d` just before this session began, not by a session. Chrome on the emulator can be read from outside once `development_settings_enabled` is 1: `adb forward tcp:9444 localabstract:chrome_devtools_remote`. `uiautomator dump` swallows touches while it runs. `input text` loses the first letter if the keyboard is not up yet. Chrome writes `localStorage` to disk some seconds late: `am force-stop` loses the last ones, the home button and then an ended app does not.
- **Left on the machine:** nothing running, apart from Gradle's own daemon. An emulator on port 5554 was there before and was not touched.
- **Next:** 010, once Q-02 was answered, in the same session.

## 25 December 2026, seventh session: 008, the first shore

- **Did:** all nine steps. The path is a list of entries with a key, a shore, a sentence and a board. Ten new boards, `p101` to `p110`; old boards 5 to 16 without 8 as `p901` to `p912`. Next, the hints, a daily's Next, film mode and the sheet walk the list, in both languages. `make_data.js` writes Kotlin's list too. `make_levels.js` is gone. The review's findings were settled in the same session.
- **Added beyond the task, in `DECISIONS.md`:** `data/keys.json` with a refusal when a key gets another board; the heading "More boards"; tests and recordings ask for boards by their kind.
- **Checks:** before: 9,148 and 78. After: `node tests/run.js` 9,513 pass, `:shared:jvmTest` 80 pass, 0 failed, `node tests/light.js all` 467, `reference_port.py` 1,089. `boards.json` is the same to the byte. Browser and an emulator of its own (Medium_Phone, Android 15, port 5600): see `reviews/phase-reviews.md`.
- **Not checked:** a real phone, people, sound by ear, vibration, TalkBack, browsers other than Chromium, other Android versions.
- **Changed, not committed:** `game/js/levels.js`, `game.js`, `kit.js`, `shell.js`, `view.js`; `tools/make_data.js`, `make_motion.js`, `make_outlook.js`, `workshop.js`, new `kinds.js` and `keys.js`, `make_levels.js` taken out; `data/golden.json`, `levels.json`, `motion.json`, `outlook.json`, `picture.json`, new `keys.json`; `tests/run.js`, `ahead.js`, `boards.js`, `light.js`, `outlook.js`, `phases.js`, `undo.js`, `workshop.js`, `reference_port.py`, new `path.js` and `old_path.js`; in `kmp`: `Session.kt`, `Stage.kt`, `PathBoards.kt`, new `PathBoard.kt`, `Sheet.kt`, `AheadTest.kt`, `LightTest.kt`, `PlayTest.kt`, `SavedBoardTest.kt`, `GoldenTest.kt`, `OutlookTest.kt`, new `Kinds.kt`; `CLAUDE.md`, `README.md`, `docs/GAME_SPEC.md`, `LOOK_MOTION_SOUND.md`, `PORTING.md`; in `docs/game-overhaul`: `TRACKER.md`, `DECISIONS.md`, `reviews/phase-reviews.md`, both files in `handoffs`.
- **Good to know:** the parts of `run.js` can be run by themselves and at the same time (`node tests/boards.js` and so on). To put a board into the path: add it to `levels.js` with a new key, then `make_data.js`, `make_outlook.js`, `make_motion.js`. When an old board leaves, take its key out of `EXCUSED` in `tests/boards.js`. If the last board with moss, quartz or a ring leaves, `tools/kinds.js` says so. On the emulator, `uiautomator dump` waits half a minute on the moving lake: press at fixed places and read `shared_prefs/tarn2.xml`.
- **Left on the machine:** nothing running, apart from Gradle's own daemon. The emulator was read-only, so nothing in it was kept.
- **Next:** 009, its first part.

## 25 December 2026, sixth session: 007, the board workshop

- **Did:** all seven steps. `node tools/workshop.js tools/ideas/two-spires.json` makes a sheet in `tools/sheets/` with the 12 best boards: picture, numbers, answer move by move, text to paste. Without an idea it prints the path with its faults. The nine findings of the review were settled in the same session.
- **Differs from the task, each in `DECISIONS.md`:** difficulty is sorted by the exact chance of a random player, with the three numbers beside it; a ring that decides nothing is refused; boards are taken further apart than `make` does. The spire idea has 8 or 9 stones, not 7: with 7 there are only two such boards (R16).
- **Checks:** before: 8,281 and 78. After: `node tests/run.js` 9,148 pass, `:shared:jvmTest` 78 pass, 0 failed. `make_data.js`: 0 boards changed. No file in `game/`, `data/` or `kmp/` changed.
- **Not checked:** whether the boards are pleasant to play, browsers other than Chromium.
- **Changed, not committed:** new `tools/workshop.js`, `tools/measure.js`, `tests/workshop.js` and five files in `tools/ideas/`; `tests/boards.js`, `tests/run.js`; `.gitignore`, `CLAUDE.md`, `README.md`; in `docs/game-overhaul`: `README.md`, `TRACKER.md`, `DECISIONS.md`, `RESEARCH_LOG.md`, `reviews/phase-reviews.md`, both files in `handoffs`.
- **Good to know:** the list of what an idea may hold is at the top of `tools/workshop.js`, and a wrong word in an idea is named. To choose a board that looks like an old one it replaces, name the old one in `instead`. Boards of 4 stones are few: the idea for two at once needs 4 or 5. To play a candidate without changing a file: `__lab.game.def.levels[4] = board; __lab.game.start('p4')`. The four ideas for shore 1 were trials of the tool; 008 may change them freely.
- **Left on the machine:** nothing running, apart from Gradle's own daemon.
- **Next:** 008.

## 25 December 2026, fifth session: 003, pieces that matter, and end lines that are true

- **Did:** all twelve steps. Daily, endless and bonus boards are made by new rules, by `maker.js` and `Generator.kt` alike. Every piece matters, and boards without moss mostly have two resting places or more. The end line says what is true. In the app boards are made on another thread, and the open one is saved whole. `make_data.js` writes the stored data, `tests/boards.js` judges it. The review's findings were settled in the same session.
- **Differs from the task, each in `DECISIONS.md`:** each spire by itself must matter; quartz with spires has at most 10 stones; the Kotlin search keeps positions as numbers, because the slowest board first took 6.8 s, so the limit of 60,000 could stay; "Next" can wait too; a damaged save is mended off the main thread.
- **Checks:** before: 7,567 and 68. After: `node tests/run.js` 8,281 pass, `:shared:jvmTest` 78 pass, 0 failed. Before the review also `node tests/light.js all`, 462 pass. 102 of 103 made boards are new; no path board changed. In `motion.json` and `picture.json` only the runs on made boards changed. Browser and an emulator of its own (Medium_Phone, Android 15, port 5600): see `reviews/phase-reviews.md` and R15.
- **Not checked:** a real phone and how long a board takes there, "Next" while its board is still being made, sound by ear, vibration, TalkBack, late frames for this change, browsers other than Chromium, other Android versions.
- **Changed, not committed:** `game/index.html`; `game/js/rules.js`, `outlook.js`, `kit.js`, `view.js`, `game.js`, `shell.js`, new `maker.js`; `tools/load.js`, `make_outlook.js`, new `make_data.js`; `data/boards.json`, `outlook.json`, `motion.json`, `picture.json`; `tests/run.js`, `ahead.js`, `light.js`, `outlook.js`, `phases.js`, new `boards.js`; in `kmp`: `Board.kt`, `Sim.kt`, `Outlook.kt`, `Generator.kt`, `Session.kt`, `TarnApp.kt`, `Sheet.kt`, `MainActivity.kt`, `GoldenTest.kt`, `OutlookTest.kt`, `AheadTest.kt`, new `SavedBoardTest.kt`; `CLAUDE.md`, `README.md`, `docs/GAME_SPEC.md`, `docs/PORTING.md`; in `docs/game-overhaul`: `TRACKER.md`, `DECISIONS.md`, `RESEARCH_LOG.md`, `reviews/phase-reviews.md`, both files in `handoffs`.
- **Good to know:** settings and saves in the app are now in `shared_prefs/tarn2.xml`. To see a tile wait, build once with a `delay` in `Maker` in `TarnApp.kt`. A screen film started before the last move shows more than taps at a guess. The computer was very busy, and commands took several times as long as usual: run one heavy thing at a time.
- **Left on the machine:** nothing running, apart from Gradle's own daemon. The emulator was started read-only, so nothing in it was kept.
- **Next:** 007.

## 25 December 2026, fourth session: 006, count ahead, and an aim that holds

- **Did:** all seven steps. While a pile is held or picked, each place it can land shows how tall the joined pile would be. Once there is a direction, the other axis must be 1.2 times as long to take over. The review's findings were settled in the same session.
- **Differs from the task, each in `DECISIONS.md`:** every count gives way to a skip number, not only a sum, and the last skip number may sit lower on a very tall pile, because the old game already laid these numbers on each other; one class, `Numbers.kt`, places the numbers for both boards in the app; a held pile's own count keeps its side for as long as the aim is the same.
- **Checks:** before: 6,509 and 62. After: `node tests/run.js` 7,567 pass, `:shared:jvmTest` 68 pass, 0 failed. `motion.json` is the same. Overlapping numbers on all stored boards: 5,103 before, 0 now (R14). Browser and an emulator of its own (Medium_Phone, Android 15, port 5600): see `reviews/phase-reviews.md`.
- **Not checked:** a real phone, how the aim feels in the hand, whether players use the sums, late frames for this change, sound by ear, vibration, TalkBack, browsers other than Chromium, other Android versions.
- **Changed, not committed:** `game/js/view.js`; `data/picture.json`; `tests/run.js`, new `tests/ahead.js`; in `kmp`: `Stage.kt`, `Thumb.kt`, `LakePainter.kt`, new `Numbers.kt`, `BoardPicture.kt`, new `AheadTest.kt`; `CLAUDE.md`, `README.md`, `docs/GAME_SPEC.md`, `docs/LOOK_MOTION_SOUND.md`, `docs/PORTING.md`; in `docs/game-overhaul`: `TRACKER.md`, `DECISIONS.md`, `RESEARCH_LOG.md`, `reviews/phase-reviews.md`, both files in `handoffs`.
- **Good to know:** `ahead.js` and `AheadTest` name made boards, and 003 makes those boards again: see "Noticed, not done" in the tracker. To see the plain board in the app, two lines of `TarnApp.kt` must be changed for a moment: the test for `Glass.Is.MISSING`, and the one for `STARTING` in `Clock.run`, or the stones never rise. A held touch is made with `adb shell input motionevent DOWN`, `MOVE`, `CANCEL`, all in one `adb shell` call. If `adb` loses the emulator while it still runs, `adb connect 127.0.0.1:5601` finds it again (the port is its own plus one).
- **Left on the machine:** nothing running, apart from Gradle's own daemon. The emulator was started read-only, so nothing in it was kept.
- **Next:** 003.

## 25 December 2026, third session: 005, honest light

- **Did:** all ten steps. The light rises only while the board can still be finished. Going on after it is lost brings a thin still ring round undo, until the board can be finished again or no move is left. Off the main thread in the app, in slices of a few milliseconds on the web. The review's findings were settled in the same session.
- **Differs from the task, each in `DECISIONS.md`:** the test board is index 12, not 11; the ring also stays at the first lost move on the way back; questions are asked in the order of the moves; `later()` is gone; the switch `honest` is on the web only, so late frames in the app were compared with a build that never asks.
- **Checks:** before: 5,994 and 54. After: `node tests/run.js` 6,509 pass, `:shared:jvmTest` 62 pass, 0 failed. `node tests/light.js all` passes. In the old recorded runs only the light changed. Browser and an emulator of its own (Medium_Phone, Android 15, port 5600): see `reviews/phase-reviews.md` and R13.
- **Not checked:** a real phone, whether a player notices the light holding, TalkBack's voice, browsers other than Chromium, other Android versions.
- **Changed, not committed:** `game/js/kit.js`, `view.js`, `outlook.js`, `shell.js`, `game.js`; `tools/load.js`, `make_motion.js`; `data/motion.json`, `picture.json`; `tests/run.js`, `outlook.js`, new `light.js`; in `kmp`: `Stage.kt`, new `Hope.kt`, `Outlook.kt`, `TarnApp.kt`, `MotionTest.kt`, `GoldenTest.kt`, `OutlookTest.kt`, new `LightTest.kt`; `CLAUDE.md`, `README.md`, `docs/GAME_SPEC.md`, `docs/LOOK_MOTION_SOUND.md`, `docs/PORTING.md`; in `docs/game-overhaul`: `TRACKER.md`, `DECISIONS.md`, `RESEARCH_LOG.md`, `reviews/phase-reviews.md`, both files in `handoffs`.
- **Good to know:** 004 was committed just before this session began (`fbf0aff`), not by a session. `gfxinfo` does not see the lake, which has a surface of its own: use `dumpsys SurfaceFlinger --latency` with the name of the `SurfaceView...(BLAST)` layer. `uiautomator dump` leaves out a button's state; a few lines of Java with `UiAutomation`, run by `app_process`, show it. To open any position in a debug build, write `now` in `shared_prefs/tarn.xml` with `run-as`. In the desktop app's hidden browser pane the page gets one frame a second: step it with `__lab.step`. Do not use `gradlew --stop`: it stops the daemons of other projects too.
- **Left on the machine:** nothing running. The emulator was started read-only, so nothing in it was kept.
- **Next:** 006.

## 25 December 2026, second session: 004, hold undo to go back

- **Did:** all steps. A tap on undo takes back one move when it is let go. Held, it takes the last move at 0.35 s and one more every 0.22 s, each gliding home low and leaving as the one before lands. Letting go, sliding 24 off the button, a sheet, or hiding the game ends it. The review's findings were settled in the same session.
- **Differs from the task, each in `DECISIONS.md`:** the app's button keeps `clickable` (R12); a finished board waits while undo is pressed; on the web a touch that is taken away is no longer sent as a move.
- **Checks:** before: 4,478 and 46. After: `node tests/run.js` 5,994 pass, `:shared:jvmTest` 54 pass, 0 failed. `make_motion.js`: the old eight runs are the same, three are new. Browser and an emulator of its own (Medium_Phone, Android 15, port 5600), TalkBack included: see `reviews/phase-reviews.md`.
- **Not checked:** a real phone, how it feels in the hand, sound by ear, vibration, browsers other than Chromium, other Android versions. No test loads `shell.js`; its part was seen in the browser.
- **Changed, not committed:** `game/js/kit.js`, `view.js`, `shell.js`; `tools/make_motion.js`; `data/motion.json`, `picture.json`; `tests/run.js`, new `tests/undo.js`; in `kmp`: `Stage.kt`, `Score.kt`, `MotionTest.kt`, `PlayTest.kt`, `TarnApp.kt`; `CLAUDE.md`, `README.md`, `docs/GAME_SPEC.md`, `docs/LOOK_MOTION_SOUND.md`, `docs/PORTING.md`; in `docs/game-overhaul`: `TRACKER.md`, `DECISIONS.md`, `RESEARCH_LOG.md`, task 005, `reviews/phase-reviews.md`, both files in `handoffs`.
- **Good to know:** on a busy computer the emulator drops to 5 frames a second and shows "isn't responding" windows. Look at a screenshot before you believe a result, and wait until Tarn is in front before sending keys. Turning off Google Play services in the throwaway emulator helped most (`pm disable-user com.google.android.gms`). With `window.__hold = 1` the page can be stepped frame by frame in a slow browser. `uiautomator dump` does not work well on a screen that never rests.
- **Left on the machine:** nothing running. The emulator was started read-only, so nothing in it was kept.
- **Next:** 005.

## 25 December 2026: 002, Outlook

- **Did:** all ten steps. `outlook.js` and `Outlook.kt` say whether a position can still be finished, and where the cairn can rest and which pieces matter on a board. The web's `early` switch uses it. `make_outlook.js` records 300 positions and 119 boards.
- **Found:** the old position key in `rules.js` gave different positions the same key, and hid a resting place on `e49`. Mended in place, so `solve()` is sound too. The plan's 90 boards with one resting place are 89 (R11).
- **Checks:** before: 3,142 and 40. After: `node tests/run.js` 4,478 pass, `:shared:jvmTest` 46 pass, 0 failed. `make_motion.js` gives the same files. Timing on an emulator of its own: 95 in 100 answers within 22 ms; the limit stays at 20,000. Browser: the `early` switch on and off, one board to its picture. See `reviews/phase-reviews.md`.
- **Not checked:** a real phone, iPhone, browsers other than Chromium.
- **Changed, not committed:** `game/index.html`; `game/js/rules.js`, `kit.js`, `game.js`, new `outlook.js`; `tools/load.js`, new `make_outlook.js`; `tests/run.js`, new `tests/outlook.js`; new `data/outlook.json`; in `kmp/shared`: `Sim.kt`, `Solver.kt`, new `Outlook.kt` and `OutlookTest.kt`; `CLAUDE.md`, `README.md`, `docs/PORTING.md`; in `docs/game-overhaul`: `TRACKER.md`, `README.md`, `DECISIONS.md`, `RESEARCH_LOG.md`, `PROJECT_BASELINE.md`, tasks 002, 003 and 005, two reports (90 to 89), `reviews/phase-reviews.md`, both files in `handoffs`.
- **Good to know:** start the emulator with `-gpu host -memory 4096`; with software drawing it swaps, and timings mean nothing. A phone and another emulator may be attached: always name yours with `adb -s`. The desktop app's own page preview does not load the game's scripts: serve `game/` with `python -m http.server` and open it by `127.0.0.1`.
- **Left on the machine:** nothing running.
- **Next:** 004.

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
