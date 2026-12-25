package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.Kinds
import com.prosperincode.tarn.rules.PATH
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Making a board can take a second or more on a slow phone. So the open one is saved whole beside its moves, and nothing that happens on
 * the main thread makes one: not opening the app, not "Again", not a board that was handed over. The same as in tests/phases.js.
 */
class SavedBoardTest {
    private class Notes(val map: MutableMap<String, String> = HashMap()) : Store {
        override fun get(key: String) = map[key]
        override fun put(key: String, value: String) { map[key] = value }
        override fun keys(): Set<String> = map.keys
    }

    private val made = listOf("d20270104", "e7", "e31", "b3").associateWith { Session.boardOf(it)!! }
    /* path boards are only looked up */
    private val never: (String) -> Board? = { if (it[0] == 'p') Session.boardOf(it) else error("$it was made on the main thread") }

    private fun opened(key: String, store: Store = Notes()) = Session(store, make = never).apply {
        prepared(key, made.getValue(key))
        start(key)
    }

    @Test
    fun openingTheAppOnAMadeBoardMakesNothing() {
        for ((key, board) in made) {
            val store = Notes()
            val s = opened(key, store)
            for (n in 0..board.sol.size) {
                assertNull(Session.unmade(store), "$key after $n")
                val again = Session(store, make = never)
                assertEquals(Triple(key, board, board.sol.take(n)), Triple(again.key, again.board, again.moves.toList()))
                assertEquals(n == board.sol.size, again.solved)
                if (n < board.sol.size) s.play(board.sol[n])
            }
        }
    }

    @Test
    fun afterReopeningUndoRestartAndAgainMakeNothing() {
        for ((key, board) in made) {
            val store = Notes()
            opened(key, store).let { s -> board.sol.take(3).forEach(s::play) }
            val s = Session(store, make = never)
            assertEquals(board.sol[2], s.undo())
            assertEquals(board.sol.take(2), Session(store, make = never).moves)
            s.restart()
            assertEquals(board.stones, s.sim.stones())
            board.sol.forEach(s::play)
            /* "Again" under a finished board */
            val t = Stage(Session(store, make = never)).apply { resize(390f, 844f, 74f, 24f) }
            assertEquals(Phase.KEEP, t.phase)
            t.again()
            assertEquals(Triple(key, board, emptyList()), Triple(t.session.key, t.session.board, t.session.moves))
            /* and the same board from its tile */
            t.start(key)
            assertEquals(key, Session(store, make = never).key)
        }
    }

    @Test
    fun aBoardThatWasHandedOverIsNotMadeAgain() {
        val asked = ArrayList<String>()
        val s = Session(Notes(), make = { asked += it; Session.boardOf(it) })
        asked.clear()
        assertFalse(s.ready("e7"))
        s.prepared("e7", made.getValue("e7"))
        assertTrue(s.ready("e7") && s.ready(Kinds.at(3)))
        s.start("e7")
        s.start(Kinds.at(3))
        s.start("e7")
        assertEquals(listOf(Kinds.at(3)), asked, "path boards are not made, only looked up")
        assertFalse(s.ready("e8"))
    }

    @Test
    fun everyBoardComesBackFromItsText() {
        for (b in PATH.map { it.board } + made.values) {
            assertFalse(' ' in b.text)
            assertEquals(b, Board.read(b.text))
        }
    }

    @Test
    fun aDamagedBoardIsNeverPlayed() {
        assertNull(Board.read(""))
        assertNull(Board.read("1x1;0;;;-1;-1;-1;0"))
        for (b in made.values) for (i in b.text.indices) for (to in listOf("", "9", ";", "-", "x")) {
            val text = b.text.replaceRange(i, i + 1, to)
            /* a change that still gives a board that can be finished does no harm */
            val got = Board.read(text) ?: continue
            assertEquals(got.w * got.h, got.stones.size, text)
            Session(Notes(), make = { got }).apply { start("e1") }.let { s ->
                got.sol.forEach(s::play)
                assertTrue(s.solved, text)
            }
        }
    }

    @Test
    fun aSaveWithoutItsBoardStillOpens() {
        for ((key, board) in made) {
            val moves = board.sol.take(2).joinToString(" ") { "${it.cell}${it.dir}" }
            for (part in listOf("", "4x3;broken ", "${board.text.dropLast(3)} ")) {
                val store = Notes(hashMapOf("now" to "$key 0 $part$moves"))
                assertEquals(key, Session.unmade(store), part)
                val s = Session(store, saved = board, make = never)
                assertEquals(Triple(key, board, board.sol.take(2)), Triple(s.key, s.board, s.moves))
                assertNull(Session.unmade(store), "from now on it is saved whole")
            }
        }
        for (now in listOf("", "p5 0", "p5 0 42", "p101 0", "p101 0 12", "e 0", "x7 0", "p99 0", "e-3 0")) assertNull(Session.unmade(Notes(hashMapOf("now" to now))), now)
        assertNull(Session.unmade(Notes()))
    }

    @Test
    fun movesThatDoNotFitTheBoardAreCutOff() {
        val board = made.getValue("e7")
        val sol = board.sol
        val wrong = (0 until board.stones.size * 4).map { Move(it / 4, it % 4) }.first { !opened("e7").apply { play(sol[0]) }.sim.legal(it) }
        for (bad in listOf("${wrong.cell}${wrong.dir}", "990", "?", "")) {
            val store = Notes(hashMapOf("now" to "e7 0 ${board.text} ${sol[0].cell}${sol[0].dir} $bad ${sol[1].cell}${sol[1].dir}"))
            assertEquals(sol.take(1), Session(store, make = never).moves, "\"$bad\"")
        }
    }

    @Test
    fun whatAFinishedBoardSaysIsTrue() {
        val some = PATH[3].board
        fun line(ends: Int, found: Int): String {
            val store = Notes(hashMapOf("done.e1" to (0 until found).joinToString(" ") { "${100 + it}" }))
            return Session(store, make = { if (it == "e1") some.copy(ends = ends) else PATH[0].board }).apply { start("e1") }.endLine()
        }
        assertEquals("Resting places found: 1", line(0, 1))
        assertEquals("Resting places found: 4", line(0, 4))
        assertEquals("The only place it could rest", line(1, 1))
        assertEquals("Resting places found: 1 of 2", line(2, 1))
        assertEquals("Resting places found: 2 of 3", line(3, 2))
        assertEquals("Every resting place found: 2", line(2, 2))
        /* and on the stored boards nothing says "the only place" where there are more */
        for ((key, board) in made) assertNotNull(opened(key)).let { s ->
            board.sol.forEach(s::play)
            assertEquals(board.ends == 1, s.endLine() == "The only place it could rest", key)
        }
    }
}
