package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board
import com.prosperincode.tarn.rules.Sim
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Where everything stands, in dp. The same sums as `layout()` in view.js.
 * [top] is the height of the bar with the phone's status strip, [foot] the phone's own strip at the bottom.
 */
class Layout(private val board: Board, val w: Float, val h: Float, val top: Float, val foot: Float) {
    /** The horizon. */
    val horizon: Float

    /** Width of a cell. */
    val u: Float

    /** Rows are squashed by this, so the lake looks seen from above. */
    val squash: Float
    private val ox: Float
    private val oy: Float

    init {
        val lake = h - top - foot
        val room = lake - lake * 0.135f - 150
        horizon = top + lake * 0.135f
        u = minOf(
            minOf(w / (board.w + 0.62f), lake * 0.6f / (board.h * 0.8f + 0.4f), 104f),
            room / (0.8f * max(1, board.h - 1) + 0.6f),
        )
        squash = (room / (max(1f, board.h - 0.4f) * u)).coerceIn(0.78f, 1.08f)
        ox = w / 2 - (board.w - 1) * u / 2
        oy = horizon + (lake * 0.865f - 78) / 2 - (board.h - 1) * u * squash / 2 + min(u * 0.2f, 14f)
    }

    fun x(cell: Int): Float = ox + cell % board.w * u
    fun y(cell: Int): Float = oy + cell / board.w * u * squash

    /** The pile nearest to a touch, within 0.66 of a cell, or -1. A tall pile can be taken anywhere along its height. */
    fun find(sim: Sim, px: Float, py: Float): Int {
        var best = -1
        var near = u * 0.66f
        for (i in 0 until sim.size) {
            if (sim[i] == 0) continue
            val up = min(u * 0.75f, (sim[i] - 1) * u * 0.2f)
            val d = hypot(x(i) - px, max(0f, abs(y(i) - up / 2 - py) - up / 2))
            if (d < near) {
                near = d
                best = i
            }
        }
        return best
    }
}
