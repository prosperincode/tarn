package com.prosperincode.tarn.rules

/** Right, down, left, up. The order is part of the saved format. */
internal val DX = intArrayOf(1, 0, -1, 0)
internal val DY = intArrayOf(0, 1, 0, -1)

/** Send the pile on [cell] in direction [dir]: 0 right, 1 down, 2 left, 3 up. */
data class Move(val cell: Int, val dir: Int) {
    /** Cell, then direction: "102" is cell 10 going left. Part of the saved format. */
    val text: String get() = "$cell$dir"

    companion object {
        /** Null if it is damaged. */
        fun read(text: String): Move? {
            val cell = text.dropLast(1).toIntOrNull() ?: return null
            return Move(cell, text.last().digitToIntOrNull() ?: return null)
        }
    }
}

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
    /** [rock] with one bit for each cell, to look at quickly. */
    internal val wall: Int = rock.fold(0) { all, cell -> all or (1 shl cell) }

    /** The whole board as it is saved: `4x3;0,0,1,…;100,20;;-1;-1;-1;3`, in the order above. It has no space in it. */
    val text: String
        get() = listOf("${w}x$h", stones.joinToString(","), sol.joinToString(",") { it.text }, rock.joinToString(","), "$root", "$white", "$ring", "$ends").joinToString(";")

    /** The stored answer is legal and finishes it. */
    internal fun answered(): Boolean {
        val s = Sim(this)
        return sol.all { m -> m.cell in stones.indices && m.dir in 0..3 && s.legal(m).also { if (it) s.apply(m) } } && s.solved()
    }

    /** Such a board can be played. */
    private fun whole(): Boolean =
        w > 0 && h > 0 && w * h == stones.size && stones.size <= 30 && stones.all { it in 0..15 } && stones.sum() in 1..15 &&
            rock.all { stones.getOrNull(it) == 0 } && listOf(root, white).all { it == NONE || (stones.getOrNull(it) ?: 0) > 0 } &&
            (ring == NONE || ring in stones.indices) && ends >= 0 && answered()

    companion object {
        const val NONE = -1

        /** The board that was saved as [text], or null if it is damaged. */
        fun read(text: String): Board? {
            val part = text.split(';')
            if (part.size != 8) return null
            fun list(s: String) = if (s.isEmpty()) emptyList() else s.split(',')
            fun ints(s: List<String>): List<Int>? = s.map { it.toIntOrNull() ?: return null }
            val size = ints(part[0].split('x')) ?: return null
            if (size.size != 2 || size.any { it !in 1..30 }) return null
            val stones = ints(list(part[1])) ?: return null
            val rock = ints(list(part[3])) ?: return null
            val one = ints(part.drop(4)) ?: return null
            val sol = list(part[2]).map { Move.read(it) ?: return null }
            return Board(size[0], size[1], stones, sol, rock, one[0], one[1], one[2], one[3]).takeIf { it.whole() }
        }
    }
}
