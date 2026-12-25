# 018. Wide screens

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | M | NOT_STARTED | UI and UX | Art, performance |

## 2. Objective

On tablets, open folding phones and in a window, the lake fills the screen and the board stands in the middle. The app is marked as a game. The end line can always be read. Fixes F9 and U5.

## 3. Design to follow

Blueprint sections 6, 7 and 12. D-013. `art-direction.md` proposal 4, `ui-ux.md` proposal 5. Research R1.

## 4. Depends on

001 COMPLETE, because turning and resizing recreate the screen more often.

## 5. Code (check before relying on it)

`TarnApp.kt` (`widthIn(max = 520.dp)`, `plain(light)`), `Layout.kt`, `LakePainter.kt`, `LakePen.kt`, `Water.kt` (its grid spans the board's width), `LakeSurface.android.kt`, the lake shader (made from `lake.js`), manifest. Web: the page's own width limit in `index.html` and `shell.js` `size()`.

## 6. Steps

1. Manifest: `android:appCategory="game"` on `<application>`. Keep the portrait lock.
2. Split two sizes that are one today: the picture's size (the whole window) and the board's box (at most 520 dp wide, centred). `Layout` keeps working in the board's box. The painter gets the box's offset. Hills, sky and water cover the whole width.
3. The sun's place, the horizon and the finished cairn follow the middle of the window.
4. Ripples: the grid stays the size it is and covers the board's box, fading out over its last two cells. Do not make the grid larger.
5. Touch: the board's box takes touches as now. Outside it nothing happens.
6. Low windows (sideways, under 480 dp high): the board is limited by height already. Check that undo and the end buttons do not cover it. If they do, put them at the right side when the window is wider than high.
7. Sheets keep their width of 520 dp, centred, with the lake to be seen beside them.
8. **End line:** measure its contrast over the finished pictures of all path boards in both lights. If the lowest is under 4.5, put a soft dark shade behind the words, in the picture's own dark tone, no box and no edge. If it is 4.5 or more, change nothing and write the numbers down. (From 012: an average over the water hides the glints of the sun behind the words. See R19 for how to measure and for the first numbers.)
9. On phones nothing may change: `picture.json` stays the same.

## 7. States

Changing size in any phase keeps the phase. `Stage.resize` clears the thumb and flights: moves are already counted, so this is safe. In keep the picture is laid out again at once.

## 8. Work with

Performance: a large tablet has up to four times the pixels. `Pacing` starts lower there: 1.3 dots for windows above 900 dp.

## 9. Look up

The current page on orientation and resizing for API 37, and the values of `android:appCategory`. Test on a tablet emulator with API 37 if there is an image. (Planning used API 36.)

## 10. Questions

None.

## 11. Accepted when

1. On a tablet emulator, upright and sideways, no band and no broken horizon. A fresh reader calls it one picture.
2. On a phone all recorded pictures are the same.
3. With the game marking, what happens to the portrait lock on a tablet is written down as seen, not as read.
4. Folding, unfolding and dragging a window's edge ten times loses nothing.
5. The end line's contrast is 4.5 or more everywhere.

## 12. Checks

Both test commands. Stills: 360 x 640, 412 x 915, 673 x 841, 1280 x 800, 800 x 1280, in both lights, in play and in keep.

## 13. When done

Update `LOOK_MOTION_SOUND.md`, `PORTING.md`, `EVIDENCE.md`. Follow "Ending a session".
