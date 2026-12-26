package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board
import com.prosperincode.tarn.rules.Kinds
import com.prosperincode.tarn.rules.Move
import com.prosperincode.tarn.rules.Outlook
import com.prosperincode.tarn.rules.PATH
import com.prosperincode.tarn.rules.Sim
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What a screen reader finds on the board and hears of it. The web game has no such words. */
class ReadingTest {
    private class Notes(val map: MutableMap<String, String> = HashMap()) : Store {
        override fun get(key: String) = map[key]
        override fun put(key: String, value: String) { map[key] = value }
        override fun keys(): Set<String> = map.keys
    }

    private fun session(board: Board, done: String? = null) =
        Session(Notes(if (done == null) HashMap() else hashMapOf("done.e1" to done)), make = { board }).apply { start("e1") }

    private fun read(s: Session, sign: String? = null, before: Reading? = null) = Reading(s, sign, before)
    private fun Reading.at(cell: Int) = items.first { it.cell == cell }

    /** Three in a row, and one below the last. */
    private val row = Board(3, 2, listOf(1, 1, 1, 0, 0, 1), emptyList())

    /** The words against the rules, on every stored board and in many positions. */
    @Test
    fun everyPileIsThereAndItsActionsAreItsLegalMoves() {
        val made = listOf("d20270104", "e3", "e7", "e12", "b2").map { Session.boardOf(it)!! }
        val chance = Random(17)
        var seen = 0
        for (board in PATH.map { it.board } + made) {
            val s = session(board)
            repeat(12) {
                s.restart()
                while (true) {
                    val now = read(s)
                    val piles = board.stones.indices.filter { s.sim[it] > 0 }
                    assertEquals(piles, now.items.filter { it.pile }.map { it.cell })
                    assertEquals((piles + board.rock + listOf(board.ring).filter { it != Board.NONE }).distinct().sorted(), now.items.map { it.cell }, "in reading order")
                    assertEquals(now.items.size, now.items.map { it.id }.toSet().size)
                    assertEquals(s.sim.moves(), now.items.flatMap { item -> item.moves.map { it.first } })
                    for (item in now.items) for ((m, words) in item.moves) {
                        val way = listOf("right", "down", "left", "up")[m.dir]
                        assertEquals("Skip $way to a pile of ${s.sim[s.sim.land(m.cell, m.dir)]}, making ${s.sim.gain(m)}", words)
                    }
                    for (item in now.items.filter { it.pile }) {
                        assertTrue(item.text.startsWith("${s.sim[item.cell]} stone"), item.text)
                        assertTrue("row ${item.cell / board.w + 1}, column ${item.cell % board.w + 1}" in item.text, item.text)
                    }
                    seen++
                    s.play(s.sim.moves().ifEmpty { break }.random(chance))
                }
            }
        }
        assertTrue(seen > 3000, "$seen positions")
    }

    @Test
    fun eachKindOfPileSaysWhatItIs() {
        val now = read(session(row))
        assertEquals(listOf("1 stone, row 1, column 1", "1 stone, row 1, column 2", "1 stone, row 1, column 3", "1 stone, row 2, column 3"), now.items.map { it.text })
        assertEquals(listOf("Skip right to a pile of 1, making 2", "Skip left to a pile of 1, making 2"), now.at(1).moves.map { it.second })
        assertEquals("Skip right to a pile of 1, making 2. Skip left to a pile of 1, making 2.", now.at(1).answer)

        val tall = read(session(row.copy(stones = listOf(3, 1, 1, 0, 0, 1)))).at(0)
        assertEquals("3 stones, row 1, column 1, cannot move now" to emptyList(), tall.text to tall.moves)
        assertEquals(tall.text, tall.answer, "whoever asks hears it again")

        assertEquals("1 stone, row 1, column 2, mossy, stays where it is", read(session(row.copy(root = 1))).at(1).text)
        val quartz = read(session(row.copy(white = 1)))
        assertEquals("1 stone, row 1, column 2, quartz on top, nothing can land on it", quartz.at(1).text)
        assertEquals("1 stone, row 1, column 1, cannot move now", quartz.at(0).text, "it stands beside the quartz")
        assertEquals("1 stone, row 1, column 2, in the ring", read(session(row.copy(ring = 1))).at(1).text)
        assertEquals("2 stones, row 1, column 2, mossy, stays where it is, in the ring", read(session(row.copy(stones = listOf(1, 2, 1, 0, 0, 1), root = 1, ring = 1))).at(1).text)
    }

    @Test
    fun theQuartzIsNamedWhereItIsNow() {
        val s = session(row.copy(white = 1))
        s.play(Move(1, 0))
        assertEquals(listOf("1 stone, row 1, column 1, cannot move now", "2 stones, row 1, column 3, quartz on top, nothing can land on it", "1 stone, row 2, column 3, cannot move now"),
            read(s).items.map { it.text }.map { it.replace("land on it, cannot move now", "land on it") })
    }

    @Test
    fun spiresAndTheEmptyRingAreItemsWithoutActions() {
        val s = session(row.copy(rock = listOf(3), ring = 1))
        assertEquals("Spire, row 2, column 1, nothing can skip across it", read(s).at(3).text)
        s.play(Move(1, 0))
        val now = read(s)
        assertEquals("The ring, empty, row 1, column 2", now.at(1).text)
        for (cell in listOf(1, 3)) now.at(cell).let { assertTrue(!it.pile && it.moves.isEmpty() && it.answer == it.text) }
    }

    @Test
    fun aMarkedPlaceIsNamed() {
        val s = session(row, "0")
        assertEquals(listOf("1 stone, row 1, column 1, rested here before", "1 stone, row 1, column 2"), read(s).items.take(2).map { it.text })
        s.play(Move(1, 2))
        assertEquals("2 stones, row 1, column 1, rested here before", read(s).at(0).text.removeSuffix(", cannot move now"), "whoever stands there")
        assertTrue(read(session(row.copy(ends = 1), "0")).items.none { "rested" in it.text }, "where there is only one place it would say nothing")
    }

    /** A reader stays with an item for as long as it has the same id. */
    @Test
    fun theReaderStaysWithThePileThatMoves() {
        val s = session(row)
        val first = read(s)
        val mover = first.at(1).id
        s.play(Move(1, 2))
        val second = read(s, null, first)
        assertEquals(mover to mover, second.at(0).id to second.moved)
        s.play(Move(0, 0))
        val third = read(s, null, second)
        assertEquals(mover to mover, third.at(2).id to third.moved)
        s.undo()
        val back = read(s, null, third)
        assertEquals(mover to mover, back.at(0).id to back.moved)
        assertEquals(first.at(2).id, back.at(2).id, "the pile below is there again")
        s.undo()
        assertEquals(first.items.map { it.id to it.text }, read(s, null, back).items.map { it.id to it.text })
    }

    @Test
    fun oneLineSaysWhatHappened() {
        val s = session(row)
        val open = read(s)
        assertEquals("Board, 4 piles. Bring all stones to one pile." to true, open.line to open.aloud)
        val same = read(s, null, open)
        assertEquals(Triple(open.line, true, open.opening), Triple(same.line, same.aloud, same.opening), "nothing happened")

        /* the pile says its own new words, so the line does not say them too */
        s.play(Move(1, 2))
        val moved = read(s, null, same)
        assertEquals(Triple("2 stones, row 1, column 1.", false, open.opening), Triple(moved.line, moved.aloud, moved.opening))
        val later = read(s, "This cannot be finished from here", moved)
        assertEquals("This cannot be finished from here." to true, later.line to later.aloud)
        assertEquals(moved.moved, later.moved)
        s.play(Move(0, 0))
        val still = read(s, "This cannot be finished from here", later)
        assertEquals("3 stones, row 1, column 3." to false, still.line to still.aloud, "it is not said again with every move")
        val stuck = read(s, "No move is left", still)
        assertEquals("No move is left." to true, stuck.line to stuck.aloud)
        s.undo()
        val undone = read(s, null, stuck)
        assertEquals("2 stones, row 1, column 1." to false, undone.line to undone.aloud)

        s.play(Move(0, 0))
        val two = read(s, null, undone)
        s.restart()
        val again = read(s, null, two)
        assertEquals(Triple(open.line, true, open.opening + 1), Triple(again.line, again.aloud, again.opening))
        assertEquals(Board.NONE, again.moved)
        s.start("e2")
        assertNotEquals(again.opening, read(s, null, again).opening, "another board")
    }

    /** The pile that is taken back is not always the one that landed last. */
    @Test
    fun theOneThatComesBackIsTheOneThatIsSaid() {
        val s = session(row)
        s.play(Move(1, 2))
        val one = read(s)
        s.play(Move(5, 3))
        val two = read(s, null, one)
        s.undo()
        val back = read(s, null, two)
        assertEquals(5, back.items.first { it.id == back.moved }.cell)
        assertEquals("1 stone, row 2, column 3.", back.line)
    }

    @Test
    fun aBoardWithARingSaysSo() {
        assertEquals("Board, 4 piles. Bring all stones to one pile in the ring.", read(session(row.copy(ring = 0))).line)
    }

    @Test
    fun aBoardThatWasLeftOpenSaysHowItStands() {
        val s = session(row)
        s.play(Move(1, 2))
        val lost = "Board, 3 piles. Bring all stones to one pile. This cannot be finished from here."
        assertEquals(lost, read(s, "This cannot be finished from here").line)
        /* the answer mostly comes a moment after the board, and must not take its place */
        val open = read(s)
        val told = read(s, "This cannot be finished from here", open)
        assertEquals(Triple(lost, true, open.opening), Triple(told.line, told.aloud, told.opening))
        assertEquals(lost, read(s, "This cannot be finished from here", told).line)
    }

    @Test
    fun theFinishedCairnHasNothingToAsk() {
        val s = Session(Notes())
        s.board.sol.forEach(s::play)
        val n = s.board.stones.sum()
        val cairn = read(s).items.single()
        assertEquals("$n stones, row 1, column ${s.sim.way() + 1}", cairn.text)
        assertTrue(cairn.moves.isEmpty())
        assertNull(cairn.answer)
        assertEquals("Picture of a cairn of $n stones", Reading.cairn(s))
    }

    /* ---------- a move from a screen reader ---------- */

    private fun stage(key: String = Kinds.at(2)) = Stage(Session(Notes()).apply { start(key) }).apply { resize(390f, 844f, 74f, 24f) }
    private fun Stage.run(frames: Int) = repeat(frames) { tick(1 / 60f) }
    private fun Stage.stones() = piles.map { it.stones.size }.also { now -> for (f in flights) assertTrue(now.size > f.to) }

    @Test
    fun anActionIsAMoveLikeAnyOther() {
        val key = Kinds.at(2)
        val a = stage(key)
        val b = stage(key)
        for (m in a.session.board.sol) {
            assertTrue(a.act(m))
            b.send(m)
            assertEquals(b.session.moves, a.session.moves)
            a.run(20)
            b.run(20)
            assertEquals(b.stones() to b.flights.size, a.stones() to a.flights.size)
        }
        assertTrue(a.session.solved)
        while (a.phase != Phase.KEEP) a.tick(1 / 60f)
        assertTrue(!a.act(a.session.board.sol[0]), "the board is over")
    }

    /** What a screen reader offers may be a moment old. */
    @Test
    fun anActionThatIsTooLateDoesNothing() {
        val t = stage()
        val m = t.session.board.sol[0]
        assertTrue(t.act(m))
        assertTrue(!t.act(m), "the pile has gone")
        t.undoDown()
        assertTrue(!t.act(t.session.sim.moves()[0]), "undo is pressed")
        assertEquals(1, t.session.moves.size)
        t.undoUp()
        assertEquals(0, t.session.moves.size)
        /* a pile that a thumb has chosen is put down */
        t.down(t.at.x(1), t.at.y(1))
        t.up()
        assertEquals(1, t.thumb.picked)
        assertTrue(t.act(m))
        assertEquals(Board.NONE, t.thumb.picked)
    }

    @Test
    fun undoSaysWhatItsGlowAndItsRingSay() {
        val t = stage(PATH.first { p -> Sim(p.board).let { s -> s.moves().any { m -> s.copy().run { apply(m); stuck() } } } }.key)
        assertNull(t.sign)
        val dead = t.session.sim.moves().first { m -> t.session.sim.copy().run { apply(m); stuck() } }
        t.act(dead)
        assertEquals("No move is left", t.sign)
        t.undo()
        assertNull(t.sign)
    }

    @Test
    fun undoSaysThatABoardIsLost() {
        val t = Stage(session(Board(4, 3, listOf(0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 1), emptyList())), oracle = { from, answer -> answer(Outlook.canFinish(from)) }).apply { resize(390f, 844f, 74f, 24f) }
        t.act(Move(3, 2))
        assertNull(t.sign, "one lost move says nothing")
        t.act(Move(8, 0))
        assertEquals("This cannot be finished from here", t.sign)
        t.act(Move(9, 0))
        assertEquals("No move is left", t.sign)
        repeat(3) { t.undo() }
        assertNull(t.sign)
    }
}
