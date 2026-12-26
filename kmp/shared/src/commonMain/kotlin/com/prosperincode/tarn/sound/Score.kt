package com.prosperincode.tarn.sound

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * What is heard and felt for each thing that happens. Pitches, levels and lengths come from view.js and kit.js, and
 * data/motion.json holds this class to them. The web game vibrates for so many milliseconds where this class asks for a [Touch],
 * and not at all for a skip. Every note is made here, before play starts.
 */
class Score(private val to: Senses) {
    private val press = List(13) { Note(Timbre.STONE, pitch(it, 147.0), 0.045f, 0.25f) }
    private val open = Note(Timbre.PURE, pitch(9, 220.0), 0.03f, 0.3f)
    private val ready = Note(Timbre.PURE, pitch(8, 220.0), 0.022f, 0.12f)
    private val refused = Note(Timbre.REFUSE, 104.0, 0.09f, 0.16f)
    private val back = List(8) { Note(Timbre.STONE, pitch(6, 220.0), 0.025f * max(0.5f, 0.9f.pow(it)), 0.3f) }
    private val offWater = List(TALLEST) { Note(Timbre.DROP, pitch(12 - it, 220.0), 0.1f, 0.55f) }
    private val offPile = List(TALLEST) { Note(Timbre.STONE, pitch(12 - it, 220.0), 0.1f, 0.55f) }
    private val landing = List(13) { Note(Timbre.STONE, pitch(it, 147.0), 0.26f, 1.25f) }
    private val low = List(13) { Note(Timbre.PURE, pitch(it, 73.5), 0.13f, 1.6f) }
    private val click = List(TALLEST) { Note(Timbre.CLICK, 1900.0 - it * 90, 0.12f, 0.05f) }
    private val under = Note(Timbre.DRONE, 73.42, 0.028f, 0f)

    private val deep = Note(Timbre.DEEP, 73.5, 0.26f, 4.5f)
    private val fuller = Note(Timbre.FULL_DRONE, 73.42, 0.03f, 0f)
    private val replay = List(13) { Note(Timbre.STONE, pitch(it, 294.0), 0.12f, 1.5f) }
    private val chord = listOf(0, 2, 4, 7).map { Note(Timbre.CHORD, pitch(it + 5, 147.0), 0.09f, 3.2f) }

    /** A board is open. */
    fun board() = to.drone(under)

    /** A pile of [stones] is under the thumb. */
    fun press(stones: Int) {
        to.play(press[tall(stones)])
        to.touch(Touch.PICK_UP)
    }

    /** Open water is touched. */
    fun water() = to.play(open)

    /** The thumb points somewhere the pile can land. */
    fun aim() {
        to.play(ready)
        to.touch(Touch.AIM)
    }

    /** A pile that goes [places] comes off the water, or off another pile, for the [nth] time. The pitch rises with every skip. */
    fun skip(places: Int, nth: Int, pile: Boolean) {
        to.play((if (pile) offPile else offWater)[min(places - nth - 1, TALLEST - 1)])
        to.touch(if (nth == 1) Touch.SKIP_1 else if (nth == 2) Touch.SKIP_2 else Touch.SKIP_3)
    }

    /** A landing made a pile of [stones]. The taller, the lower. */
    fun land(stones: Int) {
        val k = tall(stones)
        to.play(landing[k])
        to.play(click[min(stones, TALLEST - 1)])
        if (stones > 3) to.play(low[k])
        to.touch(if (stones < 4) Touch.LAND_SOFT else if (stones < 7) Touch.LAND else Touch.LAND_DEEP)
    }

    fun refuse() = to.play(refused)

    /** A move is taken back. A rewind gets softer with every one [before] it, down to half. */
    fun undo(before: Int = 0) {
        to.play(back[min(before, back.lastIndex)])
        to.touch(Touch.UNDO)
    }

    /** The finished cairn holds still. */
    fun hush() = to.drone(null)

    /**
     * The release: a deep note, the player's own [landings] again, then a chord. Each waits for its own
     * moment, so skipping the picture does not cut the music short.
     */
    fun release(landings: List<Int>) {
        to.play(deep)
        to.drone(fuller)
        landings.forEachIndexed { i, n -> to.play(replay[n], 0.25f + i * 0.17f) }
        chord.forEachIndexed { i, n -> to.play(n, 0.5f + landings.size * 0.17f + i * 0.09f) }
        to.touch(Touch.RELEASE)
    }

    companion object {
        /** One more than any board has stones. The most is 13 */
        private const val TALLEST = 16
        private val SCALE = intArrayOf(0, 2, 4, 7, 9)

        private fun tall(stones: Int) = 12 - min(12, stones)

        /** Steps of a five-note scale, so any run of notes sounds right together. */
        private fun pitch(step: Int, base: Double) = base * 2.0.pow(step.floorDiv(5) + SCALE[step.mod(5)] / 12.0)
    }
}
