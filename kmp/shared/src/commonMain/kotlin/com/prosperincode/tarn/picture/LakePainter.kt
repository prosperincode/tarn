package com.prosperincode.tarn.picture

import com.prosperincode.tarn.game.Flight
import com.prosperincode.tarn.game.Kind
import com.prosperincode.tarn.game.Layout
import com.prosperincode.tarn.game.Pile
import com.prosperincode.tarn.game.Stage
import com.prosperincode.tarn.game.Stone
import com.prosperincode.tarn.game.height
import com.prosperincode.tarn.rules.Board.Companion.NONE
import com.prosperincode.tarn.rules.Rng
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/** Turns the [stage] into a [LakeFrame]. The same picture as `paintLake()` in view.js; data/picture.json holds it to that. */
class LakePainter(private val stage: Stage, private val light: Light) {
    /** A spire is three pieces of the same rock. */
    private class Rock(val cell: Int, val x: Float, val y: Float, val a: Float, val b: Float, val seed: Float, val turn: Float)

    private var at: Layout? = null
    private var rocks: List<Rock> = emptyList()
    private var piles = 0
    private var u = 0f
    private lateinit var f: LakeFrame

    fun paint(frame: LakeFrame) {
        f = frame
        val at = stage.at
        if (at !== this.at) prepare(at)
        frame.w = at.w
        frame.h = at.h
        frame.horizon = at.horizon
        frame.time = stage.time * if (stage.quiet) 0.25f else 1f
        light.at(stage.progress * Light.NEARLY, frame.light)
        frame.solidCount = 0
        frame.shade.count = 0
        frame.under.count = 0
        frame.over.count = 0
        water()
        standing()
        for (i in stage.beads.indices) {
            val b = stage.beads[i]
            mark(frame.over, b.x, b.y - b.z, b.r, 1f, 0f, DISC, 0f, 0.8f, Light.SUN, 0f)
        }
        slopes()
    }

    private fun prepare(at: Layout) {
        this.at = at
        u = at.u
        val board = stage.session.board
        piles = board.stones.count { it > 0 }
        rocks = board.rock.flatMap { cell ->
            val r = Rng(cell + 40L)
            fun rnd(a: Double, b: Double) = (a + r.next() * (b - a)).toFloat()
            val s = if (r.next() < 0.5) -1f else 1f
            fun piece(dx: Float, dy: Float, a: Float, b: Float) =
                Rock(cell, at.x(cell) + dx * u, at.y(cell) + u * 0.1f + dy * u, a * u, b, rnd(1.0, 50.0), rnd(-0.13, 0.13))
            listOf(piece(-s * 0.17f, -0.05f, 0.3f, 1.5f), piece(s * 0.02f, 0f, 0.42f, 2.15f), piece(s * 0.23f, 0.05f, 0.22f, 1.35f))
        }
    }

    private fun slopes() {
        val water = stage.water
        val f = f
        f.still = water.live <= 0
        if (f.still || (f.wave == water.version && f.rows == water.rows)) return
        if (f.slopes.size != water.slopes.size) f.slopes = FloatArray(water.slopes.size)
        water.slopes.copyInto(f.slopes)
        f.columns = water.columns
        f.rows = water.rows
        f.wave = water.version
    }

    /* ---------- marks ---------- */

    private fun mark(to: LakeFrame.Marks, x: Float, y: Float, r: Float, squash: Float, width: Float, type: Float, value: Float, alpha: Float, colour: Int, bend: Float) =
        mark(to, x, y, r, squash, width, type, value, alpha, f.light, colour, bend)

    private fun mark(
        to: LakeFrame.Marks, x: Float, y: Float, r: Float, squash: Float, width: Float, type: Float, value: Float, alpha: Float,
        colours: FloatArray, colour: Int, bend: Float,
    ) {
        val k = to.next()
        if (k < 0) return
        val d = to.data
        d[k] = x
        d[k + 1] = y
        d[k + 2] = r
        d[k + 3] = squash
        d[k + 4] = width
        d[k + 5] = type
        d[k + 6] = value
        d[k + 7] = alpha
        d[k + 8] = colours[colour]
        d[k + 9] = colours[colour + 1]
        d[k + 10] = colours[colour + 2]
        d[k + 11] = bend
    }

    private fun ring(x: Float, y: Float, r: Float, alpha: Float, width: Float, glow: Float = 0f) =
        mark(f.under, x, y, r, 0.5f, width, RING, glow, alpha, Light.SUN, if (r < u * 0.2f) 0.25f else 1f)

    private fun dot(x: Float, y: Float, r: Float, alpha: Float) = mark(f.under, x, y, r, 0.6f, 0f, DISC, 0f, alpha, Light.SUN, 0.15f)

    private fun shade(x: Float, y: Float, r: Float, alpha: Float) = mark(f.shade, x, y, r, 0.42f, 0f, SOFT, 0f, alpha, Light.DEEP, 0f)

    private fun number(n: Int, x: Float, y: Float, size: Float, colour: Int) =
        mark(f.over, x, y + 0.5f, size / 1.32f, 1f, 0f, NUMBER, n.toFloat(), 1f, INKS, colour, 0f)

    /** Empty places, the resting ring, where a skip touched, and what the chosen pile could do. */
    private fun water() {
        val at = stage.at
        val board = stage.session.board
        val y0 = u * 0.1f
        for (i in stage.piles.indices) if (stage.piles[i].stones.isEmpty() && i !in board.rock) ring(at.x(i), at.y(i) + y0, u * 0.11f, 0.86f, 1.9f)
        if (board.ring != NONE) {
            val x = at.x(board.ring)
            val y = at.y(board.ring) + y0
            val b = 0.8f + 0.2f * sin(stage.time * 1.4f)
            ring(x, y, u * 0.54f, 0.95f * b, 2.2f)
            ring(x, y, u * 0.63f, 0.5f * b, 2.2f)
            ring(x, y, u * 0.72f, 0.24f * b, 2.2f)
        }
        for (i in stage.marks.indices) {
            val m = stage.marks[i]
            val q = 1 - m.age / Stage.MARK
            dot(m.x, m.y, u * 0.1f * (0.7f + 0.3f * q), q * 0.9f)
        }
        val pile = stage.thumb.active
        if (pile != NONE && pile != board.root) for (d in 0..3) reach(pile, d)
    }

    /** A mark for every skip in one direction, and a ring round the place it could come down. Skips are numbered while aiming. */
    private fun reach(pile: Int, dir: Int) {
        val at = stage.at
        val board = stage.session.board
        val sim = stage.session.sim
        val n = sim[pile]
        val to = sim.land(pile, dir)
        val on = stage.thumb.held != NONE && stage.thumb.aim == dir
        val dx = if (dir % 2 == 0) 1 - dir else 0
        val dy = if (dir % 2 == 0) 0 else 2 - dir
        for (k in 1..n) {
            val col = pile % board.w + dx * k
            val row = pile / board.w + dy * k
            if (col < 0 || row < 0 || col >= board.w || row >= board.h) break
            val cell = row * board.w + col
            if (cell in board.rock) break
            val x = at.x(cell)
            val y = at.y(cell)
            if (k < n) {
                dot(x, y + u * 0.1f, u * 0.1f, if (to == NONE) 0.18f else if (on) 0.95f else 0.55f)
                if (on && to != NONE) step(k, x, y + u * 0.1f)
            } else if (to != NONE) {
                ring(x, y + u * 0.1f, u * if (on) 0.55f else 0.5f, if (on) 1f else 0.68f + 0.1f * sin(stage.time * 2.6f), if (on) 3.4f else 2.2f, if (on) 0.5f else 0f)
                /* the last number sits on top of the pile it reaches, so it cannot be read as one place further */
                if (on && n > 1) step(n, x, y - (stage.piles[to].stones.height() + 0.12f) * u)
            }
        }
    }

    private fun step(k: Int, x: Float, y: Float) {
        val r = u * 0.19f
        mark(f.over, x, y, r, 1f, 0f, DISC, 0f, 1f, Light.SUN, 0f)
        number(k, x, y, r * 1.55f, STEP_INK)
    }

    /* ---------- stones ---------- */

    /** Back to front: each row, then whatever flies between it and the next. */
    private fun standing() {
        val board = stage.session.board
        val at = stage.at
        var nth = 0
        flying(Float.NEGATIVE_INFINITY, at.y(0))
        for (row in 0 until board.h) {
            for (i in rocks.indices) {
                val r = rocks[i]
                if (r.cell / board.w == row) solid(r.x, r.y, 0f, r.a, r.b, 3f, r.seed, r.turn, ROCK, 0f, 0f)
            }
            for (i in row * board.w until (row + 1) * board.w) if (stage.piles[i].stones.isNotEmpty()) resting(stage.piles[i], nth++)
            flying(at.y(row * board.w), if (row == board.h - 1) Float.POSITIVE_INFINITY else at.y((row + 1) * board.w))
        }
    }

    /** The piles in the air from [near] up to [far] down the screen, the furthest first. */
    private fun flying(near: Float, far: Float) {
        var done = 0L
        while (true) {
            var next = -1
            for (i in stage.flights.indices) {
                val y = stage.flights[i].y + 0.5f
                if (y >= near && y < far && done shr i and 1L == 0L && (next < 0 || y < stage.flights[next].y + 0.5f)) next = i
            }
            if (next < 0) return
            done = done or (1L shl next)
            flight(stage.flights[next])
        }
    }

    private fun flight(q: Flight) {
        val side = if (q.dir % 2 == 0) (1 - q.dir).toFloat() else 0f
        val arc = sin(q.t.coerceIn(0f, 1f) * PI.toFloat())
        val lean = if (q.home) 0f else -side * 0.55f * cos(q.t * PI.toFloat()) + if (q.skip == 0) q.lean * u * 0.05f * (1 - q.t) else 0f
        shade(q.x, q.y + u * 0.1f, u * 0.62f, 0.42f)
        pile(q.stones, q.x, q.y + u * 0.1f, q.z, lean, arc * 1.1f, if (q.home) 0f else -side * 0.1f * arc, 0f)
    }

    private fun resting(p: Pile, nth: Int) {
        val x = stage.at.x(p.cell) + p.dx
        val y = stage.at.y(p.cell) + p.dy
        val risen = stage.risen(nth, piles)
        val bob = if (stage.thumb.picked == p.cell) sin(stage.time * 2.6f) * 1.1f else 0f
        shade(x, y + u * 0.13f, u * 0.66f, (0.5f - (p.lift / u).coerceIn(0f, 0.25f)) * risen)
        pile(p.stones, x, y + u * 0.1f, p.lift + p.z * 0.8f + bob - stage.sunk(p, nth, piles), p.lean * u * 0.05f, (p.z * 0.1f).coerceIn(0f, 2f), 0f, p.lift / (u * 0.24f))
        if (p.stones.size > 1 && risen > 0.9f) count(p, x, y)
    }

    private fun pile(stones: List<Stone>, x: Float, y: Float, lift: Float, lean: Float, gap: Float, turn: Float, glow: Float) {
        var up = 0f
        val n = stones.size
        for (i in stones.indices) {
            val s = stones[i]
            val b = s.tall * u
            up += b * if (i == 0) 0.5f else 0.93f
            solid(
                x + s.dx * u + lean * i * i * 0.5f, y, up + lift + gap * i, s.across * u, s.tall / s.across, s.kind.ordinal.toFloat(),
                (s.id * 1.37f + 0.5f) % 61, s.turn + turn + lean * i * 0.012f,
                when (s.kind) {
                    Kind.PLAIN -> s.id % 8 * 3
                    Kind.QUARTZ -> QUARTZ
                    Kind.MOSS -> MOSS
                },
                (if (i > 0) 1f else 0f) + if (i < n - 1) 2f else 0f, glow,
            )
            up += b * 0.93f
        }
    }

    private fun solid(x: Float, y: Float, up: Float, a: Float, b: Float, kind: Float, seed: Float, turn: Float, tone: Int, touch: Float, glow: Float) {
        if (f.solidCount == LakeFrame.MOST_SOLIDS) return
        val d = f.solids
        val k = f.solidCount++ * LakeFrame.SOLID
        d[k] = x
        d[k + 1] = y
        d[k + 2] = up
        d[k + 3] = a
        d[k + 4] = b
        d[k + 5] = kind
        d[k + 6] = seed
        d[k + 7] = turn
        d[k + 8] = TONES[tone]
        d[k + 9] = TONES[tone + 1]
        d[k + 10] = TONES[tone + 2]
        d[k + 11] = touch
        d[k + 12] = 0f
        d[k + 13] = 1f
        d[k + 14] = glow
        d[k + 15] = 0f
    }

    /** The number stands in the water under its pile. If a tall pile in front would cover it, it moves to the side. */
    private fun count(p: Pile, x: Float, y: Float) {
        val w = stage.session.board.w
        var side = false
        var cell = p.cell + w
        var far = stage.at.squash
        while (cell < stage.piles.size && far < 4) {
            val front = stage.piles[cell].stones
            if (front.size > 1 && front.height() * 0.92f > far - 0.52f) side = true
            cell += w
            far += stage.at.squash
        }
        val cx = if (side) x + u * if (p.cell % w == w - 1) -0.47f else 0.47f else x
        val cy = y + u * if (side) 0.12f else 0.45f
        mark(f.over, cx, cy, max(11f, u * 0.17f) * 1.3f, 0.86f, 0f, DISC, 0f, 0.88f, INKS, COUNT_DISC, 0f)
        number(p.stones.size, cx, cy, max(18f, u * 0.31f), COUNT_INK)
    }

    private companion object {
        const val RING = 0f
        const val DISC = 1f
        const val SOFT = 2f
        const val NUMBER = 3f

        /* eight pebble tones, then quartz, moss and rock */
        const val QUARTZ = 24
        const val MOSS = 27
        const val ROCK = 30
        val TONES = FloatArray(33).also {
            intArrayOf(0x4A4F57, 0x8B8379, 0x5D6A70, 0xA5998A, 0x3B4048, 0x74685F, 0x9AA0A0, 0xA8674C, 0xE6DED2, 0x5F665A).forEachIndexed { i, c -> rgb(c, it, i * 3) }
            it[ROCK] = 0.36f
            it[ROCK + 1] = 0.38f
            it[ROCK + 2] = 0.42f
        }
        const val COUNT_DISC = 0
        const val COUNT_INK = 3
        const val STEP_INK = 6
        val INKS = floatArrayOf(0.07f, 0.115f, 0.17f, 1f, 0.97f, 0.91f, 0.13f, 0.2f, 0.25f)
    }
}
