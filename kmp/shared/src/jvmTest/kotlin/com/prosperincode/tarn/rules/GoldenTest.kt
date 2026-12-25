package com.prosperincode.tarn.rules

import kotlinx.serialization.json.*
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A board as the web game writes it. */
internal fun board(o: JsonObject): Board {
    fun JsonElement.ints() = jsonArray.map { it.jsonPrimitive.int }
    fun cell(k: String) = o[k]?.jsonPrimitive?.int ?: -1
    return Board(
        cell("w"), cell("h"), o.getValue("c").ints(), o.getValue("sol").jsonArray.map { m -> m.ints().let { Move(it[0], it[1]) } },
        o["rock"]?.ints().orEmpty(), cell("root"), cell("white"), cell("ring"), o["ends"]?.jsonPrimitive?.int ?: 0,
    )
}

/** Holds the Kotlin rules to the same files as `node tests/run.js`. */
class GoldenTest {
    private fun read(name: String) = Json.parseToJsonElement(File(System.getProperty("tarn.data"), name).readText()).jsonObject

    private val golden = read("golden.json")
    private val levels = read("levels.json").getValue("levels").jsonArray.map { it.jsonObject }

    private fun JsonElement.ints() = jsonArray.map { it.jsonPrimitive.int }
    private fun JsonElement.moves() = jsonArray.map { m -> m.ints().let { Move(it[0], it[1]) } }
    private fun JsonObject.text(k: String) = getValue(k).jsonPrimitive.content
    private fun JsonObject.list(k: String) = getValue(k).jsonArray.map { it.jsonObject }

    private fun level(key: String) = board(levels.first { it.text("key") == key }.getValue("board").jsonObject)

    private fun check(what: String, s: Sim, want: JsonObject) {
        for ((k, v) in want) {
            val got: Any = when (k) {
                "c" -> s.stones()
                "white" -> s.white
                "note" -> s.note
                "moves" -> s.moves().size
                "solved" -> s.solved()
                "stuck" -> s.stuck()
                else -> error("golden.json has a new field: $k")
            }
            assertEquals(if (v is JsonArray) v.ints() else v.jsonPrimitive.booleanOrNull ?: v.jsonPrimitive.int, got, "$what $k")
        }
    }

    @Test
    fun randomNumbersMatch() {
        val seeds = golden.list("rng")
        assertEquals(6, seeds.size)
        for (t in seeds) {
            val seed = t.text("seed").toLong()
            val raw = Rng(seed)
            for (v in t.getValue("raw").jsonArray) assertEquals(v.jsonPrimitive.double, raw.next(), "raw, seed $seed")
            val ints = Rng(seed)
            assertEquals(t.getValue("int0to10").ints(), t.getValue("int0to10").ints().map { ints.int(0, 10) }, "int, seed $seed")
            assertEquals(t.getValue("shuffle0to7").ints(), Rng(seed).shuffle((0..7).toMutableList()), "shuffle, seed $seed")
        }
    }

    @Test
    fun pathBoardsMatchTheirFile() {
        assertEquals(levels.map { it.text("key") to it.text("shore").toInt() }, PATH.map { it.key to it.shore })
        assertEquals(levels.map { level(it.text("key")) }, PATH.map { it.board })
        for (shore in 1..5) assertEquals((1..10).map { "p${100 * shore + it}" }, PATH.filter { it.shore == shore }.map { it.key }, "shore $shore")
        assertEquals(PATH.size, PATH.map { it.key }.toSet().size, "a key belongs to one board")
    }

    @Test
    fun everyStepOfEveryPathBoardMatches() {
        val paths = golden.list("paths")
        assertEquals(PATH.map { it.key }, paths.map { it.text("key") })
        for (p in paths) {
            val key = p.text("key")
            val steps = p.list("steps")
            val s = Sim(level(key))
            check("$key start", s, steps[0])
            assertEquals(p.getValue("firstMoves").moves(), s.moves(), "$key first moves")
            p.getValue("sol").moves().forEachIndexed { i, m ->
                assertTrue(s.legal(m), "$key move ${i + 1} is legal")
                assertEquals(s.apply(m), s.last)
                check("$key after move ${i + 1}", s, steps[i + 1])
            }
            assertEquals(p.text("way").toInt(), s.way(), "$key way")
        }
    }

    @Test
    fun deadEndsMatch() {
        val ends = golden.list("deadEnds")
        assertTrue(ends.size >= 30)
        /* one of every board but these, on which nothing can go wrong */
        assertEquals(setOf("p101", "p102", "p201"), PATH.map { it.key }.toSet() - ends.map { it.text("key") }.toSet())
        for (d in ends) {
            val s = Sim(level(d.text("key")))
            d.getValue("play").moves().forEach(s::apply)
            check("${d.text("key")} dead end", s, d.getValue("end").jsonObject)
        }
    }

    @Test
    fun generatorMakesTheSameBoards() {
        val file = read("boards.json")
        var made = 0
        for (kind in Kind.entries) for ((key, want) in file.getValue(kind.name.lowercase()).jsonObject) {
            assertEquals(kind.code, key[0])
            val b = board(want.jsonObject)
            assertEquals(b, makeBoard(kind, key.drop(1).toInt()), key)
            val s = Sim(b)
            b.sol.forEach(s::apply)
            assertTrue(s.solved(), "$key is solved by its stored answer")
            made++
        }
        assertEquals(103, made)
    }

    @Test
    fun endlessGrowsAndEveryFifthIsEasy() {
        for (n in 1..200) {
            val b = assertNotNull(makeBoard(Kind.ENDLESS, n))
            val most = if (n % 5 == 0 || n <= 10) 8 else if (n <= 20) 9 else if (n <= 30) 10 else 11
            assertTrue(b.stones.sum() in (if (most == 8) 7 else 8)..most, "e$n has ${b.stones.sum()} stones")
            assertTrue(b.ends > 0 && b.answered(), "e$n")
        }
    }

    @Test
    fun makingCanBeStopped() {
        for (n in listOf(0, 1, 5, 40)) {
            var left = n
            assertNull(makeBoard(Kind.DAILY, 20270102) { left-- > 0 })
        }
        /* with spires, stopped at every moment: the board or nothing, never another one */
        val board = makeBoard(Kind.ENDLESS, 16)
        var asked = 0
        makeBoard(Kind.ENDLESS, 16) { ++asked > 0 }
        for (n in 0..asked) {
            var left = n
            val got = makeBoard(Kind.ENDLESS, 16) { left-- > 0 }
            assertEquals(if (n < asked) null else board, got, "stopped after $n")
        }
    }

    @Test
    fun solverFindsAnswersThatWork() {
        for (b in PATH.map { it.board }) {
            val start = Sim(b)
            val s = start.copy()
            assertNotNull(solve(start).sol).forEach(s::apply)
            assertTrue(s.solved())
            assertEquals(b.stones, start.stones(), "searching must not touch the board")
        }
    }

    @Test
    fun illegalMovesAreRefusedAndChangeNothing() {
        val s = Sim(PATH[0].board)
        assertFailsWith<IllegalArgumentException> { s.apply(Move(0, 3)) }
        assertEquals(PATH[0].board.stones, s.stones())
    }
}
