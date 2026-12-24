package com.prosperincode.tarn.rules

/** Right, down, left, up. The order is part of the saved format. */
internal val DX = intArrayOf(1, 0, -1, 0)
internal val DY = intArrayOf(0, 1, 0, -1)

/** Send the pile on [cell] in direction [dir]: 0 right, 1 down, 2 left, 3 up. */
data class Move(val cell: Int, val dir: Int)

/** A board as it starts. Cells are numbered left to right, top to bottom, from 0. [NONE] means the board has no such thing. */
data class Board(
    val w: Int,
    val h: Int,
    /** Stones on each cell. 0 is open water. */
    val stones: List<Int>,
    /** One stored answer. */
    val sol: List<Move>,
    /** Cells with a spire. A pile cannot skip across one. */
    val rock: List<Int> = emptyList(),
    /** The mossy pile, which never moves. */
    val root: Int = NONE,
    /** The pile whose top stone is quartz. Nothing may land on it. */
    val white: Int = NONE,
    /** The only cell where the final cairn may stand. */
    val ring: Int = NONE,
    /** How many different cells the cairn can finish on, or 0 if nobody has counted. */
    val ends: Int = 0,
) {
    companion object {
        const val NONE = -1
    }
}
