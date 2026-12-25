package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board
import com.prosperincode.tarn.rules.Kinds
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.Outlook
import com.prosperincode.tarn.rules.PATH
import com.prosperincode.tarn.rules.PathBoard
import com.prosperincode.tarn.rules.Rng
import com.prosperincode.tarn.rules.Sim
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The light moves on only while the board can still be finished, and a ring comes round undo when the player goes on in vain. Whatever
 * the answers do, no move changes and nobody is told "lost" on a board that can be finished. The same as tests/light.js.
 */
class LightTest {
    private class Notes(val map: MutableMap<String, String> = HashMap()) : Store {
        override fun get(key: String) = map[key]
        override fun put(key: String, value: String) { map[key] = value }
        override fun keys(): Set<String> = map.keys
    }

    /** A board of the old path, kept here because the path will change. Always building the tallest pile can end with 1 and 8 stones. */
    private val ringed = Board(5, 3, listOf(1, 1, 0, 0, 0, 1, 0, 0, 0, 1, 1, 1, 1, 1, 1), moves("12 132 91 120 112 51 142 01"), ring = 10, ends = 1)
    private val tallest = moves("12 01 51 112 120 142 132")
    private val lost = 5
    private val joins = 8

    private fun moves(s: String) = s.split(' ').map { Move(it.dropLast(1).toInt(), it.last().digitToInt()) }
    private val now = Oracle { from, answer -> answer(Outlook.canFinish(from)) }

    private fun open(oracle: Oracle, board: Board = ringed, store: Store = Notes()) = Stage(Session(store), oracle = oracle).apply {
        resize(390f, 844f, 74f, 24f)
        session.prepared("p90", board)
        start("p90")
    }

    private fun Stage.run(frames: Int) = repeat(frames) { tick(1 / 60f) }

    private fun Stage.drag(m: Move) {
        val x = at.x(m.cell)
        val y = at.y(m.cell)
        down(x, y)
        for (k in 1..5) move(x + listOf(1, 0, -1, 0)[m.dir] * 10.4f * k, y + listOf(0, 1, 0, -1)[m.dir] * 10.4f * k)
        up()
    }

    private fun near(want: Float, got: Float, what: String, off: Float = 2e-3f) = assertTrue(abs(want - got) <= off, "$what: want $want, got $got")

    @Test
    fun theSunHoldsOnceTheBoardIsLostAndTheRingComesWithTheNextMove() {
        val t = open(now)
        tallest.forEachIndexed { i, m ->
            assertEquals(t.session.sim.moves().maxOf(t.session.sim::gain), t.session.sim.gain(m))
            t.drag(m)
            val before = t.progress
            var top = 0f
            repeat(300) { t.run(1); top = maxOf(top, t.progress) }
            val n = i + 1
            near(minOf(n, lost - 1) / 8f, t.progress, "light after move $n")
            if (n >= lost) assertTrue(top <= 0.5f && t.progress >= before, "it holds after move $n")
            assertEquals(if (n == 6) 1f else 0f, t.ring, "ring after move $n")
            assertEquals(n == 6, t.vain)
            near(if (n == 7) 1f else 0f, t.glow, "glow after move $n")
        }
        assertEquals(listOf(1, 8), t.session.sim.stones().filter { it > 0 }.sorted())
        /* back again. The ring stays until the board can be finished, also after the first lost move */
        for (n in 6 downTo 4) {
            t.undo()
            t.run(60)
            assertEquals(n to if (n >= lost) 1f else 0f, t.session.moves.size to t.ring)
        }
        t.drag(Move(9, 1))
        t.run(300)
        near(5 / 8f, t.progress, "the light goes on")
        assertEquals(0f, t.ring)
    }

    @Test
    fun theRingTakesItsTimeAndIsStillInBetween() {
        val t = open(now)
        tallest.take(6).forEach { m -> t.drag(m) }
        t.run(18)
        near(0.5f, t.ring, "half way in", 0.03f)
        t.run(60)
        assertEquals(1f, t.ring)
        t.undo()
        t.undo()
        t.run(9)
        near(0.5f, t.ring, "half way out", 0.03f)
        t.restart()
        t.run(60)
        assertEquals(0f, t.ring)
    }

    @Test
    fun aLateOrMissingAnswerOnlyEverMovesTheLight() {
        for (wait in listOf(0, 6, 29, 50, Int.MAX_VALUE)) {
            var f = 0
            val box = ArrayDeque<Pair<Int, () -> Unit>>()
            val t = open({ from, answer -> if (wait == 0) now.ask(from, answer) else if (wait < Int.MAX_VALUE) box += f + wait to { now.ask(from, answer) } })
            var back = 0
            fun go(n: Int) = repeat(n) {
                while (box.isNotEmpty() && box.first().first <= f) box.removeFirst().second()
                val was = t.progress
                t.run(1)
                f++
                if (t.progress < was - 1e-6f) back++
            }
            tallest.forEachIndexed { i, m ->
                t.drag(m)
                assertEquals(i + 1, t.session.moves.size)
                val was = t.progress
                go(28)
                if (wait > 28 && i < lost - 1) near(was, t.progress, "answers after $wait: the light waits", 0.01f)
                go(5)
                if (wait > 28 && i < lost - 1) assertTrue(t.progress > was + 1e-4f, "answers after $wait: but not for ever")
                go(120)
            }
            go(400)
            assertEquals(wait == 50, back > 0, "answers after $wait: the light went back")
            near(if (wait == Int.MAX_VALUE) 7 / 8f else 0.5f, t.progress, "answers after $wait: in the end")
            assertEquals(Sim(ringed).also { s -> tallest.forEach(s::apply) }.stones(), t.session.sim.stones())
        }
    }

    @Test
    fun anAnswerAboutMovesThatAreGoneIsThrownAway() {
        fun said(go: Stage.() -> Unit): Boolean {
            val box = ArrayList<(Boolean?) -> Unit>()
            val t = open({ _, answer -> box += answer })
            t.drag(tallest[0])
            t.go()
            box[0](false)
            t.drag(t.session.sim.moves()[0])
            return t.vain
        }
        assertTrue(said { })
        assertTrue(said { drag(tallest[1]) }, "one more move does not make it old")
        assertTrue(said { undo(); drag(tallest[0]) }, "the same move again")
        assertTrue(!said { undo() })
        assertTrue(!said { restart() })
        assertTrue(!said { undo(); drag(tallest[1]) }, "another move")
        assertTrue(!said { session.prepared("p91", ringed); start("p91"); drag(tallest[0]) }, "another board")
        /* and the other move is asked about too */
        val box = ArrayList<(Boolean?) -> Unit>()
        val t = open({ _, answer -> box += answer })
        t.drag(tallest[0])
        t.undo()
        t.drag(tallest[1])
        assertEquals(2, box.size)
        box[1](false)
        t.drag(t.session.sim.moves()[0])
        assertTrue(t.vain)
    }

    @Test
    fun theWinningMoveAlwaysGivesTheWholeLight() {
        for (oracle in listOf(now, Oracle { _, _ -> }, Oracle { _, answer -> answer(null) })) {
            val t = open(oracle)
            ringed.sol.forEach { t.drag(it); t.run(1) }
            t.run(60)
            assertTrue(t.progress > 0.7f, "it does not wait: ${t.progress}")
            while (t.phase != Phase.KEEP) t.run(1)
            assertEquals(1f to 0f, t.evening to t.ring)
        }
    }

    @Test
    fun aBoardLeftOpenComesBackInItsOwnLight() {
        for (n in 4..7) {
            val store = Notes()
            open(now, store = store).let { t -> tallest.take(n).forEach { m -> t.drag(m) } }
            val saved = store.map.getValue("now")
            assertEquals(2 + n, saved.split(' ').size, "nothing new is saved")
            /* on a path that has this board, so that it can be opened from its key */
            val path = PATH + PathBoard("p90", 1, ringed)
            val t = Stage(Session(store, path = path), oracle = now).apply { resize(390f, 844f, 74f, 24f) }
            assertEquals(ringed.stones to n, t.session.board.stones to t.session.moves.size)
            near(minOf(n, lost - 1) / 8f, t.progress, "the first picture at move $n")
            t.run(100)
            near(minOf(n, lost - 1) / 8f, t.progress, "and it stays")
            assertEquals(if (n == 6) 1f else 0f, t.ring)
            /* answers that come after the first picture: from the first hour up, never too far and back */
            val box = ArrayDeque<() -> Unit>()
            val late = Stage(Session(store, path = path), oracle = { from, answer -> box += { now.ask(from, answer) } }).apply { resize(390f, 844f, 74f, 24f) }
            assertEquals(0f, late.progress)
            var was = 0f
            repeat(200) {
                late.run(1)
                box.removeFirstOrNull()?.invoke()
                assertTrue(late.progress >= was && late.progress <= minOf(n, lost - 1) / 8f + 1e-6f)
                was = late.progress
            }
        }
    }

    @Test
    fun heldUndoTakesTheRingAwayWhenTheBoardCanBeFinished() {
        val t = open(now)
        tallest.take(6).forEach { t.drag(it); t.run(80) }
        t.undoDown()
        while (t.session.moves.size > 2) {
            val gone = t.session.moves.size >= lost
            val was = t.ring
            t.run(1)
            assertTrue(if (gone) t.ring == 1f else t.ring < was || was == 0f, "${t.session.moves.size} moves, ring ${t.ring}")
        }
        t.undoUp()
        assertEquals(0f, t.ring)
    }

    /** Random games on stored boards. What is true is worked out here, by looking at everything that can follow. */
    @Test
    fun neitherTheSunNorTheRingEverSaysLostOnABoardThatCanBeFinished() {
        var holds = 0
        for (key in PATH.map { it.key }.filter { Kinds.board(it).sol.size >= 5 } + listOf("d20270104", "e2", "e9", "b2")) {
            val board = Session.boardOf(key)!!
            val known = HashMap<Sim.Key, Boolean>()
            fun can(s: Sim): Boolean = known[s.key()] ?: (s.solved() || s.moves().any { m -> can(s.copy().also { it.apply(m) }) }).also { known[s.key()] = it }
            val r = Rng(key.length * 13L + board.sol.size)
            val t = open(now, board)
            repeat(300) {
                val moves = t.session.sim.moves()
                if (moves.isEmpty() || r.int(0, 7) == 0) t.undo() else t.drag(r.pick(moves))
                if (t.session.solved) return@repeat t.restart()
                val fine = can(t.session.sim)
                if (!fine) holds++
                val was = t.progress
                t.tick(0.05f)
                if (fine) assertTrue(!t.vain, "$key, step $it: a ring on a board that can be finished")
                /* the light is where the last good position was, or on its way there from below or above */
                val s = Sim(board)
                val good = t.session.moves.takeWhile { m -> s.apply(m); can(s) }.size / (board.stones.count { c -> c > 0 } - 1f)
                assertTrue(if (was <= good) t.progress in was..good + 1e-6f else t.progress in good - 1e-6f..was, "$key, step $it: from $was to ${t.progress}, not towards $good")
            }
        }
        assertTrue(holds > 300, "$holds")
    }
}
