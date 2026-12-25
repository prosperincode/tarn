package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board.Companion.NONE
import com.prosperincode.tarn.rules.Move
import kotlin.math.abs
import kotlin.math.hypot

/** What a touch turned out to mean. */
internal interface Touches {
    fun send(m: Move)

    /** A pile was pressed. */
    fun lift(pile: Int)

    /** Open water was touched. */
    fun splash(x: Float, y: Float)

    /** The thumb now points somewhere the pile can land. */
    fun aim()

    /** The pile was sent somewhere it cannot land. */
    fun refuse(pile: Int, dx: Float, dy: Float)
}

/** Turns touches into moves. Drag a pile the way it should go, or tap it and then tap a ring. Positions are in dp. */
class Thumb internal constructor(private val session: Session, private val on: Touches) {
    /** The pile under the thumb, or -1. */
    var held = NONE
        private set

    /** The pile chosen by a tap, or -1. */
    var picked = NONE
        private set

    /** The direction being aimed, or -1. */
    var aim = NONE
        private set
    var dx = 0f
        private set
    var dy = 0f
        private set
    private var x0 = 0f
    private var y0 = 0f

    /** The pile whose landings should be shown, or -1. */
    val active: Int get() = if (held != NONE) held else picked

    internal fun press(at: Layout, x: Float, y: Float) {
        val sim = session.sim
        val pile = at.find(sim, x, y)
        val from = picked
        clear()
        if (from != NONE && pile != from) for (d in 0..3) {
            val to = sim.land(from, d)
            if (to != NONE && hypot(at.x(to) - x, at.y(to) - y - 4) < at.u * 0.55f) {
                on.send(Move(from, d))
                return
            }
        }
        if (pile == NONE) {
            on.splash(x, y)
            return
        }
        held = pile
        x0 = x
        y0 = y
        on.lift(pile)
    }

    internal fun drag(x: Float, y: Float) {
        if (held == NONE) return
        dx = x - x0
        dy = y - y0
        val was = aim
        aim = when {
            hypot(dx, dy) <= 14 -> NONE
            across() -> if (dx > 0) 0 else 2
            else -> if (dy > 0) 1 else 3
        }
        if (aim != was && aim != NONE && session.sim.land(held, aim) != NONE) on.aim()
    }

    /** The longer axis wins, but the one being aimed along only gives way to one clearly longer. */
    private fun across(): Boolean = when (aim) {
        NONE -> abs(dx) > abs(dy)
        0, 2 -> abs(dy) < abs(dx) * HOLDS
        else -> abs(dx) >= abs(dy) * HOLDS
    }

    internal fun release() {
        val pile = held
        if (pile == NONE) return
        val x = dx
        val y = dy
        val d = aim
        clear()
        when {
            hypot(x, y) < 12 -> picked = pile
            hypot(x, y) > 16 && d != NONE && session.sim.land(pile, d) != NONE -> on.send(Move(pile, d))
            else -> on.refuse(pile, x, y)
        }
    }

    /** Puts everything down without moving. */
    internal fun clear() {
        held = NONE
        picked = NONE
        aim = NONE
        dx = 0f
        dy = 0f
    }

    private companion object {
        /** How many times as long the other axis must be to take over the aim, so a thumb near a diagonal does not flicker. */
        const val HOLDS = 1.2f
    }
}
