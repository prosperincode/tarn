# Tarn: master blueprint

The one plan. Where a specialist report says something else, this page wins. Changes go through `DECISIONS.md`.

Items marked **[owner]** wait for an answer in `QUESTIONS.md`. Everything else is approved within this plan, and the owner can overrule any of it.

## 1. Vision

**A quiet lake that answers you honestly.** Each pile's height tells you what it can do. The light tells you how the board stands. Finishing is worth looking at.

**For:** people who like a small puzzle in the evening, on one thumb, without being chased.

**Design rules, in order:**

1. Never say anything untrue: not in words, not in light, not with a piece that does nothing.
2. Never punish. No clocks, lives, streaks, lost progress, flashing or shaking.
3. Teach with boards, not text.
4. The player works things out. The game shows what is, never what to do, unless the player asks for one good move (13.5).
5. The simplest thing that does it.

## 2. What stays exactly as it is

The rule and its five parts. Drag and tap. Rules ahead of animation. The look of stones and water. The release. Free, endless undo. No network in the game itself. Web first, then Kotlin, with recorded data between them. No new library except for payment and ads (section 13).

## 3. Play

| Change | In short | Decision |
|---|---|---|
| Honest light (chosen by the owner) | The sunrise follows joins only while the board can still be finished. After a second lost move, a still, thin ring round undo. No move left: undo warms, as today | D-006 |
| Hold undo | A tap takes back one move. Held 0.35 s, it goes on every 0.22 s until let go | D-007 |
| Count ahead | While a pile is held or picked, each landing shows the height the joined pile would have | D-008 |
| Aim that holds | The other axis must be 1.2 times as long to take over | D-009 |
| True end lines | The number of resting places is counted for made boards. If not known, only what was found is said | D-010 |
| Places found | Earlier resting places carry a small flat mark, at the foot of the pile there, on a board played again | D-011 |

## 4. Boards

**Five shores of ten [owner: how many]:** Open water, Moss, Spires, Quartz, The ring. Details in `specialist-reports/progression-level-design.md`, D.

**Every board, path or made (D-004):**

- each special piece changes the possible moves in at least 10% of reachable positions (30% on the board that introduces it);
- no path board is another one turned or mirrored;
- made boards without moss or a ring have two resting places or more when one can be found in the tries allowed; otherwise the best one found is used;
- spires are placed where some reachable move really skips across.

**Path boards also:** a third or more begin with a taller pile; on average half the moves of the stored answer go further than one place; each has a sentence saying what it is for.

**Endless** grows from 7 or 8 stones (boards 1 to 10) to 11 at most, easier every fifth. **Daily** 8 to 10. **Bonus** as endless from board 20. Spires without quartz only on 9 stones or fewer. Making a board has a limit counted in positions (D-021).

**Keys (D-003):** path boards are `p` and shore times 100 plus place: `p101` to `p510`. The path is an ordered list of keys.

## 5. Returning

Today's board, a month of days that can all be opened, shores that fill with pictures, an album that keeps everything, places still to find. No notifications, streaks or percentages.

## 6. Picture

One lake, five places to stand on it **[owner]**: own hills and a small lean in the hour for each shore (D-012). Two lights as now. On wide screens the lake fills the screen and the board stays in the middle (D-013). No colour is the only sign of anything.

## 7. Screens

The board, the boards sheet, the picture. No start screen, no menu. The sheet shows the path as shores, one row or two of small tiles each, folded beyond the furthest shore reached; folded shores can be opened, so no board of the path is locked. The end line keeps a contrast of 4.5 or more. Touch areas 48 dp or more. Text at twice the size fits at 320 dp.

**Without seeing (D-014):** every pile is an item with its height, place, kind and legal moves as actions.

## 8. Motion

As in `docs/LOOK_MOTION_SOUND.md`, plus: rewind (0.22 s a pile, low arc, at most three in the air), the ring round undo (fades in over 0.6 s, then still). Held light uses the sunrise's own easing. With reduced motion, rewinding does not glide.

## 9. Sound and touch

- Listen first **[owner]**, then change. Likely: a quiet water bed, an octave for small speakers. A lost board makes no sound.
- Touches (D-015): pick up, aim, skip, land in three strengths, undo, release. Made with Android's primitives where the phone has them, its predefined effects where not, and today's landing buzz before that. The phone's own touch setting rules.

## 10. Architecture

- The same layers. One new module beside the rules, `Outlook`: can this position still be finished, and how many resting places are there. It has a limit, and "do not know" always counts as "yes, it can".
- Who owns what: `Session` owns moves and saving. `Stage` owns phases and time. `Outlook` answers questions and changes nothing. Compose owns only sheets and buttons.
- A saved board is finished when its moves solve it. A finished board reopens on its finished picture until the player leaves it (D-005).
- A made board in play is saved whole, so opening the app never makes one (D-021).
- `golden.json`, `boards.json`, `levels.json` and the Kotlin path list come from one tool (F14).
- No state-machine library.

## 11. Speed

On the Galaxy Note 10 Lite with the `speed` build: at most one late frame in 700, never two together; open in 0.3 s or less; no thermal warning in ten minutes. `Outlook` never runs on the main thread and answers 95 times in 100 within 0.5 s. Nothing is made during play that is not made today.

## 12. Platforms

Android 8 and later, phones first, tablets and folding phones well behaved. The web build is the workshop. iPhone is out of scope until the owner brings it up.

## 13. The free version

**Decided by the owner on 26 December 2026 (Q-05, D-022): B+,** ads between boards, a banner, a hint for an ad, and one payment of $4.99 that ends them all. **The owner said yes to this section the same day (Q-14), "Yes to all",** the banner and every sentence included. What is marked ◆ went further than Q-05 or differed from it. It is built in 023 to 029; the tracker says how far.

### 13.1 What is free, and what is offered

| | Free, for ever, without a network | For an ad the player asks for | With the payment |
|---|---|---|---|
| The path, daily, endless, undo, the honest light, the album, saving pictures | Yes | | Yes |
| First light | Yes | | Yes |
| Moonrise | | One ad, then it is the player's for good | Open |
| Bonus boards | Every one that was opened, for good | One ad opens the next one | All open, one after another |
| One good move | The first three ◆ | One ad each | As often as wanted |
| Ads by themselves | None before ten boards are finished | | None, and no banner |

Never sold, and never given for an ad: a way past a board, undo, a place in the album, anything the light already says for nothing.

### 13.2 When ads begin

**Ten quiet boards.** "Finished boards" are different boards of any kind that have a picture in the album. Until ten are finished the app loads no ad, asks for no consent and opens no connection for either. The one exception: the player taps an offer earlier. Then ads begin at that tap, for offers only; ads by themselves still wait for the tenth board.

**The consent form** (Europe, the UK, Switzerland, and wherever Google's form says it is needed) comes once: on the finished picture of the tenth board, in the place described in 13.3, or after the first tap on an offer. Its words are Google's. From then on the app asks Google at each start whether a form is due, in the background, and shows one only in the same place. It is loaded first and shown only when it is there: if it is not ready within the 2.5 seconds of 13.3, the buttons come, and it waits for the next finished picture. A form and an ad never come on the same picture. No ad is asked for unless Google's library says it may be. If there is no answer, there are no ads, and the game goes on.

**Whoever has paid** never gets that far: no form, no ad, no connection for ads.

### 13.3 An ad between two boards ◆

On the finished picture, **before its buttons.** Google strongly recommends that place, and calls an ad after a tap on "Next" surprising (R26).

| Time | What the player sees |
|---|---|
| The sunrise ends, or a tap jumped to its end | The finished picture. The end line fades in as always |
| To 2.5 s | Where the buttons will be, one quiet line: "An ad comes next" |
| 2.5 s | The ad. The game is silent and stands still |
| The ad is closed | The same picture. The buttons fade in as always, with their wait of 0.35 s |

It comes only if **all** of these are true. Otherwise the buttons come at once, as today, and nothing is said.

1. Ten different boards were finished before this one. A board that is played again counts too.
2. The board was finished just now by a move, not opened again on its picture.
3. 120 seconds have passed since the last full-screen ad was closed, asked for or not. The time is saved, so closing the app does not change it. If the phone's clock was put back past it, they begin anew.
4. An ad is loaded already. The game never waits for one.
5. The player has not paid, Google Play has answered at least once whether they have (13.7), and consent allows ads.

Leaving the picture by the bar at the top, or leaving the app, in those 2.5 seconds: no ad, and it is not made up for at once. Never on opening the app, on undo, on "Again", over a board, or two in a row.

**After such an ad** a small line stands under the buttons: "Play without ads" ◆. It opens the sheet at "Something extra". It is there on that picture only, and only when the sheet has the offer: not while a payment is pending.

### 13.4 The banner ◆

- **A strip of its own under the lake,** never over it. The game's window ends where the strip begins, so `Layout` needs no new sums, and sheets end above it too.
- **In the strip,** from the top: 16 dp of plain dark water colour that takes no touch, a thin line, the ad, and the phone's own strip. Undo stands 16 dp above the strip, so 32 dp lie between undo and the ad.
- **From the eleventh board on,** and only if a banner is loaded when a board opens. The strip comes and goes only between boards, so nothing jumps during play. The one exception is a payment that comes through: then it goes at once. Without a network it is not there, and the lake is as it was.
- **Only where the board keeps its size:** a place on a board six rows high stays 48 dp wide or more. With an ad 60 dp high that holds at 360 x 640; at 320 x 568 it does not, so there is no banner there. An ad is at most 90 dp high. On a phone of 360 x 800 the board then loses at most 11% of its size with 60 dp, 15% with 90 (R26).
- **The risk:** Google advises against banners where people play, and may stop ads in the app if they lead to accidental taps (R26). So it is built last, alone, behind one switch.

### 13.5 One good move

- **The button** stands beside undo, on its right, 48 dp or larger, a small sun over a line of water. Not on the first two boards, which show their moves by themselves while the player follows them.
- **What it gives:** the ghost thumb of the first boards shows one move after which the board can still be finished. It repeats until the player moves. It never plays the move.
- **Which move:** the next one of the stored answer while the player is on it, else the first in the order of moves for which `Outlook` says a certain yes.
- **Worked out first.** An ad is offered only when there is a move to show. On a lost board, with no move left, or when `Outlook` does not know, the button says so and costs nothing.
- **The first three are free** ◆. After that a small card asks, every time, before the ad. Google wants the reward and the ad named beforehand.
- **One hint belongs to one position.** Asking again before the next move, or after the app was closed there, shows the same thumb and costs nothing.
- **A hint that was earned is never lost.** The reward is written down as one free hint before anything is shown, and taken off when the thumb appears. If the app is closed in between, the hint waits.

### 13.6 Bonus boards and Moonrise

- The tile of the next bonus board and the button "Moonrise" carry their offer in words. A tap plays the ad. What it earned is written down in the moment Google's library says so, before the board is made or the light changes. So the board stands on the sheet even if the app is closed then.
- **Whoever goes elsewhere no longer waits,** as with a board that is being made today. Closing the sheet or the card, a move, undo, another board or leaving the app ends the wait for an ad, for a hint too. An ad that arrives later is kept for the next time and never shown by itself. So no ad can come up over a board that is being played.
- **"Next" after a bonus board** ◆ goes where it goes after a daily: to the first unfinished board of the path, then to endless. For somebody who has paid it opens the next bonus board, as today.
- Whoever already uses Moonrise or has opened bonus boards when this is built keeps them.

### 13.7 The payment

One product, bought once, for good. The price is set in the Play Console at $4.99, and the app shows only what Google Play says, in the player's own money. No subscription, no sale, no countdown.

| State | How the app knows | What the player sees at "Something extra" | Ads | What is saved | Goes to |
|---|---|---|---|---|---|
| **Unknown** | Google Play has not yet given this phone a complete list of purchases | The offer without a price: "No ads, everything open". A tap asks Google Play again | Only those asked for. None by themselves, no banner | Nothing | Not bought, Pending, Bought |
| **Not bought** | Google Play gave a complete list, and it is not on it | The offer with its price | As 13.2 to 13.6 | `paid 0` | Asked, Pending, Bought |
| **Asked** | The player tapped the offer | Google Play's own window over the game | None: the window covers everything | Nothing. If the app is closed now, the next answer decides | Not bought, Pending, Bought, or as before if Google Play does not answer. "Already owned" means: ask for the list again, then Bought |
| **Pending** | Google Play has the purchase, but the money is not there yet (cash, a parent's approval) | "Waiting for your payment. Google Play is still working on it." No second offer | As "Not bought" | `paid 0`. Google Play keeps the rest | Bought, Not bought |
| **Bought** | Google Play answered with a finished purchase, now or at any time before | "No ads, everything open. Thank you." | None, from this moment. The strip goes at once | `paid 1` | Refunded; Pending, if it was given back and bought again without the money being there yet |
| **Refunded** | It was bought, and a complete answer from Google Play no longer has it | The offer again, as "Not bought" | Again as before, from the next board | `paid 0`. Boards and lights that were opened stay open. From the next start it is simply "Not bought" | Asked, Pending, Bought |

What holds in every state:

- **Only a complete list of purchases, or a finished purchase, changes anything.** No network, an error or no answer leaves the state as it is saved. So does "cannot pay", which can mean an old Play Store, an expired card or a country without payments: the offer stays, and a tap on it says so. So who has paid plays without ads in flight mode, for as long as they like.
- **Only a finished purchase opens anything,** a pending one never does.
- **Google Play is asked** when the app opens or comes back, and after its own window closes without a finished purchase. On a new phone the purchase comes back by itself; "Already paid? Look again" asks by hand.
- **Google Play wants each purchase confirmed within three days,** or it gives the money back. The app confirms at once and tries again at every start until it has worked. The player sees nothing of it.
- **The state does not travel in Android's backup.** It stands in a file of its own that is left out of it. A new phone starts with "Unknown" and asks.
- **There is no server.** The phone believes Google Play. Somebody who tampers with the app can get it for nothing; a server against that would cost more than it brings.
- What happens to "Bought" when another Google account is used on the phone: Google Play answers for that account. Then it is as if refunded, and comes back with the first account.

### 13.8 Every sentence the player reads

| Where | Sentence |
|---|---|
| "Something extra", the payment | **No ads, everything open** / *price*, once |
| Under it | One payment, no subscription. It ends all ads and opens Moonrise, every bonus board, and hints whenever you want one. |
| Under that | Already paid? Look again |
| Bonus board | **Bonus board 4** / Watch an ad to open it |
| "Light" | **Moonrise** / Watch an ad to keep it |
| If Google's form must stay reachable | Ad choices |
| Last on the sheet | Privacy |
| Finished picture, before an ad | An ad comes next |
| Finished picture, after an ad ◆ | Play without ads |
| The hint button, for a screen reader | Show one good move |
| Above undo, for three seconds, with each of the first three hints only | Free hints left: 2 |
| The card for a hint | **One good move** / Watch an ad, and a thumb shows you a move after which this board can still be finished. / **Watch the ad** / **Not now** |
| Hint on a lost board | This cannot be finished from here. Take some moves back first. |
| Hint with no move left | No move is left. Take some moves back first. |
| Hint, when nobody knows | No sure move was found here. |
| While an ad or Google Play is awaited, at most ten seconds | One moment |
| No ad came | No ad could be loaded. Try again later. |
| An ad that was asked for was closed too early | The ad was closed before its end, so nothing was opened. |
| The same, for a hint | The ad was closed before its end, so there is no hint this time. |
| Bought | No ads, everything open. Thank you. |
| "Look again" found it | Found it. No ads, everything open. |
| "Look again" found nothing | Google Play knows of no payment with this account. |
| Pending | Waiting for your payment. Google Play is still working on it. |
| The player closed Google Play's window | Nothing is said |
| Google Play did not answer | Google Play did not answer. If you have paid, it opens by itself as soon as it does. |
| The purchase was refused | Google Play did not accept the payment. |
| "Cannot pay" | Google Play cannot take a payment on this phone just now. |

A price is never written into the app. No sentence asks for pity, hurries, or says what is missing.

### 13.9 Without a network, and when things go wrong

| What | Then |
|---|---|
| No network, ever | The whole of the first row in 13.1, three hints, and no ads. Offers for an ad say that none could be loaded |
| The network goes during play | A banner that is there stays until the board ends. Nothing else is noticed |
| The app is closed during an ad that was asked for | Nothing was earned, and nothing is said. If it was earned, it is there at the next start |
| An ad does not close or crashes the app | The board was saved before the ad. The next start shows its finished picture with buttons, without an ad |
| Google Play is missing on the phone, or never gives a list | It stays "Unknown": no ads by themselves and no banner. The rest works |
| The game's sound is off | Ads are asked to be silent too. Google then leaves out those that need sound |
| A screen reader | Hears the end line and "An ad comes next" before the ad. The strip is an item of its own after undo |

### 13.10 How it is built

- **`shared/`** decides, and draws nothing: `Offers.kt` holds the state of the payment, what is open, free hints, and whether an ad is due. It is tested with stand-ins for time, Google Play and the ads.
- **`androidApp/`** holds the libraries behind two small interfaces, one for the payment and one for ads, as `Senses` and `Outlet` do for sound and pictures. Without them the game behaves as with no network.
- **Saved** in the same store: `hints` (free ones left), `own.moon`, when the last ad was closed, and `bonus` as today. `paid` alone in a file that is left out of the backup. What the album holds already says how many boards are finished.
- **The web game** has no ads and no payment. Its **AD** marks go, both lights and bonus boards are simply open, and the hint is free, so that it can be tried there first.
- **Nothing loads during play.** Ads are loaded while a finished picture or a sheet stands, and the library starts on another thread. Exceptions: one ad right after the app opens, on another thread, or the first board of every visit would never have one; an ad that was asked for at the board; and a banner that Google renews by itself. 026 and 028 measure what each costs.
- **Debug builds show Google's test ads only.** Tapping real ones in one's own app can close the account.
- **Libraries (as of 26 December 2026, look again on the day):** Google's new ads library, "GMA Next-Gen", 1.7.0, because the old one only gets repairs now; its consent library; Google Play Billing 9.2.1. All three run on Android 8.

## 14. Testing standard

`node tests/run.js` and `./gradlew :shared:jvmTest` pass after every task. A task that regenerates recorded data says which numbers were meant to change. What can be seen is looked at in the browser and on an emulator. What must be felt or heard is marked "not checked" until the owner has done it.

## 15. Turned down or put off

| Idea | Answer | Why |
|---|---|---|
| Show a good move | Only when the player asks (13.5) | Turned down at first, because it plays for the player. The owner chose it with Q-05 |
| Warn before a losing move | No | Plays for the player |
| Show where a joined pile could go next | Later, if the owner finds counting is the trouble | Count ahead may be enough |
| Stars, scores, streaks, timers, power-ups | No | Against the calm rules |
| A new kind of piece | No | Four pieces are not yet used well |
| A moving 3D camera, a game engine, React Native | No | The present picture is better than a rewrite would reach |
| Darken or mist over a lost board | No | Feels like blame. Holding still is enough |
| A separate vibration switch | No | The phone has one |
| Own hills for every single board | No | Five shores give variety and keep one lake |
| Start with a rewrite of state handling | No | Two small fixes are all it needs |
| A lower frame rate when still | Only if measured heat or battery asks for it | May show as a hitch |
| iPhone | Out of scope | The owner's word |

## 16. How the conflicts were settled

| Between | Conflict | Settled |
|---|---|---|
| Gameplay and engagement; puzzle depth | Telling early saves people from wasted moves, but can turn the puzzle into trial and error | Two steps: quiet light at once, plain ring after the second lost move. The owner chose this on 24 December 2026, and judges it by playing |
| Art and calm | Variety for fifty boards against one restful lake | Five shores, small shifts, stills shown before building |
| Level design and speed | A full count of a board can take seconds | Limits on stones and on positions looked at; done ahead, in the background |
| Animation and speed | Rewind could put twelve piles in the air | Three at most |
| UI and the rule that nothing is locked | Fifty tiles are a wall | Folded, never locked |
| Calm and income | Ads break the quiet, and the game has to earn | The owner put income first (Q-05). Ten quiet boards, no ad over a board, one payment ends them all |
| Game feel and audio | A tick for every skip and a note for every skip | Same instant, soft; the owner judges by hand and ear |
| Direction and level design | Fifty boards at once, or in steps | Ten, then the rest |
| Architecture | Two copies of everything against speed of work | Keep both: the recorded data has already caught many mistakes. Phone-only things are written once |
