package com.prosperincode.tarn.sound

import kotlin.math.abs
import kotlin.math.ln

/** What a sound is made of. Each has its own files in `sounds/`. */
enum class Timbre { STONE, DROP, PURE, CLICK, REFUSE, DEEP, CHORD, DRONE, FULL_DRONE }

/** One file in `sounds/`. At [gain] it is as loud as the web game when it asks for [level]. */
class SoundFile(val name: String, val timbre: Timbre, val pitch: Double, val level: Float, val seconds: Float, val gain: Float)

/** Every sound file, in the order players are given them. */
val SOUND_FILES: List<SoundFile> = soundFiles()

/** One sound as the web game asks for it, and which file to play for it. When no file has the pitch, the nearest one is played faster or slower. */
class Note internal constructor(val timbre: Timbre, val pitch: Double, val level: Float, val seconds: Float) {
    /** The place of the file in [SOUND_FILES]. */
    val file: Int
    val gain: Float
    val rate: Float

    init {
        val best = SOUND_FILES.filter { it.timbre == timbre && it.seconds == seconds }.minBy { abs(ln(it.pitch / pitch)) }
        file = SOUND_FILES.indexOf(best)
        gain = best.gain * level / best.level
        rate = (pitch / best.pitch).toFloat()
    }
}

/**
 * The phone's speaker and motor. Every call comes in the middle of a frame or a touch, so it must return at once and never wait
 * for sound.
 */
interface Senses {
    /** Plays [note] after [wait] seconds. */
    fun play(note: Note, wait: Float = 0f)

    /** Keeps [note] going under everything, until another takes over or null fades it out. */
    fun drone(note: Note?)

    /** Vibrates for [ms] milliseconds. */
    fun buzz(ms: Int)

    /** Vibrates twice, with a pause between. */
    fun buzz(on: Int, off: Int, again: Int)

    /** The player's own choice. It does not change vibration. */
    fun sound(on: Boolean)
}

/** Nothing is heard or felt. An iPhone gets this until it has a player of its own. */
object Silence : Senses {
    override fun play(note: Note, wait: Float) = Unit
    override fun drone(note: Note?) = Unit
    override fun buzz(ms: Int) = Unit
    override fun buzz(on: Int, off: Int, again: Int) = Unit
    override fun sound(on: Boolean) = Unit
}
