package com.prosperincode.tarn.rules

import com.prosperincode.tarn.rules.Board.Companion.NONE

/**
 * What can still become of a position. It only answers questions: it changes nothing and keeps nothing.
 *
 * An answer can take thousands of positions, so never ask on the main thread. `goOn` is asked every 64 positions, and the work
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
     * changes the list of moves, or null if the board has none. [spires] is the same for each spire alone, in the order of the board.
     *
     * @property ends the cells where the cairn can rest, sorted
     * @property positions how many can be reached
     * @property crossed the empty cells some move skips across, sorted. A spire would be in the way there
     * @property full false if it gave up, and then the rest is only what was seen so far
     */
    data class Chart(
        val ends: List<Int>, val positions: Int, val rock: Double?, val root: Double?, val white: Double?, val spires: List<Double>,
        val crossed: List<Int>, val full: Boolean,
    )

    /** Can this position still be finished? */
    fun canFinish(from: Sim, cap: Int = CAP, goOn: () -> Boolean = { true }): Boolean? = ask(from, cap, goOn).can

    fun ask(from: Sim, cap: Int = CAP, goOn: () -> Boolean = { true }): Answer {
        var can = false
        val walk = walk(from, cap, goOn) { s -> s.solved().also { can = it } }
        return Answer(if (can) true else if (walk.all) false else null, walk.looked)
    }

    fun chart(board: Board, cap: Int = 200_000, goOn: () -> Boolean = { true }): Chart {
        val size = board.stones.size
        val spire = IntArray(size) { board.rock.indexOf(it) }
        val empty = BooleanArray(size) { board.stones[it] == 0 }
        val ends = BooleanArray(size)
        val crossed = BooleanArray(size)
        val alone = IntArray(board.rock.size)
        /* the last position in which each spire was felt, so that it counts once in each */
        val seen = IntArray(board.rock.size)
        var open = 0
        var rocks = 0
        var roots = 0
        var whites = 0
        /* a piece only ever forbids moves. So it is enough to find one move that this piece alone forbids */
        fun feel(s: Sim) {
            var rock = false
            var root = false
            var white = false
            for (i in 0 until size) {
                val q = s[i]
                if (q == 0) continue
                for (d in 0..3) {
                    val x = i % board.w + DX[d] * q
                    val y = i / board.w + DY[d] * q
                    if (x < 0 || y < 0 || x >= board.w || y >= board.h || s[y * board.w + x] == 0) continue
                    val step = DX[d] + DY[d] * board.w
                    val moss = i == board.root
                    val quartz = y * board.w + x == s.white
                    var shut = 0
                    var by = -1
                    for (k in 1 until q) if (spire[i + step * k] >= 0) {
                        shut++
                        by = spire[i + step * k]
                    }
                    if ((if (moss) 1 else 0) + (if (quartz) 1 else 0) + (if (shut > 0) 1 else 0) > 1) continue
                    if (shut > 0) {
                        rock = true
                        if (shut == 1 && seen[by] != open) {
                            seen[by] = open
                            alone[by]++
                        }
                    } else if (moss) root = true
                    else if (quartz) white = true
                    else for (k in 1 until q) if (empty[i + step * k]) crossed[i + step * k] = true
                }
            }
            if (rock) rocks++
            if (root) roots++
            if (white) whites++
        }
        val walk = walk(Sim(board), cap, goOn) { s ->
            if (s.solved()) ends[s.way()] = true
            else {
                open++
                feel(s)
            }
            false
        }
        fun part(felt: Int) = felt.toDouble() / maxOf(1, open)
        fun cells(at: BooleanArray) = at.indices.filter { at[it] }
        return Chart(
            cells(ends), walk.looked,
            if (board.rock.isEmpty()) null else part(rocks), if (board.root == NONE) null else part(roots), if (board.white == NONE) null else part(whites),
            alone.map(::part), cells(crossed), walk.all,
        )
    }

    /** @property all nothing was left unvisited */
    private class Walk(val looked: Int, val all: Boolean)

    /**
     * Visits the positions that can be reached from [from], each once, deep first, moves in the order of [Sim.moves]. With a limit
     * the order decides the answer, so it must stay the same as in outlook.js. It has its own list of what is left to do, so a deep
     * board cannot overflow a thread's stack. [look] returns true to stop. It is given the same [Sim] every time.
     *
     * Positions are kept as the two numbers of [Sim.key]: with an object for each, a phone spent its time collecting them.
     */
    private inline fun walk(from: Sim, cap: Int, goOn: () -> Boolean, look: (Sim) -> Boolean): Walk {
        val seen = Seen()
        val todo = Todo()
        from.key().let { todo.add(it.a, it.b) }
        val s = from.copy()
        while (todo.size > 0) {
            val a = todo.a
            val b = todo.b
            todo.drop()
            if (seen.has(a, b)) continue
            if (seen.size >= cap || (seen.size % 64 == 0 && !goOn())) return Walk(seen.size, all = false)
            seen.add(a, b)
            s.load(a, b)
            if (look(s)) return Walk(seen.size, all = false)
            /* the last move first, so that the first one is taken up next */
            for (i in s.size - 1 downTo 0) if (s[i] != 0) for (d in 3 downTo 0) {
                val to = s.land(i, d)
                if (to == NONE) continue
                val q = s[i].toLong()
                var x = a
                var y = b
                if (i < 16) x -= q shl 4 * i else y -= q shl 4 * i - 59
                if (to < 16) x += q shl 4 * to else y += q shl 4 * to - 59
                /* the quartz goes along with its pile */
                if (i == s.white) y += to - i
                todo.add(x, y)
            }
        }
        return Walk(seen.size, all = true)
    }

    /** What is left to do. The next one is [a] and [b]. */
    private class Todo {
        private var all = LongArray(512)
        var size = 0
            private set
        val a: Long get() = all[2 * size - 2]
        val b: Long get() = all[2 * size - 1]

        fun add(a: Long, b: Long) {
            if (2 * size == all.size) all = all.copyOf(2 * all.size)
            all[2 * size] = a
            all[2 * size + 1] = b
            size++
        }

        fun drop() {
            size--
        }
    }

    /** The positions that were visited. A place where both numbers are 0 is free: every position has stones. */
    private class Seen {
        private var all = LongArray(2 * 1024)
        var size = 0
            private set

        /** Where this position is, or where it would go. */
        private fun at(a: Long, b: Long): Int {
            val mask = all.size / 2 - 1
            val h = (a * -0x61c8864680b583ebL xor b) * -0x4b47d0c5a1a6a94dL
            var i = (h ushr 32).toInt() and mask
            while ((all[2 * i] != a || all[2 * i + 1] != b) && (all[2 * i] != 0L || all[2 * i + 1] != 0L)) i = i + 1 and mask
            return 2 * i
        }

        fun has(a: Long, b: Long): Boolean = at(a, b).let { all[it] == a && all[it + 1] == b }

        fun add(a: Long, b: Long) {
            if (4 * size >= all.size) {
                val old = all
                all = LongArray(2 * old.size)
                for (i in old.indices step 2) if (old[i] != 0L || old[i + 1] != 0L) put(old[i], old[i + 1])
            }
            put(a, b)
            size++
        }

        private fun put(a: Long, b: Long) {
            val i = at(a, b)
            all[i] = a
            all[i + 1] = b
        }
    }
}
