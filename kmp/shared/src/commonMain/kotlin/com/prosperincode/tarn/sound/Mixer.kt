package com.prosperincode.tarn.sound

import kotlin.concurrent.Volatile
import kotlin.math.exp
import kotlin.math.pow

/**
 * A sound in memory. One sample is kept before it and two after, so [Mixer] can always look around the point it is at: silence,
 * or for a [loop] the other end of it.
 */
class Pcm(samples: ShortArray, val rate: Int, loop: Boolean) {
    val size = samples.size
    internal val padded = ShortArray(size + 3).also {
        samples.copyInto(it, 1)
        if (loop) {
            it[0] = samples[size - 1]
            it[size + 1] = samples[0]
            it[size + 2] = samples[1]
        }
    }

    /** The sound at [p], on a smooth curve through the four samples around it. */
    fun at(p: Double): Float {
        val a = padded
        val i = p.toInt()
        val t = (p - i).toFloat()
        val w = a[i].toFloat()
        val x = a[i + 1].toFloat()
        val y = a[i + 2].toFloat()
        val z = a[i + 3].toFloat()
        val c = (y - w) * 0.5f
        val v = x - y
        val q = c + v
        val r = q + v + (z - x) * 0.5f
        return ((r * t - q - r) * t + c) * t + x
    }
}

/** Reads a WAV file with one channel of 16-bit samples, which is what `sounds/` has. */
fun readWav(b: ByteArray, loop: Boolean): Pcm {
    fun int16(i: Int) = (b[i].toInt() and 255) or (b[i + 1].toInt() shl 8)
    fun int32(i: Int) = (int16(i) and 0xffff) or (int16(i + 2) shl 16)
    var at = 12
    var rate = 0
    while (at + 8 <= b.size) {
        val name = b.decodeToString(at, at + 4)
        val size = int32(at + 4)
        at += 8
        if (name == "fmt ") {
            require(int16(at) == 1 && int16(at + 2) == 1 && int16(at + 14) == 16) { "not 16-bit mono" }
            rate = int32(at + 4)
        }
        if (name == "data") return Pcm(ShortArray(size / 2) { int16(at + it * 2).toShort() }, rate, loop)
        at += size + size % 2
    }
    error("no sound in it")
}

/** More sound beside the game's own, for trying something out. Called on the player's thread, so it must not wait or create anything. The game has none. */
interface Layer {
    /** A sound of the game begins with the next block: its place in [SOUND_FILES]. */
    fun begins(file: Int)

    /** Adds to the first [n] of [out]. [drone]: what is to go on under everything now, or [Mixer.NONE]. */
    fun mix(out: FloatArray, n: Int, drone: Int)

    /** Forgets all that was playing. */
    fun clear()
}

/**
 * Adds together everything that sounds, a block at a time, for a player at [rate] samples a second.
 *
 * The game asks with [play] and [drone] from its own thread; the player's thread calls [mix]. Neither ever waits for the other,
 * and nothing is created on either side. [sounds] are in the order of [SOUND_FILES].
 */
class Mixer(private val sounds: List<Pcm>, private val rate: Int, private val layer: Layer? = null) {
    /* ---------- from the game to the player ---------- */

    private val askFile = IntArray(ASKS)
    private val askGain = FloatArray(ASKS)
    private val askRate = FloatArray(ASKS)
    private val askWait = FloatArray(ASKS)

    @Volatile
    private var asked = 0

    @Volatile
    private var taken = 0

    /** The file to keep going under everything, or -1. */
    @Volatile
    var drone = NONE

    /** False fades everything out. */
    @Volatile
    var open = false

    /** Only from the game's thread. */
    fun play(note: Note, wait: Float) {
        val i = asked
        /* the player has fallen far behind. A sound this late is better left out */
        if (i - taken >= ASKS) return
        val k = i and ASKS - 1
        askFile[k] = note.file
        askGain[k] = note.gain
        askRate[k] = note.rate
        askWait[k] = wait
        asked = i + 1
    }

    /* ---------- on the player's thread ---------- */

    private val file = IntArray(VOICES) { NONE }
    private val pos = DoubleArray(VOICES)
    private val step = DoubleArray(VOICES)
    private val gain = FloatArray(VOICES)
    private val wait = IntArray(VOICES)

    /* two drones, so a new one can rise while the old one is still fading */
    private val bed = IntArray(2) { NONE }
    private val bedPos = DoubleArray(2)
    private val bedLevel = FloatArray(2)
    private val bedUp = BooleanArray(2)
    private val rise = 10f.pow(4 / (DRONE_IN * rate))
    private val fall = exp(-3 / (DRONE_OUT * rate))
    private var master = 0f

    /** Everything has faded out after [open] was turned off. */
    val silent: Boolean get() = master == 0f && !open

    /** Forgets all that was playing or asked for. */
    fun clear() {
        taken = asked
        file.fill(NONE)
        bed.fill(NONE)
        layer?.clear()
        master = 0f
    }

    /** Fills the first [n] of [out]. 1 is as loud as the phone's own volume allows. */
    fun mix(out: FloatArray, n: Int) {
        while (taken != asked) begin(taken and ASKS - 1)
        out.fill(0f, 0, n)
        for (v in 0 until VOICES) if (file[v] != NONE) voice(v, out, n)
        beds()
        for (b in 0..1) if (bed[b] != NONE) bed(b, out, n)
        layer?.mix(out, n, drone)
        val to = if (open) 1f else 0f
        if (master == to && to == 1f) return
        val d = (if (open) 1f else -1f) / (MASTER * rate)
        for (i in 0 until n) {
            master = (master + d).coerceIn(0f, 1f)
            out[i] *= master
        }
    }

    private fun begin(k: Int) {
        /* with every voice busy, the one nearest its end has almost faded away */
        var v = 0
        var far = -1.0
        for (i in 0 until VOICES) {
            if (file[i] == NONE) {
                v = i
                break
            }
            val done = pos[i] / sounds[file[i]].size
            if (done > far) {
                far = done
                v = i
            }
        }
        val f = askFile[k]
        file[v] = f
        pos[v] = 0.0
        step[v] = askRate[k].toDouble() * sounds[f].rate / rate
        gain[v] = askGain[k] / FULL
        wait[v] = (askWait[k] * rate).toInt()
        layer?.begins(f)
        taken++
    }

    private fun voice(v: Int, out: FloatArray, n: Int) {
        val from = wait[v]
        if (from >= n) {
            wait[v] = from - n
            return
        }
        wait[v] = 0
        val s = sounds[file[v]]
        val size = s.size
        val g = gain[v]
        val d = step[v]
        var p = pos[v]
        var i = from
        while (i < n && p < size) {
            out[i++] += s.at(p) * g
            p += d
        }
        pos[v] = p
        if (p >= size) file[v] = NONE
    }

    private fun beds() {
        val want = drone
        var there = false
        for (b in 0..1) if (bed[b] != NONE && bedUp[b]) {
            if (bed[b] == want) there = true else bedUp[b] = false
        }
        if (want == NONE || there) return
        val b = if (bed[0] == NONE || bed[1] != NONE && bedLevel[0] < bedLevel[1]) 0 else 1
        bed[b] = want
        bedPos[b] = 0.0
        bedLevel[b] = QUIET
        bedUp[b] = true
    }

    private fun bed(b: Int, out: FloatArray, n: Int) {
        val s = sounds[bed[b]]
        val g = SOUND_FILES[bed[b]].gain / FULL
        val d = s.rate.toDouble() / rate
        val up = bedUp[b]
        var p = bedPos[b]
        var l = bedLevel[b]
        for (i in 0 until n) {
            l = if (up) (l * rise).coerceAtMost(1f) else l * fall
            out[i] += s.at(p) * g * l
            p += d
            if (p >= s.size) p -= s.size
        }
        bedPos[b] = p
        bedLevel[b] = l
        if (!up && l < QUIET) bed[b] = NONE
    }

    companion object {
        const val NONE = -1

        /** A sound lasts about two seconds, so this is sixteen new ones a second. */
        private const val VOICES = 32
        private const val ASKS = 64
        private const val FULL = 32768f

        /** Seconds for the drone to come up from [QUIET], and to go. Both as in the web game. */
        private const val DRONE_IN = 4f
        private const val DRONE_OUT = 0.5f
        private const val QUIET = 1e-4f

        /** Seconds for everything to fade when the sound is turned off or the app goes away. */
        private const val MASTER = 0.08f
    }
}
