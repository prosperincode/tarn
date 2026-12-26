# 014. Marks where the cairn has rested

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P3 | S | NOT_STARTED | Gameplay | Art, animation |

## 2. Objective

When a finished board is played again, the places where its cairn has rested are marked, so finding another one is a clear aim.

## 3. Design to follow

Blueprint section 3. D-011. `gameplay.md` proposal 5, `animation-vfx.md` proposal 5.

## 4. Depends on

006 and 008 COMPLETE.

## 5. Code (check before relying on it)

- Kotlin: `Session.ways(key)` (private), `LakePen.kt`, `BoardPicture.kt`. Web: `this.done[key].ways` (text numbers), `view.js` paint, `art.js`.
- How the ring piece (finish here) is drawn: the mark must not look like it.

## 6. Steps

1. When a board opens, take the found places once. Do not change them during the board, so a mark never appears under the cairn that has just made it.
2. Draw a small flat stone just under the surface: a disc of 0.2 of a place, the shade of wet stone, no ring, no glow, moved by ripples like the other marks. It must read as "something lies here", weaker than any pile, ring or number.
3. Show them only if the board has more than one resting place or an unknown number. With a moss or ring board there is only one, so a mark says nothing.
4. The daily, endless and bonus boards have them as well.
5. Screen reader: the empty place, or the pile standing there, adds "rested here before".
6. The finished picture never shows the marks.

## 7. States

None new. Restarting keeps them. A board opened from the start and one resumed show the same.

## 8. Work with

Art looks at the stills next to the ring piece and a spire's foot.

## 9. Look up

Nothing outside the project.

## 10. Questions

None.

## 11. Accepted when

1. Finish a board with several places, press "Again": one mark at the right place. Finish it elsewhere: two.
2. In grey and at 320 wide, a fresh reader does not take a mark for a pile, a ring or a landing.
3. A board never finished looks the same as before, value for value in `picture.json`.

## 12. Checks

Both test commands. New run or picture in `make_motion.js` with two marks. Stills in both lights.

## 13. When done

Update `GAME_SPEC.md` and `LOOK_MOTION_SOUND.md`. Follow "Ending a session".

## 14. How it was built

- **Step 2 differs.** The mark lies at the front left foot of the pile, 0.3 of a place to the left and 0.28 down, and is two discs. A cairn can only rest where a pile stood at the start, so in the middle of the place it would have been hidden. See "Change control" in `DECISIONS.md`.
- **Step 5 moved to 017.** No pile is an item for a screen reader yet.
- **Accepted when 1:** seen on the emulator and in the browser, and held by `tests/rested.js` and `RestedTest`. **2:** an AI reader who was told nothing, with stills 320 wide, in colour and grey. **3:** no picture of a board without marks changed in `picture.json`.
