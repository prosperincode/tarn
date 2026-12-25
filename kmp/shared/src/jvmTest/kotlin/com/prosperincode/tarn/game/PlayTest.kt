package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.PATH_BOARDS
import com.prosperincode.tarn.rules.Rng
import com.prosperincode.tarn.rules.Sim
import com.prosperincode.tarn.sound.Note
import com.prosperincode.tarn.sound.Senses
import com.prosperincode.tarn.sound.Silence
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
    fun aFinishedBoardIsKeptUntilThePlayerLeavesIt() {
        val store = MapStore()
        val s = Session(store).apply { start("p3") }
        s.board.sol.forEach(s::play)
        assertEquals("Resting places found: 1 of 3", s.endLine())
        val again = Session(store)
        assertEquals("p3" to s.moves, again.key to again.moves)
        assertTrue(again.solved)
        assertEquals("Resting places found: 1 of 3", again.endLine(), "opening it again finds nothing new")
        assertEquals("p4" to emptyList(), again.apply { next() }.let { it.key to it.moves })
        assertEquals("p4", Session(store).key)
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
        assertEquals("p0" to s.board.sol, Session(store).let { it.key to it.moves }, "a board at rest stays finished")
    }

    @Test
    fun touchingAndUndoingAtRandomNeverPartsThePictureFromTheRules() {
        for (key in listOf("p4", "p10", "p14", "p15", "e9")) for (calm in listOf(false, true)) {
            val s = Session(MapStore()).apply { start(key) }
            val t = Stage(s).apply { quiet = calm; resize(360f, 740f, 74f, 24f) }
            val r = Rng(key.length * 7L + s.board.sol.size)
            repeat(4000) {
                when (r.int(0, 15)) {
                    0, 1, 2 -> t.down(r.int(0, 360).toFloat(), r.int(0, 740).toFloat())
                    3, 4 -> s.sim.moves().let { m -> if (m.isNotEmpty()) drag(t, r.pick(m)) }
                    5, 6 -> t.move(r.int(0, 360).toFloat(), r.int(0, 740).toFloat())
                    7 -> t.up()
                    8 -> t.undo()
                    9 -> if (r.int(0, 8) == 0) t.restart()
                    10 -> if (r.int(0, 20) == 0) t.cancel() else if (r.int(0, 40) == 0) t.resize(411f, 890f, 74f, 24f)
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

    /** The stones the moves ask for, and those on the lake, with the ones in the air counted where they will land. */
    private fun dealt(t: Stage) = gather(t.session.board, deal(t.session.board, t.session.key.drop(1).toInt()), t.session.moves).map { st -> st.map { it.id } }
    private fun stones(t: Stage) = t.piles.map { p -> (p.stones + t.flights.filter { it.to == p.cell }.flatMap { it.stones }).map { it.id } }

    /** Board 16 after [moves] moves, everything at rest. */
    private fun sixteen(moves: Int, senses: Senses = Silence) = Stage(Session(MapStore()), senses).sized().apply {
        start("p15")
        for (m in session.board.sol.take(moves)) {
            drag(this, m)
            repeat(80) { tick(1 / 60f) }
        }
    }

    @Test
    fun aTapOnUndoTakesBackOneMoveWhenItIsLetGo() {
        val t = sixteen(3)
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
            val t = sixteen(8, ear).apply { quiet = calm }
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
            assertEquals(8 to 8, ear.heard.count { it == "STONE" } to ear.heard.count { it == "buzz" })
        }
        val t = sixteen(8)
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
            val t = sixteen(5)
            t.undoDown()
            repeat(before) { t.tick(1 / 60f) }
            t.end()
            repeat(60) { t.tick(1 / 60f) }
            t.undoUp()
            assertEquals(left, t.session.moves.size, "$name after $before frames")
        }
        for ((name, go) in mapOf<String, Stage.() -> Unit>("start again" to { restart() }, "another board" to { start("p4") })) {
            val t = sixteen(5)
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
        val t = sixteen(4)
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
        val t = Stage(Session(MapStore())).sized().apply { start("p8") }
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
        val t = sixteen(9, object : Senses by Silence {
            override fun play(note: Note, wait: Float) { levels += note.level }
        })
        levels.clear()
        t.undoDown()
        t.until { session.moves.isEmpty() }
        assertEquals(9, levels.size)
        levels.forEachIndexed { i, v -> assertEquals(0.025f * maxOf(0.5f, List(i) { 0.9f }.fold(1f, Float::times)), v, 1e-6f) }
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

    /** Writes down everything it is asked to play. */
    private class Ear : Senses {
        val heard = ArrayList<String>()
        override fun play(note: Note, wait: Float) { heard += note.timbre.name }
        override fun drone(note: Note?) { heard += "drone" }
        override fun buzz(ms: Int) { heard += "buzz" }
        override fun buzz(on: Int, off: Int, again: Int) { heard += "buzz" }
        override fun sound(on: Boolean) = Unit
    }

    private fun Stage.sized() = apply { resize(390f, 844f, 74f, 24f) }

    private fun Stage.until(there: Stage.() -> Boolean) {
        while (!there()) tick(1 / 60f)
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
        for (key in listOf("p0", "p15", "d20270104", "e3", "b2")) for (calm in listOf(false, true)) for ((name, wait) in moments) {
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
            again.next()
            assertEquals(Triple(following, Phase.PLAY, emptyList()), Triple(again.session.key, again.phase, again.session.moves), what)
            assertEquals(listOf("drone"), ear.heard, what)
            assertEquals(following, Session(store).key, what)
        }
    }

    @Test
    fun finishedIsWorkedOutFromTheMovesAndNotReadFromTheSave() {
        val sol = PATH_BOARDS[4].sol
        fun open(flag: Int, moves: List<Move>) =
            Stage(Session(MapStore(hashMapOf("now" to (listOf("p4", "$flag") + moves.map { "${it.cell}${it.dir}" }).joinToString(" "))))).let { Triple(it.session.key, it.phase, it.session.moves) }
        for (flag in 0..1) {
            assertEquals(Triple("p4", Phase.KEEP, sol), open(flag, sol))
            assertEquals(Triple("p4", Phase.PLAY, sol.dropLast(1)), open(flag, sol.dropLast(1)))
        }
        assertEquals("p0", Session(MapStore(hashMapOf("now" to "p99 1 42"))).key, "a finished board that no longer exists")
    }

    @Test
    fun aFinishedBoardWithNoPictureGetsOneWhenItIsOpened() {
        val whole = MapStore().also { Session(it).finish("p4") }
        for (lost in listOf(setOf("keep.p4"), setOf("keep.p4", "done.p4"))) {
            val store = MapStore((whole.map - lost).toMutableMap())
            assertEquals("p4", Session(store).key)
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
                    if (t.phase == Phase.KEEP) if (r.int(0, 5) > 0) t.next() else t.again()
                    if (t.session.key[0] != 'p' && r.int(0, 2) == 0) t.start("p${r.int(0, 16)}")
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
