# 020. The free version

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | L, to be split when Q-05 is answered | BLOCKED (Q-05) | Owner, then architect | UI, QA |

## 2. Objective

Whatever the owner decides about ads and payment is built, keeps the calm, and never sells a hint, a move or a way past a board.

## 3. Design to follow

Blueprint section 13. D-016, D-020. `CLAUDE.md`, the lines on ads and network. Research R4.

## 4. Depends on

013 COMPLETE. **Q-05 answered on all three points.** Do not begin a design, add a library or a permission before that.

## 5. Code (check before relying on it)

`Sheet.kt`, section "Something extra"; `Session` (`BONUS`); `Settings`; manifest (no internet permission today); `libs.versions.toml`. In the web build, the **AD** buttons in `shell.js`, which are only stand-ins.

## 6. Steps

1. With the answers in hand, write the design into the blueprint through change control: what is free, what is offered, where, in which words, and what happens without a network.
2. Split this task into smaller ones and add them to the tracker: payment; ads and consent, if any; the paper work (privacy policy text, Data safety answers).
3. What holds for every answer:
   - an offer stands only in the sheet or on the finished picture, never during play, and can always be left alone;
   - the whole path, undo, saving and the album work without a network and without paying;
   - what was bought is kept on the phone and can be restored;
   - a failed or slow connection never holds up the game;
   - no library that is not needed. Nothing starts before the player has chosen, and with ads not before consent.
4. Read the payment library's current documents on the day. Version numbers in R4 are from planning.
5. Test purchases are made by the owner, with Google's test accounts. An agent never enters payment details.

## 7. States

Payment is a true state machine (nothing, asked, pending, bought, refunded, unknown). Write its table in the design, with what the player sees in each, before writing code.

## 8. Work with

UI, engagement, and the owner for every sentence the player reads.

## 9. Look up

Google Play Billing, current version and rules; consent rules for ads if chosen; Play's Data safety form.

## 10. Questions

Q-05.

## 11. Accepted when

Written with the design in step 1. At the least: the points in step 3 are tested, in flight mode as well; and the owner has read every offer and said yes.

## 12. Checks

Both test commands. Every row of the payment table with a stand-in, then with Google's test purchases by the owner.

## 13. When done

Update `GAME_SPEC.md`, `PORTING.md`, `CLAUDE.md` (the network rule as the owner answered it). Follow "Ending a session".
