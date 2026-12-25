package com.prosperincode.tarn.picture

import com.prosperincode.tarn.game.Phase
import com.prosperincode.tarn.game.Stage
import com.prosperincode.tarn.game.height
import com.prosperincode.tarn.rules.Board.Companion.NONE
import com.prosperincode.tarn.rules.DX
import com.prosperincode.tarn.rules.DY
import kotlin.math.max
import kotlin.math.min

/**
 * Where the numbers of a board stand, in dp: the count of each pile, the sum at each landing and the number of each skip. None lies on
 * another. The lake and the plain board both ask here, and view.js does the same in `label()` and `stepAt()`. Nothing is made here,
 * because it is asked in every frame. [tall] is how tall a pile looks in this picture, and [above] how far over it the last skip is
 * numbered, in cells.
 */
class Numbers(private val stage: Stage, private val tall: Float = 1f, private val above: Float = 0.12f) {
    /** Where the number asked for in [place] stands. */
    var x = 0f
        private set
    var y = 0f
        private set

    /** The pile whose landings are shown, or -1. */
    val active: Int get() = stage.thumb.active.takeIf { stage.phase == Phase.PLAY && it != stage.session.board.root } ?: NONE

    /** The held or picked pile can land on [cell], so the place shows the sum and not its own count. */
    fun landing(cell: Int): Boolean {
        val from = active
        if (from != NONE) for (d in 0..3) if (stage.session.sim.land(from, d) == cell) return true
        return false
    }

    /** How strongly the sum shows of a landing in direction [dir]: as its ring does, but without coming and going. */
    fun strength(dir: Int): Float = if (stage.thumb.aim == dir) 1f else 0.68f

    /**
     * Finds the place for the count or the sum of the pile on [cell], which is drawn at [px], [py]. It stands in the water under its pile.
     * If a tall pile in front would cover it, or a skip is numbered there, it moves to the side, and to the other side if that one is
     * taken. The place is chosen for where the pile rests, or for as far as it can be pulled the way it is aimed, so the number does not
     * jump about while the thumb moves. Pulled down, towards the first skip number, it stays under its pile and stops short of that number.
     */
    fun place(cell: Int, px: Float, py: Float) {
        val u = stage.at.u
        val w = stage.session.board.w
        val side = u * if (cell % w == w - 1) -0.47f else 0.47f
        val aim = if (stage.thumb.held == cell) stage.thumb.aim else NONE
        val restX = stage.at.x(cell) + if (aim == NONE) 0f else DX[aim] * Stage.PULL * Stage.PULL_FAR
        val restY = stage.at.y(cell) + if (aim == NONE) 0f else DY[aim] * Stage.PULL * Stage.PULL_FAR
        val hidden = hidden(cell)
        if (!hidden && aim == 1 && stage.session.sim.land(cell, 1) != NONE) {
            x = px
            y = min(py + u * 0.45f, stage.at.y(cell) + u * (stage.at.squash + 0.1f - STEP) - countSize(u) * 0.43f - 1)
        } else if (!hidden && !taken(restX, restY + u * 0.45f)) {
            x = px
            y = py + u * 0.45f
        } else {
            x = if (taken(restX + side, restY + u * 0.12f)) px - side else px + side
            y = py + u * 0.12f
        }
    }

    private fun hidden(cell: Int): Boolean {
        val w = stage.session.board.w
        var i = cell + w
        var far = stage.at.squash
        while (i < stage.piles.size && far < 4) {
            val front = stage.piles[i].stones
            if (front.size > 1 && front.height() * 0.92f > far - 0.52f) return true
            i += w
            far += stage.at.squash
        }
        return false
    }

    /** A count here would lie on the number of a skip, or under it. Their discs may meet at the rim. */
    private fun taken(x: Float, y: Float): Boolean {
        val pile = stage.thumb.held
        val dir = stage.thumb.aim
        if (pile == NONE || dir == NONE || stage.session.sim.land(pile, dir) == NONE) return false
        val n = stage.session.sim[pile]
        if (n < 2) return false
        val u = stage.at.u
        val r = u * STEP
        val size = countSize(u) / 2
        for (k in 1..n) {
            val across = (stage.at.x(cell(pile, dir, k)) - x) / (size + r)
            val down = (stepY(pile, dir, k, n) - y) / (size * 0.86f + r)
            if (across * across + down * down < 1) return true
        }
        return false
    }

    /** The place that skip [k] in direction [dir] touches. */
    fun cell(pile: Int, dir: Int, k: Int): Int = pile + (DX[dir] + DY[dir] * stage.session.board.w) * k

    /**
     * How far down the number of skip [k] of [n] stands. The last one sits on top of the pile it reaches, so it cannot be read as one place
     * further. On a pile so tall that it would cover the number before it, it sits a little lower.
     */
    fun stepY(pile: Int, dir: Int, k: Int, n: Int): Float {
        val u = stage.at.u
        val to = cell(pile, dir, k)
        val water = stage.at.y(to)
        if (k < n) return water + u * 0.1f
        val top = water - (stage.piles[to].stones.height() * tall + above) * u
        return if (dir == 1) max(top, water - u * (stage.at.squash - 0.5f)) else top
    }

    companion object {
        /** Radius of the disc behind the number of a skip, in cells. */
        const val STEP = 0.19f

        /** Height of the figures of a count, for a cell [u] wide. */
        fun countSize(u: Float): Float = max(18f, u * 0.31f)
    }
}
