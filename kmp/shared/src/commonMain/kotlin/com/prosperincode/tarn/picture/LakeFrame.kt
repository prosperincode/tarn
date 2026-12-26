package com.prosperincode.tarn.picture

import kotlin.math.ceil
import kotlin.math.min

/**
 * Everything the graphics chip needs for one picture of the lake, as plain numbers. It is filled on the game's thread and drawn
 * on another, and used again and again so nothing is made while playing. Positions are in dp.
 */
class LakeFrame {
    var w = 0f
        internal set
    var h = 0f
        internal set

    /** Where the board's box begins and how wide it is. Everything on the lake has its size by the box, and beside it the lake goes on. */
    var left = 0f
        internal set
    var box = 0f
        internal set

    /** How many boxes wide the hills go on to each side, 0 on a phone. */
    val sides get() = if (left > 0) min(SIDES, ceil(left / box).toInt()) else 0
    var horizon = 0f
        internal set
    var time = 0f
        internal set

    /** 0 while playing, 1 in the finished picture. */
    var evening = 0f
        internal set

    /** How far the eye looks down at the lake, in radians. */
    var look = LOOK_DOWN
        internal set

    /** See [Light] for what is where. */
    val light = FloatArray(Light.SIZE)

    /** How much of each shore is in the picture, 1 in all. It chooses the hills. */
    val shores = FloatArray(SHORES)

    /** Stones and pieces of spire, back to front, [SOLID] numbers each. */
    val solids = FloatArray(SOLID * MOST_SOLIDS)
    var solidCount = 0
        internal set

    /** Soft shadows on the water, [MARK] numbers each. */
    val shade = Marks(48)

    /** Rings and dots that lie on the water, under the stones. */
    val under = Marks(120)

    /** Numbers and beads of water, over everything. */
    val over = Marks(260)

    /** The slope of the water across and down, in pairs. */
    var slopes = FloatArray(0)
        internal set
    var columns = 0
        internal set
    var rows = 0
        internal set

    /** Changes whenever [slopes] does. */
    var wave = 0
        internal set

    /** The water is quite still, and [slopes] can be left out. */
    var still = true
        internal set

    internal fun clear() {
        solidCount = 0
        shade.count = 0
        under.count = 0
        over.count = 0
    }

    class Marks(private val most: Int) {
        val data = FloatArray(MARK * most)
        var count = 0
            internal set

        /** Room for one more, as the place its numbers start, or -1. */
        internal fun next(): Int = if (count < most) count++ * MARK else -1
    }

    companion object {
        /** x, y of the water line, height above it, radius; flatness, kind, seed, turn; red, green, blue, what it touches; mirrored, alpha, glow, spare. */
        const val SOLID = 16

        /** x, y, radius, squash; line width, type (0 ring, 1 disc, 2 soft disc, 3 number), glow or number, alpha; red, green, blue, bend with the ripples. */
        const val MARK = 12
        const val MOST_SOLIDS = 80

        /** How far the eye looks down at the lake while playing, in radians. */
        const val LOOK_DOWN = 0.44f

        /** And in the finished picture. */
        const val LOOK_LOW = 0.13f

        /** Where the sun stands, from left to right. */
        const val SUN_ACROSS = 0.66f
    }
}
