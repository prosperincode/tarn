# 029. The papers for ads and payment

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | S | BLOCKED (Q-14) | QA | Owner |

## 2. Objective

Every text and answer that Google asks for because of ads and the payment, ready for the owner to put in.

## 3. Design to follow

Blueprint 13. D-020. `021-release-build.md`, step 5.

## 4. Depends on

026, because only then it is known what the libraries collect. That 026 lacks the AdMob account does not matter. To complete: the website and the ages of Q-08.

## 5. Code (check before relying on it)

The merged manifest of the release build; "Privacy" on the sheet.

## 6. Steps

1. A privacy policy in plain words: what the game keeps on the phone, what Google's ads library collects, consent, the payment, whom to write to.
2. "Privacy" at the end of the sheet opens it. Google wants it in the app and in the store entry.
3. The answers for the Data safety form, from Google's own list of what its ads library collects, and the declarations on ads and on the advertising ID.
4. `app-ads.txt`, with the place for the owner's number.
5. A list for the owner in the order in which it is done: AdMob account, app, the units for each kind of ad, the consent texts, blocked kinds of ads, product and price, 15% enrolment, trader declaration.

## 7. States

None.

## 8. Work with

Owner. The owner for every sentence that differs from 13.8.

## 9. Look up

The User Data policy, the Data safety form, Google's page on what the ads library collects, the rules for ages and for families, `app-ads.txt`, the trader declaration (due by 1 February 2027).

## 10. Questions

Q-14, answered 26 December 2026: yes to all. Q-08, to complete.

## 11. Accepted when

1. Each answer names the page it comes from and the date.
2. Nothing private of the owner stands in the public repository.
3. The owner has read the privacy policy and said yes.

## 12. Checks

Read the policy against the merged manifest, line by line.

## 13. When done

Tick what is done under "Before you ship" in `PORTING.md`. Follow "Ending a session".
