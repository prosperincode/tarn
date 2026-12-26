package com.prosperincode.tarn.sound

import kotlin.concurrent.Volatile
import kotlin.math.exp
import kotlin.math.pow

/**
 * The trial sounds of task 016, each behind a switch that is off until somebody turns it on. Only in debug builds; the tests of
 * `shared` read this file too. The sounds are in `assets/trial`, made by `tools/make_trials.js`, in the order of [FILES].
 *
 * Whatever goes on under the board does what the game's drone does: it comes with a board, goes in the hush, comes back with the
 * release, and is not there while another app has music on.
 */
class Trial(sounds: List<Pcm>, private val rate: Int) : Layer {
    private val overPlay = Bed(sounds[0], OCTAVE_PLAY)
    private val overRelease = Bed(sounds[1], OCTAVE_RELEASE)
    private val water = Bed(sounds[3], WATER)

    /* the refused tone. A second refusal begins it anew, long after the first has faded away */
    private val refused = sounds[2]
    private val refusedStep = refused.rate.toDouble() / rate
    private var refusedAt = refused.size.toDouble()

    /* how much louder the water is after a big landing, 0 to 1, and for how many more samples */
    private var swell = 0f
    private var swelling = 0
    private val swellUp = 1 - exp(-1 / (0.1f * rate))
    private val swellDown = 1 - exp(-1 / (0.5f * rate))

    override fun begins(file: Int) {
        val f = SOUND_FILES[file]
        if (f.timbre == Timbre.REFUSE && Switches.refused) refusedAt = 0.0
        /* the game plays this low note only when a landing makes 4 stones or more */
        if (f.timbre == Timbre.PURE && f.seconds == 1.6f && Switches.water) swelling = (SWELL_LASTS * rate).toInt()
    }

    override fun mix(out: FloatArray, n: Int, drone: Int) {
        val now = if (drone == Mixer.NONE) null else SOUND_FILES[drone].timbre
        overPlay.mix(out, n, Switches.drone && now == Timbre.DRONE, false)
        overRelease.mix(out, n, Switches.drone && now == Timbre.FULL_DRONE, false)
        water.mix(out, n, Switches.water && now != null, true)
        var p = refusedAt
        var i = 0
        while (i < n && p < refused.size) {
            out[i++] += refused.at(p) * OCTAVE_REFUSED
            p += refusedStep
        }
        refusedAt = p
    }

    override fun clear() {
        for (b in listOf(overPlay, overRelease, water)) b.level = 0f
        refusedAt = refused.size.toDouble()
        swell = 0f
        swelling = 0
    }

    /** A loop that rises and falls as fast as the drone does in [Mixer]. It goes on from where it is, so the water is soon back after a short hush. */
    private inner class Bed(private val sound: Pcm, private val gain: Float) {
        private val rise = 10f.pow(4 / (4f * rate))
        private val fall = exp(-3 / (0.5f * rate))
        private val step = sound.rate.toDouble() / rate
        private var p = 0.0
        var level = 0f

        fun mix(out: FloatArray, n: Int, on: Boolean, swells: Boolean) {
            if (level == 0f) {
                if (!on) return
                p = 0.0
                level = QUIET
            }
            for (i in 0 until n) {
                level = if (on) (level * rise).coerceAtMost(1f) else level * fall
                var g = gain * level
                if (swells) {
                    swell += if (swelling > 0) (1 - swell) * swellUp else -swell * swellDown
                    if (swelling > 0) swelling--
                    g *= 1 + (SWELL - 1) * swell
                }
                out[i] += sound.at(p) * g
                p += step
                if (p >= sound.size) p -= sound.size
            }
            if (!on && level < QUIET) level = 0f
        }
    }

    /** What the owner has turned on. Any thread may change it; the next block does as it says. */
    object Switches {
        @Volatile
        var water = false

        @Volatile
        var drone = false

        @Volatile
        var refused = false
    }

    companion object {
        val FILES = listOf("octave_play.wav", "octave_release.wav", "octave_refuse.wav", "water.wav")

        /** All of them, in that order. All but the refused tone go round. */
        fun read(open: (String) -> ByteArray) = FILES.map { readWav(open(it), it != "octave_refuse.wav") }

        private const val FULL = 32768f

        /* the tool prints these: half as strong as what lies an octave below */
        private const val OCTAVE_PLAY = 0.01961f / FULL
        private const val OCTAVE_RELEASE = 0.02411f / FULL
        private const val OCTAVE_REFUSED = 0.02425f / FULL

        /** So quiet that the softest sounds of play, the tick of the aim and the last of a held undo, are 12 dB above it at their own pitch. */
        private const val WATER = 0.01f / FULL

        /** Nearly 4 dB louder for two seconds, and gone again about a second later. */
        private const val SWELL = 1.55f
        private const val SWELL_LASTS = 2f
        private const val QUIET = 1e-4f
    }
}
