package com.prosperincode.tarn.rules

import com.prosperincode.tarn.rules.Board.Companion.NONE
import kotlin.math.min

/** Boards made from a number. [code] is the first letter of the board's key, as in `d20270104`. */
enum class Kind(val code: Char, internal val recipeSeed: Long, internal val boardSeed: Long) {
    DAILY('d', 5, 0),
    ENDLESS('e', 70_001, 900_007),
    BONUS('b', 900_001, 5_000_011),
}

/** How much work a board may be, counted in positions and not in time, so that a slow phone stops at the same place as a fast one. */
private object Limit {
    const val TRIES = 24

    /** Positions a chart may look at. */
    const val ONE = 20_000

    /** Positions for one board, over all its tries. */
    const val ALL = 60_000

    /** Positions in which a new answer must be found when a spire has closed the old one. */
    const val SOLVE = 1_000

    /** The share of positions in which a piece must change the moves. */
    const val FELT = 0.1
}

internal class Recipe(val n: Int, val root: Boolean = false, val white: Boolean = false, val rock: Int = 0)

/** Endless boards grow from 7 or 8 stones to 11, and every fifth is an easy one. */
private fun size(kind: Kind, n: Int): Int = when {
    kind == Kind.DAILY -> 8 + n % 3
    kind == Kind.BONUS -> size(Kind.ENDLESS, 19 + n)
    n % 5 == 0 || n <= 10 -> 7 + n % 2
    n <= 20 -> 8 + n % 2
    n <= 30 -> 8 + n % 3
    else -> 9 + n % 3
}

/** Spires leave so much open that a larger board could not be charted. */
private fun recipe(kind: Kind, n: Int): Recipe {
    val stones = size(kind, n)
    return when (Rng(n * 17L + kind.recipeSeed).int(0, 5)) {
        1 -> Recipe(stones, root = true)
        2 -> Recipe(stones, white = true)
        3 -> Recipe(min(9, stones), rock = 3)
        4 -> Recipe(min(10, stones), white = true, rock = 2)
        else -> Recipe(stones)
    }
}

/**
 * The board for [kind] number [n], or null if [goOn] said no, which is asked now and then. For the daily, [n] is the date as yyyymmdd.
 * It can take a second or more on a slow phone, so never on the main thread. maker.js has the same.
 */
fun makeBoard(kind: Kind, n: Int, goOn: () -> Boolean = { true }): Board? = Maker(kind, n, goOn).make()

/**
 * In this order, cheapest first: always building the tallest pile fails, the chart is complete, every piece changes the moves often
 * enough, and without moss the cairn has two places to rest or more. The first board that passes everything is taken, or else the one
 * with most places among those that pass all but the last.
 */
private class Maker(kind: Kind, n: Int, private val ask: () -> Boolean) {
    private val want = recipe(kind, n)
    private val first = n * 101L + kind.boardSeed
    private var left = Limit.ALL
    private var stopped = false

    /** Once no, always no. */
    private val goOn = { if (!stopped) stopped = !ask(); !stopped }

    private fun seed(q: Int) = first + q * 7919L

    /* a chart that was put down looks like one that is too large, so a board found after that may be another one */
    fun make(): Board? = found().takeIf { !stopped }

    private fun found(): Board? {
        var best: Board? = null
        /* the best one without the spires it should have had */
        var spare: Board? = null
        for (q in 0 until Limit.TRIES) {
            if (left <= 0) break
            if (!goOn()) return null
            val b = unplay(seed(q), want)?.let(::trim)?.takeIf { !easy(it) } ?: continue
            val c = chart(b)
            /* a spire never adds a place to rest */
            if (!c.full || !felt(c) || c.ends.size <= (best?.ends ?: 0)) continue
            var got = b.copy(ends = c.ends.size)
            if (want.rock > 0) {
                if (c.ends.size > (spare?.ends ?: 0)) spare = got
                got = spires(b, c, Rng(seed(q) + 31))?.takeIf { !easy(it) } ?: continue
            }
            if (want.root || got.ends > 1) return got
            if (got.ends > (best?.ends ?: 0)) best = got
        }
        if (!goOn()) return null
        return best ?: spare ?: uncounted()
    }

    /** No work was left to count its places. */
    private fun uncounted(): Board? {
        var last: Board? = null
        for (q in 0 until Limit.TRIES) {
            last = unplay(seed(q), Recipe(want.n))?.let(::trim) ?: continue
            if (!easy(last)) break
        }
        return last
    }

    private fun chart(b: Board) = Outlook.chart(b, min(Limit.ONE, left), goOn).also { left -= it.positions }

    private fun felt(c: Outlook.Chart) = (listOfNotNull(c.root, c.white) + c.spires).all { it >= Limit.FELT }

    /** Stands spires in the way, one at a time, four places tried for each. Fewer than wanted is fine, none is not. */
    private fun spires(plain: Board, plainChart: Outlook.Chart, r: Rng): Board? {
        var b = plain
        var c = plainChart
        val places = r.shuffle(c.crossed.toMutableList())
        repeat(want.rock) {
            var tries = 0
            while (tries < 4 && places.isNotEmpty()) {
                val at = places.removeAt(places.lastIndex)
                /* no pile gets this far any more, since an earlier spire */
                if (at !in c.crossed) continue
                tries++
                val more = b.copy(rock = b.rock + at)
                val seen = chart(more)
                if (!seen.full || seen.ends.isEmpty() || !felt(seen)) continue
                b = more
                c = seen
                break
            }
        }
        if (b.rock.isEmpty()) return null
        if (!b.answered()) {
            val a = solve(Sim(b), min(Limit.SOLVE, left))
            left -= a.looked
            b = b.copy(sol = a.sol ?: return null)
        }
        return b.copy(ends = c.ends.size)
    }
}

/** Always building the tallest pile finishes the board. */
private fun easy(b: Board): Boolean = (0 until 6).any { greedyWins(b, Rng(it + 3L)) }

private fun greedyWins(b: Board, rng: Rng): Boolean {
    val s = Sim(b)
    while (true) {
        val moves = s.moves()
        if (moves.isEmpty() || s.solved()) return s.solved()
        val best = moves.maxOf(s::gain)
        s.apply(rng.pick(moves.filter { s.gain(it) == best }))
    }
}

/**
 * Un-plays a finished cairn: lifts the top k stones off and puts them k places away, so the board can always be solved.
 * The order of the random calls decides the board. Do not move them.
 */
private fun unplay(seed: Long, o: Recipe): Board? {
    val r = Rng(seed)
    val w = 5
    val h = 6
    val cells = w * h
    repeat(500) {
        val end = r.int(0, cells)
        val c = IntArray(cells)
        c[end] = o.n
        val sol = ArrayDeque<Move>()
        var white = if (o.white) end else NONE
        var fail = 0
        while (c.any { it > 1 } && fail < 260) {
            val i = r.int(0, cells)
            if (c[i] < 2) {
                fail++
                continue
            }
            val k = r.int(1, min(c[i] - 1, 5) + 1)
            val d = r.int(0, 4)
            val x = i % w - DX[d] * k
            val y = i / w - DY[d] * k
            val j = y * w + x
            if (x < 0 || y < 0 || x >= w || y >= h || c[j] != 0) {
                fail++
                continue
            }
            c[j] = k
            c[i] -= k
            if (white == i) white = j
            sol.addFirst(Move(j, d))
        }
        if (c.any { it > 1 }) return@repeat
        val b = Board(w, h, c.toList(), sol.toList(), root = if (o.root) end else NONE, white = white)
        if (b.answered()) return b
    }
    return null
}

/** A pile can only land where stones already stand, so empty outer rows and columns change nothing: cut them off. */
private fun trim(b: Board): Board {
    val used = b.stones.indices.filter { b.stones[it] != 0 }
    val xs = used.minOf { it % b.w }..used.maxOf { it % b.w }
    val ys = used.minOf { it / b.w }..used.maxOf { it / b.w }
    val w = xs.last - xs.first + 1
    fun to(i: Int) = if (i == NONE) NONE else (i / b.w - ys.first) * w + i % b.w - xs.first
    return b.copy(
        w = w,
        h = ys.last - ys.first + 1,
        stones = ys.flatMap { y -> xs.map { x -> b.stones[y * b.w + x] } },
        sol = b.sol.map { Move(to(it.cell), it.dir) },
        rock = b.rock.filter { it % b.w in xs && it / b.w in ys }.map(::to),
        root = to(b.root),
        white = to(b.white),
        ring = to(b.ring),
    )
}
