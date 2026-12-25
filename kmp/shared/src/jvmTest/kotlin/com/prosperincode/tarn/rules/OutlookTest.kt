package com.prosperincode.tarn.rules

import kotlinx.serialization.json.*
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Holds [Outlook] to what outlook.js answered: `node tools/make_outlook.js`. */
class OutlookTest {
    private fun read(name: String) = Json.parseToJsonElement(File(System.getProperty("tarn.data"), name).readText()).jsonObject

    private val file = read("outlook.json")
    private val stored = read("boards.json")
    private val asked = file.getValue("asked").jsonArray.map { it.jsonObject }
    private val charts = file.getValue("charts").jsonArray.map { it.jsonObject }

    private val JsonObject.key get() = getValue("key").jsonPrimitive.content
    private val JsonObject.can get() = getValue("can").jsonPrimitive.booleanOrNull
    private val JsonObject.looked get() = getValue("looked").jsonPrimitive.int
    private fun JsonElement.ints() = jsonArray.map { it.jsonPrimitive.int }

    /* boards that are only in this file, and the stored ones, which GoldenTest holds to the generator */
    private val boards = file.getValue("own").jsonObject.mapValues { board(it.value.jsonObject) } + PATH.associate { it.key to it.board } +
        listOf("daily", "endless", "bonus").flatMap { kind -> stored.getValue(kind).jsonObject.map { it.key to board(it.value.jsonObject) } }

    private fun board(key: String) = boards.getValue(key)
    private fun JsonObject.position() = Sim(board(key)).also { s ->
        for (m in getValue("play").jsonArray) m.ints().let { s.apply(Move(it[0], it[1])) }
    }

    @Test
    fun theSameAnswersAfterTheSameNumberOfPositions() {
        assertEquals(300, asked.size)
        assertTrue(asked.count { it.can == null } >= 5)
        for (t in asked) {
            val s = t.position()
            val what = "${t.key} after ${t["play"]}"
            val before = s.stones() to s.white
            val got = Outlook.ask(s)
            assertEquals(t.can, got.can, what)
            assertEquals(t.looked, got.looked, what)
            assertEquals(before, s.stones() to s.white, "$what: asking must not touch the board")
        }
    }

    @Test
    fun oneTooFewIsNeverANo() {
        for (t in asked) {
            if (t.can == null) continue
            val s = t.position()
            assertEquals(t.can, Outlook.canFinish(s, t.looked), "${t.key} after ${t["play"]}, just enough")
            assertNull(Outlook.canFinish(s, t.looked - 1), "${t.key} after ${t["play"]}, one too few")
        }
    }

    @Test
    fun theSameCharts() {
        assertEquals(boards.keys, charts.map { it.key }.toSet())
        assertEquals(154, charts.size)
        fun JsonObject.share(k: String) = getValue(k).jsonPrimitive.doubleOrNull
        for (t in charts) {
            val want = Outlook.Chart(
                t.getValue("ends").ints(), t.getValue("positions").jsonPrimitive.int,
                t.share("rock"), t.share("root"), t.share("white"),
                t.getValue("spires").jsonArray.map { it.jsonPrimitive.double }, t.getValue("crossed").ints(), t.getValue("full").jsonPrimitive.boolean,
            )
            assertEquals(want, Outlook.chart(board(t.key), 1_000_000), t.key)
        }
    }

    @Test
    fun whatIsKnownOfTheBoards() {
        for (p in PATH) assertEquals(p.board.ends, Outlook.chart(p.board).ends.size, p.key)
        /* this one has left the path, for that reason */
        val eight = Board(5, 3, listOf(1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0), emptyList(), rock = listOf(6))
        assertEquals(0.0, Outlook.chart(eight).rock, "the spire of old board 8 was never in the way")
        val made = boards.filterKeys { it[0] in "deb" }
        assertEquals(103, made.size)
        var one = 0
        for ((key, b) in made) {
            val c = Outlook.chart(b)
            assertTrue(c.full, key)
            assertEquals(c.ends.size, b.ends, "$key says how many places it has")
            assertTrue((c.spires + listOfNotNull(c.root, c.white)).all { it >= 0.1 }, "$key: a piece hardly matters")
            if (b.root == Board.NONE && b.ends == 1) one++
        }
        assertTrue(3 * one <= made.count { it.value.root == Board.NONE }, "$one boards without moss have one resting place")
    }

    @Test
    fun itCanBeStoppedFromOutside() {
        var left = 3
        val hard = asked.first { it.can == null }.position()
        val got = Outlook.ask(hard) { left-- > 0 }
        assertNull(got.can)
        assertEquals(3 * 64, got.looked)
        assertNull(Outlook.canFinish(Sim(PATH[0].board)) { false })
        assertFalse(Outlook.chart(board(Kinds.rich)) { false }.full)
    }

    @Test
    fun aBoardTooLargeForTheKeyIsRefused() {
        fun board(w: Int, stones: List<Int>) = Sim(Board(w, 1, stones, emptyList()))
        assertEquals(true, Outlook.canFinish(board(30, List(28) { 0 } + listOf(14, 1))), "30 cells and 15 stones fit")
        assertFailsWith<IllegalArgumentException> { Outlook.canFinish(board(31, List(29) { 0 } + listOf(1, 1))) }
        assertFailsWith<IllegalArgumentException> { Outlook.canFinish(board(2, listOf(15, 1))) }
    }
}
