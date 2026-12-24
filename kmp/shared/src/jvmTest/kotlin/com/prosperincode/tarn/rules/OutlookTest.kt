package com.prosperincode.tarn.rules

import com.prosperincode.tarn.game.Session.Companion.boardOf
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
    private val file = Json.parseToJsonElement(File(System.getProperty("tarn.data"), "outlook.json").readText()).jsonObject
    private val asked = file.getValue("asked").jsonArray.map { it.jsonObject }
    private val charts = file.getValue("charts").jsonArray.map { it.jsonObject }

    private val JsonObject.key get() = getValue("key").jsonPrimitive.content
    private val JsonObject.can get() = getValue("can").jsonPrimitive.booleanOrNull
    private val JsonObject.looked get() = getValue("looked").jsonPrimitive.int
    private fun JsonElement.ints() = jsonArray.map { it.jsonPrimitive.int }

    private fun board(key: String) = checkNotNull(boardOf(key)) { "no board $key" }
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
        assertEquals(119, charts.size)
        fun JsonObject.share(k: String) = getValue(k).jsonPrimitive.doubleOrNull
        for (t in charts) {
            val want = Outlook.Chart(
                t.getValue("ends").ints(), t.getValue("positions").jsonPrimitive.int,
                t.share("rock"), t.share("root"), t.share("white"), t.getValue("full").jsonPrimitive.boolean,
            )
            assertEquals(want, Outlook.chart(board(t.key), 1_000_000), t.key)
        }
    }

    @Test
    fun whatIsKnownOfTheBoards() {
        for ((i, b) in PATH_BOARDS.withIndex()) assertEquals(b.ends, Outlook.chart(b).ends.size, "p$i")
        assertEquals(0.0, Outlook.chart(PATH_BOARDS[7]).rock, "the spire of p7 is never in the way")
        val made = charts.filter { it.key[0] != 'p' }
        assertEquals(103, made.size)
        assertEquals(89, made.count { Outlook.chart(board(it.key)).ends.size == 1 }, "made boards with one resting place")
    }

    @Test
    fun itCanBeStoppedFromOutside() {
        var left = 3
        val hard = asked.first { it.can == null }.position()
        val got = Outlook.ask(hard) { left-- > 0 }
        assertNull(got.can)
        assertEquals(3 * 256, got.looked)
        assertNull(Outlook.canFinish(Sim(PATH_BOARDS[0])) { false })
        assertFalse(Outlook.chart(PATH_BOARDS[15]) { false }.full)
    }

    @Test
    fun aBoardTooLargeForTheKeyIsRefused() {
        fun board(w: Int, stones: List<Int>) = Sim(Board(w, 1, stones, emptyList()))
        assertEquals(true, Outlook.canFinish(board(30, List(28) { 0 } + listOf(14, 1))), "30 cells and 15 stones fit")
        assertFailsWith<IllegalArgumentException> { Outlook.canFinish(board(31, List(29) { 0 } + listOf(1, 1))) }
        assertFailsWith<IllegalArgumentException> { Outlook.canFinish(board(2, listOf(15, 1))) }
    }
}
