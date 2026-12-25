# 013. An album that keeps everything, days, and the path as shores

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | L | NOT_STARTED | UI and UX | Engagement |

## 2. Objective

Every finished board can be found again, any past day can be played, and fifty boards do not become a wall. Fixes F10, U3 and U4.

## 3. Design to follow

Blueprint sections 5 and 7. `ui-ux.md`, proposals 2, 3 and 4. `player-engagement.md`, proposals 3 and 5.

## 4. Depends on

001, 003 and 008 COMPLETE. It works with one shore or with five.

## 5. Code (check before relying on it)

- Kotlin: `Session.album`, `Album` (`OLDER = 11`), `Sheet.kt` (`BoardsSheet`, `Prints`), `TarnApp.kt` (`Over`, `MakeAhead`).
- Web: `shell.js` `boards()`.
- Test: `PlayTest.theSheetShowsEveryKindOfBoard`.

## 6. Steps

1. **Path.** For each shore: its name, then its tiles in rows of five, small, with the picture when finished. The names are placeholders from the blueprint until the owner says otherwise. Since 010 the sheet shows them already (`get shores()` in `kit.js`, `Shore` in `Session.kt`). Open: every shore up to the one after the furthest finished board. Later ones show their name only and open with a tap. Nothing is locked. `p9…` boards, while they exist, stand under "More boards".
2. **Days.** Today's tile first, then the last days as now. "All days" opens a month: seven columns, finished days with a small picture, others a plain number, days to come not shown. Back a month at a time to 1 January 2026 or the first finished day, whichever is earlier. A day's board is made on another thread and then opened, as 003 built it. No count, no streak, no mark on missed days.
3. **Endless and bonus.** As now, with "All" when there are more than fit. It opens the full list, newest first.
4. Lists are lazy, so a thousand pictures cost nothing until seen. Small pictures are made in the background as now, and the memory for them has a limit: keep the last 60.
5. Back (gesture, key) goes from the month or list to the sheet, then to the game.
6. The web gets steps 1 to 3 in plain form.
7. Text at twice the size and 320 dp wide: five tiles in a row still have 48 dp touch areas.
8. For a screen reader each tile says shore, place and state: "Moss, 3, finished, 2 of 3 resting places found".

## 7. States

`Over` gains two: a month, and a list. Going back is one step, never out of the app from inside a sheet. The game stays paused under all of them, and the board made ahead stays valid.

## 8. Work with

Performance for step 4. 014 uses the found places.

## 9. Look up

`LazyVerticalGrid` and back handling in the Compose version used here.

## 10. Questions

None. The names of the shores are part of the theme, so they stay the owner's to change.

## 11. Accepted when

1. With 200 finished boards in a test store, every one can be reached, and scrolling has no late frames in the `speed` build beyond today's.
2. Any past day opens and plays. No day after today can be opened.
3. All fits at 320 dp with text at twice the size.
4. A new player sees one open shore and four names, not fifty tiles.
5. Nothing on the sheet counts what is missing.

## 12. Checks

Both test commands. Fill a test store by a debug-only way that does not ship. Stills in both lights, narrow, wide, large text. Listen with TalkBack, or read the accessibility dump and say that TalkBack was not used.

## 13. When done

Update `GAME_SPEC.md` (the sheet). Follow "Ending a session".
