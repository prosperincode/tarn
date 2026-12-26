# What waits for what

**A task may start only when every task in its row is COMPLETE** (or closed as not wanted, see `README.md`) **and every answer it needs before starting is given.** One exception: 025 and 026 count as done for 026, 027, 028, 029 and 019 when they are IMPLEMENTED and nothing is missing but the Play Console or AdMob. The number of a task says nothing about when it may start.

| Task | Waits for tasks | Needs before starting | Needs in the middle or to complete |
|---|---|---|---|
| 001 Endings are never lost | none | | |
| 002 Outlook | none | | |
| 003 Boards worth playing | 002 | | |
| 004 Hold undo | 001 | | |
| 005 Honest light | 002, 004 | | |
| 006 Count ahead | none | | |
| 007 Board workshop | 002, 003 | | |
| 008 First shore | 001, 003, 007 | | |
| 009 (closed: not wanted, Q-11) | | | |
| 010 Shores two and three | 008 | Q-02 | |
| 011 Shores four and five | 010 | Q-02 | |
| 012 Each shore its own place | 011 | | Q-03 |
| 013 Album and path sheet | 001, 003, 008 | | |
| 014 Places found | 006, 008 | | |
| 015 Touch feedback | 004 | | Q-10 |
| 016 Sound by ear | 004 | | Q-04. Part one need not wait for Q-10 |
| 017 Play without seeing | 001, 005, 006 | | |
| 018 Wide screens | 001 | | |
| 019 Speed, heat, battery | 005, 011, 012, 015, 018, 028 | A real phone | Q-09, optional |
| 020 Free version, the design | 013 | Q-05 | Q-14 |
| 021 Release build | 001 to 020, 022 to 029. 025, 026 and 029 may lack what needs the Play Console or AdMob | Q-08, and the owner has tested the app | |
| 022 Shore chords | 012, 016 | | |
| 023 Offers and payment states | 020 | | |
| 024 One good move | 023 | | |
| 025 Payment | 023 | | Q-08, the product in the Play Console |
| 026 Ads asked for | 024, 025 | | Q-08, the AdMob account |
| 027 Ads between boards | 026 | | |
| 028 Banner | 027 | | |
| 029 Papers | 026 | | Q-08, website and ages |
| Final review | 021 | | |

## The shape

```mermaid
graph LR
  001 --> 004 --> 005
  002 --> 003 --> 007 --> 008
  002 --> 005
  001 --> 008
  008 --> 010 --> 011 --> 012 --> 019
  008 --> 013 --> 020
  008 --> 014
  006 --> 014
  004 --> 015 --> 019
  004 --> 016 --> 022
  012 --> 022
  005 --> 017
  006 --> 017
  001 --> 018 --> 019
  019 --> 021
  020 --> 023 --> 024 --> 026 --> 027 --> 028 --> 019
  023 --> 025 --> 026 --> 029 --> 021
  022 --> 021
  014 --> 021
  017 --> 021
  021 --> F[Final review]
```

Lines that follow from others are left out of the picture. The table is complete, and it counts.

**The longest way that is left:** 020, 023, 024 or 025, 026, 027, 028, 019, 021, final review. What it waits for besides code is the owner: their answers, and their own test of the app before 021.

## Tasks that touch the same files

One task at a time, always, because everything is done on one branch. If a task stops half way, do not start one from the same row.

| Files | Tasks |
|---|---|
| `view.js`, `Stage.kt` | 001, 004, 005, 006, 012, 014 |
| `kit.js`, `Session.kt` | 001, 003, 004, 005, 008, 013 |
| `levels.js`, `PathBoards.kt`, `data/` | 003, 008, 010, 011 |
| `LakePen.kt`, `LakePainter.kt` | 006, 012, 014, 018 |
| `TarnApp.kt` | 001, 004, 005, 013, 017, 018 |
| `Score.kt`, `Mixer.kt`, `Motor.kt` | 004, 015, 016, 022 |
| `Offers.kt`, `Sheet.kt`, `TarnApp.kt`, manifest | 023 to 028 |

## What can go on while the owner is away

001 to 008, 013, 014, 015 (as far as IMPLEMENTED), 016 part one, 017, 018. Not 010 and what follows it: that needs Q-02.
