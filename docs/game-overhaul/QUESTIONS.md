# Questions for the owner

**BLOCKING** stops the tasks named, and only those. **NON_BLOCKING** has a default that is used until answered. **OPTIONAL** can wait for ever. Once answered, a question is not asked again: write the answer and date here, and update `DECISIONS.md`.

| ID | Kind | For | Status |
|---|---|---|---|
| Q-01 | BLOCKING | 005 | **Answered 24 December 2026: A** |
| Q-02 | BLOCKING | 010, 011 | **Answered 25 December 2026: A, 50 boards** |
| Q-03 | | 012 | **Answered 25 December 2026: A, five shores** |
| Q-04 | BLOCKING | 016, after its first part (and 022) | Open |
| Q-05 | BLOCKING | 020 | Open |
| Q-06 | NON_BLOCKING | 001 | Open. The default, A, is built. B would now be a small change |
| Q-07 | NON_BLOCKING | 003, 008 | Open, default in use |
| Q-08 | BLOCKING | 021 | Open |
| Q-09 | OPTIONAL | 019 | Open |
| Q-10 | BLOCKING | Completing 015 | Open |
| Q-11 | | 009 | **Answered 25 December 2026: no, never** |
| Q-12 | | 009 | Fell away with Q-11 |
| Q-13 | NON_BLOCKING | 021 | Open, default in use |

## Q-01. May the light tell the player that a board is lost?

**Why:** a board is often lost by the second move, and today the game says so four to six moves later while the sun keeps rising.

| Option | What happens |
|---|---|
| **A. Quiet light, then a ring (recommended)** | The sun stops climbing at once. After a second lost move a thin still ring appears round undo |
| B. Ring only | The sun goes on as today. The ring comes after the second lost move. Harder to use for trial and error, but the sunrise still says something untrue |
| C. As today | Undo warms only when nothing can move. Truest to a hard puzzle, and people may feel stuck by board 8 |

A makes the game gentler and easier. C keeps it stern. **Answer (24 December 2026):** A. In the owner's words: "Light, then ring".

## Q-02. How long should the path be?

**A. 50 boards in five shores (recommended).** B. 30 in five shores of six: about half the work, a short game. C. 100: like the larger games of this kind, about twice the work. **Answer (25 December 2026):** A. 50 boards.

## Q-03. May each shore have its own hills and a small lean in the light?

The pictures are ready: open `reference/choices/4_one_lake_or_five_shores.html` in a browser. Two switches change between five shores and one lake, and between the two lights.

**A. Five shores (recommended).** B. One lake for all, as you chose before: calmer, but fifty boards on one view. C. Five shores, but with something changed (say which shore and what). **Answer: A, 25 December 2026.** Shore 1 stays as it is, and the others lean a little less on the water than in the pictures.

## Q-04. Can you listen for twenty minutes?

Ten on the phone's speaker, ten on headphones, with the one page in [LISTENING_LIST.md](LISTENING_LIST.md), which covers Q-10 too. Nobody has ever heard the game, and no script can judge it. The page is ready (26 December 2026): ten things to do in the game, and three trials with a switch each, on the page "Sounds" in the debug build. For each trial: keep, leave out, or keep but louder or quieter.

If you would rather not listen, say so: then the trials are taken out, and sound stays as it is and is recorded as never heard. **Answer:**

## Q-05. How does the free version work?

Your plan is free with ads and one payment that removes them. Three things need your word:

1. **"No network calls."** Ads and payment both need the network. May the Android app use it for these two only?
2. **Where ads stand.** A: only when the player asks, for a bonus board or a light (fits `CLAUDE.md` as written; recommended for calm). B: also between boards, now and then (earns more, breaks the calm). C: no ads, a free first shore or two and one payment for the rest (no ad library and no consent form, but a different plan from yours).
3. **What the payment gives,** and its price. No recommendation: yours to choose.

With ads come a consent form, a privacy policy and a longer Data safety form. **Answer:**

## Q-06. Should a finished board wait on its picture when the app is opened again?

**Default: A. Yes.** Today the next board opens instead, and after a crash or a changed phone setting the sunrise is never seen. B: keep opening the next board, and only repair the faults. **Answer:**

## Q-07. May saves from the old sixteen boards be dropped?

**Default: A. Yes.** Nothing is released, so only your own phone has any. The old pictures of path boards would no longer show; daily, endless and bonus boards change too, because the way they are made changes. B: write a conversion, about one more session. **Answer:**

## Q-08. What do you need to have ready for the store?

Name, application ID (it can never change after the first upload), icon, signing key, and the kind of Play account. A personal account opened after 13 November 2023 needs at least 12 testers for 14 days without a break. **Answer:**

## Q-09. Which other Android phones could you borrow?

A cheap one and one with a 120 Hz screen would settle the open questions about speed. **Answer:**

## Q-10. Can you try the vibration by hand?

Five minutes with the phone. The touches are built (26 December 2026), and nobody has felt them. [LISTENING_LIST.md](LISTENING_LIST.md) puts this and Q-04 into one sitting.

1. Connect the phone with USB debugging on. In PowerShell: `cd C:\rn\GAMES\Tarn\kmp; ./gradlew :androidApp:installDebug`
2. Press Tarn's icon long and choose "Touches". The first line says what this phone can do. Try each button.
3. Play a few boards. Then answer:
   - **a.** Without looking, can you count the skips of a move of three places? Try it in play, not only with the button "Three places", which leaves out the pick-up and the aim. Do those two get counted as well? On board 3: the middle stone to the right, that pile to the left, then the pile of three to the right goes three places: two skips and the landing.
   - **b.** Is anything tiring?
   - **c.** Is anything missing?

**Answer:**

## Q-11. A test with other people

**Answer (25 December 2026):** No, never. In the owner's words: "am the only user", "am the only one that needs to test the app, after my tests we can get ready to upload it to playstore". It holds for every project. Do not ask again and do not plan one.

## Q-12. Hiding two buttons for that test

Fell away with Q-11.

## Q-13. May Tarn turn sideways on a tablet?

**Default: A. No.** It stays an upright game everywhere. On a tablet held sideways Android then shows it upright in the middle, with black at both sides, and the player can choose "Full screen" in Android's settings. B: on tablets and open folding phones it turns with the screen, and the lake fills it at once. It is built and tested for that; only the lock would have to go on large screens, a few lines. Phones stay upright either way. **Answer:**
