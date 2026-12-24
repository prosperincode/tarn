# Progression and level design

Role: level design and progression specialist.

## A. Assessment

The weakest part of the game, and the one with most to gain. The maker, solver and bots are a good workshop that was used once.

## B. Today

One attempt per slot, chosen by how often a random player wins. Introductions: moss on 5, spire on 8, quartz on 10, ring on 13. Endless and daily boards are drawn at random between 7 and 13 stones with a random piece.

## C. Weaknesses

| # | Weakness | Severity |
|---|---|---|
| L1 | Board 8 is board 7 mirrored with an idle spire (F3, F4) | High |
| L2 | The special rule is shown late: every board starts with single stones, so every opening is a one-place move | High |
| L3 | Hard too soon: random play solves 41% on board 3, 16% on 4 | Medium |
| L4 | The path ends at 16. Similar games ship 50 to 100 (R6) | High |
| L5 | Endless does not grow. `e5` has 7 stones, `e3` has 11 | Medium |
| L6 | Most made boards with spires have idle ones | High |
| L7 | 89 of 103 made boards have one resting place, so the replay idea does not exist outside the path (F13) | High |

## D. Proposals

**Five shores of ten boards.** One idea each:

| Shore | Idea | First board shows | Last board asks |
|---|---|---|---|
| 1 | Height is distance | A pile of two already standing, one way to go | Choose which pile to grow |
| 2 | Moss: a pile that waits | Moss in the middle of a small board | Bring everything to it at the right heights |
| 3 | Spires: lines that are closed | A spire that blocks the obvious skip | Go round |
| 4 | Quartz: a pile you cannot land on | Quartz that must move first | Keep it free until the end |
| 5 | The ring: where, not only how | Two easy finishes, only one in the ring | Everything together, 12 stones |

Rules for choosing a board:

1. Every piece changes the possible moves in at least 10% of reachable positions; on its introduction, in at least 30%.
2. No board is another one turned or mirrored.
3. Difficulty is read from three numbers: how early a random player loses, how many first moves keep the board alive, and the narrowest point on the way. It rises within a shore and falls back at the start of the next.
4. At least a third of the boards begin with a taller pile standing.
5. On average half the moves of the stored answer go further than one place.
6. Each board gets one sentence saying what it is for. If nobody can write it, the board goes.

**Endless that grows:** boards 1 to 10 have 7 or 8 stones, then up to 9, 10 and 11 in steps, with an easier one every fifth. **Daily:** 8 to 10 stones, the same feel each day. Boards without moss or a ring are kept only if they have two resting places or more, when one is found within the tries allowed.

## E. Considerations

`tools/make_levels.js` becomes a workshop that prints a sheet of candidates with their numbers; a person or an agent picks. `make()` already supports starting piles through `start`.

## F. Risks

Numbers choose boards that are fair, not boards that are lovely. Someone must play each one. Fifty boards are perhaps three sessions of choosing.

## G. Depends on

`Outlook`, lasting keys, art for the shores.

## H. Questions

Q-02 (how many), Q-07 (test saves).

## I. Accepted when

The quality checks pass for every path board and all 103 stored boards. In the test, 3 of 5 people reach board 5 in five minutes.

## J. Priority and confidence

Fixing pieces and the first shore: highest, confident. Five shores: high, but only after the test.
