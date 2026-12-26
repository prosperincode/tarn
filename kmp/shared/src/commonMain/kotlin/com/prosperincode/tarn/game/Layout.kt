package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board
import com.prosperincode.tarn.rules.Sim
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Where everything stands, in dp. The same sums as `layout()` in view.js. The window is [w] by [h]. The board and all that belongs to it stands in
 * a box in the middle, never wider than [BOX], and the lake fills the window.
 * [top] is the height of the bar with the phone's status strip, [foot] the phone's own strip at the bottom.
 */
class Layout(private val board: Board, val w: Float, val h: Float, val top: Float, val foot: Float) {
    /** How wide the board's box is, and where it begins. On a phone it is the whole window. */
    val box: Float = min(w, BOX)
    val left: Float = (w - box) / 2

    /** The end line and its buttons have no room under the finished cairn, and stand beside it. */
    val aside: Boolean = w > h && w >= ASIDE_WIDE && h - foot < ASIDE_HIGH

    /** How wide the buttons under the end line are together. Beside the cairn they end [ASIDE_OFF] from the window's edge, and otherwise stand in the middle. */
    val endWide: Float = min(330f, if (aside) w / 2 - 90 else w - 44)
    val endMiddle: Float = if (aside) w - ASIDE_OFF - endWide / 2 else w / 2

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
        val room = max(20f, lake - lake * 0.135f - 150)
        horizon = top + lake * 0.135f
        u = minOf(
            minOf(box / (board.w + 0.62f), lake * 0.6f / (board.h * 0.8f + 0.4f), 104f),
            room / (0.8f * max(1, board.h - 1) + 0.6f),
        )
        squash = (room / (max(1f, board.h - 0.4f) * u)).coerceIn(0.78f, 1.08f)
        ox = w / 2 - (board.w - 1) * u / 2
        oy = horizon + (lake * 0.865f - 78) / 2 - (board.h - 1) * u * squash / 2 + min(u * 0.2f, 14f)
    }

    fun x(cell: Int): Float = ox + cell % board.w * u
    fun y(cell: Int): Float = oy + cell / board.w * u * squash

    /**
     * Where the cairn has rested before, a small flat stone lies just under the water, with its middle here and [BED] in radius. A pile stands on
     * every such place when the board opens, so in the middle nobody would see it. `BED` in view.js has the same.
     */
    fun bedX(cell: Int): Float = x(cell) - u * 0.3f
    fun bedY(cell: Int): Float = y(cell) + u * 0.28f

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

    /** A touch beside the box is not meant for the board. */
    fun inside(px: Float): Boolean = px >= left && px <= left + box

    companion object {
        const val BOX = 520f
        const val ASIDE_OFF = 22f

        /** In cells. */
        const val BED = 0.18f
        private const val ASIDE_WIDE = 640f
        private const val ASIDE_HIGH = 640f
    }
}
