package com.prosperincode.tarn.picture

import com.prosperincode.tarn.game.Flight
import com.prosperincode.tarn.game.Layout
import com.prosperincode.tarn.game.Pile
import com.prosperincode.tarn.game.Stage
import com.prosperincode.tarn.game.height
import com.prosperincode.tarn.rules.Board.Companion.NONE
import com.prosperincode.tarn.rules.Rng
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/** Turns the [stage] into a [LakeFrame]. The same picture as `paintLake()` in view.js; data/picture.json holds it to that. */
class LakePainter(private val stage: Stage, var light: Light) : LakePen() {
    /** A spire is three pieces of the same rock. */
    private class Rock(val cell: Int, val x: Float, val y: Float, val a: Float, val b: Float, val seed: Float, val turn: Float)

    private val numbers = Numbers(stage)
    private var at: Layout? = null
    private var rocks: List<Rock> = emptyList()
    private var piles = 0
    private var u = 0f

    /** How far the picture is from the board to the finished cairn, and how strongly everything that belongs to the board still shows. */
    private var e = 0f
    private var fade = 1f

    fun paint(frame: LakeFrame) {
        f = frame
        val at = stage.at
        if (at !== this.at) prepare(at)
        frame.w = at.w
        frame.h = at.h
        frame.left = at.left
        frame.box = at.box
        e = stage.evening
        fade = 1 - (e * 3).coerceIn(0f, 1f)
        frame.horizon = lerp(at.horizon, at.h * SKY, e)
        frame.evening = e
        frame.look = lerp(LakeFrame.LOOK_DOWN, LakeFrame.LOOK_LOW, e)
        frame.time = stage.time * if (stage.quiet) 0.25f else 1f
        stage.shores.copyInto(frame.shores)
        light.at(hour(stage), frame.shores, frame.light)
        frame.clear()
        if (fade > 0) water()
        standing()
        for (i in stage.beads.indices) {
            val b = stage.beads[i]
            mark(frame.over, b.x, b.y - b.z, b.r, 1f, 0f, DISC, 0f, 0.8f * fade, Light.SUN, 0f)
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

    private fun ring(x: Float, y: Float, r: Float, alpha: Float, width: Float, glow: Float = 0f) =
        mark(f.under, x, y, r, 0.5f, width, RING, glow, alpha, Light.SUN, if (r < u * 0.2f) 0.25f else 1f)

    private fun dot(x: Float, y: Float, r: Float, alpha: Float) = mark(f.under, x, y, r, 0.6f, 0f, DISC, 0f, alpha, Light.SUN, 0.15f)

    private fun shade(x: Float, y: Float, r: Float, alpha: Float) = mark(f.shade, x, y, r, 0.42f, 0f, SOFT, 0f, alpha, Light.DEEP, 0f)

    private fun number(n: Int, x: Float, y: Float, size: Float, colour: Int, alpha: Float = 1f) =
        mark(f.over, x, y + 0.5f, size / 1.32f, 1f, 0f, NUMBER, n.toFloat(), alpha, INKS, colour, 0f)

    private fun bed(x: Float, y: Float, r: Float, squash: Float, alpha: Float, colour: Int) = mark(f.under, x, y, r, squash, 0f, DISC, 0f, alpha, colour, 1f)

    /** Where the cairn has rested before, empty places, the resting ring, where a skip touched, and what the chosen pile could do. */
    private fun water() {
        val at = stage.at
        val board = stage.session.board
        val y0 = u * 0.1f
        val rested = stage.session.rested
        for (k in rested.indices) {
            val x = at.bedX(rested[k])
            val y = at.bedY(rested[k])
            bed(x, y + u * 0.02f, u * (Layout.BED + 0.01f), 0.46f, 0.65f * fade, Light.DEEP)
            bed(x, y, u * Layout.BED, 0.44f, 0.4f * fade, Light.AMB)
        }
        for (i in stage.piles.indices) if (stage.piles[i].stones.isEmpty() && i !in board.rock) ring(at.x(i), at.y(i) + y0, u * 0.11f, 0.86f * fade, 1.9f)
        if (board.ring != NONE) {
            val x = at.x(board.ring)
            val y = at.y(board.ring) + y0
            val b = (0.8f + 0.2f * sin(stage.time * 1.4f)) * fade
            ring(x, y, u * 0.54f, 0.95f * b, 2.2f)
            ring(x, y, u * 0.63f, 0.5f * b, 2.2f)
            ring(x, y, u * 0.72f, 0.24f * b, 2.2f)
        }
        for (i in stage.marks.indices) {
            val m = stage.marks[i]
            val q = 1 - m.age / Stage.MARK
            dot(m.x, m.y, u * 0.1f * (0.7f + 0.3f * q), q * fade * 0.9f)
        }
        val pile = numbers.active
        if (pile != NONE) for (d in 0..3) reach(pile, d)
    }

    /** A mark for every skip in one direction, and a ring round the place it could come down. Skips are numbered while aiming. */
    private fun reach(pile: Int, dir: Int) {
        val at = stage.at
        val board = stage.session.board
        val sim = stage.session.sim
        val n = sim[pile]
        val to = sim.land(pile, dir)
        val on = stage.thumb.aim == dir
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
                if (on && to != NONE) step(k, x, numbers.stepY(pile, dir, k, n))
            } else if (to != NONE) {
                ring(x, y + u * 0.1f, u * if (on) 0.55f else 0.5f, if (on) 1f else 0.68f + 0.1f * sin(stage.time * 2.6f), if (on) 3.4f else 2.2f, if (on) 0.5f else 0f)
                if (on && n > 1) step(n, x, numbers.stepY(pile, dir, n, n))
                /* how tall the two would be together, in place of the pile's own count */
                val p = stage.piles[to]
                count(n + sim[to], to, x + p.dx, y + p.dy, numbers.strength(dir))
            }
        }
    }

    private fun step(k: Int, x: Float, y: Float) {
        val r = u * Numbers.STEP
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
            if (fade > 0) for (i in rocks.indices) {
                val r = rocks[i]
                if (r.cell / board.w == row) solid(r.x, r.y, 0f, r.a, r.b, 3f, r.seed, r.turn, ROCK, 0f, 0f, fade)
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
        pile(q.stones, u, q.x, q.y + u * 0.1f, q.z, lean, arc * 1.1f, if (q.home) 0f else -side * 0.1f * arc, 0f)
    }

    private fun resting(p: Pile, nth: Int) {
        val at = stage.at
        var x = at.x(p.cell) + p.dx
        var y = at.y(p.cell) + p.dy
        var u = u
        val cairn = stage.finished
        if (cairn) {
            x = lerp(x, at.left + at.box * CAIRN_ACROSS, e)
            y = lerp(y, at.h * CAIRN_DOWN - u * 0.1f, e)
            u = lerp(u, cairnSize(at.box, at.h, p.stones), e)
        }
        val y0 = y + this.u * 0.1f
        val risen = stage.risen(nth, piles)
        val bob = if (stage.thumb.picked == p.cell) sin(stage.time * 2.6f) * 1.1f else 0f
        shade(x, y0 + u * 0.03f, u * 0.66f, (0.5f - (p.lift / u).coerceIn(0f, 0.25f)) * risen)
        pile(p.stones, u, x, y0, p.lift + p.z * 0.8f + bob - stage.sunk(p, nth, piles), p.lean * this.u * 0.05f, (p.z * 0.1f).coerceIn(0f, 2f), 0f, p.lift / (this.u * 0.24f))
        if (cairn) for (k in 0..2) {
            /* rings go out from its foot for as long as the picture is on screen */
            val q = ((if (stage.quiet) 0f else stage.time * 0.11f) + k / 3f) % 1
            mark(f.under, x, y0, u * (0.5f + q * 1.05f), lerp(0.42f, 0.2f, e), 1.4f, RING, 0f, 0.36f * sin(q * PI.toFloat()) * e, Light.SUN, 1f)
        }
        if (fade > 0 && p.stones.size > 1 && risen > 0.9f && !numbers.landing(p.cell)) count(p.stones.size, p.cell, x, y, fade)
    }

    /** The number [n] beside the pile on [cell], which is drawn at [px], [py]. */
    private fun count(n: Int, cell: Int, px: Float, py: Float, alpha: Float) {
        numbers.place(cell, px, py)
        mark(f.over, numbers.x, numbers.y, max(11f, u * 0.17f) * 1.3f, 0.86f, 0f, DISC, 0f, 0.88f * alpha, INKS, COUNT_DISC, 0f)
        number(n, numbers.x, numbers.y, Numbers.countSize(u), COUNT_INK, alpha)
    }

    companion object {
        /** The hour on the lake, 0 to 1. The board takes it up to [Light.NEARLY], and the release from there to 1 in one unbroken move. */
        fun hour(stage: Stage): Float = lerp(stage.progress.coerceIn(0f, 1f) * Light.NEARLY, 1f, stage.evening)

        private const val COUNT_DISC = 0
        private const val COUNT_INK = 3
        private const val STEP_INK = 6
        private val INKS = floatArrayOf(0.07f, 0.115f, 0.17f, 1f, 0.97f, 0.91f, 0.13f, 0.2f, 0.25f)
    }
}
