package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.rules.Board
import com.prosperincode.tarn.rules.Kinds
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.PATH
import com.prosperincode.tarn.rules.PathBoard
import com.prosperincode.tarn.rules.Rng
import com.prosperincode.tarn.rules.Sim
import com.prosperincode.tarn.sound.Note
import com.prosperincode.tarn.sound.Senses
import com.prosperincode.tarn.sound.Silence
import com.prosperincode.tarn.sound.Touch
import kotlin.math.abs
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
    private val screens = listOf(320f to 568f, 390f to 844f, 411f to 914f, 520f to 1000f, 673f to 841f, 841f to 673f, 1280f to 800f, 960f to 480f)

    /** Windows a phone or a tablet can turn, fold or be dragged into. */
    private val sizes = listOf(390f to 844f, 673f to 841f, 841f to 673f, 800f to 1280f, 1280f to 800f, 640f to 800f, 960f to 480f, 1920f to 900f, 360f to 640f, 411f to 890f)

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
        for ((w, h) in screens) for (key in PATH.map { it.key }) {
            val s = Session(MapStore()).apply { start(key) }
            val t = Stage(s).apply { resize(w, h, 74f, 24f) }
            for (m in s.board.sol) {
                val before = s.moves.size
                play(t, m, s)
                assertEquals(before + 1, s.moves.size, "$key on $w x $h, $m")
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
        for ((i, one) in PATH.withIndex()) {
            val s = Session(MapStore()).apply { start(one.key) }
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
                assertEquals(want, s.sim.stones() to s.sim.white, one.key)
            }
            repeat(50) { assertNull(s.undo()) }
            assertEquals(s.board.stones, s.sim.stones())
        }
    }

    @Test
    fun closingAfterAnyMoveBringsBackTheSamePosition() {
        for (key in listOf(Kinds.moss, Kinds.quartz, Kinds.rich, "d20270104", "e7", "b3")) {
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
    fun aFinishedBoardIsKeptUntilThePlayerLeavesIt() {
        val store = MapStore()
        /* a board with more than one place to rest, and the one after it */
        val at = PATH.indexOfFirst { it.board.ends > 1 }
        val (key, following) = listOf(at, at + 1).map(Kinds::at)
        val s = Session(store).apply { start(key) }
        val line = "Resting places found: 1 of ${PATH[at].board.ends}"
        s.board.sol.forEach(s::play)
        assertEquals(line, s.endLine())
        val again = Session(store)
        assertEquals(key to s.moves, again.key to again.moves)
        assertTrue(again.solved)
        assertEquals(line, again.endLine(), "opening it again finds nothing new")
        assertEquals(following to emptyList(), again.apply { start(following) }.let { it.key to it.moves })
        assertEquals(following, Session(store).key)
        s.start(key)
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
        assertEquals(Kinds.at(0) to s.board.sol, Session(store).let { it.key to it.moves }, "a board at rest stays finished")
    }

    @Test
    fun touchingAndUndoingAtRandomNeverPartsThePictureFromTheRules() {
        for (key in listOf(Kinds.moss, Kinds.quartz, Kinds.ring, Kinds.rich, "e9")) for (calm in listOf(false, true)) {
            val s = Session(MapStore()).apply { start(key) }
            val t = Stage(s).apply { quiet = calm; resize(360f, 740f, 74f, 24f) }
            val r = Rng(key.length * 7L + s.board.sol.size)
            repeat(4000) {
                when (r.int(0, 15)) {
                    0, 1, 2 -> t.down(t.at.w * r.int(0, 360) / 360, t.at.h * r.int(0, 740) / 740)
                    3, 4 -> s.sim.moves().let { m -> if (m.isNotEmpty()) drag(t, r.pick(m)) }
                    5, 6 -> t.move(t.at.w * r.int(0, 360) / 360, t.at.h * r.int(0, 740) / 740)
                    7 -> t.up()
                    8 -> t.undo()
                    9 -> if (r.int(0, 8) == 0) t.restart()
                    10 -> if (r.int(0, 20) == 0) t.cancel() else if (r.int(0, 40) == 0) r.pick(sizes).let { (w, h) -> t.resize(w, h, 74f, 24f) }
                    11, 12 -> t.undoDown()
                    13 -> if (r.int(0, 2) == 0) t.undoUp() else if (r.int(0, 8) == 0) t.undoCancel()
                    else -> repeat(r.int(1, 30)) { t.tick(r.int(1, 90) / 1000f) }
                }
                if (t.phase == Phase.KEEP) t.again()
                val seen = IntArray(s.sim.size) { t.piles[it].stones.size }
                for (f in t.flights) seen[f.to] += f.stones.size
                assertEquals(s.sim.stones(), seen.toList(), "$key, step $it")
                assertEquals(dealt(t), stones(t), "$key, step $it")
            }
        }
    }

    /** Ten other sizes, one after the other, in every phase of a board. */
    @Test
    fun anotherSizeLosesNothing() {
        val frame = 1 / 60f
        val phases = linkedMapOf<String, Stage.() -> Unit>(
            "the stones come up" to { repeat(5) { tick(frame) } },
            "a pile is held" to { repeat(90) { tick(frame) }; down(at.x(session.board.sol[0].cell), at.y(session.board.sol[0].cell)); repeat(8) { tick(frame) } },
            "a pile is aimed" to { session.board.sol[0].let { m -> down(at.x(m.cell), at.y(m.cell)); move(at.x(m.cell) + dirs[m.dir].first * 50, at.y(m.cell) + dirs[m.dir].second * 50) }; tick(frame) },
            "a pile is chosen" to { tap(this, session.board.sol[0].cell); repeat(20) { tick(frame) } },
            "a pile is in the air" to { drag(this, session.board.sol[0]); repeat(12) { tick(frame) } },
            "undo is held" to { session.board.sol.take(4).forEach { drag(this, it); repeat(60) { tick(frame) } }; undoDown(); repeat(30) { tick(frame) } },
            "the last pile is in the air" to { session.board.sol.forEach { drag(this, it) }; repeat(5) { tick(frame) } },
            "the release" to { session.board.sol.forEach { drag(this, it) }; until { phase == Phase.RELEASE }; repeat(40) { tick(frame) } },
            "the finished picture" to { session.board.sol.forEach { drag(this, it) }; until { phase == Phase.KEEP }; repeat(90) { tick(frame) } },
            "the way to the next board" to { session.board.sol.forEach { drag(this, it) }; until { phase == Phase.KEEP }; repeat(90) { tick(frame) }; start(session.following); repeat(20) { tick(frame) } },
        )
        for (key in listOf(Kinds.moss, Kinds.rich, "e9")) for ((name, reach) in phases) {
            val store = MapStore()
            val t = Stage(Session(store)).sized().apply { start(key); reach() }
            val moves = t.session.moves.toList()
            val open = t.session.key
            for ((w, h) in sizes) {
                val before = t.phase
                t.resize(w, h, 74f, 24f)
                val what = "$key, $name, $w by $h"
                assertEquals(Triple(open, moves, before), Triple(t.session.key, t.session.moves.toList(), t.phase), what)
                assertEquals(dealt(t), stones(t), what)
                t.tick(frame)
                /* whoever still has a thumb there holds nothing any more */
                t.move(t.at.w / 2, t.at.h / 2)
                t.undoUp()
                t.up()
                assertEquals(moves, t.session.moves.toList(), what)
                for (cell in 0 until t.session.sim.size) assertTrue(t.at.x(cell) in t.at.left..t.at.left + t.at.box, what)
            }
            assertEquals(moves, Session(store).moves, "$key, $name: and it is saved")
            if (t.phase == Phase.PLAY && !t.session.solved) {
                while (t.session.moves.isNotEmpty()) t.undo()
                t.session.board.sol.forEach { drag(t, it) }
            }
            t.until { phase == Phase.KEEP }
            assertTrue(t.session.solved, "$key, $name: it can still be finished")
        }
    }

    @Test
    fun besideTheBoardNothingAnswers() {
        val t = Stage(Session(MapStore())).apply { start(Kinds.moss); resize(1280f, 800f, 74f, 24f) }
        assertEquals(380f to 520f, t.at.left to t.at.box)
        repeat(120) { t.tick(1 / 60f) }
        val m = t.session.board.sol[0]
        for (x in listOf(3f, 379f, 901f, 1277f)) {
            t.down(x, t.at.y(m.cell))
            t.move(x + 60, t.at.y(m.cell))
            t.up()
            assertEquals(Triple(0, 0f, Board.NONE), Triple(t.session.moves.size, t.water.live, t.thumb.picked), "at $x")
        }
        /* a thumb that began on the board may end anywhere */
        drag(t, m, 700f)
        assertEquals(1, t.session.moves.size)
    }

    /** The stones the moves ask for, and those on the lake, with the ones in the air counted where they will land. */
    private fun dealt(t: Stage) = gather(t.session.board, deal(t.session.board, t.session.key.drop(1).toInt()), t.session.moves).map { st -> st.map { it.id } }
    private fun stones(t: Stage) = t.piles.map { p -> (p.stones + t.flights.filter { it.to == p.cell }.flatMap { it.stones }).map { it.id } }

    /** The board with everything on it after [moves] moves, everything at rest. */
    private fun played(moves: Int, senses: Senses = Silence) = Stage(Session(MapStore()), senses).sized().apply {
        start(Kinds.rich)
        for (m in session.board.sol.take(moves)) {
            drag(this, m)
            repeat(80) { tick(1 / 60f) }
        }
    }

    @Test
    fun aTapOnUndoTakesBackOneMoveWhenItIsLetGo() {
        val t = played(3)
        t.undoDown()
        repeat(20) { t.tick(1 / 60f) }
        assertEquals(3, t.session.moves.size)
        t.undoUp()
        assertEquals(2 to 1, t.session.moves.size to t.flights.size)
        repeat(120) { t.tick(1 / 60f) }
        assertEquals(2 to 0, t.session.moves.size to t.flights.size)
    }

    @Test
    fun holdingUndoGoesOnUntilItIsLetGoOrNothingIsLeft() {
        for (calm in listOf(false, true)) for (dt in listOf(1 / 60f, 1 / 120f, 0.013f, 0.05f)) {
            val ear = Ear()
            val t = played(8, ear).apply { quiet = calm }
            ear.heard.clear()
            t.undoDown()
            var time = 0f
            val at = ArrayList<Float>()
            while (time < 2.5f) {
                val n = t.session.moves.size
                t.tick(dt)
                time += dt
                if (t.session.moves.size < n) at += time
                assertTrue(t.flights.size <= if (calm) 0 else 1)
                assertEquals(dealt(t), stones(t))
            }
            assertEquals(0 to 8, t.session.moves.size to at.size)
            at.forEachIndexed { i, s -> assertTrue(s - (0.35f + 0.22f * i) in -1e-4f..dt + 1e-4f, "move $i came at $s, frames of $dt") }
            assertEquals(8 to 8, ear.heard.count { it == "STONE" } to ear.heard.count { it == "UNDO" })
        }
        val t = played(8)
        t.undoDown()
        t.until { session.moves.size == 3 }
        repeat(5) { t.tick(1 / 60f) }
        t.undoUp()
        assertEquals(3 to 1, t.session.moves.size to t.flights.size, "a glide that has begun may land")
        repeat(120) { t.tick(1 / 60f) }
        assertEquals(3 to 0, t.session.moves.size to t.flights.size)
    }

    @Test
    fun whateverTakesTheThumbAwayEndsTheHold() {
        val ends = mapOf<String, Stage.() -> Unit>("slid off" to { undoCancel() }, "covered" to { cancel() }, "another size" to { resize(411f, 890f, 74f, 24f) })
        for ((name, end) in ends) for ((before, left) in listOf(10 to 5, 30 to 4)) {
            val t = played(5)
            t.undoDown()
            repeat(before) { t.tick(1 / 60f) }
            t.end()
            repeat(60) { t.tick(1 / 60f) }
            t.undoUp()
            assertEquals(left, t.session.moves.size, "$name after $before frames")
        }
        for ((name, go) in mapOf<String, Stage.() -> Unit>("start again" to { restart() }, "another board" to { start(Kinds.moss) })) {
            val t = played(5)
            t.undoDown()
            repeat(30) { t.tick(1 / 60f) }
            t.go()
            drag(t, t.session.board.sol[0])
            repeat(60) { t.tick(1 / 60f) }
            t.undoUp()
            assertEquals(1, t.session.moves.size, name)
        }
    }

    @Test
    fun undoAndAPileAreNeverHeldTogether() {
        val t = played(4)
        val m = t.session.board.sol[4]
        t.down(t.at.x(m.cell), t.at.y(m.cell))
        t.undoDown()
        t.undoUp()
        assertEquals(4 to m.cell, t.session.moves.size to t.thumb.held)
        t.cancel()
        t.undoDown()
        repeat(30) { t.tick(1 / 60f) }
        t.down(t.at.x(m.cell), t.at.y(m.cell))
        t.undo()
        assertEquals(3 to -1, t.session.moves.size to t.thumb.held)
    }

    @Test
    fun theWinningMoveCanBeTakenBackByHolding() {
        val t = Stage(Session(MapStore())).sized()
        t.session.board.sol.forEach { drag(t, it) }
        assertTrue(t.session.solved)
        t.undoDown()
        repeat(22) { t.tick(1 / 60f) }
        t.undoUp()
        repeat(200) { t.tick(1 / 60f) }
        assertEquals(Phase.PLAY to t.session.board.sol.size - 1, t.phase to t.session.moves.size)
    }

    /** Pressed two frames before the board would be at rest. It waits: the move comes back, or if the thumb slides off, the board is finished. */
    @Test
    fun undoPressedAtTheLastMomentStillCounts() {
        fun finished() = Stage(Session(MapStore())).sized().also { t -> t.session.board.sol.forEach { drag(t, it) } }
        var rest = 0
        finished().until { rest++; tick(1 / 60f); phase == Phase.HUSH }
        for ((frames, slide) in listOf(6 to false, 25 to false, 6 to true)) {
            val t = finished()
            repeat(rest - 2) { t.tick(1 / 60f) }
            t.undoDown()
            repeat(frames) { t.tick(1 / 60f) }
            if (slide) t.undoCancel() else t.undoUp()
            repeat(20) { t.tick(1 / 60f) }
            assertEquals(if (slide) Phase.HUSH to true else Phase.PLAY to false, t.phase to t.session.solved, "$frames frames, slid off $slide")
        }
    }

    /** They are held up there by hand, because on a real board they land before the first is back. */
    @Test
    fun aRewindNeverHasMoreThanThreePilesInTheAir() {
        val quick = Board(
            5, 3, listOf(1, 1, 0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 0),
            listOf(Move(1, 2), Move(12, 2), Move(0, 1), Move(11, 0), Move(4, 2), Move(10, 0), Move(3, 1)), ends = 4,
        )
        val t = Stage(Session(MapStore(), path = listOf(PathBoard("p90", 1, quick)) + PATH)).sized()
        for (m in listOf(Move(3, 0), Move(13, 2), Move(0, 0), Move(10, 0))) drag(t, m)
        for (f in t.flights) f.t = -99f
        assertEquals(listOf(3, 13, 0, 10), t.flights.map { it.from })
        t.undoDown()
        repeat(22) { t.tick(1 / 60f) }
        assertEquals(listOf(13 to false, 0 to false, 11 to true), t.flights.map { it.from to it.home })
        assertEquals(dealt(t), stones(t))
        repeat(13) { t.tick(1 / 60f) }
        assertEquals(listOf(13 to false, 1 to true), t.flights.map { it.from to it.home })
        assertEquals(dealt(t), stones(t))
        repeat(60) { t.tick(1 / 60f) }
        assertEquals(0 to 0, t.session.moves.size to t.flights.size)
        assertEquals(dealt(t), stones(t))
    }

    @Test
    fun aRewindGetsSofterButNeverUnderHalf() {
        val levels = ArrayList<Float>()
        /* one move fewer than the board has, or there is nothing left to rewind */
        val t = played(8, object : Senses by Silence {
            override fun play(note: Note, wait: Float) { levels += note.level }
        })
        levels.clear()
        t.undoDown()
        t.until { session.moves.isEmpty() }
        assertEquals(8, levels.size)
        levels.forEachIndexed { i, v -> assertEquals(0.025f * maxOf(0.5f, List(i) { 0.9f }.fold(1f, Float::times)), v, 1e-6f) }
    }

    @Test
    fun nextGoesFromThePathToEndlessAndFromADailyToTheFirstUnfinishedBoard() {
        val store = MapStore()
        val s = Session(store)
        fun finish(key: String) = s.start(key).also { s.board.sol.forEach(s::play) }
        for (one in PATH.take(2)) finish(one.key)
        finish("d20270104")
        s.start(s.following)
        assertEquals(Kinds.at(2), s.key)
        for (one in PATH.drop(2)) finish(one.key)
        s.start(s.following)
        assertEquals("e1", s.key)
        finish("e4")
        finish("e2")
        finish("d20270105")
        s.start(s.following)
        assertEquals("e5", s.key)
    }

    /** The key of a board does not say where it stands, so a board can come, go or move, and what was found stays where it was found. */
    @Test
    fun whatWasFoundStaysWithItsBoardWhenThePathChanges() {
        val store = MapStore()
        val s = Session(store)
        for (one in PATH.take(6)) s.start(one.key).also { s.board.sol.forEach(s::play) }
        s.start(s.following)
        s.play(s.board.sol[0])
        val before = store.map.toMap()
        val made = PathBoard("p999", 1, Board(2, 1, listOf(1, 1), listOf(Move(0, 0)), ends = 2))
        val paths = mapOf(
            "a board put in the middle" to PATH.take(3) + made + PATH.drop(3),
            "a board put first" to listOf(made) + PATH,
            "two boards the other way round" to listOf(PATH[1], PATH[0]) + PATH.drop(2),
            "a finished board taken out" to PATH - PATH[2],
        )
        for ((what, path) in paths) {
            val kept = MapStore(before.toMutableMap())
            val again = Session(kept, path = path)
            assertEquals<Map<String, String>>(before, kept.map, what)
            assertEquals(Triple(s.key, s.board, s.moves), Triple(again.key, again.board, again.moves), what)
            for (one in path) {
                val picture = again.keepsake(one.key) ?: continue
                assertEquals(one.board.stones.sum(), picture.stones.size, "$what: the picture of ${one.key}")
                assertTrue(kept.map.getValue("done.${one.key}").split(' ').all { one.board.stones[it.toInt()] > 0 }, "$what: the places of ${one.key}")
            }
            assertEquals(path.map { it.key }, again.album(20261224).shores.flatMap { it.boards }, what)
            again.start("d20270104")
            assertEquals(path.first { "done.${it.key}" !in before }.key, again.following, "$what: the first that is not finished")
            assertEquals(path.drop(1).map { it.key } + "e1", path.map { one -> again.start(one.key); again.following }, "$what: one after the other")
            assertEquals(path.take(2), path.filter { one -> again.start(one.key); again.hinted }, "$what: the hints")
        }
        val gone = Session(MapStore(before.toMutableMap()), path = PATH.filter { it.key != s.key })
        assertEquals(Kinds.at(0) to emptyList(), gone.key to gone.moves, "the open board has gone")
    }

    /** A thumb shows the next move of the stored answer on the first two boards. On the second one that is a move of two places. */
    @Test
    fun theFirstTwoBoardsShowTheNextMove() {
        for ((i, one) in PATH.withIndex()) {
            val t = Stage(Session(MapStore())).sized().apply { start(one.key) }
            val board = t.session.board
            var far = 0f
            var seen = 0f
            repeat(240) {
                t.tick(1 / 60f)
                val h = t.hint()
                seen = maxOf(seen, h.alpha)
                val m = board.sol[0]
                if (h.alpha > 0) far = maxOf(far, (h.x - t.at.x(m.cell)) * dirs[m.dir].first + (h.y - t.at.y(m.cell)) * dirs[m.dir].second)
            }
            assertEquals(i < 2, seen > 0.5f, "${one.key} shows a thumb")
            if (i < 2) assertTrue(far > 40, "${one.key}: and it goes the way of the move")
        }
        assertEquals(2, PATH[1].board.stones[PATH[1].board.sol[0].cell])
    }

    @Test
    fun restartTakesBackEveryMove() {
        val store = MapStore()
        val s = Session(store).apply { start(Kinds.moss) }
        s.board.sol.take(3).forEach(s::play)
        s.restart()
        assertEquals(s.board.stones, s.sim.stones())
        assertEquals(Kinds.moss to emptyList(), Session(store).let { it.key to it.moves })
    }

    @Test
    fun aDamagedSaveStillOpens() {
        /* p0 to p15 were the boards of the first path */
        for (bad in listOf("", " ", "p0 0 00", "p5 0 42", "p15 1", "p99 0", "x3 0 10", "p", "p-1 0", "e")) assertEquals(Kinds.at(0), Session(MapStore(hashMapOf("now" to bad))).key, "'$bad'")
        val s = Session(MapStore(hashMapOf("now" to "p103 0 20 999 zz 32")))
        assertEquals("p103" to listOf(Move(2, 0)), s.key to s.moves)
        for (odd in listOf("p103", "p103 0 ", "p103 0 x", "p103 0 20  32", "p103 0 -10")) assertEquals("p103", Session(MapStore(hashMapOf("now" to odd))).key, "'$odd'")
    }

    private fun Session.finish(key: String) = start(key).also { board.sol.forEach(::play) }

    @Test
    fun aFinishedBoardKeepsItsPictureInTheLightItWasFinishedIn() {
        val store = MapStore()
        val choices = Settings(store)
        val s = Session(store, choices)
        choices.light = Light.MOON
        for (key in listOf(Kinds.rich, "d20270104", "e3", "b2")) {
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
        s.finish(Kinds.rich)
        assertEquals(Light.DAWN, s.keepsake(Kinds.rich)!!.light, "the latest finish is the one that is kept")
        assertEquals(Light.MOON, s.keepsake("e3")!!.light, "and the others stay as they were")
        /* and where: the second shore, the last, and the first for everything else */
        for ((key, shore) in listOf(Kinds.shore(2) to 2, Kinds.last to 5, Kinds.at(0) to 1, "d20270104" to 1, "e3" to 1, "b2" to 1)) {
            s.finish(key)
            assertEquals(shore, s.shore, key)
            assertEquals(shore, Session(store).keepsake(key)!!.shore, key)
            assertEquals(if (shore == 1) "dawn" else "dawn:$shore", store.map.getValue("keep.$key").substringBefore(' '), key)
        }
        /* a picture from before there were five shores, and damaged ones: only the shore is lost */
        assertEquals(1, Keepsake.read("moon 1:0:1000:0")!!.shore)
        assertEquals(4, Keepsake.read("moon:4 1:0:1000:0")!!.shore)
        for (odd in listOf("moon:0", "moon:6", "moon:", "moon:x", "moon:-2", "moon:2:3")) Keepsake.read("$odd 1:0:1000:0")!!.let {
            assertEquals(1 to Light.MOON, it.shore to it.light, odd)
            assertEquals(1, it.stones.size)
        }
        for (bad in listOf("", "dawn", "dawn x", "dawn 1:0:1000", "dawn 1:9:1000:0", "dawn -1:0:1000:0", "dawn 1:0:0:0")) assertNull(Keepsake.read(bad), "'$bad'")
    }

    @Test
    fun theLakeGoesFromOneShoreToTheNext() {
        fun only(n: Int) = List(5) { if (it == n - 1) 1f else 0f }
        val s = Session(MapStore()).apply { start(Kinds.shore(3)) }
        val t = Stage(s).apply { resize(390f, 844f, 74f, 24f) }
        assertEquals(only(3), t.shores.toList(), "a board that was left open is on its shore at once")
        t.tick(1 / 60f)
        t.start(Kinds.shore(4))
        assertEquals(only(3), t.shores.toList(), "nothing jumps")
        repeat(12) { t.tick(1 / 60f) }
        val now = t.shores.toList()
        assertTrue(now[2] in 0.1f..0.9f && abs(now.sum() - 1) < 1e-6f, "$now")
        t.start(Kinds.shore(5))
        assertEquals(now, t.shores.toList(), "another board on the way: it goes on from where it is")
        repeat(25) {
            t.tick(1 / 60f)
            assertEquals(0f, t.rise, "no stone rises before the hills are there")
        }
        repeat(12) { t.tick(1 / 60f) }
        assertEquals(only(5), t.shores.toList())
        repeat(60) { t.tick(1 / 60f) }
        assertEquals(1f, t.rise, "then they do")
        t.start("d20270104")
        repeat(37) { t.tick(1 / 60f) }
        assertEquals(only(1), t.shores.toList(), "a daily board is on the first")
        t.quiet = true
        t.start(Kinds.shore(2))
        assertEquals(only(2), t.shores.toList(), "with less motion it changes at once")
    }

    @Test
    fun theSheetShowsEveryKindOfBoard() {
        val store = MapStore()
        val s = Session(store)
        s.album(20261224).let {
            assertEquals("d20261224" to emptyList(), it.today to it.days)
            assertEquals(PATH.map { one -> one.key }, it.shores.flatMap { shore -> shore.boards }, "every board of the path, in order")
            assertEquals(PATH.map { one -> one.shore }.distinct(), it.shores.map { shore -> shore.number })
            assertEquals(listOf("Open water", "Moss", "Spires", "Quartz", "The ring"), it.shores.map { shore -> shore.name })
            for (shore in it.shores) assertEquals(PATH.filter { one -> one.shore == shore.number }.map { one -> one.key }, shore.boards)
            assertEquals("e1" to emptyList(), it.newEndless to it.endless)
            assertEquals("b1" to emptyList(), it.newBonus to it.bonus)
            assertEquals(emptySet(), it.finished)
        }
        for (key in listOf("p102", "d20261222", "d20261224", "d20261223", "e1", "e2", "e10")) s.finish(key)
        s.start("b1")
        s.finish("b2")
        store.map["done.p105"] = "3"
        val a = s.album(20261224)
        assertEquals("d20261224" to listOf("d20261223", "d20261222"), a.today to a.days)
        assertEquals("e11" to listOf("e10", "e2", "e1"), a.newEndless to a.endless)
        assertEquals("b3" to listOf("b2", "b1"), a.newBonus to a.bonus)
        assertEquals(setOf("p102", "p105", "d20261222", "d20261223", "d20261224", "e1", "e2", "e10", "b2"), a.finished)
        assertTrue(s.keepsake("p102") != null)
        assertNull(s.keepsake("p105"), "finished before pictures were kept")
    }

    /** Writes down everything it is asked to play. */
    private class Ear : Senses {
        val heard = ArrayList<String>()
        override fun play(note: Note, wait: Float) { heard += note.timbre.name }
        override fun drone(note: Note?) { heard += "drone" }
        override fun touch(touch: Touch) { heard += touch.name }
        override fun sound(on: Boolean) = Unit
    }

    private fun Stage.sized() = apply { resize(390f, 844f, 74f, 24f) }

    private fun Stage.until(there: Stage.() -> Boolean) {
        /* a minute is more than anything here takes. Without an end, a test that waits in vain never says so */
        repeat(3600) { if (there()) return else tick(1 / 60f) }
        error("waited in vain on ${session.key} after ${session.moves.size} moves")
    }

    /** Closes the game at some moment of a board and opens it again from the same store. */
    @Test
    fun closingAtAnyMomentLosesNothing() {
        val moments = mapOf<String, Stage.() -> Unit>(
            "in the air" to { tick(1 / 60f) },
            "still settling" to { until { flights.isEmpty() } },
            "hush" to { until { phase == Phase.HUSH } },
            "release" to { until { phase == Phase.RELEASE && phaseTime > 1 } },
            "keep, before the buttons" to { until { phase == Phase.KEEP } },
            "keep" to { until { phase == Phase.KEEP && phaseTime > 2 } },
        )
        for (key in listOf(Kinds.at(0), Kinds.last, "d20270104", "e3", "b2")) for (calm in listOf(false, true)) for ((name, wait) in moments) {
            val what = "$key, $name, calm $calm"
            val store = MapStore()
            val s = Session(store)
            val t = Stage(s).apply { quiet = calm }.sized()
            t.start(key)
            for (m in s.board.sol.dropLast(1)) {
                drag(t, m)
                val open = Stage(Session(store)).sized()
                assertEquals(Triple(key, Phase.PLAY, s.moves), Triple(open.session.key, open.phase, open.session.moves), what)
                assertEquals(s.sim.stones(), open.piles.map { it.stones.size }, what)
            }
            drag(t, s.board.sol.last())
            t.wait()
            val before = store.map.toMap()

            val ear = Ear()
            val again = Stage(Session(store), ear).apply { quiet = calm }.sized()
            assertEquals(Triple(key, Phase.KEEP, s.moves), Triple(again.session.key, again.phase, again.session.moves), what)
            /* the first frame is the whole picture: the sun is up, the cairn is there and so are the buttons */
            assertEquals(listOf(1f, 1f, 0f, 1f), listOf(again.evening, again.progress, again.come, again.rise), what)
            assertEquals(Stage.SHOWN, again.phaseTime, what)
            assertEquals(again.session.keepsake(key)!!.stones.map { it.id to it.kind }, again.piles.single { it.stones.isNotEmpty() }.stones.map { it.id to it.kind }, what)
            repeat(120) { again.tick(1 / 60f) }
            assertEquals(Phase.KEEP to 1f, again.phase to again.evening, what)
            assertEquals(emptyList(), ear.heard, "$what: nothing is heard")
            assertEquals(before, store.map, "$what: nothing is counted twice")

            assertEquals(Phase.PLAY to emptyList(), Stage(Session(MapStore(store.map.toMutableMap()))).sized().apply { again() }.let { it.phase to it.session.moves }, what)
            val following = again.session.following
            again.start(again.session.following)
            assertEquals(Triple(following, Phase.PLAY, emptyList()), Triple(again.session.key, again.phase, again.session.moves), what)
            assertEquals(listOf("drone"), ear.heard, what)
            assertEquals(following, Session(store).key, what)
        }
    }

    @Test
    fun finishedIsWorkedOutFromTheMovesAndNotReadFromTheSave() {
        val key = Kinds.moss
        val sol = Kinds.board(key).sol
        fun open(flag: Int, moves: List<Move>) =
            Stage(Session(MapStore(hashMapOf("now" to (listOf(key, "$flag") + moves.map { "${it.cell}${it.dir}" }).joinToString(" "))))).let { Triple(it.session.key, it.phase, it.session.moves) }
        for (flag in 0..1) {
            assertEquals(Triple(key, Phase.KEEP, sol), open(flag, sol))
            assertEquals(Triple(key, Phase.PLAY, sol.dropLast(1)), open(flag, sol.dropLast(1)))
        }
        assertEquals(Kinds.at(0), Session(MapStore(hashMapOf("now" to "p99 1 42"))).key, "a finished board that no longer exists")
    }

    @Test
    fun aFinishedBoardWithNoPictureGetsOneWhenItIsOpened() {
        val key = Kinds.at(4)
        val whole = MapStore().also { Session(it).finish(key) }
        for (lost in listOf(setOf("keep.$key"), setOf("keep.$key", "done.$key"))) {
            val store = MapStore((whole.map - lost).toMutableMap())
            assertEquals(key, Session(store).key)
            assertEquals<Map<String, String>>(whole.map, store.map)
        }
    }

    /** Everything a player can do, at random, with the app closed again and again. */
    @Test
    fun aFinishedBoardIsNeverLeftInPlay() {
        val store = MapStore()
        val r = Rng(11)
        var t = Stage(Session(store)).sized()
        var solves = 0
        val met = HashMap<String, Int>()
        fun found() = store.map.filterKeys { it.startsWith("done.") }.values.sumOf { it.split(' ').size }
        repeat(12_000) { step ->
            val s = t.session
            val was = s.solved
            when (r.int(0, 100)) {
                in 0..44 -> {
                    val n = s.moves.size
                    val legal = s.sim.moves()
                    val m = if (s.moves == s.board.sol.take(n) && r.int(0, 20) > 0) s.board.sol.getOrNull(n) else if (legal.isEmpty()) null else r.pick(legal)
                    if (m != null) drag(t, m)
                    if (!was && s.solved) solves++
                }
                in 45..49 -> t.undo()
                50 -> t.restart()
                in 51..60 -> {
                    val at = if (t.phase == Phase.PLAY && was) "landing" else "${t.phase}"
                    met[at] = (met[at] ?: 0) + 1
                    val before = found()
                    t = Stage(Session(store)).sized()
                    assertEquals(Triple(s.key, s.moves, if (was) Phase.KEEP else Phase.PLAY), Triple(t.session.key, t.session.moves, t.phase), "step $step, reopened in $at")
                    assertEquals(before, found(), "step $step")
                }
                in 61..63 -> {
                    if (t.phase == Phase.KEEP) if (r.int(0, 5) > 0) t.start(t.session.following) else t.again()
                    if (t.session.key[0] != 'p' && r.int(0, 2) == 0) t.start(r.pick(PATH).key)
                }
                else -> repeat(r.int(1, 60)) { t.tick(1 / 60f) }
            }
            if (t.phase == Phase.PLAY && t.session.solved && t.flights.isEmpty()) {
                val p = t.piles[t.session.sim.way()]
                assertTrue(abs(p.vz) >= 6 || abs(p.vLean) >= 0.12f || abs(p.lean) >= 0.05f, "step $step: ${t.session.key} is finished and at rest, but still in play")
            }
        }
        assertTrue(solves > 100 && listOf("PLAY", "landing", "HUSH", "RELEASE", "KEEP").all { (met[it] ?: 0) >= 5 }, "$solves boards finished, $met")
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
        assertEquals(Kinds.at(0), t.session.key, "a tap on the picture does nothing")
    }

    @Test
    fun aBoardMadeAheadIsTheSameBoard() {
        val s = Session(MapStore()).apply { finish("e1") }
        s.prepared(s.following, Session.boardOf(s.following)!!)
        s.start(s.following)
        assertEquals("e2" to Session.boardOf("e2"), s.key to s.board)
        val slow = (1..80).map { "e$it" } + (1..80).map { "b$it" } + (1..28).flatMap { listOf("d202701${it + 10}", "d202702${if (it < 10) "0" else ""}$it") }
        val ms = slow.map { k -> System.nanoTime().let { Session.boardOf(k); (System.nanoTime() - it) / 1e6 } }.sorted()
        println("TIMING making a board: typical ${ms[ms.size / 2]} ms, slowest ${ms.last()} ms")
    }
}
