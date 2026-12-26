# 025. The payment

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | M | BLOCKED (Q-14) | Architect | QA, UI |

## 2. Objective

One purchase through Google Play, bought once, that opens everything for good and works in flight mode.

## 3. Design to follow

Blueprint 13.7, 13.8 and 13.10. D-022, D-020.

## 4. Depends on

023. To complete: the product in the Play Console, which only the owner can make, and so the name and ID of Q-08.

## 5. Code (check before relying on it)

`Offers.kt` and its interface from 023; `Sheet.kt`, "Something extra"; `MainActivity.kt`; `libs.versions.toml`; the manifest after merging.

## 6. Steps

1. Read the current pages of Google Play Billing, and add the library to `androidApp/` only.
2. Behind the interface `Till` of `Offers.kt`, which says what is asked of whoever builds it. `Offers.look()` is called when the app opens and comes back: connect, ask what was bought, show the price as Google Play gives it, buy, confirm, and try to confirm again at each start.
3. The offer at "Something extra", in every state, with "Already paid? Look again".
4. What the library and what it brings with it ask for in the merged manifest. By itself it asks only for `BILLING` (R26).
5. A list for the owner: make the product, set $4.99, enter their own account for test purchases, and what to try. Test purchases cost nothing.

## 7. States

All of 13.7. Also: the app is closed while Google Play's window is open; the purchase comes through while the app is away; bought on another phone; a phone set up from a backup.

## 8. Work with

QA, UI. The owner for every sentence that differs from 13.8.

## 9. Look up

Google Play Billing: current version, waiting purchases, confirming, errors. **Not found in planning, so try it:** what the library answers without a network, and how soon a refund is seen (R26). Also what it answers in a country without payments: if such phones stay "Unknown" for good they never see an ad by itself, and the owner decides whether they should.

## 10. Questions

Q-14, answered 26 December 2026: yes to all. Q-08, to complete.

## 11. Accepted when

1. Every row of 13.7 was seen on an emulator with a stand-in, in both lights and at twice the text size.
2. The owner has gone through a purchase, a slow one, a refused one, a refund, and a new installation with Google's test cards.
3. After a purchase everything is open in flight mode, also after the app was closed.
4. No price stands in the code. An agent never entered payment details.

## 12. Checks

Both test commands. The release build: nothing lost by shrinking.

## 13. When done

Update `GAME_SPEC.md` and `PORTING.md`. Follow "Ending a session".
