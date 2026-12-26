package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.LakeFrame
import com.prosperincode.tarn.picture.LakePainter
import com.prosperincode.tarn.picture.LakePen
import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.picture.Numbers
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.Kinds
import com.prosperincode.tarn.rules.PATH
import com.prosperincode.tarn.rules.Rng
import com.prosperincode.tarn.rules.Sim
import com.prosperincode.tarn.sound.Note
import com.prosperincode.tarn.sound.Senses
import com.prosperincode.tarn.sound.Silence
import com.prosperincode.tarn.sound.Touch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * While a pile is held or picked, every place it can land shows how tall the two would be together, and no number lies on another. And
 * the aim: a thumb near a diagonal keeps the direction it has. The same as tests/ahead.js.
 */
class AheadTest {
    private class Notes : Store {
        private val map = HashMap<String, String>()
        override fun get(key: String) = map[key]
        override fun put(key: String, value: String) { map[key] = value }
        override fun keys(): Set<String> = map.keys
    }

    /** A number on the lake. [w] and [h]: how far its disc reaches. [step]: it counts skips. */
    private class Seen(val n: Int, val x: Float, val y: Float, val size: Float, val alpha: Float, val w: Float, val h: Float, val step: Boolean)

    private val small = floatArrayOf(320f, 568f, 50f, 0f)
    private val phone = floatArrayOf(390f, 844f, 74f, 24f)
    private val frame = LakeFrame()

    private fun open(key: String, screen: FloatArray, moves: List<Move> = emptyList(), senses: Senses = Silence): Stage {
        val session = Session(Notes()).apply { start(key) }
        val stage = Stage(session, senses).apply { resize(screen[0], screen[1], screen[2], screen[3]) }
        stage.start(key)
        for (m in moves) stage.drag(m, 52f)
        stage.rest()
        return stage
    }

    /** Long enough for everything to land and settle. Coarse steps, because nothing here looks at the water. */
    private fun Stage.rest() = repeat(50) { tick(0.05f) }

    private fun Stage.hold(cell: Int, dir: Int, far: Float) {
        down(at.x(cell), at.y(cell))
        move(at.x(cell) + listOf(1, 0, -1, 0)[dir] * far, at.y(cell) + listOf(0, 1, 0, -1)[dir] * far)
    }

    private fun Stage.drag(m: Move, far: Float) {
        hold(m.cell, m.dir, far)
        up()
    }

    private fun Stage.numbers(painter: LakePainter = LakePainter(this, Light.DAWN)): List<Seen> {
        beads.clear()
        painter.paint(frame)
        val d = frame.over.data
        return (0 until frame.over.count).map { it * LakeFrame.MARK }.filter { d[it + 5] == LakePen.NUMBER }.map { k ->
            val disc = k - LakeFrame.MARK
            Seen(d[k + 6].toInt(), d[k], d[k + 1] - 0.5f, d[k + 2] * 1.32f, d[k + 7], d[disc + 2], d[disc + 2] * d[disc + 3], d[disc + 3] == 1f)
        }
    }

    /** The disc of one covers part of a figure of the other. */
    private fun covers(a: Seen, b: Seen): Boolean {
        val x = max(0f, abs(a.x - b.x) - 0.27f * b.size * "${b.n}".length)
        val y = max(0f, abs(a.y - b.y) - 0.36f * b.size)
        return hypot(x / a.w, y / a.h) < 1
    }

    @Test
    fun everyLandingShowsTheHeightAfterTheMoveAndNoNumberLiesOnAnother() {
        var shown = 0
        for ((b, one) in PATH.withIndex()) for (screen in listOf(small, phone)) for (game in 0..2) {
            val key = one.key
            val r = Rng(b * 7L + game + 1)
            val stage = open(key, screen)
            val painter = LakePainter(stage, Light.DAWN)
            val sim = stage.session.sim
            while (true) {
                for (cell in 0 until sim.size) if (sim[cell] > 0) for (dir in -1..3) {
                    if (dir < 0) {
                        stage.down(stage.at.x(cell), stage.at.y(cell))
                        stage.up()
                        assertEquals(cell, stage.thumb.picked)
                    } else {
                        stage.hold(cell, dir, 60f)
                        assertEquals(dir, stage.thumb.aim)
                        /* it follows the thumb */
                        repeat(3) { stage.tick(0.05f) }
                    }
                    val what = "$key ${screen[0]} after ${stage.session.moves}, pile $cell, dir $dir"
                    val seen = stage.numbers(painter).toMutableList()
                    for (one in seen) for (other in seen) assertTrue(one === other || !covers(one, other), "$what: ${one.n} lies on ${other.n}")
                    seen.removeAll { it.step }
                    val want = HashMap<Int, Pair<Int, Float>>()
                    for (j in 0 until sim.size) if (sim[j] > 1) want[j] = sim[j] to 1f
                    for (d in 0..3) if (sim.legal(Move(cell, d))) {
                        val after = sim.copy()
                        val to = after.apply(Move(cell, d))
                        want[to] = after[to] to if (d == dir) 1f else 0.68f
                        shown++
                    }
                    for ((j, w) in want) {
                        val p = stage.piles[j]
                        val x = stage.at.x(j) + p.dx
                        val y = stage.at.y(j) + p.dy
                        val u = stage.at.u
                        val it = seen.firstOrNull { it.n == w.first && it.alpha == w.second && abs(it.x - x) < u * 0.48f && it.y - y > 0 && it.y - y < u * 0.46f }
                        assertTrue(it != null, "$what: place $j should say ${w.first}")
                        seen.remove(it)
                    }
                    assertEquals(emptyList(), seen.map { it.n }, "$what: a number too many")
                    stage.cancel()
                }
                val m = if (game == 0) stage.session.board.sol[stage.session.moves.size] else sim.moves().ifEmpty { null }?.let(r::pick) ?: break
                if (sim.copy().also { it.apply(m) }.solved()) break
                stage.drag(m, 52f)
                stage.rest()
            }
        }
        assertTrue(shown > 2000, "$shown sums")
    }

    @Test
    fun theSumsComeAndGoWithTheRings() {
        val stage = open(Kinds.at(0), phone)
        fun said() = stage.numbers().map { it.n }
        val m = stage.session.sim.moves()[0]
        val lands = stage.session.sim.moves().filter { it.cell == m.cell }.map { 2 }
        assertEquals(emptyList(), said(), "no count on single stones")
        stage.down(stage.at.x(m.cell), stage.at.y(m.cell))
        assertEquals(lands, said(), "held")
        stage.cancel()
        assertEquals(emptyList(), said(), "put down: gone at once")
        stage.down(stage.at.x(m.cell), stage.at.y(m.cell))
        stage.up()
        assertEquals(lands, said(), "picked")
        stage.down(5f, 830f)
        stage.up()
        assertEquals(emptyList(), said(), "dropped")
        /* stones that are still in the air count, also where nothing stands yet */
        val home = open(Kinds.rich, phone, Kinds.board(Kinds.rich).sol.take(1))
        val from = home.session.moves[0].cell
        home.undo()
        assertEquals(1 to 0, home.flights.size to home.piles[from].stones.size)
        val near = home.session.sim.moves().first { home.session.sim.land(it.cell, it.dir) == from }
        home.down(home.at.x(near.cell), home.at.y(near.cell))
        home.up()
        val sum = home.session.sim[near.cell] + home.session.sim[from]
        assertTrue(home.numbers().any { it.n == sum && it.x == home.at.x(from) && abs(it.y - home.at.y(from) - home.at.u * 0.45f) < 0.1f })
        /* the mossy pile goes nowhere */
        val moss = open(Kinds.moss, phone)
        val root = moss.session.board.root
        val counts = moss.numbers().map { it.n }
        moss.down(moss.at.x(root), moss.at.y(root))
        assertEquals(root, moss.thumb.held)
        assertEquals(counts, moss.numbers().map { it.n }, "moss: only the counts that were there, and no sums")
    }

    /** On made boards piles grow taller, so a skip number would lie on a count. The count steps aside and comes back. */
    @Test
    fun aCountStepsAsideForTheNumberOfASkip() {
        var aside = 0
        var lower = 0
        for (key in listOf("d20270105", "e38", "e47")) for (game in 0..4) {
            val stage = open(key, small)
            val sim = stage.session.sim
            val r = Rng(game + 5L)
            val numbers = Numbers(stage)
            fun places() = stage.piles.filter { it.stones.size > 1 }.map { numbers.place(it.cell, stage.at.x(it.cell), stage.at.y(it.cell)); numbers.x to numbers.y }
            while (true) {
                val rest = places()
                for (m in sim.moves()) {
                    stage.hold(m.cell, m.dir, 15f)
                    if (places() != rest) aside++
                    val n = sim[m.cell]
                    val to = sim.land(m.cell, m.dir)
                    if (n > 1 && numbers.stepY(m.cell, m.dir, n, n) > stage.at.y(to) - (stage.piles[to].stones.height() + 0.12f) * stage.at.u + 0.01f) lower++
                    val seen = stage.numbers()
                    for (one in seen) for (other in seen) assertTrue(one === other || !covers(one, other), "$key after ${stage.session.moves}, $m: ${one.n} lies on ${other.n}")
                    stage.cancel()
                    assertEquals(rest, places())
                }
                val m = sim.moves().ifEmpty { null }?.let(r::pick) ?: break
                if (sim.copy().also { it.apply(m) }.solved()) break
                stage.drag(m, 52f)
                stage.rest()
            }
        }
        assertTrue(aside > 0 && lower > 0, "$aside stepped aside, $lower lower")
    }

    /** The number of a pile keeps to its side of it while the pile is pulled, and stands on the inner side in the last column. */
    @Test
    fun aCountDoesNotJumpWhileItsPileIsPulled() {
        val sides = HashSet<Pair<Boolean, Int>>()
        for (key in listOf("d20270105", "d20270117", "e32", "e38", "e47", Kinds.rich)) for (game in 0..2) {
            val stage = open(key, small)
            val sim = stage.session.sim
            val w = stage.session.board.w
            val r = Rng(game + 5L)
            val numbers = Numbers(stage)
            /* -1, 0 or 1: beside it on the left, under it, or beside it on the right */
            fun side(cell: Int): Int {
                val x = stage.at.x(cell) + stage.piles[cell].dx
                numbers.place(cell, x, stage.at.y(cell) + stage.piles[cell].dy)
                val off = (numbers.x - x) / stage.at.u
                return if (off > 0.1f) 1 else if (off < -0.1f) -1 else 0
            }
            while (true) {
                for (p in stage.piles) if (p.stones.size > 1) sides += (p.cell % w == w - 1) to side(p.cell)
                for (m in sim.moves()) {
                    /* pulled down, it stays where it stood */
                    val got = HashSet<Int>()
                    if (m.dir == 1) got += side(m.cell)
                    for (far in listOf(15f, 25f, 40f, 55f, 70f, 90f)) {
                        if (far == 15f) stage.hold(m.cell, m.dir, far)
                        else stage.move(stage.at.x(m.cell) + listOf(far, 9f, -far, -9f)[m.dir], stage.at.y(m.cell) + listOf(9f, far, -9f, -far)[m.dir])
                        assertEquals(m.dir, stage.thumb.aim)
                        got += side(m.cell)
                        stage.tick(0.05f)
                        got += side(m.cell)
                    }
                    assertEquals(1, got.size, "$key after ${stage.session.moves}, $m: the number stands at $got")
                    val n = sim[m.cell]
                    val to = sim.land(m.cell, m.dir)
                    if (n > 1 && m.dir != 1) assertEquals(stage.at.y(to) - (stage.piles[to].stones.height() + 0.12f) * stage.at.u, numbers.stepY(m.cell, m.dir, n, n), 0.01f, "$key, $m: on top")
                    stage.cancel()
                    stage.rest()
                }
                val m = sim.moves().ifEmpty { null }?.let(r::pick) ?: break
                if (sim.copy().also { it.apply(m) }.solved()) break
                stage.drag(m, 52f)
                stage.rest()
            }
        }
        assertEquals(setOf(false to 0, false to 1, true to 0, true to -1), sides, "last column to side")
        /* beside its pile, and pulled that way: it stands on the other side from the start */
        for ((key, moves, m) in listOf(
            Triple("e47", listOf(Move(22, 2), Move(13, 1)), Move(17, 0)),
            Triple("d20270127", listOf(Move(8, 0), Move(13, 0)), Move(9, 2)),
            Triple("e40", listOf(Move(9, 2), Move(19, 3), Move(7, 3), Move(3, 1)), Move(11, 2)),
        )) {
            val stage = open(key, small, moves)
            assertEquals(moves.size, stage.session.moves.size)
            val numbers = Numbers(stage)
            fun off(): Float {
                val x = stage.at.x(m.cell) + stage.piles[m.cell].dx
                numbers.place(m.cell, x, stage.at.y(m.cell) + stage.piles[m.cell].dy)
                return (numbers.x - x) / stage.at.u
            }
            val rest = off()
            assertEquals(if (m.dir == 0) 0.47f else -0.47f, rest, 0.001f, key)
            for (far in listOf(15f, 30f, 50f, 70f, 90f)) {
                stage.hold(m.cell, m.dir, far)
                repeat(4) { assertEquals(-rest, off(), 0.001f, "$key pulled $far"); stage.tick(0.05f) }
            }
        }
    }

    private class Ticks : Senses by Silence {
        var n = 0
        override fun touch(touch: Touch) { if (touch == Touch.AIM) n++ }
        override fun play(note: Note, wait: Float) = Unit
    }

    /** One pile that can go right and down, and the thumb at any angle and distance from where it took it. */
    private inner class Hand {
        val ticks = Ticks()
        val stage = open(Kinds.corner, phone, senses = ticks)
        private val cell = (0 until stage.session.sim.size).first { c -> stage.session.sim[c] > 0 && (0..1).all { stage.session.sim.legal(Move(c, it)) } }

        fun press() {
            stage.cancel()
            stage.down(stage.at.x(cell), stage.at.y(cell))
            assertEquals(cell to -1, stage.thumb.held to stage.thumb.aim)
        }

        fun to(dx: Float, dy: Float): Int {
            stage.move(stage.at.x(cell) + dx, stage.at.y(cell) + dy)
            return stage.thumb.aim
        }

        fun turn(degrees: Double, far: Double = 52.0) = (degrees * PI / 180).let { to((cos(it) * far).toFloat(), (sin(it) * far).toFloat()) }
    }

    @Test
    fun aThumbNearADiagonalKeepsItsDirection() {
        val hand = Hand()
        for (diagonal in listOf(45, 135, 225, 315)) for (side in listOf(-1, 1)) {
            hand.press()
            val first = hand.turn(diagonal + side * 30.0)
            hand.ticks.n = 0
            val got = (0..360 step 5).map { hand.turn(diagonal + 5 * sin(it * PI / 30), 40 + 12 * cos(it * PI / 180)) }.toSet()
            assertEquals(setOf(first) to 0, got to hand.ticks.n, "a wobble at $diagonal, from $side")
            assertTrue(hand.turn(diagonal - side * 6.0) != first, "clearly past $diagonal, from $side")
        }
        /* with no direction yet the longer axis wins, by however little */
        for ((degrees, dir) in listOf(44 to 0, 46 to 1, 134 to 1, 136 to 2, 224 to 2, 226 to 3, 314 to 3, 316 to 0)) {
            hand.press()
            assertEquals(dir, hand.turn(degrees.toDouble()), "first aim at $degrees")
        }
    }

    @Test
    fun theOtherAxisTakesOverWhenItIsAFifthLonger() {
        val hand = Hand()
        hand.press()
        assertEquals(listOf(0, 0, 1), listOf(hand.to(40f, 0f), hand.to(40f, 47.9f), hand.to(40f, 48.1f)))
        assertEquals(listOf(1, 0), listOf(hand.to(47.9f, 40f), hand.to(48.1f, 40f)))
        assertEquals(listOf(0, 2, 1, 3), listOf(hand.to(30f, 0f), hand.to(-15f, 0f), hand.to(0f, 30f), hand.to(0f, -15f)), "turning round is at once")
        assertEquals(listOf(-1, 0), listOf(hand.to(3f, 13f), hand.to(20f, 19f)), "close to the start there is no direction, and none is remembered")
        hand.press()
        assertEquals(1, hand.to(19f, 20f), "nor from the hold before")
        hand.press()
        hand.ticks.n = 0
        for (degrees in listOf(0, 20, 40, 49, 80, 90, 50, 41)) hand.turn(degrees.toDouble())
        assertEquals(2, hand.ticks.n, "one tick for each new direction")
    }
}
