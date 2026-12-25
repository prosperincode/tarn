package com.prosperincode.tarn.rules

import com.prosperincode.tarn.rules.Board.Companion.NONE
import kotlin.math.min

/** One board being played. The rules only: no drawing, no sound, no clock. */
class Sim private constructor(
    val board: Board,
    private val c: IntArray,
    white: Int,
    note: Int,
    last: Int,
) {
    constructor(board: Board) : this(board, board.stones.toIntArray(), board.white, 0, NONE)

    /** Where the quartz pile stands now, or [NONE]. The quartz travels with its pile. */
    var white: Int = white
        private set

    /** Pitch of the last landing: taller is lower. */
    var note: Int = note
        private set

    /** Where the last pile landed, or [NONE] before the first move. */
    var last: Int = last
        private set

    val size: Int get() = c.size

    /** Stones standing on [cell]. */
    operator fun get(cell: Int): Int = c[cell]

    fun stones(): List<Int> = c.toList()

    /** Where the pile on [cell] would come down going [dir], or [NONE] if it cannot. */
    fun land(cell: Int, dir: Int): Int {
        val q = c[cell]
        if (q == 0 || cell == board.root) return NONE
        val x = cell % board.w + DX[dir] * q
        val y = cell / board.w + DY[dir] * q
        if (x < 0 || y < 0 || x >= board.w || y >= board.h) return NONE
        val to = y * board.w + x
        if (c[to] == 0 || to == white) return NONE
        val step = DX[dir] + DY[dir] * board.w
        for (k in 1 until q) if (board.wall ushr (cell + step * k) and 1 != 0) return NONE
        return to
    }

    fun legal(m: Move): Boolean = land(m.cell, m.dir) != NONE

    /** Every legal move, by cell and then by direction. The generator depends on this order. */
    fun moves(): List<Move> = buildList {
        for (i in c.indices) if (c[i] != 0) for (d in 0..3) if (land(i, d) != NONE) add(Move(i, d))
    }

    /** Makes a legal move and returns the cell the pile landed on. */
    fun apply(m: Move): Int {
        val to = land(m.cell, m.dir)
        require(to != NONE) { "$m is not a legal move" }
        c[to] += c[m.cell]
        c[m.cell] = 0
        if (white == m.cell) white = to
        last = to
        note = 12 - min(12, c[to])
        return to
    }

    fun piles(): Int = c.count { it != 0 }

    fun solved(): Boolean = piles() == 1 && (board.ring == NONE || c[board.ring] > 0)

    /** Not solved, and nothing can move. */
    fun stuck(): Boolean = !solved() && c.indices.none { i -> (0..3).any { land(i, it) != NONE } }

    /** Height of the pile that legal move [m] would make. */
    fun gain(m: Move): Int = c[m.cell] + c[land(m.cell, m.dir)]

    /** How many piles have been joined so far. */
    fun score(): Int = c.sum() - piles()

    /** The first cell with stones: once solved, where the cairn stands. */
    fun way(): Int = c.indexOfFirst { it > 0 }

    fun copy(): Sim = Sim(board, c.copyOf(), white, note, last)

    /**
     * The position, packed. Boards have at most 30 cells and 15 stones, so four bits do for each cell and five for the quartz:
     * 16 cells in [Key.a], and the quartz and 14 cells in [Key.b].
     */
    internal fun key(): Key {
        require(c.size <= 30) { "a board has at most 30 cells" }
        var a = 0L
        var b = 0L
        var stones = 0
        for (i in c.indices) {
            stones += c[i]
            if (i < 16) a = a or (c[i].toLong() shl 4 * i) else b = b or (c[i].toLong() shl 4 * i - 59)
        }
        require(stones <= 15) { "a board has at most 15 stones" }
        return Key(a, b or (white + 1).toLong())
    }

    internal data class Key(val a: Long, val b: Long)

    /** Becomes the position whose [key] is [a] and [b]. How it came about is not in there. */
    internal fun load(a: Long, b: Long) {
        for (i in c.indices) c[i] = ((if (i < 16) a ushr 4 * i else b ushr 4 * i - 59) and 15).toInt()
        white = (b and 31).toInt() - 1
        note = 0
        last = NONE
    }
}
