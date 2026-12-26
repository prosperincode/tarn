package com.prosperincode.tarn.picture

import com.prosperincode.tarn.rules.Rng
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/** How many points across the board's box the hills are worked out at. */
const val HILL_POINTS = 1024

/** The shores of the path, each with its own hills and its own lean in the [Light]. */
const val SHORES = 5

/**
 * The hills of all five shores, worked out once by whoever asks first: the height of four ridges at each point, far to near, in widths of
 * the board's box. The same as `ridges()` in lake.js. Ask before anything is played, and not on the main thread.
 */
val HILLS: List<FloatArray> by lazy { shores(0) }

/** So many boxes on each side of the board's have hills of their own. Further out the last point goes on. */
const val SIDES = 2

private val more = (1..SIDES).flatMap { listOf(-it, it) }.associateWith { lazy { shores(it) } }

/**
 * The hills [k] boxes to the right of the board's, or to the left if it is less than 0, and [HILLS] for 0. The same as `beside()` in lake.js.
 * Only a wide window asks for them. They are worked out once, and not on the main thread.
 */
fun hillsBeside(k: Int): List<FloatArray> = if (k == 0) HILLS else more.getValue(k).value

private fun shores(k: Int) = listOf(openWater(k)) + PLACES.map { place(it, k) }

/** The hills when there is so much of each shore in the picture, 1 in all, [k] boxes beside the board's. [out] is used only on the way from one to another. */
fun hillsOf(shores: FloatArray, out: FloatArray, k: Int = 0): FloatArray {
    val all = hillsBeside(k)
    for (n in 0 until SHORES) if (shores[n] == 1f) return all[n]
    out.fill(0f)
    for (n in 0 until SHORES) {
        val part = shores[n]
        if (part <= 0f) continue
        val hills = all[n]
        for (i in out.indices) out[i] += part * hills[i]
    }
    return out
}

/* a tree beside the board stands this far from the edge of its box, so none is cut in two */
private const val CLEAR = 0.005

/* the trees of a box beside the board */
private fun other(seed: Long, k: Int) = Rng(seed + 100L * (k + 5))

/**
 * Beside the board the three far ridges are now and then lower, each in places of its own, or the same tops would come back at even steps.
 * [x]: where, with 0 and 1 the edges of the board's box. Between them nothing changes.
 */
private fun lower(x: Double, ridge: Int): Double {
    val out = max(-x, x - 1)
    if (out <= 0) return 1.0
    val q = min(1.0, out / 0.3)
    return 1 - 0.55 * (q * q * (3 - 2 * q)) * (0.5 + 0.5 * sin(x * (6.1 + ridge * 1.7) + ridge * 2.3))
}

/* the first shore. The nearest ridge carries a line of trees */
private fun openWater(k: Int): FloatArray {
    val r = Rng(21)
    val phase = DoubleArray(24) { r.next() * 2 * PI }
    class Tree(val x: Double, val tall: Double, val wide: Double)

    val trees = ArrayList<Tree>()
    fun wood(r: Rng, from: Double, far: Int) {
        fun rnd(a: Double, b: Double) = a + r.next() * (b - a)
        var at = from
        while (at < 1 - from) {
            trees += Tree(at + far, rnd(0.004, 0.014), rnd(0.0022, 0.0046))
            at += rnd(0.004, 0.011)
        }
    }
    if (abs(k) < 2) wood(r, 0.0, 0)
    if (k != 0) wood(other(21, k), CLEAR, k)
    val out = FloatArray(HILL_POINTS * 4)
    for (i in 0 until HILL_POINTS) {
        val x = i.toDouble() / HILL_POINTS + k
        fun wave(n: Int, f: Double) = sin(x * f + phase[n])
        fun ridge(n: Int, f: Double) = 1 - abs(sin(x * f + phase[n]))
        out[i * 4] = ((0.125 + 0.036 * wave(0, 3.1) + 0.026 * ridge(1, 5.3) + 0.012 * ridge(2, 13.0) + 0.005 * wave(3, 37.0)) * lower(x, 0)).toFloat()
        out[i * 4 + 1] = ((0.083 + 0.026 * wave(4, 4.2) + 0.015 * ridge(5, 8.1) + 0.006 * wave(6, 23.0) + 0.002 * wave(7, 71.0)) * lower(x, 1)).toFloat()
        out[i * 4 + 2] = ((0.046 + 0.018 * wave(8, 5.6) + 0.007 * wave(9, 13.7) + 0.0022 * wave(10, 47.0) + 0.001 * wave(11, 160.0)) * lower(x, 2)).toFloat()
        val land = max(0.0, wave(12, 4.4))
        var near = 0.01 + 0.017 * land + 0.004 * wave(13, 17.0)
        for (t in trees) {
            val q = abs(x - t.x) / t.wide
            if (q < 1) near = max(near, 0.006 + 0.017 * land + t.tall * (1 - q) * min(1.0, 0.25 + 1.6 * land))
        }
        out[i * 4 + 3] = near.toFloat()
    }
    return out
}

/* a slow wave, and one with sharp tops: both by number and by how often they turn */
private class Waves(private val phase: DoubleArray) {
    var x = 0.0
    fun w(k: Int, f: Double) = sin(x * f + phase[k])
    fun r(k: Int, f: Double) = 1 - abs(sin(x * f + phase[k]))

    /** 0 near where the sun comes up, and 1 far from it. */
    fun aside(from: Double, to: Double): Double {
        val v = ((abs(x - 0.66) - from) / (to - from)).coerceIn(0.0, 1.0)
        return v * v * (3 - 2 * v)
    }
}

/* [wood]: how tall its trees are, and how close they stand. [hills] gives the four ridges, far to near */
private class Place(val seed: Long, val wood: DoubleArray, val hills: Waves.(DoubleArray) -> Unit)

private val PLACES = listOf(
    /* Moss: close, round and wooded */
    Place(34, doubleArrayOf(0.006, 0.024, 0.0022, 0.0075)) {
        it[0] = 0.108 + 0.022 * w(0, 3.4) + 0.008 * w(1, 9.0)
        it[1] = 0.09 + 0.022 * w(4, 4.6) + 0.006 * w(5, 13.0) + 0.002 * r(7, 60.0)
        it[2] = 0.062 + 0.02 * w(8, 5.2) + 0.005 * w(9, 15.0) + 0.003 * r(10, 75.0)
        it[3] = 0.02 + 0.014 * w(12, 5.1) + 0.004 * w(13, 19.0) + 0.002 * w(14, 43.0)
    },
    /* Spires: high and steep */
    Place(23, doubleArrayOf(0.003, 0.007, 0.002, 0.012)) {
        it[0] = 0.062 + 0.098 * r(0, 5.3).pow(1.6) + 0.032 * r(1, 13.0) + 0.008 * r(2, 41.0)
        it[1] = 0.042 + 0.07 * r(4, 7.4).pow(1.5) + 0.018 * r(5, 19.0) + 0.005 * r(6, 53.0)
        it[2] = 0.024 + 0.034 * r(8, 9.7).pow(1.4) + 0.009 * r(9, 27.0)
        it[3] = 0.006 + 0.012 * r(12, 8.2).pow(2)
    },
    /* Quartz: far away and flat, so most of it is sky */
    Place(25, doubleArrayOf(0.001, 0.003, 0.002, 0.02)) {
        it[0] = 0.04 + 0.009 * w(0, 2.6) + 0.003 * w(1, 8.0)
        it[1] = 0.027 + 0.006 * w(4, 3.7) + 0.0015 * w(5, 14.0)
        it[2] = 0.016 + 0.004 * w(8, 4.4)
        it[3] = 0.004 + 0.003 * w(12, 5.0)
    },
    /* The ring: a bowl, open where the sun comes up */
    Place(26, doubleArrayOf(0.004, 0.012, 0.0022, 0.007)) {
        it[0] = 0.03 + 0.105 * aside(0.02, 0.5) + (0.3 + aside(0.05, 0.4)) * (0.016 * w(0, 7.3) + 0.022 * r(1, 8.2) + 0.006 * r(2, 23.0))
        it[1] = 0.018 + 0.078 * aside(0.08, 0.6) + (0.25 + aside(0.1, 0.5)) * (0.012 * w(4, 9.1) + 0.014 * r(5, 11.0) + 0.003 * w(6, 37.0))
        it[2] = 0.01 + 0.05 * aside(0.14, 0.64) + (0.25 + aside(0.15, 0.55)) * (0.008 * w(8, 10.6) + 0.006 * r(9, 21.0))
        it[3] = 0.004 + 0.034 * aside(0.2, 0.66) + 0.002 * w(12, 17.0)
    },
)

private fun place(p: Place, k: Int): FloatArray {
    val rng = Rng(p.seed)
    val phase = DoubleArray(24) { rng.next() * 2 * PI }
    val waves = Waves(phase)
    val four = DoubleArray(4)
    val out = FloatArray(HILL_POINTS * 4)
    fun at(x: Double) {
        waves.x = x
        p.hills(waves, four)
        for (n in 0..3) four[n] = (if (n < 3) four[n] * lower(x, n) else four[n]).coerceIn(0.002, 0.205)
    }
    for (i in 0 until HILL_POINTS) {
        at(i.toDouble() / HILL_POINTS + k)
        for (n in 0..3) out[i * 4 + n] = four[n].toFloat()
    }
    /* trees stand on the nearest hill, and are lower where it is low */
    val land = FloatArray(HILL_POINTS) { out[it * 4 + 3] }

    /* trees from [from] to 1 - [from] in a box that is so many points further on */
    fun trees(rng: Rng, from: Double, far: Int, land: (Int) -> Float) {
        fun rnd(a: Double, b: Double) = a + rng.next() * (b - a)
        var x = from
        while (x < 1 - from) {
            val c = min(HILL_POINTS - 1, floor(x * HILL_POINTS + 0.5).toInt())
            val foot = land(c)
            val there = x + k - far.toDouble() / HILL_POINTS
            val tall = rnd(p.wood[0], p.wood[1]) * min(1.0, 0.3 + foot * 40.0) * (0.62 + 0.38 * sin(there * 31 + phase[20]) * sin(there * 12 + phase[21]))
            val wide = rnd(0.0022, 0.0046) * HILL_POINTS
            val m = c - far
            var i = max(0, ceil(m - wide).toInt())
            while (i < HILL_POINTS && i < m + wide) {
                out[i * 4 + 3] = max(out[i * 4 + 3], (foot + tall * (1 - abs(i - m) / wide)).toFloat())
                i++
            }
            x += rnd(p.wood[2], p.wood[3])
        }
    }
    if (k == 0) trees(rng, 0.0, 0) { land[it] }
    /* the trees at the edge of the board's box reach into the one beside it. A box further out has none in common with it */
    if (abs(k) == 1) trees(rng, 0.0, k * HILL_POINTS) {
        at(it.toDouble() / HILL_POINTS)
        four[3].toFloat()
    }
    if (k != 0) trees(other(p.seed, k), CLEAR, 0) { land[it] }
    return out
}
