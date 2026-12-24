package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.Light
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
    override fun keys(): Set<String> = map.keys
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
        repeat(600) { t.tick(1 / 60f) }
        assertEquals(Phase.KEEP, t.phase)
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
                if (t.phase == Phase.KEEP) t.again()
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

    private fun Session.finish(key: String) = start(key).also { board.sol.forEach(::play) }

    @Test
    fun aFinishedBoardKeepsItsPictureInTheLightItWasFinishedIn() {
        val store = MapStore()
        val choices = Settings(store)
        val s = Session(store, choices)
        choices.light = Light.MOON
        for (key in listOf("p15", "d20270104", "e3", "b2")) {
            s.finish(key)
            val got = Session(store).keepsake(key)!!
            assertEquals(Light.MOON, got.light)
            assertEquals(s.board.stones.sum(), got.stones.size, key)
            /* the same stones as on the lake, in the same order */
            val t = Stage(Session(MapStore()))
            t.start(key)
            t.session.board.sol.dropLast(1).forEach(t.session::play)
            val m = t.session.board.sol.last()
            val dealt = gather(t.session.board, deal(t.session.board, key.drop(1).toInt()), t.session.moves)
            assertEquals((dealt[t.session.sim.land(m.cell, m.dir)] + dealt[m.cell]).map { it.id to it.kind }, got.stones.map { it.id to it.kind })
        }
        choices.light = Light.DAWN
        s.finish("p15")
        assertEquals(Light.DAWN, s.keepsake("p15")!!.light, "the latest finish is the one that is kept")
        assertEquals(Light.MOON, s.keepsake("e3")!!.light, "and the others stay as they were")
        for (bad in listOf("", "dawn", "dawn x", "dawn 1:0:1000", "dawn 1:9:1000:0", "dawn -1:0:1000:0", "dawn 1:0:0:0")) assertNull(Keepsake.read(bad), "'$bad'")
    }

    @Test
    fun theSheetShowsEveryKindOfBoard() {
        val store = MapStore()
        val s = Session(store)
        s.album(20261224).let {
            assertEquals(listOf("d20261224"), it.days)
            assertEquals((0..15).map { i -> "p$i" }, it.path)
            assertEquals(listOf("e1"), it.endless)
            assertEquals("b1" to emptyList(), it.newBonus to it.bonus)
            assertEquals(emptyMap(), it.finished)
        }
        for (key in listOf("p2", "d20261222", "d20261224", "d20261223", "e1", "e2", "e10")) s.finish(key)
        s.start("b1")
        s.finish("b2")
        store.map["done.p5"] = "3"
        val a = s.album(20261224)
        assertEquals(listOf("d20261224", "d20261223", "d20261222"), a.days)
        assertEquals(listOf("e11", "e10", "e2", "e1"), a.endless)
        assertEquals("b3" to listOf("b2", "b1"), a.newBonus to a.bonus)
        assertEquals(setOf("p2", "p5", "d20261222", "d20261223", "d20261224", "e1", "e2", "e10", "b2"), a.finished.keys)
        assertTrue(a.finished.getValue("p2") != null)
        assertNull(a.finished.getValue("p5"), "finished before pictures were kept")
    }

    @Test
    fun closingDuringTheReleaseLosesNothing() {
        for (calm in listOf(false, true)) for (wait in listOf(1, 40, 90, 200, 400)) {
            val store = MapStore()
            val s = Session(store)
            val t = Stage(s).apply { quiet = calm; resize(390f, 844f, 74f, 24f) }
            t.start("p4")
            for (m in s.board.sol) drag(t, m)
            repeat(wait) { t.tick(1 / 60f) }
            val again = Session(store)
            assertEquals("p5", again.key)
            assertTrue(again.keepsake("p4") != null)
        }
    }

    @Test
    fun aTapSkipsTheReleaseButNotAtOnce() {
        val t = Stage(Session(MapStore())).apply { resize(390f, 844f, 74f, 24f) }
        t.session.board.sol.forEach { drag(t, it) }
        while (t.phase != Phase.RELEASE) t.tick(1 / 60f)
        fun touch() { t.down(200f, 300f); t.up(); t.tick(1 / 60f) }
        repeat(60) { touch() }
        assertEquals(Phase.RELEASE, t.phase)
        repeat(20) { t.tick(1 / 60f) }
        touch()
        assertEquals(Phase.KEEP to 1f, t.phase to t.evening)
        touch()
        assertEquals("p0", t.session.key, "a tap on the picture does nothing")
    }

    @Test
    fun aBoardMadeAheadIsTheSameBoard() {
        val s = Session(MapStore()).apply { finish("e1") }
        s.prepared(s.following, Session.boardOf(s.following)!!)
        s.next()
        assertEquals("e2" to Session.boardOf("e2"), s.key to s.board)
        val slow = (1..80).map { "e$it" } + (1..80).map { "b$it" } + (1..28).flatMap { listOf("d202701${it + 10}", "d202702${if (it < 10) "0" else ""}$it") }
        val ms = slow.map { k -> System.nanoTime().let { Session.boardOf(k); (System.nanoTime() - it) / 1e6 } }.sorted()
        println("TIMING making a board: typical ${ms[ms.size / 2]} ms, slowest ${ms.last()} ms")
    }
}
