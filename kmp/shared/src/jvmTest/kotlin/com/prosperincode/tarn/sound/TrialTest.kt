package com.prosperincode.tarn.sound

import java.io.File
import java.lang.management.ManagementFactory
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The trial sounds of task 016, measured, and the game's own sounds beside them. Nothing here says how anything sounds. */
class TrialTest {
    private val pcm = File(System.getProperty("tarn.sounds")).let { f -> SOUND_FILES.map { readWav(File(f, it.name).readBytes(), it.timbre == Timbre.DRONE || it.timbre == Timbre.FULL_DRONE) } }
    private val trials = File(System.getProperty("tarn.trials")).let { f -> Trial.read { File(f, it).readBytes() } }

    private fun switch(water: Boolean = false, drone: Boolean = false, refused: Boolean = false) {
        Trial.Switches.water = water
        Trial.Switches.drone = drone
        Trial.Switches.refused = refused
    }

    @AfterTest
    fun off() = switch()

    /** A mixer that is open, and the score that plays on it. */
    private inner class Desk(layer: Boolean = true, val rate: Int = RATE) : Senses {
        val mixer = Mixer(pcm, rate, if (layer) Trial(trials, rate) else null).apply {
            clear()
            open = true
            mix(FloatArray(rate / 5), rate / 5)
        }
        val score = Score(this)
        override fun play(note: Note, wait: Float) = mixer.play(note, wait)
        override fun drone(note: Note?) { mixer.drone = note?.file ?: Mixer.NONE }
        override fun touch(touch: Touch) = Unit
        override fun sound(on: Boolean) = Unit

        fun run(seconds: Double, block: Int = 192): FloatArray {
            val out = FloatArray((seconds * rate).toInt())
            val part = FloatArray(block)
            for (i in out.indices step block) {
                val n = minOf(block, out.size - i)
                mixer.mix(part, n)
                part.copyInto(out, i, 0, n)
            }
            return out
        }

        /** A board from its first touch to the end of the release. */
        fun game() = listOf<Pair<Double, Score.() -> Unit>>(
            5.0 to { board() }, 0.4 to { press(1) }, 0.4 to { aim() }, 0.2 to { skip(3, 1, false) }, 0.2 to { skip(3, 2, true) }, 1.0 to { land(3) },
            0.5 to { refuse() }, 0.5 to { water() }, 0.3 to { undo() }, 0.3 to { undo(1) }, 3.0 to { land(5) }, 0.6 to { land(9) }, 0.45 to { hush() },
            7.0 to { release(listOf(8, 6, 4, 2)) }, 2.0 to { board() },
        ).map { (seconds, what) -> score.what().let { run(seconds) } }.reduce { a, b -> a + b }
    }

    private fun peak(a: FloatArray) = a.maxOf { abs(it) }
    private fun mean(a: FloatArray) = sqrt(a.sumOf { it.toDouble() * it } / a.size)
    private fun db(v: Double) = 20 * log10(v)
    private operator fun FloatArray.minus(b: FloatArray) = FloatArray(size) { this[it] - b[it] }

    /** The same moments with some switches on, less the same moments with none: only what the trial added. */
    private fun added(water: Boolean = false, drone: Boolean = false, refused: Boolean = false, what: Desk.() -> FloatArray): FloatArray {
        switch()
        val plain = Desk().what()
        switch(water, drone, refused)
        return Desk().what() - plain
    }

    /* ---------- the promises ---------- */

    @Test
    fun withoutTheSwitchesTheGameSoundsAsItDoes() {
        for (rate in listOf(44100, 48000)) {
            val game = Desk(false, rate).game()
            assertContentEquals(game, Desk(true, rate).game(), "at $rate")
            switch(true, true, true)
            assertTrue(!game.contentEquals(Desk(true, rate).game()), "with the switches it does not")
            /* turned off again, nothing of it is left but what fades */
            val d = Desk(true, rate).apply { score.board(); run(5.0) }
            switch()
            d.run(3.0)
            assertContentEquals(Desk(false, rate).run { score.board(); run(8.0); run(1.0) }, d.run(1.0), "after they are turned off")
        }
    }

    /** The bed, the drone and twelve quick notes together, and the busiest play a thumb can manage, all switches on. */
    @Test
    fun allOfItTogetherNeverDistortsAndCreatesNothing() {
        switch(true, true, true)
        for (rate in listOf(44100, 48000)) {
            val d = Desk(true, rate).apply { score.board(); run(5.0) }
            /* one skip a frame of 1/60 s, so all twelve ring together, and the tallest landing among them */
            for (i in 0 until 11) d.score.skip(6, 1 + i % 5, i % 2 == 0).also { d.run(1 / 60.0) }
            d.score.land(12)
            val twelve = peak(d.run(3.0))
            println("twelve quick notes with everything on, $rate: peak ${"%.1f".format(db(twelve.toDouble()))} dB")
            assertTrue(twelve < 1f)
        }
        val d = Desk()
        d.score.board()
        val part = FloatArray(192)
        val threads = ManagementFactory.getThreadMXBean() as com.sun.management.ThreadMXBean
        @Suppress("DEPRECATION") val me = Thread.currentThread().id
        var loudest = 0f
        var created = 0L
        val spent = System.nanoTime()
        for (round in 0 until 3) {
            val before = threads.getThreadAllocatedBytes(me)
            for (i in 0 until 5000) {
                if (i % 25 == 0) with(d.score) {
                    val n = 2 + i / 25 % 12
                    press(n); aim(); skip(2 + n % 4, 1, i % 2 == 0); land(n); refuse()
                }
                d.mixer.mix(part, 192)
                for (v in part) loudest = max(loudest, abs(v))
            }
            created = threads.getThreadAllocatedBytes(me) - before
        }
        println("busy board with everything on: peak ${"%.1f".format(db(loudest.toDouble()))} dB, ${"%.2f".format((System.nanoTime() - spent) / 1e7 / (15000 * 192.0 / RATE))}% of one core, $created bytes created in 20 s")
        assertTrue(loudest < 1f, "peak $loudest")
        assertTrue(created < 1000, "$created bytes")
    }

    @Test
    fun theLoopsHaveNoSeam() {
        /* octave_play, octave_release, water: how sharply the line bends where the end meets the beginning, and elsewhere */
        for (k in listOf(0, 1, 3)) {
            val a = trials[k]
            fun bend(at: Int) = abs(a.at((at + 1.0) % a.size) - 2 * a.at(at.toDouble() % a.size) + a.at((at - 1.0 + a.size) % a.size))
            val seam = (a.size - 3..a.size + 3).maxOf { bend(it) }
            /* sharper than all but one in a thousand would be a click. For the water, which is noise, make_trials.js has the stricter test */
            val usual = FloatArray(a.size - 20) { bend(it + 10) }.apply { sort() }.let { it[it.size - it.size / 1000] }
            println("${Trial.FILES[k]}: ${a.size / a.rate} s, bend at the seam ${"%.0f".format(seam)}, elsewhere hardly over ${"%.0f".format(usual)}")
            assertTrue(seam <= usual)
        }
        /* the water as the player gets it, past its seam at 64 s: no tenth of a second there is louder than the water's own waves */
        val out = added(water = true) { score.board(); run(70.0, 480) }
        fun tenths(from: Double, to: Double) = generateSequence(from) { it + 0.1 }.takeWhile { it < to - 0.05 }.map { db(mean(out.copyOfRange((it * RATE).toInt(), ((it + 0.1) * RATE).toInt()))) }.toList()
        val usual = tenths(5.0, 63.0)
        val seam = tenths(63.5, 64.6)
        println("water, tenths of a second: ${"%.1f".format(usual.min())} to ${"%.1f".format(usual.max())} dB, at the seam ${"%.1f".format(seam.min())} to ${"%.1f".format(seam.max())}")
        assertTrue(seam.max() <= usual.max() && seam.min() >= usual.min())
        /* does its coming and going come round again within a minute? 1 would be the same again */
        val e = tenths(5.0, 69.0).let { l -> l.average().let { m -> l.map { it - m } } }
        val again = (15 until 600).maxOf { k -> e.indices.sumOf { e[it] * e[(it + k) % e.size] } / e.sumOf { it * it } }
        println("water: likeness to itself at any other moment within a minute at most ${"%.2f".format(again)}")
        assertTrue(again < 0.35)
    }

    @Test
    fun theWaterFollowsTheDrone() {
        var parts = emptyList<FloatArray>()
        added(water = true) {
            fun then(seconds: Double, what: Score.() -> Unit) = score.what().let { run(seconds) }
            val all = listOf(run(1.0), then(6.0) { board() }, then(0.45) { hush() }, then(1.0) { hush() }, then(6.0) { release(listOf(3)) })
            mixer.open = false
            (all + run(1.0)).also { parts += it }.reduce { a, b -> a + b }
        }
        /* added() played it twice, first without the switch */
        val (before, play, going, hush, release, shut) = parts.take(6).zip(parts.drop(6)) { a, b -> b - a }
        val on = mean(play.copyOfRange(5 * RATE, 6 * RATE))
        assertEquals(0f, peak(before), "nothing before there is a board")
        assertTrue(on > 0.0003, "there with a board")
        assertTrue(mean(going.copyOfRange(going.size - RATE / 20, going.size)) < on * 0.15, "going in the hush")
        assertTrue(mean(hush.copyOfRange(RATE / 2, RATE)) < on * 0.01, "gone after it")
        assertTrue(mean(release.copyOfRange(5 * RATE, 6 * RATE)) > on * 0.6, "back with the release")
        assertEquals(0f, peak(shut.copyOfRange(RATE / 10, RATE)), "nothing once the sound is off")
    }

    private operator fun <T> List<T>.component6() = this[5]

    /** Louder for two seconds after a landing of four or more, and for no other sound. */
    @Test
    fun aBigLandingStirsTheWater() {
        fun stirred(what: Score.() -> Unit): List<Double> {
            val still = added(water = true) { score.board(); run(5.0); run(5.0) }
            val now = added(water = true) { score.board(); run(5.0); score.what(); run(5.0) }
            return listOf(0.0 to 0.1, 0.5 to 1.0, 1.0 to 1.9, 4.0 to 5.0).map { (a, b) ->
                fun part(x: FloatArray) = mean(x.copyOfRange((a * RATE).toInt(), (b * RATE).toInt()))
                db(part(now) / part(still))
            }
        }
        for (n in listOf(4, 13)) {
            val s = stirred { land(n) }
            println("water after a landing of $n: ${s.map { "%.1f".format(it) }} dB")
            assertTrue(s[0] in 0.5..3.0 && s[1] in 3.3..4.0 && s[2] in 3.6..4.0, "$s")
            assertEquals(0.0, s[3], 0.1)
        }
        for (s in listOf(stirred { land(3) }, stirred { press(9); skip(4, 1, true); refuse(); undo() })) assertTrue(s.all { abs(it) < 0.01 }, "$s")
    }

    /** What the trial adds an octave higher is half as strong as what the game has below it. */
    @Test
    fun theOctaveIsHalfAsStrong() {
        /* a whole loop of 30 s, taken every eighth sample: there is nothing above 500 Hz in it */
        fun strength(a: FloatArray, hz: Double): Double {
            val n = 30 * RATE / 8
            var sum = 0.0
            for (k in (hz * 30 - 12).toInt()..(hz * 30 + 12).toInt()) {
                var c = 0.0
                var s = 0.0
                for (i in 0 until n) (2 * PI * k * i / n).let { c += a[i * 8] * cos(it); s += a[i * 8] * sin(it) }
                sum += (c * c + s * s) * 4 / n / n
            }
            return sqrt(sum)
        }
        for ((what, pitches) in listOf<Pair<Score.() -> Unit, List<Double>>>({ score: Score -> score.board() } to listOf(73.42, 110.0, 146.83), { score: Score -> score.release(emptyList()) } to listOf(73.42, 110.0, 146.83, 220.0))) {
            /* past the start, and past every note of the release */
            fun Desk.loop() = score.what().let { run(9.0); run(30.0) }
            switch()
            val plain = Desk().loop()
            val more = added(drone = true) { loop() }
            for (hz in pitches) assertEquals(-6.0, db(strength(more, hz * 2) / strength(plain, hz)), 0.3, "above $hz")
        }
        switch()
        val plain = Desk().run { score.refuse(); run(0.3) }
        val more = added(refused = true) { score.refuse(); run(0.3) }
        /* half the envelope. The lower tone is slower, and its first crest comes just after the envelope's top */
        assertEquals(-5.8, db(peak(more).toDouble() / peak(plain)), 0.3)
        fun crossings(a: FloatArray) = (1 until (0.1 * RATE).toInt()).count { a[it - 1] < 0 && a[it] >= 0 }
        assertEquals(2.0 * crossings(plain), crossings(more).toDouble(), 1.0, "an octave higher")
    }

    /* ---------- what needs no ears ---------- */

    /** One filter with two poles. */
    private fun filter(x: FloatArray, b0: Double, b1: Double, b2: Double, a1: Double, a2: Double): FloatArray {
        var z1 = 0.0
        var z2 = 0.0
        return FloatArray(x.size) {
            val y = b0 * x[it] + z1
            z1 = b1 * x[it] - a1 * y + z2
            z2 = b2 * x[it] - a2 * y
            y.toFloat()
        }
    }

    /** The loudest 0.4 s, in LUFS: ITU-R BS.1770, whose numbers are for 48,000 samples a second. */
    private fun loudness(x: FloatArray): Double {
        val k = filter(
            filter(x, 1.53512485958697, -2.69169618940638, 1.19839281085285, -1.69065929318241, 0.73248077421585),
            1.0, -2.0, 1.0, -1.99004745483398, 0.99007225036621,
        )
        val n = RATE * 2 / 5
        return -0.691 + 20 * log10((0..max(0, k.size - n) step RATE / 100).maxOf { mean(k.copyOfRange(it, it + n)) } + 1e-12)
    }

    /** Leaves out what lies below 200 Hz, 24 dB for each octave: roughly what a phone's own speaker does. No real speaker was measured. */
    private fun small(x: FloatArray): FloatArray {
        val w = tan(PI * 200 / RATE)
        return listOf(0.541196, 1.306563).fold(x) { a, q ->
            val n = 1 / (1 + w / q + w * w)
            filter(a, n, -2 * n, n, 2 * (w * w - 1) * n, (1 - w / q + w * w) * n)
        }
    }

    /** The tick of the aim and the last of a held undo are the softest sounds of play. The water, also when stirred, stays under both at their own pitch. */
    @Test
    fun theWaterHidesNoSoftSound() {
        /* a third of an octave, as wide as the ear takes together */
        fun near(x: FloatArray, hz: Double): FloatArray {
            val w = 2 * PI * hz / RATE
            val a = sin(w) / 2 / 4.32
            return filter(x, a / (1 + a), 0.0, -a / (1 + a), -2 * cos(w) / (1 + a), (1 - a) / (1 + a))
        }
        val water = added(water = true) { score.board(); run(8.0); score.land(5); run(20.0) }
        for ((name, note) in listOf<Pair<String, Score.() -> Unit>>("aim" to { aim() }, "undo, the eighth" to { undo(7) })) {
            val x = Desk().run { score.note(); run(1.0) }
            val hz = if (name == "aim") 659.26 else 493.88
            val n = RATE / 10
            val soft = near(x, hz).let { y -> (0 until RATE / 2 step 480).maxOf { mean(y.copyOfRange(it, it + n)) } }
            val under = near(water, hz)
            val usual = db(soft / mean(under.copyOfRange(12 * RATE, 20 * RATE)))
            val stirred = db(soft / (0 until 3 * RATE step n).maxOf { mean(under.copyOfRange(it, it + n)) })
            println("$name: at its own pitch ${"%.1f".format(usual)} dB over the water, ${"%.1f".format(stirred)} over the loudest tenth of a second of stirred water")
            assertTrue(usual > 10 && stirred > 3, "$name $usual $stirred")
        }
    }

    @Test
    fun whatNeedsNoEars() {
        val sine = FloatArray(RATE) { sin(2 * PI * 997 * it / RATE).toFloat() }
        assertEquals(-3.01, loudness(sine), 0.05, "the meter")

        val rows = ArrayList<Triple<String, Double, Double>>()
        println("%-44s %8s %8s %8s %8s".format("", "peak dB", "LUFS", "<200 Hz", "LUFS>200"))
        fun row(name: String, x: FloatArray) {
            val s = small(x)
            val low = 1 - (mean(s) / mean(x)).let { it * it }
            rows += Triple(name, loudness(x), loudness(s))
            println("%-44s %8.1f %8.1f %7.0f%% %8.1f".format(java.util.Locale.ROOT, name, db(peak(x).toDouble()), loudness(x), low * 100, loudness(s)))
        }
        fun game(name: String, seconds: Double = 2.0, what: Score.() -> Unit) = row(name, Desk().run { score.what(); run(seconds) })
        game("press, 1 stone") { press(1) }
        game("press, 5 stones") { press(5) }
        game("water touched") { water() }
        game("aim") { aim() }
        game("skip on water, first of 3") { skip(4, 1, false) }
        game("skip on a pile, first of 3") { skip(4, 1, true) }
        game("landing, 2 stones") { land(2) }
        game("landing, 5 stones") { land(5) }
        game("landing, 12 stones") { land(12) }
        game("undo") { undo() }
        game("undo, held, the eighth") { undo(7) }
        game("refused") { refuse() }
        game("release, 9 landings", 8.0) { release(listOf(10, 9, 8, 7, 6, 5, 4, 2, 0)) }
        row("drone in play", Desk().run { score.board(); run(8.0); run(20.0) })
        row("drone in the release", Desk().run { score.release(emptyList()); run(9.0); run(20.0) })
        row("TRIAL water", added(water = true) { score.board(); run(8.0); run(40.0) })
        row("TRIAL water after a big landing", added(water = true) { score.board(); run(8.0); score.land(5); run(2.0) })
        row("TRIAL octave over the drone in play", added(drone = true) { score.board(); run(8.0); run(20.0) })
        row("TRIAL octave over the drone in the release", added(drone = true) { score.release(emptyList()); run(9.0); run(20.0) })
        row("TRIAL octave over refused", added(refused = true) { score.refuse(); run(2.0) })
        switch(true, true, true)
        row("everything under the board, all switches on", Desk().run { score.board(); run(8.0); run(20.0) })
        row("a whole board, all switches on", Desk().game())
        switch()
        row("a whole board, as the game is", Desk().game())
        assertTrue(rows.all { it.second < 0 })
    }

    private companion object {
        const val RATE = 48000
    }
}
