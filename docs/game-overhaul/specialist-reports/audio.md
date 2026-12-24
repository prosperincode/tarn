# Audio

Role: audio and sound designer. Nobody, this report's writer included, has heard the game. Everything here is from the code and the older measurements.

## A. Assessment

A thoughtful design: a five-note scale so nothing clashes, taller is lower, rising skips, the player's own landings played back at the end. Untested by ear, which is the only test that counts.

## B. Today

54 WAV files on Android, one stream mixed in the app, polite with other apps' sound. The web makes the same sounds in code. A very quiet drone runs under play.

## C. Weaknesses

| # | Weakness | Severity |
|---|---|---|
| S1 | Never heard on a phone speaker or on headphones | High |
| S2 | The drone is the only bed. At 73 Hz most phone speakers will not play its lowest note | Medium |
| S3 | One drone for every board. Fifty boards on one chord is a lot | Low |
| S4 | A refused move has a tone at 104 Hz: the same speaker problem | Medium |

## D. Proposals

1. **A listening session first,** with a short list of questions for the owner: too loud, too bright, tiring, missing.
2. **Water:** a very quiet lapping bed, louder for a moment after a big landing. Made by code from filtered noise, as the other sounds were, so no licence is needed.
3. **Small speakers:** add the octave above to the drone and the refused tone, quieter than the root.
4. **Shores (S3):** the drone changes chord with the shore, inside the same five notes. Only if shores are approved.
5. **Held undo:** the undo stone, softer each time, never more than one every 0.22 s.
6. **A lost board has no sound.** A sad note would be a punishment.

## E. Considerations

`core.js`, `sounds/`, `tools/make_sounds.js`, `Score.kt`, `Mixer.kt`. `SoundFiles.kt` is generated. A new timbre needs a name in `Timbre` and in `make_motion.js`.

## F. Risks

Changing sounds before anyone has listened repeats the mistake.

## G. Depends on

Haptics at the same instants; shores.

## H. Questions

Q-04 (the owner's ears).

## I. Accepted when

The owner has listened for ten minutes on the phone's speaker and ten on headphones and has nothing left on the list marked "must change". `MixerTest` still shows no distortion.

## J. Priority and confidence

1: high. 2 and 3: medium, after 1. 4: low.
