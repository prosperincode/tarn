package com.prosperincode.tarn.game

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The lake's surface in the board's box: a plain wave equation on a grid 112 columns wide, stepped 60 times a second whatever the screen does.
 * Waves break around spires and fade before the edge.
 */
class Water(private val at: Layout, rock: List<Int>, before: Water? = null) {
    val columns = 112
    private val gx = at.box / columns
    private val gy = gx * 0.62f
    val rows = ceil((at.h - at.horizon) / gy).toInt() + 1
    val height = FloatArray(columns * rows)
    private val speed = FloatArray(columns * rows)

    /** How much of a wave each point lets through. */
    private val dam = FloatArray(columns * rows)

    /** The slope across and down at each point, in pairs. All the lake's drawing needs to know. */
    val slopes = FloatArray(columns * rows * 2)

    /** Seconds until the water is still. */
    var live = 0f
        private set

    /** Time not yet stepped through. It carries on from the board [before]. */
    private var owed: Float = before?.owed ?: 0f

    /** Goes up whenever [slopes] changes. */
    var version = 0
        private set

    init {
        for (y in 0 until rows) for (x in 0 until columns) {
            val e = 1 - min(min(x, columns - 1 - x).toFloat(), min(y, rows - 1 - y) * 0.7f) / 9
            dam[y * columns + x] = 0.988f - if (e > 0) 0.1f * e * e else 0f
        }
        val r = at.u * 0.25f
        for (cell in rock) {
            val cx = (at.x(cell) - at.left) / gx
            val cy = (at.y(cell) + at.u * 0.1f - at.horizon) / gy
            for (y in ceil(cy - r * 0.5f / gy).toInt()..floor(cy + r * 0.5f / gy).toInt())
                for (x in ceil(cx - r / gx).toInt()..floor(cx + r / gx).toInt()) {
                    val dx = (x - cx) * gx
                    val dy = (y - cy) * gy * 2
                    if (dx * dx + dy * dy < r * r && x in 0 until columns && y in 0 until rows) dam[y * columns + x] = 0f
                }
        }
    }

    /** Something touches the water at a place on the board, with [force]. */
    fun drop(x: Float, y: Float, force: Float) {
        val cx = (x - at.left) / gx
        val cy = (y + at.u * 0.1f - at.horizon) / gy
        val g = at.u * 0.115f
        val sx = max(1f, g / gx)
        val sy = max(1f, g * 0.62f / gy)
        val reachX = ceil(sx * 3).toInt()
        val reachY = ceil(sy * 3).toInt()
        for (j in -reachY..reachY) for (i in -reachX..reachX) {
            val px = cx.roundToInt() + i
            val py = cy.roundToInt() + j
            if (px > 0 && py > 0 && px < columns - 1 && py < rows - 1) {
                val qx = (px - cx) / sx
                val qy = (py - cy) / sy
                val q = qx * qx + qy * qy
                speed[py * columns + px] -= force * 1.5f * (1 - q * 0.36f) * exp(-q * 0.6f)
            }
        }
        live = 4.5f
    }

    fun tick(dt: Float) {
        if (live <= 0) return
        live -= dt
        owed = min(2.5f, owed + dt * 60)
        if (owed < 1) return
        while (owed >= 1) {
            owed--
            step()
        }
        slope()
        version++
    }

    private fun step() {
        val w = columns
        val a = height
        val v = speed
        val q = dam
        for (y in 1 until rows - 1) for (i in y * w + 1 until y * w + w - 1)
            v[i] = (v[i] + (a[i - 1] + a[i + 1] + a[i - w] + a[i + w] - 4 * a[i]) * 0.32f) * q[i]
        for (i in w until a.size - w) a[i] = (a[i] + v[i]) * 0.993f
    }

    private fun slope() {
        val w = columns
        val a = height
        val k = 1.15f * live.coerceIn(0f, 1f)
        for (y in 1 until rows - 1) for (i in y * w + 1 until y * w + w - 1) {
            val sx = (a[i - 1] - a[i + 1]) * k
            val sy = (a[i - w] - a[i + w]) * k
            slopes[i * 2] = sx / (1 + abs(sx))
            slopes[i * 2 + 1] = sy / (1 + abs(sy))
        }
    }
}
