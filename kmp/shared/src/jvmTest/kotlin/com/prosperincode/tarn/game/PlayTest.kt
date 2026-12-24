package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.PATH_BOARDS
import com.prosperincode.tarn.rules.Rng
import com.prosperincode.tarn.rules.Sim
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class MapStore(val map: MutableMap<String, String> = HashMap()) : Store {
    override fun get(key: String) = map[key]
    override fun put(key: String, value: String) {
        map[key] = value
    }
}

class PlayTest {
    private val dirs = listOf(1 to 0, 0 to 1, -1 to 0, 0 to -1)
    private val screens = listOf(320f to 568f, 390f to 844f, 411f to 914f, 520f to 1000f)

    private fun drag(t: Stage, m: Move, far: Float = 52f) {
        val x = t.at.x(m.cell)
        val y = t.at.y(m.cell)
        t.down(x, y)
        for (k in 1..5) t.move(x + dirs[m.dir].first * far * k / 5, y + dirs[m.dir].second * far * k / 5)
        t.up()
    }

    private fun tap(t: Stage, cell: Int) {
        t.down(t.at.x(cell), t.at.y(cell))
        t.move(t.at.x(cell) + 3, t.at.y(cell) - 2)
        t.up()
    }

    private fun solveAll(play: (Stage, Move, Session) -> Unit) {
        for ((w, h) in screens) for (i in PATH_BOARDS.indices) {
            val s = Session(MapStore()).apply { start("p$i") }
            val t = Stage(s).apply { resize(w, h, 74f, 24f) }
            for (m in s.board.sol) {
                val before = s.moves.size
                play(t, m, s)
                assertEquals(before + 1, s.moves.size, "p$i on $w x $h, $m")
                assertEquals(m, s.moves.last())
            }
            assertTrue(s.solved)
        }
    }

    @Test
    fun everyPathBoardSolvesByDrag() = solveAll { t, m, _ -> drag(t, m) }

    @Test
    fun everyPathBoardSolvesByTap() = solveAll { t, m, s ->
        val to = s.sim.land(m.cell, m.dir)
        tap(t, m.cell)
        assertEquals(m.cell, t.thumb.picked)
        tap(t, to)
    }

    @Test
    fun aMoveThatCannotLandChangesNothing() {
        val s = Session(MapStore())
        val t = Stage(s).apply { resize(390f, 844f, 74f, 24f) }
        drag(t, Move(0, 3))
        drag(t, Move(0, 0), far = 15f)
        assertEquals(emptyList(), s.moves)
        t.down(t.at.x(0), t.at.y(0))
        t.move(t.at.x(0) + 60, t.at.y(0))
        t.cancel()
        t.up()
        assertEquals(emptyList(), s.moves, "a touch the phone takes away is not a move")
    }

    @Test
    fun undoWalksBackThroughEveryPosition() {
        for (i in PATH_BOARDS.indices) {
            val s = Session(MapStore()).apply { start("p$i") }
            val seen = ArrayList<Pair<List<Int>, Int>>()
            val r = Rng(i + 1L)
            repeat(50) {
                val legal = s.sim.moves()
                if (legal.isEmpty()) return@repeat
                val m = r.pick(legal)
                if (Sim(s.board).also { t -> s.moves.forEach(t::apply); t.apply(m) }.solved()) return@repeat
                seen += s.sim.stones() to s.sim.white
                s.play(m)
            }
            for (want in seen.reversed()) {
                s.undo()
                assertEquals(want, s.sim.stones() to s.sim.white, "p$i")
            }
            repeat(50) { assertNull(s.undo()) }
            assertEquals(s.board.stones, s.sim.stones())
        }
    }

    @Test
    fun closingAfterAnyMoveBringsBackTheSamePosition() {
        for (key in listOf("p5", "p14", "p15", "d20270104", "e7", "b3")) {
            val store = MapStore()
            var s = Session(store).apply { start(key) }
            for (m in s.board.sol.dropLast(1)) {
                s.play(m)
                val again = Session(store)
                assertEquals(key, again.key)
                assertEquals(s.moves, again.moves)
                assertEquals(s.sim.stones() to s.sim.white, again.sim.stones() to again.sim.white)
                s = again
            }
            s.undo()
            assertEquals(s.moves, Session(store).moves, "an undo is saved too")
        }
    }

    @Test
    fun aFinishedBoardIsKeptAndTheNextOneOpens() {
        val store = MapStore()
        val s = Session(store).apply { start("p3") }
        s.board.sol.forEach(s::play)
        assertEquals("Resting places found: 1 of 3", s.endLine())
        assertEquals("p4", Session(store).key)
        assertEquals("p5", Session(store).apply { next() }.key)
        s.start("p3")
        s.board.sol.forEach(s::play)
        assertEquals(1, s.waysFound(), "the same place counts once")
    }

    @Test
    fun theWinningMoveCanBeTakenBackUntilEverythingHoldsStill() {
        val store = MapStore()
        val s = Session(store)
        val t = Stage(s).apply { resize(390f, 844f, 74f, 24f) }
        s.board.sol.forEach { drag(t, it) }
        repeat(3) { t.tick(1 / 60f) }
        assertTrue(s.solved)
        t.undo()
        assertEquals(1, Session(store).moves.size)
        drag(t, s.board.sol.last())
        repeat(300) { t.tick(1 / 60f) }
        assertEquals(Phase.REST, t.phase)
        t.undo()
        assertEquals("p1", Session(store).key, "a board at rest stays finished")
    }

    @Test
    fun touchingAndUndoingAtRandomNeverPartsThePictureFromTheRules() {
        for (key in listOf("p4", "p10", "p14", "p15", "e9")) for (calm in listOf(false, true)) {
            val s = Session(MapStore()).apply { start(key) }
            val t = Stage(s).apply { quiet = calm; resize(360f, 740f, 74f, 24f) }
            val r = Rng(key.length * 7L + s.board.sol.size)
            repeat(4000) {
                when (r.int(0, 12)) {
                    0, 1, 2 -> t.down(r.int(0, 360).toFloat(), r.int(0, 740).toFloat())
                    3, 4 -> s.sim.moves().let { m -> if (m.isNotEmpty()) drag(t, r.pick(m)) }
                    5, 6 -> t.move(r.int(0, 360).toFloat(), r.int(0, 740).toFloat())
                    7 -> t.up()
                    8 -> t.undo()
                    9 -> if (r.int(0, 8) == 0) t.restart()
                    10 -> if (r.int(0, 20) == 0) t.cancel() else if (r.int(0, 40) == 0) t.resize(411f, 890f, 74f, 24f)
                    else -> repeat(r.int(1, 30)) { t.tick(r.int(1, 90) / 1000f) }
                }
                if (t.phase == Phase.REST) t.again()
                val seen = IntArray(s.sim.size) { t.piles[it].stones.size }
                for (f in t.flights) seen[f.to] += f.stones.size
                assertEquals(s.sim.stones(), seen.toList(), "$key, step $it")
            }
        }
    }

    @Test
    fun nextGoesFromThePathToEndlessAndFromADailyToTheFirstUnfinishedBoard() {
        val store = MapStore()
        val s = Session(store)
        fun finish(key: String) = s.start(key).also { s.board.sol.forEach(s::play) }
        for (i in 0 until 2) finish("p$i")
        finish("d20270104")
        s.next()
        assertEquals("p2", s.key)
        for (i in 2 until 16) finish("p$i")
        s.next()
        assertEquals("e1", s.key)
        finish("e4")
        finish("e2")
        finish("d20270105")
        s.next()
        assertEquals("e5", s.key)
    }

    @Test
    fun restartTakesBackEveryMove() {
        val store = MapStore()
        val s = Session(store).apply { start("p6") }
        s.board.sol.take(3).forEach(s::play)
        s.restart()
        assertEquals(s.board.stones, s.sim.stones())
        assertEquals("p6" to emptyList(), Session(store).let { it.key to it.moves })
    }

    @Test
    fun aDamagedSaveStillOpens() {
        for (bad in listOf("", " ", "p99 0", "x3 0 10", "p", "p-1 0", "e")) assertEquals("p0", Session(MapStore(hashMapOf("now" to bad))).key, "'$bad'")
        val s = Session(MapStore(hashMapOf("now" to "p5 0 42 999 zz 200")))
        assertEquals("p5" to listOf(Move(4, 2)), s.key to s.moves)
        for (odd in listOf("p5", "p5 0 ", "p5 0 x", "p5 0 42  200", "p5 0 -10")) assertEquals("p5", Session(MapStore(hashMapOf("now" to odd))).key, "'$odd'")
    }
}
