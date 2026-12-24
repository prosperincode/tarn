package com.prosperincode.tarn.rules

import com.prosperincode.tarn.rules.Board.Companion.NONE

/**
 * What can still become of a position. It only answers questions: it changes nothing and keeps nothing.
 *
 * An answer can take thousands of positions, so never ask on the main thread. `goOn` is asked every 256 positions, and the work
 * stops when it says no. [Sim] changes with every move, so another thread must be given a [Sim.copy], made before it starts.
 */
object Outlook {
    /** How many positions are looked at before giving up. outlook.js has the same number. */
    const val CAP = 20_000

    /**
     * @property can null when it gave up before it knew. Treat that as "it can": a wrong "lost" would be a lie
     * @property looked how many positions that took
     */
    class Answer(val can: Boolean?, val looked: Int)

    /**
     * Everything that can happen on a board.
     *
     * [rock], [root] and [white] are the share of unfinished positions in which taking the spires, the moss or the quartz away
     * changes the list of moves, or null if the board has none.
     *
     * @property ends the cells where the cairn can rest, sorted
     * @property positions how many can be reached
     * @property full false if it gave up, and then the rest is only what was seen so far
     */
    data class Chart(val ends: List<Int>, val positions: Int, val rock: Double?, val root: Double?, val white: Double?, val full: Boolean)

    /** Can this position still be finished? */
    fun canFinish(from: Sim, cap: Int = CAP, goOn: () -> Boolean = { true }): Boolean? = ask(from, cap, goOn).can

    fun ask(from: Sim, cap: Int = CAP, goOn: () -> Boolean = { true }): Answer {
        var can = false
        val walk = walk(from, cap, goOn) { s -> s.solved().also { can = it } }
        return Answer(if (can) true else if (walk.all) false else null, walk.looked)
    }

    fun chart(board: Board, cap: Int = 200_000, goOn: () -> Boolean = { true }): Chart {
        val ends = HashSet<Int>()
        var open = 0
        var rock = 0
        var root = 0
        var white = 0
        val walk = walk(Sim(board), cap, goOn) { s ->
            if (s.solved()) ends += s.way()
            else {
                open++
                val now = s.moves()
                val here = board.copy(stones = s.stones(), white = s.white)
                if (board.rock.isNotEmpty() && Sim(here.copy(rock = emptyList())).moves() != now) rock++
                if (board.root != NONE && Sim(here.copy(root = NONE)).moves() != now) root++
                if (board.white != NONE && Sim(here.copy(white = NONE)).moves() != now) white++
            }
            false
        }
        fun share(has: Boolean, felt: Int) = if (has) felt.toDouble() / maxOf(1, open) else null
        return Chart(
            ends.sorted(), walk.looked,
            share(board.rock.isNotEmpty(), rock), share(board.root != NONE, root), share(board.white != NONE, white),
            walk.all,
        )
    }

    /** @property all nothing was left unvisited */
    private class Walk(val looked: Int, val all: Boolean)

    /**
     * Visits the positions that can be reached from [from], each once, deep first, moves in the order of [Sim.moves]. With a limit
     * the order decides the answer, so it must stay the same as in outlook.js. It has its own list of what is left to do, so a deep
     * board cannot overflow a thread's stack. [look] returns true to stop.
     */
    private inline fun walk(from: Sim, cap: Int, goOn: () -> Boolean, look: (Sim) -> Boolean): Walk {
        val seen = HashSet<Sim.Key>()
        val todo = arrayListOf(from)
        while (todo.isNotEmpty()) {
            val s = todo.removeAt(todo.lastIndex)
            val key = s.key()
            if (key in seen) continue
            if (seen.size >= cap || (seen.size % 256 == 0 && !goOn())) return Walk(seen.size, all = false)
            seen += key
            if (look(s)) return Walk(seen.size, all = false)
            val moves = s.moves()
            for (i in moves.indices.reversed()) todo += s.copy().also { it.apply(moves[i]) }
        }
        return Walk(seen.size, all = true)
    }
}
