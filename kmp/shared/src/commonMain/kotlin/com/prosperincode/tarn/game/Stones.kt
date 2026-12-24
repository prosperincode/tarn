package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.Rng
import com.prosperincode.tarn.rules.Sim

/** What a stone is made of. */
enum class Kind { PLAIN, QUARTZ, MOSS }

/** One pebble. It keeps its looks for the whole board. Sizes are in cells. */
class Stone(val id: Int, val kind: Kind, val size: Float, val dx: Float) {
    /** Half its width. */
    val across: Float

    /** Half its height. */
    val tall: Float

    /** How far it is turned, in radians. */
    val turn: Float

    init {
        val r = Rng(id * 13L + 3)
        val flat = when (kind) {
            Kind.QUARTZ -> 0.92f
            Kind.MOSS -> 0.44f
            Kind.PLAIN -> r.between(0.345, 0.43)
        }
        turn = if (kind == Kind.QUARTZ) 0f else r.between(-0.07, 0.07)
        across = 0.45f * size * when (kind) {
            Kind.QUARTZ -> 0.68f
            Kind.MOSS -> 1.04f
            Kind.PLAIN -> r.between(0.95, 1.05)
        }
        tall = across * flat
    }
}

/* mossy and quartz stones skip their random numbers, but nothing else uses that generator, so only a stone's own order matters */
private fun Rng.between(a: Double, b: Double) = (a + next() * (b - a)).toFloat()

/** Height of the top of a pile above the water, in cells. */
fun List<Stone>.height(): Float {
    var up = 0f
    for (i in indices) up += ((if (i == 0) 0.5f else 0.93f) + 0.93f) * this[i].tall
    return up
}

/** The stones each cell starts with. Tones are dealt like cards, so neighbours rarely match. [number] is the one in the board's key. */
fun deal(board: Board, number: Int): List<List<Stone>> {
    val r = Rng(board.stones.sumOf { it.toString().length } * 31L + board.sol.size * 7 + number)
    val deck = ArrayList<Int>()
    for (q in 0 until 4) deck += r.shuffle((0..if (q % 2 == 1) 6 else 7).toMutableList())
    var next = 0
    return board.stones.mapIndexed { cell, n ->
        List(n) { k ->
            val id = deck[next++ % deck.size] + 8 * r.int(0, 9)
            val moss = board.root == cell && k == 0
            val kind = if (board.white == cell && k == n - 1) Kind.QUARTZ else if (moss) Kind.MOSS else Kind.PLAIN
            Stone(id, kind, if (moss) 1.16f else r.between(0.9, 1.07), r.between(-0.045, 0.045))
        }
    }
}

/** The stones on each cell after [moves], from the [dealt] ones. */
internal fun gather(board: Board, dealt: List<List<Stone>>, moves: List<Move>): List<List<Stone>> {
    val now = dealt.toMutableList()
    val sim = Sim(board)
    for (m in moves) {
        val to = sim.apply(m)
        now[to] = now[to] + now[m.cell]
        now[m.cell] = emptyList()
    }
    return now
}
