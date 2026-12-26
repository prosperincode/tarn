package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.SHORES
import com.prosperincode.tarn.rules.Board.Companion.NONE
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.sound.Score
import com.prosperincode.tarn.sound.Senses
import com.prosperincode.tarn.sound.Silence
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/** A pile at rest on its cell. Each number is a spring, in dp or radians. */
class Pile(val cell: Int) {
    var stones: List<Stone> = emptyList()
        internal set

    /** Bob up and down in the water, and its speed. */
    var z = 0f
        internal set
    internal var vz = 0f

    /** Lean to the side, and its speed. */
    var lean = 0f
        internal set
    internal var vLean = 0f

    /** Pulled out of place by the thumb. */
    var dx = 0f
        internal set
    var dy = 0f
        internal set

    /** Lifted while held or chosen. */
    var lift = 0f
        internal set
}

/** A pile in the air, skipping [places] cells in direction [dir], or gliding home after an undo, in [glide] seconds. */
class Flight internal constructor(
    val stones: List<Stone>,
    val from: Int,
    val to: Int,
    val dir: Int,
    val places: Int,
    internal val glide: Float = 0f,
    internal val sx: Float = 0f,
    internal val sy: Float = 0f,
    internal val z0: Float = 0f,
    val lean: Float = 0f,
) {
    val home: Boolean get() = glide > 0

    /** Skips finished. */
    var skip = 0
        internal set

    /** How far through this skip, 0 to 1. */
    var t = 0f
        internal set

    /** Where it is now, and how high above the water. */
    var x = 0f
        internal set
    var y = 0f
        internal set
    var z = 0f
        internal set
}

/** A mark where something touched the water. It fades over [Stage.MARK] seconds. */
class Mark(val x: Float, val y: Float) {
    var age = 0f
        internal set
}

class Bead(var x: Float, var y: Float, var z: Float, val vx: Float, val vy: Float, var vz: Float, val r: Float)

enum class Phase {
    /** The player moves. It lasts until the winning pile has come to rest. */
    PLAY,

    /** Everything holds still for a moment. */
    HUSH,

    /** The sun comes up. A tap skips to the end of it. */
    RELEASE,

    /** The finished picture, and the player chooses what is next. */
    KEEP,
}

/**
 * Everything that moves, and when it is heard: touch, flights, springs, water and timing. The rules in [session] are always ahead of it: a move counts
 * the moment the thumb lets go, and nothing ever waits for an animation.
 *
 * The numbers come from view.js. data/motion.json holds this class to them frame by frame.
 *
 * [oracle]: says whether the board can still be finished. Without one the light follows every move, half a second late.
 */
class Stage(val session: Session, senses: Senses = Silence, oracle: Oracle = Oracle { _, _ -> }) : Touches {
    private val score = Score(senses)
    val thumb = Thumb(session, this)

    /** The phone asks for less motion. */
    var quiet = false
    lateinit var at: Layout
        private set
    lateinit var water: Water
        private set
    var piles: List<Pile> = emptyList()
        private set
    val flights = ArrayList<Flight>()
    val marks = ArrayList<Mark>()
    val beads = ArrayList<Bead>()
    var phase = Phase.PLAY
        private set

    /** Seconds in this phase. */
    var phaseTime = 0f
        private set
    var time = 0f
        private set

    /** A new board comes up out of the lake, 0 to 1. */
    var rise = 0f
        private set

    /** How far the eye has come down to the lake in the release, 0 to 1. */
    private var tilt = 0f

    /** On the way back up from a finished picture to the next board, 1 to 0. The new stones wait for it. */
    var come = 0f
        private set

    /** How much of each shore is in the picture, 1 in all. On the way from one to another there is something of both. */
    val shores = FloatArray(SHORES)
    private val left = FloatArray(SHORES)

    /** How far the picture has come from the shore it [left] to that of the open board, 0 to 1, and which one that is, from 0. */
    private var walk = 1f
    private var there = 0

    /** How far the picture is from the board, 0, to the finished cairn, 1. The hour, the eye and the cairn all follow this one number. */
    val evening: Float
        get() = max(if (phase == Phase.KEEP) 1f else if (phase == Phase.RELEASE) tilt else 0f, come * come * (3 - 2 * come))

    /** The finished cairn is on its way to its place in the picture, or there. */
    val finished: Boolean get() = phase == Phase.RELEASE || phase == Phase.KEEP

    /** How far the board has come, 0 to 1. The dawn follows it, and undo takes it back. Once the board is lost it stays where it was. */
    var progress = 0f
        private set

    /** How warm the undo button is, 0 to 1. */
    var glow = 0f
        private set

    /** The still ring round undo, 0 to 1: the player went on after the board was lost. */
    var ring = 0f
        private set

    /** Goes up whenever the buttons may have to change. */
    var turn = 0
        private set

    private val hope = Hope(session, oracle) {
        if (vain) turn++
        /* an answer that is there before the first picture: a board that was left open comes back in its own light */
        if (phase == Phase.PLAY && phaseTime == 0f) progress = goal()
    }

    /** The ring is on its way, or there. When no move is left, undo is warm instead. */
    val vain: Boolean get() = hope.vain && !session.stuck

    /** The glow or the ring of undo in words, for a screen reader. */
    val sign: String? get() = if (session.stuck) "No move is left" else if (vain) "This cannot be finished from here" else null
    private var touching = false

    /** Undo is pressed: for how long, and how many moves that has taken back. */
    private var undoing = false
    private var held = 0f
    private var back = 0
    private var idle = 0f
    private var home: List<List<Stone>> = emptyList()

    init {
        open()
    }

    /* ---------- the board ---------- */

    /**
     * The window's size, in dp. Another size in the middle of anything loses nothing: moves are counted when the thumb lets go, so every pile
     * stands where they have brought it.
     */
    fun resize(w: Float, h: Float, top: Float, foot: Float) {
        undoing = false
        if (::at.isInitialized && (w != at.w || h != at.h)) touching = false
        thumb.clear()
        flights.clear()
        marks.clear()
        beads.clear()
        at = Layout(session.board, w, h, top, foot)
        water = Water(at, session.board.rock, if (::water.isInitialized) water else null)
        settlePiles(false)
    }

    /** Lays out the board the session has open. One that was finished before the app was closed is back on its picture at once, without a sound. */
    private fun open() {
        val back = session.solved
        undoing = false
        come = if (phase == Phase.KEEP && !quiet && !back) 1f else 0f
        home = deal(session.board, session.key.drop(1).toInt())
        phase = if (back) Phase.KEEP else Phase.PLAY
        tilt = 0f
        phaseTime = if (back) SHOWN else 0f
        idle = 0f
        rise = if (quiet || back) 1f else 0f
        ring = 0f
        /* to the shore of this board. At once if nothing was on screen yet, or with less motion */
        shores.copyInto(left)
        there = session.shore - 1
        walk = if (time > 0 && !quiet && shores[there] != 1f) 0f else 1f
        ashore()
        hope.open(time)
        progress = goal()
        if (::at.isInitialized) resize(at.w, at.h, at.top, at.foot) else settlePiles(false)
        turn++
        if (!back) score.board()
    }

    private fun ashore() {
        val q = walk * walk * (3 - 2 * walk)
        for (n in shores.indices) {
            val part = if (n == there) 1f else 0f
            shores[n] = if (walk < 1) left[n] + (part - left[n]) * q else part
        }
    }

    private fun goal(): Float = hope.lit(time) / max(1f, session.board.stones.count { it > 0 } - 1f)

    fun next() {
        session.next()
        open()
    }

    fun again() = start(session.key)

    /** Opens any board, from its beginning. */
    fun start(key: String) {
        session.start(key)
        open()
    }

    /** Takes back every move, or plays a finished board again. */
    fun restart() {
        undoing = false
        if (phase != Phase.PLAY) return again()
        if (session.moves.isEmpty()) return
        session.restart()
        hope.back()
        thumb.clear()
        settlePiles(true)
        turn++
    }

    /* ---------- undo ---------- */

    /** Takes back one move at once, for a key or a screen reader. Not while the button is pressed. */
    fun undo() {
        if (!undoing) takeBack()
    }

    /** The button goes down. A tap takes back one move when it is let go. Held, it takes back one after the other until it is let go. */
    fun undoDown() {
        if (undoing || touching || phase != Phase.PLAY || session.moves.isEmpty()) return
        undoing = true
        held = 0f
        back = 0
    }

    fun undoUp() {
        if (!undoing) return
        undoing = false
        if (back == 0) takeBack()
    }

    /** The thumb slid off the button, or the phone took the touch away. */
    fun undoCancel() {
        undoing = false
    }

    /** On the game's own clock, so it waits when the game does. */
    private fun rewind(dt: Float) {
        if (!undoing) return
        held += dt
        val late = held - HOLD - back * REWIND
        if (late < 0) return
        val m = session.undo() ?: return undoCancel()
        hope.back()
        thumb.clear()
        idle = 0f
        turn++
        score.undo(back++)
        if (session.moves.isEmpty()) undoing = false
        finish(session.sim.land(m.cell, m.dir))
        while (flights.size > 2) land(flights.removeAt(0), true)
        /* the other piles stay in the air and go on bobbing. Only the stones are dealt again */
        gather(session.board, home, session.moves).forEachIndexed { i, st -> piles[i].stones = st }
        for (f in flights) piles[f.to].let { it.stones = it.stones.dropLast(f.stones.size) }
        if (!quiet) glideHome(m, REWIND, late)
    }

    private fun takeBack() {
        if (phase != Phase.PLAY) return
        val m = session.undo() ?: return
        hope.back()
        thumb.clear()
        idle = 0f
        settlePiles(false)
        turn++
        score.undo()
        if (!quiet) glideHome(m, GLIDE, 0f)
    }

    /** The pile glides back to where it came from. The rules have already gone back, so nothing waits for it. [late]: seconds since it was due to leave. */
    private fun glideHome(m: Move, seconds: Float, late: Float) {
        val pile = piles[m.cell]
        val to = session.sim.land(m.cell, m.dir)
        flights += Flight(pile.stones, to, m.cell, m.dir, 1, seconds, z0 = seat(piles[to].stones, pile.stones)).also {
            it.t = late / seconds
            place(it)
        }
        pile.stones = emptyList()
    }

    /** Rebuilds the piles from the move list, so undo and resume always agree with the rules. [bob]: piles that changed bob. */
    private fun settlePiles(bob: Boolean) {
        val old = piles
        piles = gather(session.board, home, session.moves).mapIndexed { i, st -> Pile(i).also { it.stones = st } }
        flights.clear()
        if (bob) for (p in piles) if (p.stones.isNotEmpty() && p.stones.size != old[p.cell].stones.size) {
            p.z = -5f
            p.vz = 90f
            water.drop(at.x(p.cell), at.y(p.cell), 0.5f)
        }
    }

    /* ---------- touch ---------- */

    fun down(x: Float, y: Float) {
        if (undoing || !at.inside(x)) return
        idle = 0f
        if (phase == Phase.RELEASE && phaseTime > SKIP_AFTER) phaseTime = max(phaseTime, length)
        if (phase != Phase.PLAY || session.solved) return
        touching = true
        thumb.press(at, x, y)
    }

    fun move(x: Float, y: Float) {
        if (!touching) return
        idle = 0f
        thumb.drag(x, y)
    }

    fun up() {
        if (!touching) return
        touching = false
        idle = 0f
        thumb.release()
    }

    /** A move from a screen reader. From here on it is a pile that was tapped, and then its ring. False if it cannot be made any more. */
    fun act(m: Move): Boolean {
        if (undoing || phase != Phase.PLAY || !session.sim.legal(m)) return false
        cancel()
        idle = 0f
        send(m)
        return true
    }

    /** The phone took the touch away, so it was not a move. */
    fun cancel() {
        undoing = false
        touching = false
        thumb.clear()
    }

    override fun lift(pile: Int) {
        /* other piles may still be in the air. Only one on its way to this pile has to come down now */
        finish(pile)
        if (pile != session.board.root) water.drop(at.x(pile), at.y(pile), 0.42f)
        score.press(piles[pile].stones.size)
    }

    override fun splash(x: Float, y: Float) {
        water.drop(x, y, 0.35f)
        score.water()
    }

    override fun aim() = score.aim()

    /** It cannot land there: it leans that way, and comes back. */
    override fun refuse(pile: Int, dx: Float, dy: Float) {
        val p = piles[pile]
        p.dx = (dx * 0.3f).coerceIn(-14f, 14f)
        p.dy = (dy * 0.3f).coerceIn(-10f, 10f)
        p.vLean = if (dx == 0f) 1.5f else (dx * 0.05f).coerceIn(-3f, 3f)
        score.refuse()
    }

    override fun send(m: Move) {
        val sim = session.sim
        val to = sim.land(m.cell, m.dir)
        finish(m.cell)
        finish(to)
        val p = piles[m.cell]
        val x = at.x(m.cell)
        val y = at.y(m.cell)
        flights += Flight(p.stones, m.cell, to, m.dir, sim[m.cell], sx = p.dx, sy = p.dy, z0 = p.lift, lean = p.lean).also(::place)
        piles = piles.toMutableList().also { it[m.cell] = Pile(m.cell) }
        water.drop(x, y, 0.8f)
        spray(x, y, 0.6f, false)
        session.play(m)
        hope.moved(time)
        turn++
    }

    /* ---------- flights ---------- */

    /** Brings down at once everything on its way to [to]. */
    private fun finish(to: Int) {
        var i = 0
        while (i < flights.size) if (flights[i].to == to) land(flights.removeAt(i), true) else i++
    }

    private fun land(f: Flight, quick: Boolean) {
        val p = piles[f.to]
        val x = at.x(f.to)
        val y = at.y(f.to)
        p.stones = p.stones + f.stones
        val n = p.stones.size
        if (f.home) {
            p.vz = -60f
            if (!quick) water.drop(x, y, 0.6f)
            return
        }
        /* a taller pile pushes deeper into the water and takes longer to come back up */
        p.vz = -(105f + min(12, n) * 9)
        p.vLean += if (f.dir % 2 == 0) (1 - f.dir) * (2.4f + n * 0.1f) else 0.9f
        water.drop(x, y, 1.25f + n * 0.09f)
        spray(x, y, 0.7f, true)
        /* one that is hurried down makes no sound, because the thumb is already making the next one */
        if (!quick) score.land(n)
    }

    /** The cell under a flight after [skips]. */
    private fun under(f: Flight, skips: Int): Int = f.from + (f.to - f.from) / f.places * skips

    /** How high a pile must be held to rest on what is already there. */
    private fun seat(below: List<Stone>, stones: List<Stone>): Float =
        (below.height() + if (stones.isEmpty()) 0f else 1.43f * stones[0].tall * 0.3f) * at.u

    /**
     * Puts a flight where it is now: a true arc between the things it touches, lower with every skip. Every skip takes the same
     * time, as a real skipping stone keeps its forward speed. That keeps the beat even and easy to count.
     */
    private fun place(f: Flight) {
        val x0 = at.x(f.from)
        val y0 = at.y(f.from)
        val u = at.u
        if (f.home) {
            val t = if (f.t < 0.5f) 2 * f.t * f.t else 1 - (2 - 2 * f.t) * (2 - 2 * f.t) / 2
            f.x = lerp(x0, at.x(f.to), t)
            f.y = lerp(y0, at.y(f.to), t)
            f.z = lerp(f.z0, 0f, t) + 4 * t * (1 - t) * u * 1.4f * f.glide /* a quicker glide is a lower one */
            return
        }
        val q = f.skip + f.t
        val start = if (f.skip == 0) 1 - f.t else 0f
        val z0 = if (f.skip == 0) f.z0 else seat(piles[under(f, f.skip)].stones, f.stones)
        val z1 = seat(piles[under(f, f.skip + 1)].stones, f.stones)
        val h = u * 0.5f * 0.8f.pow(f.skip) * (1 - min(0.24f, f.places * 0.02f)) + abs(z1 - z0) * 0.35f
        f.x = x0 + (at.x(f.to) - x0) * q / f.places + f.sx * start
        f.y = y0 + (at.y(f.to) - y0) * q / f.places + f.sy * start
        f.z = lerp(z0, z1, f.t) + 4 * f.t * (1 - f.t) * h
    }

    /** A few beads of water where a stone touches. */
    private fun spray(x: Float, y: Float, force: Float, wide: Boolean) {
        if (quiet) return
        val o = at.u * if (wide) 0.42f else 0.1f
        repeat(5) {
            val a = rnd(-0.2f, PI.toFloat() + 0.2f)
            val c = cos(a)
            val s = sin(a)
            beads += Bead(
                x + c * o, y + at.u * 0.1f + s * o * 0.45f, 2f,
                c * rnd(14f, 40f) * force, s * rnd(6f, 16f) * force, rnd(60f, 125f) * force, rnd(0.8f, 1.7f),
            )
        }
    }

    /* ---------- the clock ---------- */

    /** Moves time on. A stall counts as 0.05 s, so it never makes things jump. */
    fun tick(seconds: Float) {
        val dt = min(seconds, 0.05f)
        time += dt
        phaseTime += dt
        idle += dt
        if (phase == Phase.HUSH && phaseTime > if (quiet) 0.3f else 0.45f) {
            enter(Phase.RELEASE)
            score.release(session.landings())
        }
        if (phase == Phase.RELEASE && phaseTime > length) enter(Phase.KEEP)
        glow += ((if (session.stuck) 1f else 0f) - glow) * min(1f, dt * 2.5f)
        ring = (ring + if (vain) dt / RING_COMES else -dt / RING_GOES).coerceIn(0f, 1f)
        fly(dt)
        for (i in piles.indices) if (piles[i].stones.isNotEmpty()) spring(piles[i], dt)
        follow(dt)
        for (i in marks.indices) marks[i].age += dt
        while (marks.isNotEmpty() && marks[0].age >= MARK) marks.removeAt(0)
        fall(dt)
        water.tick(dt)
        progress += (goal() - progress) * min(1f, dt * 1.5f)
        if (walk < 1) {
            /* a thumb hurries it. No stone rises before it is there */
            walk = min(1f, walk + dt / if (touching) 0.2f else 0.6f)
            ashore()
        }
        if (come > 0) come = max(0f, come - dt / if (touching) 0.35f else 1.1f)
        else if (walk >= 1 && rise < 1) rise = min(1f, rise + dt / if (touching) 0.15f else 0.8f)
        if (phase == Phase.RELEASE) release()
        rewind(dt)
        /* a finished board waits while undo is pressed, so whoever pressed it in time gets the move back */
        if (phase == Phase.PLAY && session.solved && !undoing && settled()) {
            enter(Phase.HUSH)
            score.hush()
        }
    }

    /** How long the release takes. */
    private val length: Float get() = if (quiet) 2.2f else 4.2f

    /** One last ring of water, then the eye comes down to the lake as the sun lifts. */
    private fun release() {
        if (phaseTime == 0f) session.sim.way().let { water.drop(at.x(it), at.y(it), 2f) }
        val t = (phaseTime / if (quiet) 1.5f else 3.1f).coerceIn(0f, 1f)
        tilt = t * t * t * (t * (t * 6 - 15) + 10)
    }

    private fun enter(next: Phase) {
        phase = next
        phaseTime = 0f
        turn++
    }

    private fun settled(): Boolean {
        if (flights.isNotEmpty()) return false
        val p = piles[session.sim.way()]
        return abs(p.vz) < 6 && abs(p.vLean) < 0.12f && abs(p.lean) < 0.05f
    }

    private fun fly(dt: Float) {
        var i = 0
        while (i < flights.size) {
            val f = flights[i]
            f.t += dt / if (f.home) f.glide else SKIP
            var landed = false
            while (f.t >= 1 && !landed) {
                f.t -= 1
                f.skip++
                if (f.home || f.skip >= f.places) {
                    flights.removeAt(i)
                    land(f, false)
                    landed = true
                } else touch(f)
            }
            if (!landed) i++
        }
        for (k in flights.indices) place(flights[k])
    }

    /** One skip on the way: off the water, or off a pile. */
    private fun touch(f: Flight) {
        val cell = under(f, f.skip)
        val x = at.x(cell)
        val y = at.y(cell)
        val pile = piles[cell]
        marks += Mark(x, y + at.u * 0.1f)
        val hit = pile.stones.isNotEmpty()
        if (hit) pile.vz = -50f else spray(x, y, 0.8f, false)
        water.drop(x, y, (if (hit) 0.4f else 1f) * 0.93f.pow(f.skip - 1))
        score.skip(f.places, f.skip, hit)
    }

    private fun spring(p: Pile, dt: Float) {
        val n = p.stones.size
        p.vz += (-p.z * 330 / (1 + min(12, n) * 0.022f) - p.vz * 19) * dt
        p.z += p.vz * dt
        p.vLean += (-p.lean * (210 / (1 + n * 0.06f)) - p.vLean * 10) * dt
        p.lean += p.vLean * dt
        val e = exp(-dt * 13)
        p.dx *= e
        p.dy *= e
        /* a taller pile comes up a little slower and not as far */
        val up = if (p.cell == session.board.root) 0f else if (thumb.held == p.cell) 1f else if (thumb.picked == p.cell) 0.8f else 0f
        p.lift += (up * at.u * (0.24f - min(8, n) * 0.008f) - p.lift) * min(1f, dt * if (up > 0) 20 - min(10, n) * 0.7f else 12f)
    }

    /** The held pile follows the thumb a little. The mossy one hardly moves. */
    private fun follow(dt: Float) {
        if (thumb.held == NONE) return
        val p = piles[thumb.held]
        val moss = thumb.held == session.board.root
        val l = hypot(thumb.dx, thumb.dy).let { if (it == 0f) 1f else it }
        val k = min(l, PULL_FAR) / l * if (moss) 0.06f else PULL
        p.dx = lerp(p.dx, thumb.dx * k, min(1f, dt * 26))
        p.dy = lerp(p.dy, thumb.dy * k, min(1f, dt * 26))
        if (!moss) p.lean = lerp(p.lean, (thumb.dx * 0.004f).coerceIn(-0.25f, 0.25f), min(1f, dt * 14))
    }

    private fun fall(dt: Float) {
        var i = 0
        while (i < beads.size) {
            val b = beads[i]
            b.x += b.vx * dt
            b.y += b.vy * dt
            b.vz -= 520 * dt
            b.z += b.vz * dt
            if (b.z > 0) i++ else beads.removeAt(i)
        }
    }

    /* ---------- the wordless hint ---------- */

    /** A ghost thumb for the first two boards. */
    class Hint {
        var x = 0f
            internal set
        var y = 0f
            internal set
        var down = false
            internal set

        /** 0 when there is nothing to show. */
        var alpha = 0f
            internal set
    }

    private val ghost = Hint()

    /** This board may show a [hint]. */
    val hints: Boolean get() = phase == Phase.PLAY && session.hinted

    /** Shows the next stored move after a short wait, and stops for good once the player leaves the stored answer. */
    fun hint(): Hint {
        val h = ghost
        h.alpha = 0f
        val sol = session.board.sol
        val n = session.moves.size
        if (!hints || session.solved || touching) return h
        if (idle < if (n > 0) 3.2f else 1.1f) return h
        for (i in 0 until n) if (session.moves[i] != sol.getOrNull(i)) return h
        val m = sol.getOrNull(n) ?: return h
        val end = 0.66f
        val t = idle * 0.8f % (end + 1.1f)
        if (t > end + 0.5f) return h
        val far = when {
            t < 0.16f -> 0f
            t < 0.52f -> ease((t - 0.16f) / 0.36f) * 52
            else -> 52 + ease(min(1f, (t - 0.52f) / 0.14f)) * 2
        }
        val across = m.dir % 2 == 0
        h.x = at.x(m.cell) + if (across) (1 - m.dir) * far else 0f
        h.y = at.y(m.cell) + if (across) 0f else (2 - m.dir) * far * 0.885f
        h.down = t < end
        h.alpha = 0.85f * min(1f, t * 4) * (1 - ((t - end) / 0.5f).coerceIn(0f, 1f))
        return h
    }

    /** How far the [nth] of [of] piles has come up out of the lake, 0 to 1. One follows another. */
    fun risen(nth: Int, of: Int): Float = if (quiet || finished) 1f else if (come > 0) 0f else (rise * 1.7f - nth * (0.7f / max(1, of))).coerceIn(0f, 1f)

    /** How far that pile is still below the water, in dp. */
    fun sunk(p: Pile, nth: Int, of: Int): Float = (1 - risen(nth, of)).pow(3) * at.u * (0.42f + p.stones.height())

    companion object {
        /** Seconds for one skip. */
        const val SKIP = 0.185f

        /** A held pile follows the thumb by this part of the way, and no further than the thumb has gone after [PULL_FAR]. */
        const val PULL = 0.32f
        const val PULL_FAR = 70f

        /** Seconds for a pile to glide home after a single undo. */
        private const val GLIDE = 0.3f

        /** Seconds undo is held before it goes on by itself, and then from one move to the next. */
        private const val HOLD = 0.35f
        private const val REWIND = 0.22f

        /** Seconds in which the ring round undo comes and goes. */
        private const val RING_COMES = 0.6f
        private const val RING_GOES = 0.3f

        /** Seconds into the release before a tap skips it, so the tap that finished the board never does. */
        private const val SKIP_AFTER = 1.2f

        /** Seconds into the finished picture when its buttons have faded in. */
        const val SHOWN = 1.2f

        /** Seconds a mark on the water lasts. */
        const val MARK = 1.3f

        private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
        private fun ease(t: Float) = if (t < 0.5f) 2 * t * t else 1 - (2 - 2 * t) * (2 - 2 * t) / 2
        private fun rnd(a: Float, b: Float) = a + Random.nextFloat() * (b - a)
    }
}
