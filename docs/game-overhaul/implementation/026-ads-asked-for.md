# 026. Consent, and ads the player asks for

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | L | BLOCKED (Q-14) | Architect | UI, QA |

## 2. Objective

A bonus board, Moonrise and a hint can be had for an ad. This brings the ads library, the network permission and the consent form into the app.

## 3. Design to follow

Blueprint 13.2, 13.5, 13.6, 13.8, 13.9 and 13.10. D-022.

## 4. Depends on

024 and 025. So the payment is there before the first ad. A task that is IMPLEMENTED and lacks nothing but the Play Console or AdMob counts as done here (`DEPENDENCIES.md`). To complete: the owner's AdMob account (Q-08).

## 5. Code (check before relying on it)

`Offers.kt` and its interface; `Sheet.kt`; the card for a hint; `MainActivity.kt` (`onPause`, `onResume`, sound); the manifest: `INTERNET` and the AdMob app ID.

## 6. Steps

1. Read the current pages. Add Google's new ads library and its consent library to `androidApp/` only.
2. Nothing of it starts before 13.2 says so. Prove it: a new installation, ten boards, and no connection by the app.
3. The form, when it is due, and "Ad choices" at the end of the sheet when Google asks for it.
4. Load an ad, wait at most ten seconds with "One moment", play it, give what was promised, write it down first.
5. The switch from 023 (`OFFERS`) goes on: Moonrise and bonus boards carry their offers. **A trap:** `Settings.light = MOON` gives Moonrise for good, whoever sets it. So `choose` in `TarnApp.kt` asks `offers.has(light)` first.
6. Silence during an ad, and the game's sound back afterwards. With the sound off, ads are asked to be silent.
7. Google's test ads in every build but the release, held by a test or by the build itself.
8. Measure: size of the app, time to open, before and after.

## 7. States

Not loaded, loading, there, playing, earned, closed early, failed, too old. The app is closed in each. Two taps in a row. A purchase that comes through while an ad loads. **Whoever goes elsewhere no longer waits** (13.6): the sheet or card closed, a move, undo, another board, the app left. An ad that arrives after that is never shown by itself.

## 8. Work with

UI, QA. The owner for every sentence that differs from 13.8.

## 9. Look up

GMA Next-Gen: start, ads with a reward, how long a loaded one may be kept, silence. The consent library: with which countries it can be tried. The rules for ads with a reward (R26). What `AD_ID` needs in the Data safety form.

## 10. Questions

Q-14, answered 26 December 2026: yes to all. Q-08, to complete.

## 11. Accepted when

1. In a new installation no connection is opened before the tenth board or the first tap on an offer.
2. Every sentence of 13.8 that belongs here was seen on an emulator.
3. In flight mode everything but the offers works as before.
4. A reward is neither lost nor given twice, wherever the app is closed.
5. Opening the app takes no longer than before, measured on an emulator with `speed`.
6. No ad comes up over a board after the player has gone on, seen with a slowed network.

## 12. Checks

Both test commands. With test ads on an emulator, and with the consent form forced on.

## 13. When done

Update `GAME_SPEC.md` (offers, "Nothing is locked"), `PORTING.md`, `README.md`. Follow "Ending a session".
