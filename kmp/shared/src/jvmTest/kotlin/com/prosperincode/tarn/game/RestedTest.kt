package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.LakeFrame
import com.prosperincode.tarn.picture.LakePainter
import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.rules.Board
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.PATH
import com.prosperincode.tarn.rules.Sim
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The marks where a cairn has rested before. The same as in tests/rested.js, and data/picture.json holds the picture of them to the web game. */
class RestedTest {
    private class Notes(val map: MutableMap<String, String> = HashMap()) : Store {
        override fun get(key: String) = map[key]
        override fun put(key: String, value: String) { map[key] = value }
        override fun keys(): Set<String> = map.keys
    }

    private val one = PATH.first { it.board.ends >= 6 }
    private val board = one.board

    /** Moves that bring the cairn to rest on each place where it can. */
    private val ways: Map<Int, List<Move>> = HashMap<Int, List<Move>>().also { found ->
        val seen = HashSet<List<Int>>()
        fun go(moves: List<Move>) {
            val sim = Sim(board).also { moves.forEach(it::apply) }
            if (sim.solved()) { if (sim.way() !in found) found[sim.way()] = moves }
            else if (seen.add(sim.stones())) sim.moves().forEach { go(moves + it) }
        }
        go(emptyList())
    }

    private fun open(store: Store) = Stage(Session(store)).apply { resize(390f, 844f, 74f, 24f) }
    private fun Stage.run(frames: Int) = repeat(frames) { tick(1 / 60f) }
    private fun Stage.finish() {
        while (phase != Phase.KEEP) tick(1 / 60f)
        run(90)
    }

    /** The places that are marked, found again from the picture: a mark is a disc in the colour of the sky's light. */
    private fun Stage.marked(): List<Int> {
        val f = LakeFrame().also { LakePainter(this, Light.DAWN).paint(it) }
        return (0 until f.under.count).map { it * LakeFrame.MARK }.filter { k -> f.under.data[k + 5] == 1f && (0..2).all { f.under.data[k + 8 + it] == f.light[Light.AMB + it] } }.map { k ->
            session.board.stones.indices.first { abs(at.y(it) + at.u * 0.28f - f.under.data[k + 1]) < 0.01f && abs(at.x(it) - at.u * 0.3f - f.under.data[k]) < 0.01f }
        }
    }

    @Test
    fun aPlaceIsMarkedWhenTheBoardIsPlayedAgainAndNotBefore() {
        val (a, b) = ways.keys.sorted().let { it.first() to it.last() }
        val store = Notes()
        val t = open(store)
        t.start(one.key)
        t.run(90)
        assertEquals(emptyList(), t.marked(), "never finished")
        ways.getValue(a).forEach { t.send(it); t.run(60) }
        assertEquals(emptyList(), t.marked(), "not under the cairn that has just come to rest")
        t.finish()
        t.restart()
        t.run(200)
        assertEquals(listOf(a), t.marked())
        for (m in ways.getValue(b)) {
            t.send(m)
            repeat(40) {
                t.tick(1 / 60f)
                assertEquals(listOf(a), t.marked(), "during the board")
            }
        }
        while (t.phase != Phase.KEEP) {
            t.tick(1 / 60f)
            assertEquals(if (t.evening >= 1 / 3f) emptyList() else listOf(a), t.marked(), "on the way to the picture, ${t.evening}")
        }
        assertEquals(emptyList(), t.marked(), "the finished picture has none")
        assertEquals(emptyList(), open(store).marked(), "nor when the app is opened on it")
        t.restart()
        t.run(200)
        assertEquals(listOf(a, b), t.marked())

        t.send(ways.getValue(a)[0])
        t.run(60)
        val again = open(store)
        again.run(200)
        assertEquals(1 to listOf(a, b), again.session.moves.size to again.marked(), "opened in the middle")
        again.undo()
        again.run(30)
        again.send(ways.getValue(b)[0])
        again.restart()
        again.run(30)
        assertEquals(0 to listOf(a, b), again.session.moves.size to again.marked(), "after undo and starting again")
    }

    @Test
    fun aLastMoveThatIsTakenBackBringsNoMark() {
        val (a, b) = ways.keys.sorted().let { it.first() to it.last() }
        val store = Notes(hashMapOf("done.${one.key}" to "$a"))
        val t = open(store)
        t.start(one.key)
        ways.getValue(b).forEach { t.send(it); t.run(20) }
        t.undoDown()
        t.run(30)
        t.undoUp()
        t.run(30)
        assertEquals(Triple(false, 2, listOf(a)), Triple(t.session.solved, t.session.waysFound(), t.marked()))
        assertEquals(listOf(a, b), open(store).also { it.run(200) }.marked(), "the next time it is there")
    }

    @Test
    fun oneRestingPlaceIsNeverMarked() {
        val made = listOf("d20270104", "e3", "e7", "b2").associateWith { Session.boardOf(it)!! }
        var marked = 0
        for ((key, board) in PATH.associate { it.key to it.board } + made) {
            val piles = board.stones.indices.filter { board.stones[it] > 0 }
            val s = Session(Notes(hashMapOf("done.$key" to piles.joinToString(" "))), make = { made[it] ?: Session.boardOf(it) })
            s.start(key)
            assertEquals(if (board.ends == 1) emptyList() else piles, s.rested, key)
            if (s.rested.isNotEmpty()) marked++
        }
        assertTrue(marked > 10)
    }

    @Test
    fun aDamagedSaveMarksNothingElse() {
        fun rested(done: String, board: Board = this.board) = Session(Notes(hashMapOf("done.${one.key}" to done)), make = { board }).apply { start(one.key) }.rested
        val a = ways.keys.min()
        val empty = board.stones.indexOf(0)
        for (bad in listOf("", " ", "99", "-1", "x", "$empty", "99 x -1 $empty")) assertEquals(emptyList(), rested(bad), "'$bad'")
        assertEquals(listOf(a), rested("99 $a x $a"))
        assertEquals(listOf(a), rested("$a", board.copy(ends = 0)), "nobody has counted the places")
        assertEquals(emptyList(), rested("$a", board.copy(ends = 1)))
    }
}
