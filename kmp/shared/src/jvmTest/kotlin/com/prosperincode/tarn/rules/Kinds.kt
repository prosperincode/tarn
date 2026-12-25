package com.prosperincode.tarn.rules

/**
 * Boards of the path by what they are. The path may change at any time, so a test that needs the first board with moss asks for that, and
 * never for a key. `tools/kinds.js` does the same for the web game.
 */
object Kinds {
    /** 0 is the first. */
    fun at(n: Int): String = PATH[n].key

    /** The first board of a shore, 1 to 5. */
    fun shore(n: Int): String = PATH.first { it.shore == n }.key
    val last: String get() = PATH.last().key
    fun board(key: String): Board = PATH.first { it.key == key }.board

    val moss: String get() = find("board with moss") { it.root != Board.NONE }
    val quartz: String get() = find("board with quartz") { it.white != Board.NONE }
    val ring: String get() = find("board with a ring") { it.ring != Board.NONE }

    /** One of its piles can go right and down at once. */
    val corner: String get() = find("board with a pile that can go right and down") { b ->
        val sim = Sim(b)
        (0 until sim.size).any { sim[it] > 0 && sim.legal(Move(it, 0)) && sim.legal(Move(it, 1)) }
    }

    /** Everything at once, and enough moves for a long rewind. */
    val rich: String get() = find("board with spires, quartz, a ring and nine moves") { it.rock.isNotEmpty() && it.white != Board.NONE && it.ring != Board.NONE && it.sol.size >= 9 }

    private fun find(what: String, fits: (Board) -> Boolean): String =
        (PATH.firstOrNull { fits(it.board) } ?: error("the path has no $what any more. Whatever needs one needs a board of its own")).key
}
