# 023. What is open, and the states of the payment

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | M | BLOCKED (Q-14) | Architect | QA |

## 2. Objective

The game knows what is free, what was opened and in which state the payment is, before any library or network is there. The player sees no difference yet.

## 3. Design to follow

Blueprint 13.1, 13.2, 13.3 (the five conditions), 13.6, 13.7 and 13.10. D-022.

## 4. Depends on

020 COMPLETE, which means that the owner has read the design (Q-14).

## 5. Code (check before relying on it)

`Session.kt` (`after`, `count(BONUS)`, `start`), `Settings.kt` (`light`), `Album.kt`; `Store` for the saves; `allowBackup` in the manifest has no exceptions today. On the web `album.js` (`own`, the **AD** marks) and `shell.js`.

## 6. Steps

1. `Offers.kt` in `shared/`: the six states of 13.7 and what moves between them, free hints left, what is open, and "is an ad due". Time, Google Play and the ads are stand-ins.
2. Two interfaces, one for the payment and one for ads, with an empty version each: the game with them behaves as with no network.
3. Saves: `hints`, `own.moon` and the time of the last ad in the store, `paid` in a file of its own that Android's backup leaves out. Whoever has Moonrise in use or has opened bonus boards keeps them.
4. "Next" after a bonus board goes to the path unless everything is open (if the owner agreed to point 5 of Q-14). `Session.following` says the same.
5. The web: take the **AD** marks and their explanation out. Both lights and bonus boards are simply open there.
6. Until 025 and 026 are there, everything stays open in the app, as today. One switch, off, holds the offers back.

## 7. States

All of 13.7, and every change between two states, late and doubled answers included. A damaged save counts as "Unknown" and three free hints.

## 8. Work with

QA. The owner for every sentence that differs from 13.8.

## 9. Look up

Nothing outside the project.

## 10. Questions

Q-14, before starting.

## 11. Accepted when

1. Every row and every arrow of the table in 13.7 has a test, and so has "no answer changes nothing".
2. Each of the five conditions of 13.3 alone holds an ad back, in a test.
3. With the switch off the app and the web game play as before, apart from the AD marks on the web.

## 12. Checks

Both test commands. `tests/album.js` changes with the marks.

## 13. When done

Update `GAME_SPEC.md` (what is saved, "Next") and `PORTING.md` (the **AD** buttons). Follow "Ending a session".
