package com.prosperincode.tarn.picture

import com.prosperincode.tarn.rules.Rng
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** How many points across the screen the hills are worked out at. */
const val HILL_POINTS = 1024

/** The height of four ridges at each point, far to near, in screen widths. The nearest carries a line of trees. */
fun hills(): FloatArray {
    val r = Rng(21)
    fun rnd(a: Double, b: Double) = a + r.next() * (b - a)
    val phase = DoubleArray(24) { r.next() * 2 * PI }
    class Tree(val x: Double, val tall: Double, val wide: Double)

    val trees = ArrayList<Tree>()
    var at = 0.0
    while (at < 1) {
        trees += Tree(at, rnd(0.004, 0.014), rnd(0.0022, 0.0046))
        at += rnd(0.004, 0.011)
    }
    val out = FloatArray(HILL_POINTS * 4)
    for (i in 0 until HILL_POINTS) {
        val x = i.toDouble() / HILL_POINTS
        fun wave(k: Int, f: Double) = sin(x * f + phase[k])
        fun ridge(k: Int, f: Double) = 1 - abs(sin(x * f + phase[k]))
        out[i * 4] = (0.125 + 0.036 * wave(0, 3.1) + 0.026 * ridge(1, 5.3) + 0.012 * ridge(2, 13.0) + 0.005 * wave(3, 37.0)).toFloat()
        out[i * 4 + 1] = (0.083 + 0.026 * wave(4, 4.2) + 0.015 * ridge(5, 8.1) + 0.006 * wave(6, 23.0) + 0.002 * wave(7, 71.0)).toFloat()
        out[i * 4 + 2] = (0.046 + 0.018 * wave(8, 5.6) + 0.007 * wave(9, 13.7) + 0.0022 * wave(10, 47.0) + 0.001 * wave(11, 160.0)).toFloat()
        val bank = max(0.0, wave(12, 4.4))
        var near = 0.01 + 0.017 * bank + 0.004 * wave(13, 17.0)
        for (t in trees) {
            val q = abs(x - t.x) / t.wide
            if (q < 1) near = max(near, 0.006 + 0.017 * bank + t.tall * (1 - q) * min(1.0, 0.25 + 1.6 * bank))
        }
        out[i * 4 + 3] = near.toFloat()
    }
    return out
}
