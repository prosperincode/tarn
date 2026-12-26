# 019. Speed, heat and battery

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | M | NOT_STARTED. Needs a real phone, free for an hour | Performance | QA |

## 2. Objective

Measure the game as it will ship, and change only what the numbers ask for.

## 3. Design to follow

Blueprint section 11. `mobile-performance.md`, proposals 1 to 4.

## 4. Depends on

005, 011, 012, 015, 018 and 028 COMPLETE (012 and 028 may be closed as not wanted). The banner is drawn beside the lake during play, so measure with and without it. A phone from the owner. Q-09 is optional.

## 5. Code (check before relying on it)

`Pacing.kt` (limit 0.0195 s), `LakeSurface.android.kt`, `Clock.run` in `TarnApp.kt`, `Outlook.kt`. `EVIDENCE.md` tells how the earlier numbers were taken.

## 6. Steps

1. Before using the owner's phone: ask, and check that nothing else is running on it. Install the `speed` build only.
2. Take, with the same method as before: 5,000 frames or more over the two fullest boards, with drags, a rewind, changes of shore (012 could not show on an emulator that they cost no late frame) and `Outlook` at work; the time to open, cold, ten times, on a path board and on a saved daily.
3. Ten minutes of play and ten of stillness: battery (`dumpsys batterystats` after a reset agreed with the owner), thermal state (`dumpsys thermalservice`), late frames in the last minute against the first.
4. `Pacing`: the limit follows the display, 1.17 times its frame length (19.5 ms at 60 Hz, 9.8 ms at 120 Hz). A test for 60, 90 and 120 Hz. If the display itself slows down, do not count that as slowness of the picture.
5. **Only if** ten still minutes cost more than 2.5% of the battery on the Note 10 Lite (a limit chosen for this plan, not taken from a rule) or raise a thermal warning: after 20 s without a touch, and with no flight, spring or ripple alive, ask for 30 frames a second. Full rate from the first touch on. If the change of rate can be seen, take it out again.
6. `Outlook`: how long answers take on the phone. If 95 in 100 take more than 0.5 s, lower its limit.
7. Other phones, if Q-09 brings any: the same table.

## 7. States

If step 5 is built: active and resting, changed only between frames.

## 8. Work with

Art looks at a resting lake at 30 frames a second beside one at 60.

## 9. Look up

`Surface.setFrameRate` and frame rate voting in the current Android documents, only if step 5 is needed.

## 10. Questions

Q-09, optional.

## 11. Accepted when

1. On the Note 10 Lite: at most one late frame in 700, never two together; open in 0.3 s or less; no thermal warning in ten minutes.
2. Every number has its phone, build and method beside it.
3. What was not measured is listed as not measured.

## 12. Checks

Both test commands, with the new `Pacing` tests.

## 13. When done

Update `EVIDENCE.md`. Follow "Ending a session".
