# 009. Five people

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P1 | M, in two parts with the owner between | NOT_STARTED. The owner runs it (Q-11) | Player engagement | Owner, QA |

## 2. Objective

Find out, before forty more boards are made, whether people who have never seen Tarn understand it, like it and go on. Answers F12 for play; touch and sound are 015 and 016.

## 3. Design to follow

D-002. `EVIDENCE.md`, "Five-person test script". Its limits were fixed before any data. **They are not changed by this task.** `player-engagement.md`, proposal 4.

## 4. Depends on

001, 003, 004, 005 and 006 COMPLETE, 008 COMPLETE. Q-11: only the owner can run it.

## 5. Code (check before relying on it)

- The play log: `core.js` `Log`, `shell.js` `log()`. It is in the web build only, so the test uses the web build, on the owner's phone.
- The "Before each person" steps in the script, which name board numbers.

## 6. Steps

**Part one, an agent:**

1. Get the web build onto the phone's browser without publishing it: serve the `game/` folder on the home network, or copy it to the phone. Write the exact steps for the owner, tried on an emulator.
2. Check the log on that build: first move, first solve, solved boards, undos, "asked", holds. Fix only what is broken.
3. Check that the fixed limits still make sense with the new boards: "undos on boards 4 to 6" and "reaches board 5" now mean `p104` to `p106` and `p105`. The measures stay. A move taken back by holding counts as one undo.
4. Make one page to print: script, table for five people, the three questions, room for what they said.
5. Set the task to BLOCKED with "waits for the owner's results", and write the next prompt for part two. If other tasks are READY (from 013 to 018), the prompt may name one of those instead.

**Part two, an agent, when the results are in:**

6. Fill the table in `EVIDENCE.md`: each measure, its number, pass, kill or neither. Quote what people said. No names.
7. Decide by the rule written there: six or more passes and no kills go on; two kills stop. Anything between: list what failed, find the smallest change for each, write remediation tasks, and test again with new people. Do not explain a failure away.
8. Answer three design questions from what was seen: did people use the light to try moves out (D-006)? Did they use the sums (D-008)? Did "you must count" come up, and should the second move ahead be shown (put off in the blueprint, section 15)?
9. Record changes to the plan through change control in `DECISIONS.md`.

## 7. States

None.

## 8. Work with

Gameplay and level design read the results before 010 starts.

## 9. Look up

Nothing.

## 10. Questions

Q-11. After it, ask for Q-02 again with the results beside it.

## 11. Accepted when

1. Five people have played, and every measure has a number or an honest "not measured".
2. The result is written as pass, fail or in between, by the fixed limits.
3. Every failed measure has a task or a decision.
4. Without real people this task cannot be COMPLETE. No simulated player, and no agent, counts as a person.

## 12. Checks

The log copied from the phone agrees with the table.

## 13. When done

Update `EVIDENCE.md`, `DECISIONS.md`, `QUESTIONS.md`. If two or more measures are kills: overall status goes back to PLANNING and the owner decides. Follow "Ending a session".
