# 022. Each shore its own chord

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P3 | S | NOT_STARTED | Audio | Art |

## 2. Objective

The quiet drone under the board changes a little from shore to shore, so fifty boards do not stand on one chord.

## 3. Design to follow

Blueprint sections 6 and 9. `audio.md`, proposal 4.

## 4. Depends on

012 and 016 COMPLETE. If either was closed as not wanted, or nobody has listened, close this one too.

## 5. Code (check before relying on it)

`core.js` `Sfx.drone`; `Score.kt` `under`, `fuller`; `Mixer.kt`; `make_motion.js` (records `drone`); `make_sounds.js`.

## 6. Steps

1. Five drones from the same five notes, so every landing still fits. Shore 1 is today's.
2. Change at the same moment as the hills, over 1.5 s, without a gap.
3. The release's fuller drone follows the shore.
4. All are made before play.
5. Let the owner hear shores 1, 3 and 5 one after the other.

## 7. States

The drone belongs to the board, as now. Sound off and focus lost behave as before.

## 8. Work with

Art, for the same moment of change.

## 9. Look up

Nothing outside the project.

## 10. Questions

None new. It uses the ears of Q-04.

## 11. Accepted when

1. The owner says they belong together and none is worse than the first.
2. `MixerTest` shows no click at the change and no distortion.

## 12. Checks

Both test commands.

## 13. When done

Update `LOOK_MOTION_SOUND.md`. Follow "Ending a session".
