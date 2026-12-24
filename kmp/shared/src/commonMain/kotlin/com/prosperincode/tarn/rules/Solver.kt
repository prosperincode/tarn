package com.prosperincode.tarn.rules

import com.prosperincode.tarn.rules.Board.Companion.NONE

/** @property full false when the search gave up, so no answer does not mean there is none */
class SolveResult(val sol: List<Move>?, val looked: Int, val full: Boolean)

/** Depth-first search. [want]: only accept a finish on this cell. Gives up after [cap] positions. */
fun solve(from: Sim, cap: Int = 60_000, want: Int = NONE): SolveResult {
    val seen = HashSet<List<Int>>()
    val path = ArrayList<Move>()
    var looked = 0
    var out: List<Move>? = null

    fun go(s: Sim) {
        if (out != null || looked > cap) return
        if (!seen.add(s.key())) return
        looked++
        if (s.solved()) {
            if (want == NONE || s[want] > 0) out = path.toList()
            return
        }
        for (m in s.moves()) {
            if (want != NONE && m.cell == want && s.piles() < 3) continue
            val t = s.copy()
            t.apply(m)
            path.add(m)
            go(t)
            path.removeAt(path.lastIndex)
        }
    }
    go(from)
    return SolveResult(out, looked, looked <= cap)
}
