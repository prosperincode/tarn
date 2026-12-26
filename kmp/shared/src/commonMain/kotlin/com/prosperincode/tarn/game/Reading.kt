package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board.Companion.NONE
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.Sim

/**
 * Something on the board where a screen reader can stop: a pile, a spire, or the resting ring when it is empty.
 *
 * @property id stays with a pile when it moves, and with the pile that it becomes part of. So a reader that stops at a pile and sends it away is
 * at the pile that was made, without being moved there.
 * @property text what it is, and where
 * @property moves its legal moves, each with its words
 * @property answer its moves once more, for whoever asks. Without moves its text again. Null for the finished cairn, where there is nothing to ask
 */
class Item internal constructor(val id: Int, val cell: Int, val pile: Boolean, val text: String, val moves: List<Pair<Move, String>>, val answer: String?)

/**
 * The board of [session] in words, as it stands now. For whoever cannot see it: it says what is, never what to do. Rows are counted from
 * the back to the front and columns from the left, both from 1. The rules are ahead of everything that moves, and so are the words.
 *
 * @param sign what undo says about the board, if anything. See [Stage.sign]
 * @param before how the board stood last, or null if nobody has read it yet
 */
class Reading(session: Session, private val sign: String?, before: Reading?) {
    private val key = session.key
    private val moves = session.moves.toList()
    private val board = session.board
    private val sim = Sim(board)
    private val ids = IntArray(board.stones.size) { it }

    /** In the order in which they are read: rows from the back to the front, each from the left. */
    val items: List<Item>

    /** The [Item.id] of the pile that moved last, by a move or because one was taken back. Its new words are said by themselves. */
    val moved: Int

    /** One more each time a board opens, or two moves or more are taken back at once. A restart after one move is no more than an undo. */
    val opening: Int

    /** One line about what happened last. [aloud]: it is said by itself. The words about a pile that moved are not, because the pile says them. */
    val line: String
    val aloud: Boolean

    /** Nothing has moved since the board opened. */
    private val fresh: Boolean

    init {
        for (m in moves) ids[sim.apply(m)] = ids[m.cell]
        items = board.stones.indices.mapNotNull { cell ->
            when {
                sim[cell] > 0 -> pile(cell, cell in session.rested)
                cell in board.rock -> thing(cell, "Spire, ${place(cell)}, nothing can skip across it")
                cell == board.ring -> thing(cell, "The ring, empty, ${place(cell)}")
                else -> null
            }
        }
        val opens = before == null || key != before.key || before.moves.size - moves.size > 1 || moves.zip(before.moves).any { (a, b) -> a != b }
        val at = if (opens) NONE else if (moves.size > before.moves.size) sim.last else if (moves.size < before.moves.size) before.moves.last().cell else NONE
        val news = sign?.takeIf { it != before?.sign }?.let { "$it." }
        opening = (before?.opening ?: 0) + if (opens) 1 else 0
        moved = if (at != NONE) ids[at] else if (opens) NONE else before.moved
        fresh = opens || at == NONE && before.fresh
        aloud = opens || news != null || at == NONE && before.aloud
        line = when {
            /* whether a board that was left open is lost is often known a moment later. Then that is added, and the board is still named */
            fresh -> listOfNotNull("Board, ${if (sim.piles() == 1) "1 pile" else "${sim.piles()} piles"}. Bring all stones to one pile${if (board.ring == NONE) "" else " in the ring"}.", sign?.let { "$it." }).joinToString(" ")
            news != null -> news
            at != NONE -> "${stones(sim[at])}, ${place(at)}."
            else -> before.line
        }
    }

    private fun thing(cell: Int, text: String) = Item(cell + board.stones.size, cell, false, text, emptyList(), text)

    private fun pile(cell: Int, rested: Boolean): Item {
        val able = (0..3).map { Move(cell, it) }.filter(sim::legal)
        val moves = able.map { it to "Skip ${WAYS[it.dir]} to a pile of ${sim[sim.land(cell, it.dir)]}, making ${sim.gain(it)}" }
        val text = listOfNotNull(
            "${stones(sim[cell])}, ${place(cell)}",
            "mossy, stays where it is".takeIf { cell == board.root },
            "quartz on top, nothing can land on it".takeIf { cell == sim.white },
            "in the ring".takeIf { cell == board.ring },
            "rested here before".takeIf { rested },
            "cannot move now".takeIf { able.isEmpty() && cell != board.root && !sim.solved() },
        ).joinToString(", ")
        return Item(ids[cell], cell, true, text, moves, if (sim.solved()) null else moves.joinToString(" ") { "${it.second}." }.ifEmpty { text })
    }

    private fun place(cell: Int) = "row ${cell / board.w + 1}, column ${cell % board.w + 1}"

    companion object {
        private val WAYS = listOf("right", "down", "left", "up")

        private fun stones(n: Int) = if (n == 1) "1 stone" else "$n stones"

        /** What is said of a finished board's picture. */
        fun cairn(session: Session): String = "Picture of a cairn of ${stones(session.board.stones.sum())}"
    }
}
