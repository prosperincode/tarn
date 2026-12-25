package com.prosperincode.tarn.rules

/**
 * One board of the path. The path is a list, [PATH], in the order in which it is played.
 *
 * @property key the name of the board for ever, such as `p101`. What a player finds is kept under it. It does not say where the board
 * stands: only the list does.
 * @property shore the part of the path it belongs to. [OLD] are boards of the first path, until better ones take their place.
 */
class PathBoard(val key: String, val shore: Int, val board: Board) {
    companion object {
        const val OLD = 9
    }
}

/** Answers are written as cell then direction: "102" is cell 10 going left. */
internal fun path(
    key: String, shore: Int, w: Int, h: Int, stones: List<Int>, sol: String, ends: Int,
    rock: List<Int> = emptyList(), root: Int = -1, white: Int = -1, ring: Int = -1,
) = PathBoard(key, shore, Board(w, h, stones, sol.split(' ').map { Move(it.dropLast(1).toInt(), it.last().digitToInt()) }, rock, root, white, ring, ends))
