package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board
import com.prosperincode.tarn.rules.Kind
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.PATH
import com.prosperincode.tarn.rules.PathBoard
import com.prosperincode.tarn.rules.Sim
import com.prosperincode.tarn.rules.makeBoard
import kotlin.math.max

/**
 * One player at one board: which board, the moves so far, undo, and saving after every move.
 *
 * Boards have a key: `p101` is on the path, `d20270104` a daily, `e1` upwards endless, `b1` upwards bonus. Where a board of the path stands
 * is told by the list and never by its key, so boards can be put in and taken out, and what was found stays with its board.
 *
 * Saved: `now` is "key, 1 if finished else 0, then the moves", for example `p103 0 20 32`. The 1 is never read back: a board is
 * finished when its moves solve it. A made board stands whole before the moves, see [Board.text], so that opening the app never has to
 * make it. `done.<key>` lists the cells its cairn has rested on, and `keep.<key>` is its [Keepsake].
 * `far` is the highest endless board finished. What was opened besides is in [Offers].
 *
 * Making a daily, endless or bonus board can take a second or more on a slow phone. So whoever runs this on the main thread asks [ready]
 * before opening one, and hands it over with [prepared].
 *
 * @param saved the board of [unmade], made on another thread
 * @param path the path, in the order in which it is played
 * @param make makes a board that nobody handed over
 * @param offers says whether everything is open. By itself it knows no payment and no ads
 */
class Session(
    private val store: Store,
    private val settings: Settings = Settings(store),
    saved: Board? = null,
    private val path: List<PathBoard> = PATH,
    private val make: (String) -> Board? = { boardOf(it, path) },
    private val offers: Offers = Offers(store, settings, paid = store),
) {
    lateinit var key: String
        private set
    lateinit var board: Board
        private set
    lateinit var sim: Sim
        private set
    private val hist = ArrayList<Move>()

    /**
     * The places where the cairn of this board has rested, to be marked when it is played again. Asked once, when it opens, so that none comes
     * while it is played. Where it can only rest in one place a mark would say nothing. A pile only lands on stones, so it never rests where none
     * stood at first: that comes from a damaged save.
     */
    var rested: List<Int> = emptyList()
        private set

    /** The open board was finished before, and has its picture. */
    private var kept = false

    /** A move was made on the open board since it was opened. */
    private var moved = false

    /** The open board was finished just now, by a move. It did not only come back on its picture. */
    val finishedNow: Boolean get() = moved && solved

    /** How many different boards had a picture when the open one was opened. Looks through everything that is saved. */
    val finishedBefore: Int get() = store.keys().count { it.startsWith(KEEP) && it != KEEP + key } + if (kept) 1 else 0

    /** Boards that are there already, the open one among them. */
    private val made = HashMap<String, Board>()

    val moves: List<Move> get() = hist
    val solved: Boolean get() = sim.solved()

    /** Which of the five shores the open board is on, 1 to 5. Everything that is not on the path is on the first. */
    val shore: Int get() = path.firstOrNull { it.key == key }?.shore ?: 1

    /** No move is left. The undo button warms, and nothing else happens. */
    val stuck: Boolean get() = hist.isNotEmpty() && sim.stuck()

    init {
        val now = Now.read(store, path)
        if (now == null) start(path.first().key)
        else {
            (saved ?: now.board)?.let { made[now.key] = it }
            start(now.key, now.moves)
        }
        /* finished before pictures were kept, or its picture is damaged */
        if (solved && keepsake(key) == null) record()
    }

    fun start(key: String) = start(key, emptyList())

    private fun start(key: String, replay: List<Move?>) {
        board = made.getOrPut(key) { requireNotNull(make(key)) { "no board $key" } }
        this.key = key
        rested = if (board.ends == 1) emptyList() else ways(key).let { found -> board.stones.indices.filter { board.stones[it] > 0 && it in found } }
        kept = store.get(KEEP + key) != null
        moved = false
        offers.opened(bonus = if (key[0] == Kind.BONUS.code) number(key) else null)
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

    /** The board that "Next" opens. */
    val following: String get() = after(key)

    /** This is one of the first two boards of the path, which show the next move by themselves. */
    val hinted: Boolean get() = key == path[0].key || key == path[1].key

    /** Opening the board with this key makes nothing. */
    fun ready(key: String): Boolean = key[0] == 'p' || key in made

    /** Takes a [board] that was made on another thread, so opening it does not have to wait for it. */
    fun prepared(key: String, board: Board) {
        made[key] = board
    }

    /** Makes a legal move and saves it. Returns the cell the pile landed on. */
    fun play(m: Move): Int {
        val to = sim.apply(m)
        hist += m
        moved = true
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

    /** Everything the boards sheet and the pages behind it show. [today] is the date as yyyymmdd. */
    fun album(today: Int): Album {
        val done = store.keys().filter { it.startsWith(DONE) }.map { it.removePrefix(DONE) }.filterTo(HashSet()) { (it.drop(1).toIntOrNull() ?: -1) >= 0 }
        return Album(today, done, Shore.all(path, done, key), far(), offers.bonus, ::spoken)
    }

    /* how many places there are is only said of the path, where it is known without making the board */
    private fun spoken(key: String): String {
        val n = max(1, ways(key).size)
        val all = path.firstOrNull { it.key == key }?.board?.ends ?: 0
        return when {
            all == 0 -> ", finished, $n resting place${if (n > 1) "s" else ""} found"
            n >= all -> ", finished, every resting place found"
            else -> ", finished, $n of $all resting places found"
        }
    }

    /** How many different places this board's cairn has rested, counting every visit. */
    fun waysFound(): Int = ways(key).size

    /** What the finished board says. */
    fun endLine(): String {
        val n = max(1, waysFound())
        val all = board.ends
        return when {
            /* nobody has counted them, so only what was found is said */
            all == 0 -> "Resting places found: $n"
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
        store.put(KEEP + key, Keepsake(settings.light, gather(board, deal(board, number(key)), hist)[sim.way()], shore).text)
        if (key[0] == Kind.ENDLESS.code) store.put(FAR, max(far(), number(key)).toString())
    }

    private fun save() = store.put(NOW, (listOfNotNull(key, if (solved) "1" else "0", board.text.takeIf { key[0] != 'p' }) + hist.map { it.text }).joinToString(" "))

    private fun ways(key: String): List<Int> = store.get(DONE + key)?.split(' ')?.mapNotNull(String::toIntOrNull).orEmpty()

    private fun far(): Int = store.get(FAR)?.toIntOrNull() ?: 0

    private fun after(key: String): String = when {
        key[0] == 'p' -> path.getOrNull(path.indexOfFirst { it.key == key } + 1)?.key ?: "e1"
        /* one ad opens one bonus board, so the next one does not follow by itself */
        kind(key) == Kind.DAILY || kind(key) == Kind.BONUS && !offers.everything -> path.firstOrNull { ways(it.key).isEmpty() }?.key ?: "e${far() + 1}"
        else -> "${key[0]}${number(key) + 1}"
    }

    companion object {
        private const val NOW = "now"
        private const val DONE = "done."
        private const val KEEP = "keep."
        private const val FAR = "far"

        private fun number(key: String) = key.drop(1).toInt()

        private fun kind(key: String) = Kind.entries.firstOrNull { it.code == key[0] }

        /** A board with this key exists. */
        private fun known(key: String, path: List<PathBoard>): Boolean {
            if (path.any { it.key == key }) return true
            val n = key.drop(1).toIntOrNull() ?: return false
            return n >= 0 && kind(key) != null
        }

        /** The board with this key, or null if there is none. Making a daily, endless or bonus board takes a while: never on the main thread. */
        fun boardOf(key: String, path: List<PathBoard> = PATH): Board? {
            if (!known(key, path)) return null
            return kind(key)?.let { makeBoard(it, number(key)) } ?: path.first { it.key == key }.board
        }

        /**
         * The key of the board that was left open, if it has to be made before the game can open, or null. Only when its save is damaged,
         * or comes from somewhere else.
         */
        fun unmade(store: Store, path: List<PathBoard> = PATH): String? = Now.read(store, path)?.takeIf { it.key[0] != 'p' && it.board == null }?.key
    }

    /** What was open when the app was closed. A damaged save may hold anything, so a [moves] entry can be null. */
    private class Now(val key: String, val board: Board?, val moves: List<Move?>) {
        companion object {
            fun read(store: Store, path: List<PathBoard>): Now? {
                val part = store.get(NOW)?.split(' ').orEmpty()
                val key = part.firstOrNull()?.takeIf { known(it, path) } ?: return null
                val whole = part.getOrNull(2)?.takeIf { ';' in it && key[0] != 'p' }
                return Now(key, whole?.let(Board::read), part.drop(if (whole == null) 2 else 3).map(Move::read))
            }
        }
    }
}
