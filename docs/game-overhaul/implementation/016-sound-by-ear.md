# 016. Sound, judged by ear

## 1. Identification

| Priority | Size | Status when planned | Lead | With |
|---|---|---|---|---|
| P2 | M, in two parts with the owner between | NOT_STARTED. The owner listens (Q-04) | Audio | Owner |

## 2. Objective

Somebody listens to the game for the first time, and what is found is put right.

## 3. Design to follow

Blueprint section 9. `audio.md`, proposals 1, 2, 3, 5 and 6.

## 4. Depends on

004 COMPLETE (the rewind's sound). Q-04 between the parts.

## 5. Code (check before relying on it)

`core.js` `Sfx`; `sounds/`; `tools/make_sounds.js`, which writes `SoundFiles.kt`; `Score.kt`, `Mixer.kt`, `Senses.kt` `Timbre`; `TIMBRE` in `make_motion.js`; `MixerTest.kt`.

## 6. Steps

**Part one, an agent:**

1. Write a listening list of one page: ten things to do in the game, and for each: too loud, too quiet, too bright, tiring, missing, fine. Ten minutes on the phone's speaker, ten on headphones.
2. Make trial sounds, off by default, on a debug page with switches: a quiet water bed made from filtered noise, a little louder for two seconds after a big landing; the octave above the drone and above the refused tone, at half their level.
3. Measure the parts that ears need not judge: peak level, loudness of the bed against the notes, what is left below 200 Hz.
4. Set the task to BLOCKED: waits for Q-04.

**Part two, after the owner has listened:**

5. Change what is marked "must change". Leave what is marked "fine". Keep only the trial sounds the owner chose.
6. Follow the rules of `CLAUDE.md`: web first, `make_sounds.js` for files, `make_motion.js` for notes, `Score.kt` by hand.
7. If the owner will not or cannot listen, take the trials out and close the task with "sound was never heard by a person" in the tracker and in `EVIDENCE.md`.

## 7. States

The bed follows the drone: on with a board, quiet in the hush, back with the release. It stops when the app is hidden and when another app takes the sound (`Speaker.Focus`).

## 8. Work with

Touch (same instants). 005: a lost board makes no sound.

## 9. Look up

Nothing, unless sounds are to be recorded instead of made. Then licences are a question for the owner.

## 10. Questions

Q-04.

## 11. Accepted when

1. The owner listened as in step 1, and nothing is left that must change.
2. `MixerTest` shows no distortion with the bed, the drone and twelve quick notes together.
3. The bed repeats without a click or a pattern one can hear within a minute (measure the seam).
4. Nothing loads or is made during play.

## 12. Checks

Both test commands. Sound off, calls, headphones out, app hidden: silence at once, as before.

## 13. When done

Update `LOOK_MOTION_SOUND.md` (sound) and `EVIDENCE.md`. Follow "Ending a session".
