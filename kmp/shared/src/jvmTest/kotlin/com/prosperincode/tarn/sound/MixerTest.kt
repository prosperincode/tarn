package com.prosperincode.tarn.sound

import java.io.File
import java.lang.management.ManagementFactory
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Listens to the mixer by measuring what comes out of it. */
class MixerTest {
    private val folder = File(System.getProperty("tarn.sounds"))
    private val pcm = SOUND_FILES.map { readWav(File(folder, it.name).readBytes(), it.timbre == Timbre.DRONE || it.timbre == Timbre.FULL_DRONE) }
    private val drone = SOUND_FILES.indexOfFirst { it.timbre == Timbre.DRONE }
    private val full = SOUND_FILES.indexOfFirst { it.timbre == Timbre.FULL_DRONE }

    private fun mixer(rate: Int = RATE) = Mixer(pcm, rate).apply {
        clear()
        open = true
        /* past the moment it takes to open */
        mix(FloatArray(rate / 5), rate / 5)
    }

    private fun Mixer.run(seconds: Double, block: Int = 192, rate: Int = RATE): FloatArray {
        val out = FloatArray((seconds * rate).toInt())
        val part = FloatArray(block)
        for (i in out.indices step block) {
            mix(part, block)
            part.copyInto(out, i, 0, minOf(block, out.size - i))
        }
        return out
    }

    private fun peak(a: FloatArray) = a.maxOf { abs(it) }
    private fun step(a: FloatArray) = (1 until a.size).maxOf { abs(a[it] - a[it - 1]) }
    private fun db(ratio: Float) = 20 * ln(ratio.toDouble()) / ln(10.0)

    /** How much of [hz] there is in [a]. */
    private fun tone(a: FloatArray, hz: Double, rate: Int = RATE): Double {
        var s = 0.0
        var c = 0.0
        for (i in a.indices) {
            s += a[i] * sin(2 * PI * hz * i / rate)
            c += a[i] * cos(2 * PI * hz * i / rate)
        }
        return hypot(s, c) * 2 / a.size
    }

    /** Collects every note the game can ask for. */
    private class All : Senses {
        val notes = LinkedHashSet<Note>()
        override fun play(note: Note, wait: Float) = notes.add(note).let { }
        override fun drone(note: Note?) = note?.let { notes.add(it) }.let { }
        override fun buzz(ms: Int) = Unit
        override fun buzz(on: Int, off: Int, again: Int) = Unit
        override fun sound(on: Boolean) = Unit
    }

    private val all = All().also { all ->
        with(Score(all)) {
            board(); water(); aim(); refuse(); undo()
            /* no board has more than 13 stones or is more than 6 cells wide */
            for (n in 1..13) press(n)
            for (n in 2..13) land(n)
            for (n in 2..5) for (k in 1 until n) for (hit in listOf(true, false)) skip(n, k, hit)
            release((0..10).toList())
        }
    }.notes

    @Test
    fun everyNoteHasAFileNearItsPitch() {
        val bent = all.filter { abs(it.rate - 1) > 1e-4 }
        println("${all.size} notes from ${all.map { it.file }.toSet().size} of ${SOUND_FILES.size} files. Played faster or slower:")
        bent.forEach { println("  ${it.timbre} ${"%.0f".format(it.pitch)} Hz from ${SOUND_FILES[it.file].name}, rate ${"%.3f".format(it.rate)}") }
        /* no file is low enough for pressing a pile of 7 or more. Such a pile can only be touched, because no board is wide enough for it to move */
        for (n in bent) assertTrue(n.rate in (if (n.timbre == Timbre.STONE && n.seconds == 0.25f) 0.39f else 0.74f)..1.2f, "${n.timbre} ${n.pitch} is too far from ${SOUND_FILES[n.file].name}")
    }

    @Test
    fun everyNoteIsAsLoudAndAsHighAsItShouldBe() {
        for (rate in listOf(44100, 48000)) for (n in all) if (n.timbre != Timbre.DRONE && n.timbre != Timbre.FULL_DRONE) {
            val m = mixer(rate)
            m.play(n, 0f)
            val out = m.run(2.4, rate = rate)
            /* the files peak at -1 dB, and a note at another level is quieter in proportion */
            val file = SOUND_FILES[n.file]
            val want = file.gain * n.level / file.level * pcm[n.file].padded.maxOf { abs(it.toInt()) } / 32768f
            if (n.timbre != Timbre.CLICK) assertEquals(0.0, db(peak(out) / want), 0.15, "${n.timbre} ${n.pitch} at $rate")
            if (n.timbre != Timbre.CLICK && n.timbre != Timbre.REFUSE) {
                val body = out.copyOf(rate / 5)
                val here = tone(body, n.pitch, rate)
                assertTrue(here > 2 * max(tone(body, n.pitch * 1.08, rate), tone(body, n.pitch / 1.08, rate)), "${n.timbre} ${n.pitch} at $rate has its pitch")
            }
        }
    }

    @Test
    fun aNoteWaitsItsTurn() {
        val m = mixer()
        m.play(all.first { it.timbre == Timbre.CLICK }, 0.25f)
        val out = m.run(0.5)
        assertEquals(12000, out.indexOfFirst { it != 0f })
    }

    @Test
    fun theDroneNeverClicks() {
        for (which in listOf(drone, full)) {
            val gain = SOUND_FILES[which].gain
            val m = mixer()
            m.drone = which
            /* it comes up in 4 seconds, and goes round its 30 second loop twice */
            val out = m.run(70.0)
            /* the steepest a sample can go from one to the next, for these pitches at this level */
            val steepest = gain * 2 * PI * 220 / RATE
            assertTrue(step(out) < steepest, "a jump of ${step(out)}")
            /* a click bends the line sharply where it would be smooth */
            fun bend(a: Int, b: Int) = (a until b).maxOf { abs(out[it + 1] - 2 * out[it] + out[it - 1]) }
            val seam = 30 * RATE
            val usual = bend(10 * RATE, 29 * RATE)
            println("drone: bend at the seam ${bend(seam - 200, seam + 200)}, elsewhere up to $usual, peak ${db(peak(out))} dB")
            assertTrue(bend(seam - 200, seam + 200) <= usual * 1.1f)
            assertTrue(peak(out.copyOf(RATE)) < gain * 0.0011f * 10, "it starts from nothing")
            assertEquals(gain, peak(out), gain * 0.15f)

            m.drone = Mixer.NONE
            val end = m.run(2.0)
            assertTrue(step(end) < steepest, "a jump of ${step(end)} while it goes")
            assertTrue(peak(end.copyOfRange(RATE / 2, RATE)) < gain * 0.06f, "it has nearly gone in half a second")
            assertEquals(0f, peak(end.copyOfRange(RATE * 7 / 4, RATE * 2)))
        }
    }

    @Test
    fun oneDroneTakesOverFromAnother() {
        val m = mixer()
        m.drone = drone
        val steepest = (SOUND_FILES[drone].gain + SOUND_FILES[full].gain) * 2 * PI * 220 / RATE
        val parts = ArrayList<FloatArray>()
        parts += m.run(5.0)
        for (k in 0..6) {
            m.drone = if (k % 2 == 0) full else drone
            parts += m.run(0.9)
        }
        val out = FloatArray(parts.sumOf { it.size })
        var at = 0
        for (p in parts) at += p.copyInto(out, at).let { p.size }
        assertTrue(step(out) < steepest, "a jump of ${step(out)}")
    }

    @Test
    fun closingFadesAndThenIsSilent() {
        val m = mixer()
        m.drone = drone
        m.run(6.0)
        m.play(all.first { it.timbre == Timbre.STONE && it.level == 0.26f }, 0f)
        val ringing = step(m.run(0.3))
        m.open = false
        val out = m.run(0.2)
        assertTrue(step(out) <= ringing * 1.05f)
        assertEquals(0f, peak(out.copyOfRange(RATE / 10, out.size)))
        assertTrue(m.silent)
    }

    /** The busiest play a thumb can manage: a new skip, press and landing every tenth of a second, over the drone. */
    @Test
    fun aBusyBoardNeverDistortsAndCreatesNothing() {
        val m = mixer()
        val score = Score(object : Senses {
            override fun play(note: Note, wait: Float) = m.play(note, wait)
            override fun drone(note: Note?) { m.drone = note?.file ?: Mixer.NONE }
            override fun buzz(ms: Int) = Unit
            override fun buzz(on: Int, off: Int, again: Int) = Unit
            override fun sound(on: Boolean) = Unit
        })
        score.board()
        val part = FloatArray(192)
        val threads = ManagementFactory.getThreadMXBean() as com.sun.management.ThreadMXBean
        @Suppress("DEPRECATION") val me = Thread.currentThread().id
        var loudest = 0f
        var square = 0.0
        var created = 0L
        val spent = System.nanoTime()
        for (round in 0 until 3) {
            val before = threads.getThreadAllocatedBytes(me)
            for (i in 0 until 5000) {
                if (i % 25 == 0) {
                    val n = 2 + i / 25 % 12
                    score.press(n)
                    score.aim()
                    score.skip(2 + n % 4, 1, i % 2 == 0)
                    score.land(n)
                }
                m.mix(part, 192)
                for (v in part) {
                    loudest = max(loudest, abs(v))
                    square += v * v
                }
            }
            created = threads.getThreadAllocatedBytes(me) - before
        }
        val share = (System.nanoTime() - spent) / 1e9 / (15000 * 192.0 / RATE)
        println("busy board: peak ${"%.1f".format(db(loudest))} dB, average ${"%.1f".format(db(sqrt(square / 15000 / 192).toFloat()))} dB, ${"%.2f".format(share * 100)}% of one core, $created bytes created in 20 s")
        assertTrue(loudest < 1f, "peak $loudest")
        assertTrue(created < 1000, "$created bytes")
    }

    private companion object {
        const val RATE = 48000
    }
}
