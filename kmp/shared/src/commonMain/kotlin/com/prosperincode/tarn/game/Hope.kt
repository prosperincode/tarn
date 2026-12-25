package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.Sim

/**
 * Looks for the answer to one question: can this position still be finished? It may answer at once, later or never, but always on the
 * thread that runs the [Stage]. `null` when it does not know. A newer question takes the place of the one before, which then needs
 * no answer.
 */
fun interface Oracle {
    fun ask(from: Sim, answer: (Boolean?) -> Unit)
}

/**
 * Whether the open board can still be finished, as far as anybody can tell. The rules never wait for it, and a late answer changes
 * nothing but the light and the ring round undo. It is worked out again whenever a board is opened, and never saved.
 *
 * kit.js has the same.
 */
internal class Hope(private val session: Session, private val oracle: Oracle, private val changed: () -> Unit) {
    /** After this many moves it could still be finished. Not known counts as true: a wrong "lost" would be a lie. */
    private var sure = 0

    /** How many moves had been made when it could first not be finished any more, or 0. */
    var lostAt = 0
        private set

    /** The player went on after that, and has not come back to a position that can be finished. */
    var vain = false
        private set

    /** The position that is being looked at, by its number of moves, or 0. */
    private var asked = 0

    /** When each move was made. */
    private val sent = ArrayList<Float>()

    /** A board was opened, perhaps with moves already made. */
    fun open(time: Float) {
        sure = 0
        lostAt = 0
        vain = false
        asked = 0
        sent.clear()
        repeat(session.moves.size) { sent += time }
        wonder()
    }

    fun moved(time: Float) {
        sent += time
        if (lostAt > 0) vain = true
        wonder()
    }

    /** Moves were taken back. */
    fun back() {
        val n = session.moves.size
        while (sent.size > n) sent.removeAt(sent.lastIndex)
        sure = minOf(sure, n)
        if (asked > n) asked = 0
        if (lostAt > n) {
            lostAt = 0
            vain = false
        }
        wonder()
    }

    /**
     * How many moves the light may count at [time]: those after which the board can still be finished, and those that have waited too
     * long for an answer.
     */
    fun lit(time: Float): Int {
        val n = session.moves.size
        if (session.solved) return n
        if (lostAt > 0) return lostAt - 1
        var k = sure
        while (k < n && time - sent[k] >= WAIT) k++
        return k
    }

    /** Asks about the first position nobody has looked at. Not about a lost board, which stays lost, and not about a finished one. */
    private fun wonder() {
        val n = sure + 1
        if (lostAt > 0 || session.solved || n > session.moves.size || n == asked) return
        asked = n
        val key = session.key
        val moves = session.moves.take(n)
        oracle.ask(Sim(session.board).also { moves.forEach(it::apply) }) { can -> hear(key, moves, can) }
    }

    /** An answer about moves that have changed is thrown away. */
    private fun hear(key: String, moves: List<Move>, can: Boolean?) {
        val n = moves.size
        if (lostAt > 0 || key != session.key || n != sure + 1 || n > session.moves.size || moves != session.moves.subList(0, n)) return
        if (can == false) {
            lostAt = n
            vain = session.moves.size > n
        } else sure = n
        changed()
        wonder()
    }

    private companion object {
        /** Seconds the light waits for the answer to a move. */
        const val WAIT = 0.5f
    }
}
