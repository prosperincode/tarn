package com.prosperincode.tarn.rules

import com.prosperincode.tarn.rules.Board.Companion.NONE
import kotlin.math.min

/** Boards made from a number. [code] is the first letter of the board's key, as in `d20270104`. */
enum class Kind(val code: Char, internal val recipeSeed: Long, internal val boardSeed: Long) {
    DAILY('d', 5, 0),
    ENDLESS('e', 70_001, 900_007),
    BONUS('b', 900_001, 5_000_011),
}

internal class Recipe(val n: Int, val root: Boolean = false, val white: Boolean = false, val rock: Int = 0)

/**
 * The board for [kind] number [n]. For the daily, [n] is the date as yyyymmdd.
 * Takes the first board on which always building the biggest pile does not work.
 */
fun makeBoard(kind: Kind, n: Int): Board? {
    val stones = if (kind == Kind.DAILY) 9 + n % 3 else min(13, 7 + (n * 3L % 5).toInt() + min(2, n / 8))
    val recipe = when (Rng(n * 17L + kind.recipeSeed).int(0, 5)) {
        1 -> Recipe(stones, root = true)
        2 -> Recipe(stones, white = true)
        3 -> Recipe(stones, rock = 3)
        4 -> Recipe(stones, white = true, rock = 2)
        else -> Recipe(stones)
    }
    var last: Board? = null
    for (q in 0 until 40) {
        val b = unplay(n * 101L + q * 7919L + kind.boardSeed, recipe) ?: continue
        last = b
        if ((0 until 6).none { greedyWins(b, Rng(it + 3L)) }) break
    }
    return last?.let(::trim)
}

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
        val crossed = HashSet<Int>()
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
            for (q in 1 until k) crossed += j + (DX[d] + DY[d] * w) * q
        }
        if (c.any { it > 1 }) return@repeat
        val rock = if (o.rock == 0) emptyList()
        else r.shuffle(c.indices.filterTo(ArrayList()) { c[it] == 0 && it !in crossed }).take(o.rock)
        val b = Board(w, h, c.toList(), sol.toList(), rock, if (o.root) end else NONE, white)
        val s = Sim(b)
        if (sol.all { m -> s.legal(m).also { if (it) s.apply(m) } } && s.solved()) return b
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
