# 020. The free version

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | L, split on 26 December 2026: this file is the design only | BLOCKED (Q-05) | Owner, then architect | UI, QA |

**Q-05 was answered on 26 December 2026: B+, rules yes, $4.99.** Steps 1 and 2 are done: the design is in the blueprint, section 13, and the building is 023 to 029. What is left here is the owner's reading (Q-14). Steps 3 to 5 and sections 5, 7 and 12 live on in the new tasks; where this file differs from them, they count.

## 2. Objective

Whatever the owner decides about ads and payment is built, keeps the calm as far as the choice allows, and never sells a way past a board.

## 3. Design to follow

Blueprint section 13. D-016, D-020. `CLAUDE.md`, the lines on ads and network. Research R4 and R25.

## 4. Depends on

013 COMPLETE. **Q-05 answered on all three points.** Do not begin a design, add a library or a permission before that.

Q-05 was written anew on 26 December 2026 with the research in R25. **If the owner chooses B or B+, these lines change with it, through change control in step 1 and not before the answer:** section 2 ("never sells a hint"); the first point of step 3 (ads between boards and a banner are not an offer and cannot be left alone, and a hint is asked for during play); in `CLAUDE.md` the lines on ads, on the network, on what flashes and on "Something extra"; in the blueprint section 13 and, for the hint, the first row of section 15; in `GAME_SPEC.md` "Nothing is locked". A banner needs room under the board: `Layout.kt`, the end line and the undo button on the smallest screens, and it shows while the lake is drawn, so look at late frames again.

## 5. Code (check before relying on it)

`Sheet.kt`, section "Something extra"; `Session` (`BONUS`); `Settings`; manifest (no internet permission today); `libs.versions.toml`. In the web build, the **AD** buttons in `shell.js`, which are only stand-ins.

## 6. Steps

1. With the answers in hand, write the design into the blueprint through change control: what is free, what is offered, where, in which words, and what happens without a network.
2. Split this task into smaller ones and add them to the tracker: payment; ads and consent, if any; the paper work (privacy policy text, Data safety answers).
3. What holds for every answer:
   - an offer stands only in the sheet or on the finished picture, and for a hint at the board, and can always be left alone. No ad comes by itself over a board;
   - the whole path, undo, saving and the album work without a network and without paying;
   - what was bought is kept on the phone and can be restored;
   - a failed or slow connection never holds up the game;
   - no library that is not needed. Nothing starts before the player has chosen, and with ads not before consent.
4. Read the payment library's current documents on the day. Version numbers in R4 and R25 are from planning.
5. Test purchases are made by the owner, with Google's test accounts. An agent never enters payment details.

## 7. States

Payment is a true state machine (nothing, asked, pending, bought, refunded, unknown). Write its table in the design, with what the player sees in each, before writing code.

## 8. Work with

UI, engagement, and the owner for every sentence the player reads.

## 9. Look up

Google Play Billing, current version and rules; consent rules for ads if chosen; Play's Data safety form. With ads between boards, Google's ads policy again: at which exact moment a full-screen ad may come when a finished picture is left (R25). And whether the consent form can wait until just before the first ad.

## 10. Questions

Q-05, answered. Q-14.

## 11. Accepted when

The owner has read section 13 of the blueprint, with every sentence in it, and said yes (Q-14). What they want changed is changed there and in 023 to 029. The points in step 3 are tested in those tasks.

## 12. Checks

Both test commands. Every row of the payment table with a stand-in, then with Google's test purchases by the owner.

## 13. When done

Update `GAME_SPEC.md`, `PORTING.md`, `CLAUDE.md` (the network rule as the owner answered it). Follow "Ending a session".
