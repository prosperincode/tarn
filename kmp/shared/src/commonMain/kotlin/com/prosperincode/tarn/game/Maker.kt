package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board

/**
 * Sees to it that a board is there before it is opened. Making one can take a second or more on a slow phone, so [elsewhere] makes it on
 * another thread, and gives it back on this one, the main thread. Null if there is no such board.
 *
 * @param tell hears which board the player waits for, or null, whenever that changes
 */
class Maker(private val session: Session, private val elsewhere: (key: String, there: (Board?) -> Unit) -> Unit, private val tell: (String?) -> Unit = {}) {
    /** Boards that are being made, so that none is made twice. */
    private val going = HashSet<String>()

    /** The boards the player is likely to ask for next, made one after another. [turn] is the one that is being made. */
    private var likely = emptyList<String>()
    private var turn: String? = null
    private var open: (() -> Unit)? = null

    /** The board the player waits for. */
    var wanted: String? = null
        private set(key) {
            if (field == key) return
            field = key
            tell(key)
        }

    /** Makes these before anybody asks. A board the player waits for does not wait for them. */
    fun ahead(keys: List<String>) {
        likely = keys
        if (turn == null) next()
    }

    /** Runs [open] at once if the board with this [key] is there, and otherwise as soon as it is. While the player waits for one, asking again changes nothing. */
    fun open(key: String, open: () -> Unit) {
        if (wanted != null) return
        if (session.ready(key)) return open()
        wanted = key
        this.open = open
        make(key)
    }

    /** The player no longer waits. The board is still made to the end, and is there the next time. */
    fun forget() {
        open = null
        wanted = null
    }

    private fun next() {
        turn = likely.firstOrNull { !session.ready(it) && it !in going }?.also(::make)
    }

    private fun make(key: String) {
        if (!going.add(key)) return
        elsewhere(key) { board ->
            going -= key
            if (board != null) session.prepared(key, board)
            /* one that cannot be made is not asked for again and again */
            else likely = likely - key
            if (turn == key) next()
            if (wanted == key) {
                val go = open
                forget()
                if (board != null) go?.invoke()
            }
        }
    }
}
