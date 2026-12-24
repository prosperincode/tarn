package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board
import com.prosperincode.tarn.rules.Kind
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.PATH_BOARDS
import com.prosperincode.tarn.rules.Sim
import com.prosperincode.tarn.rules.makeBoard
import kotlin.math.max

/**
 * One player at one board: which board, the moves so far, undo, and saving after every move.
 *
 * Boards have a key: `p0` to `p15` are the path, `d20270104` a daily, `e1` upwards endless, `b1` upwards bonus.
 *
 * Saved: `now` is "key, 1 if finished else 0, then the moves", for example `p5 0 42 200`. The 1 is never read back: a board is
 * finished when its moves solve it. `done.<key>` lists the cells its cairn has rested on, and `keep.<key>` is its [Keepsake].
 * `far` is the highest endless board finished, `bonus` the highest bonus board opened.
 */
class Session(private val store: Store, private val settings: Settings = Settings(store)) {
    lateinit var key: String
        private set
    lateinit var board: Board
        private set
    lateinit var sim: Sim
        private set
    private val hist = ArrayList<Move>()
    private val ready = HashMap<String, Board>()

    val moves: List<Move> get() = hist
    val solved: Boolean get() = sim.solved()

    /** No move is left. The undo button warms, and nothing else happens. */
    val stuck: Boolean get() = hist.isNotEmpty() && sim.stuck()

    init {
        val now = store.get(NOW)?.split(' ').orEmpty()
        val saved = now.firstOrNull()?.takeIf { boardOf(it) != null }
        if (saved == null) start("p0") else start(saved, now.drop(2).map(::readMove))
        /* finished before pictures were kept, or its picture is damaged */
        if (solved && keepsake(key) == null) record()
    }

    fun start(key: String) = start(key, emptyList())

    private fun start(key: String, replay: List<Move?>) {
        board = requireNotNull(ready[key] ?: boardOf(key)) { "no board $key" }
        ready.clear()
        this.key = key
        if (key[0] == Kind.BONUS.code && number(key) > count(BONUS)) store.put(BONUS, number(key).toString())
        sim = Sim(board)
        hist.clear()
        for (m in replay) {
            /* a damaged save may name a cell that is not on the board */
            if (m == null || m !in sim.moves()) break
            sim.apply(m)
            hist += m
        }
        save()
    }

    fun next() = start(after(key))

    /** The board that [next] opens. */
    val following: String get() = after(key)

    /** Takes a [board] that was made ahead on another thread, so opening it does not have to wait for it. */
    fun prepared(key: String, board: Board) {
        ready[key] = board
    }

    /** Makes a legal move and saves it. Returns the cell the pile landed on. */
    fun play(m: Move): Int {
        val to = sim.apply(m)
        hist += m
        if (solved) record()
        save()
        return to
    }

    /** Takes back the last move. Returns it, or null if there is nothing to take back. */
    fun undo(): Move? {
        if (hist.isEmpty()) return null
        val m = hist.removeAt(hist.lastIndex)
        rebuild()
        return m
    }

    /** Takes back every move. */
    fun restart() {
        hist.clear()
        rebuild()
    }

    /** The pitch of every landing so far, for the release to play again. */
    fun landings(): List<Int> {
        val again = Sim(board)
        return hist.map { again.apply(it); again.note }
    }

    /** The picture of a finished board, or null. */
    fun keepsake(key: String): Keepsake? = Keepsake.read(store.get(KEEP + key))

    /** Everything the boards sheet shows. [today] is the date as yyyymmdd. */
    fun album(today: Int): Album {
        val done = store.keys().filter { it.startsWith(DONE) }.map { it.removePrefix(DONE) }.filter { it.drop(1).toIntOrNull() != null }
        fun latest(kind: Kind) = done.filter { it[0] == kind.code }.sortedByDescending(::number)
        val day = "${Kind.DAILY.code}$today"
        return Album(
            finished = done.associateWith(::keepsake),
            days = listOf(day) + latest(Kind.DAILY).filter { it != day }.take(Album.OLDER),
            path = PATH_BOARDS.indices.map { "p$it" },
            endless = listOf("${Kind.ENDLESS.code}${far() + 1}") + latest(Kind.ENDLESS).take(Album.OLDER),
            newBonus = "${Kind.BONUS.code}${count(BONUS) + 1}",
            bonus = (count(BONUS) downTo 1).take(Album.OLDER).map { "${Kind.BONUS.code}$it" },
        )
    }

    /** How many different places this board's cairn has rested, counting every visit. */
    fun waysFound(): Int = ways(key).size

    /** What the finished board says. */
    fun endLine(): String {
        val n = max(1, waysFound())
        val all = board.ends
        return when {
            all == 0 -> if (n > 1) "It has rested in $n places" else "Come back and rest it somewhere else"
            all == 1 -> "The only place it could rest"
            n >= all -> "Every resting place found: $all"
            else -> "Resting places found: $n of $all"
        }
    }

    /* replayed from the start, so what is on screen always matches the rules */
    private fun rebuild() {
        sim = Sim(board)
        hist.forEach(sim::apply)
        save()
    }

    private fun record() {
        val before = ways(key)
        if (sim.way() !in before) store.put(DONE + key, (before + sim.way()).joinToString(" "))
        store.put(KEEP + key, Keepsake(settings.light, gather(board, deal(board, number(key)), hist)[sim.way()]).text)
        if (key[0] == Kind.ENDLESS.code) store.put(FAR, max(far(), number(key)).toString())
    }

    private fun save() = store.put(NOW, (listOf(key, if (solved) "1" else "0") + hist.map { "${it.cell}${it.dir}" }).joinToString(" "))

    private fun ways(key: String): List<Int> = store.get(DONE + key)?.split(' ')?.mapNotNull(String::toIntOrNull).orEmpty()

    private fun far(): Int = count(FAR)

    private fun count(name: String): Int = store.get(name)?.toIntOrNull() ?: 0

    private fun after(key: String): String = when (key[0]) {
        'p' -> if (number(key) + 1 < PATH_BOARDS.size) "p${number(key) + 1}" else "e1"
        'd' -> PATH_BOARDS.indices.firstOrNull { ways("p$it").isEmpty() }?.let { "p$it" } ?: "e${far() + 1}"
        else -> "${key[0]}${number(key) + 1}"
    }

    companion object {
        private const val NOW = "now"
        private const val DONE = "done."
        private const val KEEP = "keep."
        private const val FAR = "far"
        private const val BONUS = "bonus"

        private fun number(key: String) = key.drop(1).toInt()

        private fun readMove(s: String): Move? {
            val cell = s.dropLast(1).toIntOrNull() ?: return null
            val dir = s.last().digitToIntOrNull() ?: return null
            return Move(cell, dir)
        }

        /** The board with this key, or null if there is none. Making a daily, endless or bonus board takes a moment. */
        fun boardOf(key: String): Board? {
            val n = key.drop(1).toIntOrNull()?.takeIf { it >= 0 } ?: return null
            if (key[0] == 'p') return PATH_BOARDS.getOrNull(n)
            return Kind.entries.firstOrNull { it.code == key[0] }?.let { makeBoard(it, n) }
        }
    }
}

/** The boards sheet, as keys of boards. */
class Album(
    /** Every finished board, with its picture if there is one. */
    val finished: Map<String, Keepsake?>,
    /** Today's board, then the latest finished ones. */
    val days: List<String>,
    val path: List<String>,
    /** A new one, then the highest finished ones. */
    val endless: List<String>,
    val newBonus: String,
    /** The latest that were opened. */
    val bonus: List<String>,
) {
    companion object {
        /** How many earlier boards of one kind are shown. */
        const val OLDER = 11
    }
}
