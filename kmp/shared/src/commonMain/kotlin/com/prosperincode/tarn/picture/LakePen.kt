package com.prosperincode.tarn.picture

import com.prosperincode.tarn.game.Keepsake
import com.prosperincode.tarn.game.Kind
import com.prosperincode.tarn.game.Stone
import com.prosperincode.tarn.game.height
import kotlin.math.max
import kotlin.math.min

/** Writes stones and marks into a [LakeFrame]. Sizes and colours are those of `pile()` and `keep()` in art.js. */
abstract class LakePen {
    protected lateinit var f: LakeFrame

    protected fun mark(to: LakeFrame.Marks, x: Float, y: Float, r: Float, squash: Float, width: Float, type: Float, value: Float, alpha: Float, colour: Int, bend: Float) =
        mark(to, x, y, r, squash, width, type, value, alpha, f.light, colour, bend)

    protected fun mark(
        to: LakeFrame.Marks, x: Float, y: Float, r: Float, squash: Float, width: Float, type: Float, value: Float, alpha: Float,
        colours: FloatArray, colour: Int, bend: Float,
    ) {
        val k = to.next()
        if (k < 0) return
        val d = to.data
        d[k] = x
        d[k + 1] = y
        d[k + 2] = r
        d[k + 3] = squash
        d[k + 4] = width
        d[k + 5] = type
        d[k + 6] = value
        d[k + 7] = alpha
        d[k + 8] = colours[colour]
        d[k + 9] = colours[colour + 1]
        d[k + 10] = colours[colour + 2]
        d[k + 11] = bend
    }

    /** Stones on top of each other. [y] is the water line and [lift] how far the pile is held above it. [u] is the width of a cell. */
    protected fun pile(stones: List<Stone>, u: Float, x: Float, y: Float, lift: Float, lean: Float, gap: Float, turn: Float, glow: Float) {
        var up = 0f
        val n = stones.size
        for (i in stones.indices) {
            val s = stones[i]
            val b = s.tall * u
            up += b * if (i == 0) 0.5f else 0.93f
            solid(
                x + s.dx * u + lean * i * i * 0.5f, y, up + lift + gap * i, s.across * u, s.tall / s.across, s.kind.ordinal.toFloat(),
                (s.id * 1.37f + 0.5f) % 61, s.turn + turn + lean * i * 0.012f,
                when (s.kind) {
                    Kind.PLAIN -> s.id % 8 * 3
                    Kind.QUARTZ -> QUARTZ
                    Kind.MOSS -> MOSS
                },
                (if (i > 0) 1f else 0f) + if (i < n - 1) 2f else 0f, glow,
            )
            up += b * 0.93f
        }
    }

    protected fun solid(x: Float, y: Float, up: Float, a: Float, b: Float, kind: Float, seed: Float, turn: Float, tone: Int, touch: Float, glow: Float, alpha: Float = 1f) {
        if (f.solidCount == LakeFrame.MOST_SOLIDS) return
        val d = f.solids
        val k = f.solidCount++ * LakeFrame.SOLID
        d[k] = x
        d[k + 1] = y
        d[k + 2] = up
        d[k + 3] = a
        d[k + 4] = b
        d[k + 5] = kind
        d[k + 6] = seed
        d[k + 7] = turn
        d[k + 8] = TONES[tone]
        d[k + 9] = TONES[tone + 1]
        d[k + 10] = TONES[tone + 2]
        d[k + 11] = touch
        d[k + 12] = 0f
        d[k + 13] = alpha
        d[k + 14] = glow
        d[k + 15] = 0f
    }

    companion object {
        const val RING = 0f
        const val DISC = 1f
        const val SOFT = 2f
        const val NUMBER = 3f

        /* where the finished cairn and the horizon stand, as parts of the picture's width and height */
        const val CAIRN_ACROSS = 0.46f
        const val CAIRN_DOWN = 0.735f
        const val SKY = 0.4f

        /** The width of a cell that makes these [stones] fill the finished picture. */
        fun cairnSize(w: Float, h: Float, stones: List<Stone>): Float = min(w * 0.56f, h * 0.53f / max(1.4f, stones.height()))

        internal fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

        /* eight pebble tones, then quartz, moss and rock */
        internal const val QUARTZ = 24
        internal const val MOSS = 27
        internal const val ROCK = 30
        private val TONES = FloatArray(33).also {
            intArrayOf(0x4A4F57, 0x8B8379, 0x5D6A70, 0xA5998A, 0x3B4048, 0x74685F, 0x9AA0A0, 0xA8674C, 0xE6DED2, 0x5F665A).forEachIndexed { i, c -> rgb(c, it, i * 3) }
            it[ROCK] = 0.36f
            it[ROCK + 1] = 0.38f
            it[ROCK + 2] = 0.42f
        }
    }
}

/** The finished picture of a [Keepsake]: its cairn at sunrise or under the moon, on still water. The same as `keep()` in art.js. */
class KeepsakePainter : LakePen() {
    /** [w] and [h] are in dp and decide how thick the lines are. The web game uses 540 by 675, and 240 by 300 for the album. */
    fun paint(k: Keepsake, w: Float, h: Float, frame: LakeFrame) {
        f = frame
        frame.clear()
        frame.w = w
        frame.h = h
        frame.left = 0f
        frame.box = w
        frame.horizon = h * SKY
        frame.evening = 1f
        frame.look = LakeFrame.LOOK_LOW
        frame.time = 14f
        frame.still = true
        frame.shores.fill(0f)
        frame.shores[k.shore - 1] = 1f
        k.light.at(1f, frame.shores, frame.light)
        val u = cairnSize(w, h, k.stones)
        val x = w * CAIRN_ACROSS
        val y = h * CAIRN_DOWN
        pile(k.stones, u, x, y, 0f, 0f, 0f, 0f, 0f)
        for (i in 0..2) mark(frame.under, x, y, u * (0.62f + i * 0.34f), 0.2f, 1 + w / 600, RING, 0f, 0.3f - i * 0.09f, FOAM, 0, 0f)
    }

    private companion object {
        val FOAM = floatArrayOf(1f, 0.96f, 0.88f)
    }
}
