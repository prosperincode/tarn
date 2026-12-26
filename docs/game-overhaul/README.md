# The overhaul of Tarn: how this folder works

The game is to be made better in many sessions, each beginning with no memory of the last. This folder is the memory. **A chat is not a record: if it is not written here or in git, it did not happen.**

## What is where

| File | What it is |
|---|---|
| `TRACKER.md` | Where the work stands. The truth |
| `handoffs/NEXT_PROMPT.md` | What to paste into the next session |
| `handoffs/session-log.md` | One entry for each session |
| `implementation/` | One file for each task |
| `MASTER_BLUEPRINT.md` | What the game is to become |
| `DECISIONS.md` | What was decided, why, and how to change it |
| `QUESTIONS.md` | What only the owner can answer |
| `LISTENING_LIST.md` | One page for the owner's ears and hands, for Q-04 and Q-10 |
| `DEPENDENCIES.md` | What waits for what |
| `PROJECT_BASELINE.md` | The game before the overhaul, with findings F1 to F14 |
| `RESEARCH_LOG.md` | What was looked up or measured, R1 to R26 |
| `specialist-reports/` | Thirteen points of view. Where they differ from the blueprint, the blueprint wins |
| `reviews/` | How work is reviewed, and what was found |

If two places disagree, in this order: the owner's words, git, `CLAUDE.md`, `TRACKER.md`, `DECISIONS.md`, `MASTER_BLUEPRINT.md`, the task file, the reports.

## Starting a session

1. Read this page, `TRACKER.md` and `handoffs/NEXT_PROMPT.md`. Read the project's `CLAUDE.md`.
2. Run `git status` and `git log --oneline -10`. Is there unfinished or unknown work? Look at it before touching anything. Never discard, stash or overwrite it. If it is not explained in the tracker, ask.
3. Check that the prompt and the tracker name the same task. If not, the tracker wins: say so.
4. If a task is IN_PROGRESS or CHANGES_REQUESTED, that one is next. Otherwise take the task the prompt names, if it is READY.
5. Check that everything it waits for is COMPLETE in the tracker **and** is really in the code. Check that `QUESTIONS.md` holds the answers it needs.
6. Read the task file, the blueprint sections and decisions it names, and the parts of the reports it names. Then the code it names. Names of functions may have changed since planning: trust the code.
7. Run both test commands **before** changing anything. If they fail, that comes first.
8. Set the task to IN_PROGRESS in the tracker.

## While working

- The owner is the only user and the only tester. Never plan or suggest a test with other people (Q-11).
- One task. What else you notice goes into the tracker's log or a new task, not into this change.
- Do the steps in order. If a step turns out wrong, use "Change control" in `DECISIONS.md`.
- A question only the owner can answer: write it in `QUESTIONS.md`, go on with what does not depend on it, or set the task to BLOCKED. Do not guess, and do not ask again what is answered there.
- Look things up when the task says so. Write the source, the version and the date in `RESEARCH_LOG.md`.
- The rules of `CLAUDE.md` hold throughout: calm, no network in the game itself, drag and tap, less motion, generated files made by their tools, both languages kept alike.
- Write down where you are after every finished step, so that a session cut short loses little.
- Test data that is made again by the code under test can hide a mistake. Say beforehand which numbers should change, then look at the difference.

## Git

- Work on the current branch. **Never make a branch or a worktree with one** unless the owner asks for it in that session (D-018).
- **At the end of each task, commit the work and push it** to `origin`, on the branch you are on. The owner asked for this on 25 December 2026, for every task until the overhaul is done. Only with all tests passing: if some fail, say so and ask. The repository is public, so look for private details first. Never force a push. If a task ends unfinished, commit it too if the tests pass, and say in the message what is missing.
- No force push, no rewriting of history, no reset or clean of work that you did not make in this session.

## The two test commands

```powershell
node tests/run.js
```

```powershell
cd kmp; ./gradlew :shared:jvmTest
```

On an emulator: `./gradlew :androidApp:assembleDebug`, or `assembleSpeed` when speed matters. Use an emulator you started yourself. The owner's phone only after asking.

## Ending a session

1. Run the checks in section 12 of the task, and both test commands. Paste real numbers, not "passes".
2. Review the change against sections 3, 11 and 7 of the task and the list in `reviews/phase-reviews.md`. If you can, let a fresh reader do it who has not seen your reasoning. Write what was found there.
3. Update the project's own documents that the task names, and `CLAUDE.md` if a rule or a tool changed.
4. Update the tracker: status, last finished step, checks, review, what stops it, next action, change log. Then look through the other rows: a task whose last wait is over goes from NOT_STARTED to READY (or BLOCKED, if it needs an answer to begin). Set "Next task".
5. Update `DECISIONS.md`, `QUESTIONS.md` and `RESEARCH_LOG.md` if anything there changed.
6. Add an entry to `handoffs/session-log.md`.
7. Write `handoffs/NEXT_PROMPT.md` anew, by the rules below.
8. Commit and push, records included.
9. Tell the owner: what was done, what was seen and how, what was not checked, and what they are asked. End with the next prompt itself, in a box to copy, not only a link to it. Do not offer to start sessions: the owner pastes the prompt into a new one.

**Do not call a task COMPLETE to be able to go on.** An honest IN_PROGRESS costs nothing.

## The next prompt

It is short, stands alone, and points here instead of repeating what is here. It names: the folder, the pages to read, the task and its file, the duty to check it against the tracker, the checks, the records to update, and the duty to write the next prompt.

| Situation | What the prompt does |
|---|---|
| Task COMPLETE | Names the next READY task, in the order suggested in the tracker |
| Task not finished | Names the same task. Adds: the exact step, changed files, state of the tests, what fails and how, what to do first |
| Task waits for the owner | Says what is asked. Names another READY task if there is one |
| Nothing is READY and all wait for the owner | Says so, lists the questions, names no task |
| All tasks COMPLETE | Starts the final review with `reviews/final-review.md`, best with a fresh reviewer |
| Final review: CHANGES REQUIRED | Names the first of its new tasks |
| Final review: APPROVED | No prompt. `NEXT_PROMPT.md` says "The overhaul is complete", and a last report goes to the owner |

## Planning again

If the owner changes the direction, overall status goes back to PLANNING. Change the blueprint through change control, write new tasks with the next free numbers, and never use a number twice.
