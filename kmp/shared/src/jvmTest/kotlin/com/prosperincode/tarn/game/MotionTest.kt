package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.KeepsakePainter
import com.prosperincode.tarn.picture.LakeFrame
import com.prosperincode.tarn.picture.LakePainter
import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.picture.HILLS
import com.prosperincode.tarn.picture.LEAN
import com.prosperincode.tarn.picture.SHORES
import com.prosperincode.tarn.picture.hillsBeside
import com.prosperincode.tarn.picture.hillsOf
import com.prosperincode.tarn.rules.Kinds
import com.prosperincode.tarn.rules.Outlook
import com.prosperincode.tarn.rules.board
import com.prosperincode.tarn.sound.Note
import com.prosperincode.tarn.sound.Senses
import com.prosperincode.tarn.sound.Touch
import kotlinx.serialization.json.*
import java.io.File
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Replays the touches in data/motion.json and checks that everything moves, is drawn, is heard and is felt as it is in the web game. */
class MotionTest {
    private fun read(name: String) = Json.parseToJsonElement(File(System.getProperty("tarn.data"), name).readText()).jsonObject
    private val file = read("motion.json")
    private val drawn = read("picture.json")

    /** The same for windows wider than a phone, and one that changes its size. */
    private val wide = read("wide.json")
    private val rates = listOf<(Int) -> Float>({ 1 / 59.94f }, { 1 / 119.9f }, { listOf(1 / 59.94f, 1 / 90.3f, 1 / 59.94f, 0.05f)[it % 4] })
    private var worst = HashMap<String, Float>()

    private fun JsonElement.floats() = jsonArray.map { it.jsonPrimitive.float }
    private fun JsonObject.list(k: String) = getValue(k).jsonArray
    private fun JsonObject.num(k: String) = getValue(k).jsonPrimitive.float

    private fun near(kind: String, want: Float, got: Float, slack: Float, what: () -> String) {
        val off = abs(want - got)
        worst.merge(kind, off, ::maxOf)
        assertTrue(off <= slack, "${what()} $kind: want $want, got $got")
    }

    @Test
    fun everythingMovesAsInTheWebGame() {
        val heard = replay(file) { drawn.list("runs")[it].jsonObject }
        assertEquals(setOf("stone", "drop", "pure", "click", "refuse", "drone", "hush", "deep", "chord") + Touch.entries.filter { it !in SKIPS }.map { it.name }, heard, "the recording has every sound of play")
    }

    @Test
    fun aWideWindowIsTheSame() {
        replay(wide) { wide.list("runs")[it].jsonObject }
        for (end in wide.list("ends")) {
            val (w, h, foot, middle, width) = end.floats()
            val at = Layout(Kinds.board(Kinds.at(0)), w, h, 74f, foot)
            near("end line", middle, at.endMiddle, 1e-3f) { "$w by $h" }
            near("end line", width, at.endWide, 1e-3f) { "$w by $h" }
        }
    }

    /** Gives back every kind of sound that was heard. */
    private fun replay(file: JsonObject, sketched: (Int) -> JsonObject): Set<String> {
        var frames = 0
        var pictures = 0
        val heard = HashMap<String, Int>()
        for ((nth, run) in file.list("runs").map { it.jsonObject }.withIndex()) {
            val key = run.getValue("key").jsonPrimitive.content
            val ear = Ear()
            var now = 0
            /* the answers of the recording came so many frames after their questions */
            val answers = ArrayDeque<Pair<Int, () -> Unit>>()
            /* the places where this cairn had rested before the recording */
            val saved = HashMap<String, String>()
            run["rested"]?.let { saved["done.$key"] = it.jsonArray.joinToString(" ") }
            val stage = Stage(Session(object : Store {
                override fun get(key: String): String? = saved[key]
                override fun put(key: String, value: String) = saved.set(key, value)
                override fun keys(): Set<String> = saved.keys
            }), ear) { from, answer -> answers += now + file.getValue("answer").jsonPrimitive.int to { answer(Outlook.canFinish(from)) } }
            stage.quiet = run.getValue("quiet").jsonPrimitive.boolean
            ear.heard.clear()
            run["board"]?.let { stage.session.prepared(key, board(it.jsonObject)) }
            stage.start(key)
            val screen = run.getValue("screen").jsonObject
            stage.resize(screen.num("w"), screen.num("h"), screen.num("top"), screen.num("foot"))

            run.list("stones").forEachIndexed { cell, pile ->
                val got = deal(stage.session.board, key.drop(1).toInt())[cell]
                assertEquals(pile.jsonArray.size, got.size)
                pile.jsonArray.forEachIndexed { k, s ->
                    val (id, kind, size, dx) = s.floats()
                    assertEquals(id.toInt() to kind.toInt(), got[k].id to got[k].kind.ordinal, "$key stone")
                    near("stone", size, got[k].size, 1e-5f) { key }
                    near("stone", dx, got[k].dx, 1e-5f) { key }
                }
            }
            val rate = rates[run.num("rate").toInt()]
            val events = run.list("events").map { it.jsonArray }
            val want = run.list("frames").map { it.jsonObject }.associateBy { it.num("f").toInt() }
            val sketches = sketched(nth).list("pictures").map { it.jsonObject }.associateBy { it.num("f").toInt() }
            val painter = LakePainter(stage, Light.valueOf(run.getValue("light").jsonPrimitive.content.uppercase()))
            val picture = LakeFrame()
            val skips = ArrayList<List<Any>>()
            var e = 0
            for (f in 0 until run.num("end").toInt()) {
                ear.frame = f
                now = f
                while (e < events.size && events[e][0].jsonPrimitive.int == f) {
                    val a = events[e++]
                    when (a[1].jsonPrimitive.content) {
                        "down" -> stage.down(a[2].jsonPrimitive.float, a[3].jsonPrimitive.float)
                        "move" -> stage.move(a[2].jsonPrimitive.float, a[3].jsonPrimitive.float)
                        "up" -> stage.up()
                        "undo" -> stage.undo()
                        "undoDown" -> stage.undoDown()
                        "undoUp" -> stage.undoUp()
                        "restart" -> stage.restart()
                        "next" -> stage.start(stage.session.following)
                        "again" -> stage.again()
                        "resize" -> a.drop(2).map { it.jsonPrimitive.float }.let { (w, h, top, foot) -> stage.resize(w, h, top, foot) }
                        else -> error("new event ${a[1]}")
                    }
                }
                while (answers.isNotEmpty() && answers.first().first <= f) answers.removeFirst().second()
                val before = stage.flights.associateWith { it.skip }
                stage.tick(rate(f))
                /* one that has landed is no longer among the flights */
                for (x in stage.flights) if (!x.home && x.skip > before.getValue(x)) skips += listOf(f, SKIPS[minOf(x.skip, SKIPS.size) - 1])
                sketches[f]?.let {
                    /* the beads of water fly at random, so they cannot be compared */
                    stage.beads.clear()
                    painter.paint(picture)
                    compare("$key picture $f", picture, it)
                    pictures++
                }
                want[f]?.let { compare("$key frame $f", stage, it) }
                if (f in want) frames++
            }
            assertEquals(events.size, e)

            assertEquals<List<Any>>(skips, ear.skips, "$key skips are felt as they fly")
            val sounds = run.list("sounds").map { it.jsonArray }.map { if (it[1].jsonPrimitive.content == "buzz") JsonArray(listOf(it[0], JsonPrimitive(felt(it.drop(2)).name))) else it }
            sounds.zip(ear.heard).forEachIndexed { i, (a, b) -> assertEquals(a[0].jsonPrimitive.int, b[0], "$key sound $i ${b[1]} in its frame"); same("$key sound $i", a.drop(1), b.drop(1)) }
            assertEquals(sounds.size, ear.heard.size, "$key sounds")
            ear.heard.forEach { heard.merge(it[1].toString(), 1, Int::plus) }
        }
        println("compared $heard")
        println("compared $frames frames and $pictures pictures, furthest apart: $worst")
        return heard.keys
    }

    /** Writes down what the stage asks for, in the words of tools/make_motion.js. */
    private class Ear : Senses {
        var frame = 0
        val heard = ArrayList<List<Any>>()

        /** The web game does not vibrate for a skip, so these are not in its recording. */
        val skips = ArrayList<List<Any>>()
        private fun add(vararg what: Any) = heard.add(listOf(frame, *what)).let { }
        override fun play(note: Note, wait: Float) = add(note.timbre.name.lowercase(), note.pitch, note.level, note.seconds, wait)
        override fun drone(note: Note?) = if (note == null) add("hush", 0.5) else add("drone", note.pitch, note.level)
        override fun touch(touch: Touch) {
            if (touch !in SKIPS) return add(touch.name)
            skips += listOf(frame, touch)
            /* a skip sounds like a drop or a stone for 0.55 s, and nothing comes between that and its touch */
            val (at, timbre, _, _, seconds) = heard.last()
            assertTrue(at == frame && timbre in setOf("drop", "stone") && seconds == 0.55f, "$touch without its sound, after ${heard.last()}")
        }
        override fun sound(on: Boolean) = Unit
    }

    /** What the app lets be felt where the web game vibrates for [ms] milliseconds. */
    private fun felt(ms: List<JsonElement>): Touch = when (val v = ms.map { it.jsonPrimitive.int }) {
        listOf(4) -> Touch.AIM
        listOf(5) -> Touch.PICK_UP
        listOf(6) -> Touch.UNDO
        listOf(12), listOf(14) -> Touch.LAND_SOFT
        listOf(16), listOf(18), listOf(20) -> Touch.LAND
        listOf(22), listOf(24) -> Touch.LAND_DEEP
        listOf(12, 60, 18) -> Touch.RELEASE
        else -> error("a new vibration: $v")
    }

    private fun same(at: String, want: List<JsonElement>, got: List<Any>) {
        assertEquals(want.size, got.size, at)
        want.zip(got).forEach { (a, b) ->
            /* a drone is known by the first of its pitches */
            val v = (if (a is JsonArray) a[0] else a).jsonPrimitive
            if (b is Number) assertEquals(v.double, b.toDouble(), 1e-5 * maxOf(1.0, v.double), "$at of $want") else assertEquals(v.content, b, at)
        }
    }

    @Test
    fun theFinishedPictureIsTheSame() {
        for (want in drawn.list("kept").map { it.jsonObject }) {
            val light = Light.named(want.getValue("name").jsonPrimitive.content)
            val stones = want.list("stones").map { s -> s.floats().let { Stone(it[0].toInt(), Kind.entries[it[1].toInt()], it[2], it[3]) } }
            val shore = want["shore"]?.jsonPrimitive?.int ?: 1
            val kept = Keepsake.read(Keepsake(light, stones, shore).text)!!
            assertEquals(shore, kept.shore)
            val frame = LakeFrame().also { KeepsakePainter().paint(kept, want.num("w"), want.num("h"), it) }
            compare("picture of ${stones.size}", frame, want)
        }
    }

    @Test
    fun theHillsAreTheSame() {
        val want = drawn.list("hills").map { it.floats() }
        assertEquals(SHORES, want.size)
        assertEquals(SHORES, HILLS.size)
        for ((n, hills) in want.withIndex()) {
            hills.forEachIndexed { i, v -> near("hills", v, HILLS[n][i], 2e-6f) { "shore ${n + 1}, point $i" } }
            assertEquals(hills.size, HILLS[n].size)
        }
        val room = FloatArray(HILLS[0].size)
        assertTrue(hillsOf(floatArrayOf(0f, 0f, 1f, 0f, 0f), room) === HILLS[2], "one shore alone is not worked out again")
        val half = hillsOf(floatArrayOf(0.25f, 0f, 0.75f, 0f, 0f), room)
        for (i in half.indices) near("hills", want[0][i] * 0.25f + want[2][i] * 0.75f, half[i], 2e-6f) { "between, point $i" }
    }

    @Test
    fun theHillsBesideTheBoardAreTheSame() {
        val want = wide.list("beside")
        val sides = listOf(-2, -1, 1, 2)
        assertEquals(sides.size, want.size)
        for ((k, all) in sides.zip(want)) {
            assertEquals(SHORES, all.jsonArray.size)
            for ((n, hills) in all.jsonArray.withIndex()) {
                val got = hillsBeside(k)[n]
                assertEquals(got.size / 16, hills.jsonArray.size)
                /* four ridges at every sixteenth point */
                hills.floats().forEachIndexed { i, v -> near("hills beside", v, got[i / 4 * 64 + i % 4], 2e-6f) { "$k boxes on, shore ${n + 1}, point ${i / 4 * 16}" } }
            }
        }
        val room = FloatArray(HILLS[0].size)
        assertTrue(hillsOf(floatArrayOf(0f, 1f, 0f, 0f, 0f), room, 1) === hillsBeside(1)[1])
        val half = hillsOf(floatArrayOf(0.5f, 0.5f, 0f, 0f, 0f), room, -1)
        for (i in half.indices) near("hills beside", (hillsBeside(-1)[0][i] + hillsBeside(-1)[1][i]) / 2, half[i], 2e-6f) { "between, point $i" }
    }

    /** So many boxes of hills stand on each side, as in the web game. */
    @Test
    fun theHillsGoOnAsFarAsTheWindow() {
        val stage = Stage(Session(object : Store {
            override fun get(key: String): String? = null
            override fun put(key: String, value: String) = Unit
            override fun keys(): Set<String> = emptySet()
        }), Ear())
        val frame = LakeFrame()
        val painter = LakePainter(stage, Light.DAWN)
        for ((w, sides) in listOf(320f to 0, 390f to 0, 520f to 0, 540f to 1, 673f to 1, 1280f to 1, 1561f to 2, 2560f to 2, 5120f to 2)) {
            stage.resize(w, 800f, 74f, 24f)
            painter.paint(frame)
            assertEquals(Triple(minOf(w, 520f), (w - minOf(w, 520f)) / 2, sides), Triple(frame.box, frame.left, frame.sides), "$w wide")
        }
    }

    /** The table is written twice, by hand. The pictures would forgive a step of 255, this does not. */
    @Test
    fun theLeansAreTheSame() = assertEquals(drawn.list("leans").map { it.floats().toList() }, LEAN.map { it.toList() })

    private fun compare(at: String, p: LakeFrame, want: JsonObject) {
        val (horizon, evening, look, sun, time) = want.getValue("view").floats()
        near("horizon", horizon, p.horizon, 1e-3f) { at }
        near("time", time, p.time, 1e-3f) { at }
        near("evening", evening, p.evening, 1e-3f) { at }
        near("look", look, p.look, 1e-3f) { at }
        assertEquals(sun, LakeFrame.SUN_ACROSS)
        /* written down only when the window is wider than the board's box */
        val (left, box) = want["box"]?.floats() ?: listOf(0f, p.w)
        near("box", left, p.left, 1e-3f) { at }
        near("box", box, p.box, 1e-3f) { at }
        shores(at, want.getValue("shores").floats(), p.shores)
        /* the web game rounds its colours to whole steps of 255 */
        want.getValue("light").floats().forEachIndexed { i, v -> near("light", v, p.light[i], 0.005f) { "$at light $i" } }
        for ((k, marks) in listOf("shade" to p.shade, "under" to p.under, "over" to p.over)) {
            assertEquals(want.list(k).size, marks.count, "$at $k")
            want.list(k).forEachIndexed { i, m ->
                m.floats().forEachIndexed { j, v -> near("mark", v, marks.data[i * LakeFrame.MARK + j], if (j < 3) 0.05f else 0.005f) { "$at $k $i.$j" } }
            }
        }
        assertEquals(want.list("items").size, p.solidCount, "$at solids")
        want.list("items").forEachIndexed { i, m ->
            val order = intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 14)
            m.floats().forEachIndexed { j, v -> near("solid", v, p.solids[i * LakeFrame.SOLID + order[j]], if (j < 4) 0.05f else 0.002f) { "$at solid $i.$j" } }
        }
    }

    private fun shores(at: String, want: List<Float>, got: FloatArray) {
        assertEquals(want.size, got.size)
        want.forEachIndexed { n, v -> near("shores", v, got[n], 1e-3f) { "$at shore ${n + 1}" } }
    }

    private fun compare(at: String, stage: Stage, want: JsonObject) {
        /* written down only on the way from one to another */
        shores(at, want["shores"]?.floats() ?: List(SHORES) { if (it == stage.session.shore - 1) 1f else 0f }, stage.shores)
        assertEquals(want.getValue("phase").jsonPrimitive.content, stage.phase.name.lowercase(), at)
        near("rise", want.num("rise"), stage.rise, 1e-3f) { at }
        val (evening, hour) = want.getValue("mood").floats()
        near("evening", evening, stage.evening, 1e-3f) { at }
        near("hour", hour, LakePainter.hour(stage), 1e-3f) { at }
        near("glow", want.num("glow"), stage.glow, 1e-3f) { at }
        near("ring", want.num("ring"), stage.ring, 1e-3f) { at }
        /* a mark lasts exactly 78 frames at 60 Hz, so rounding decides which side of the last one it falls */
        assertTrue(want.num("marks").toInt() in stage.marks.count { it.age < Stage.MARK - 1e-3f }..stage.marks.count { it.age < Stage.MARK + 1e-3f }, "$at marks")
        val air = want.list("air")
        assertEquals(air.size, stage.flights.size, "$at flights")
        air.forEachIndexed { i, a ->
            val (skip, x, y, z) = a.floats()
            val f = stage.flights[i]
            assertEquals(skip.toInt(), f.skip, "$at skip")
            near("flight dp", x, f.x, 0.05f) { at }
            near("flight dp", y, f.y, 0.05f) { at }
            near("flight dp", z, f.z, 0.05f) { at }
        }
        val piles = stage.piles.filter { it.stones.isNotEmpty() }
        assertEquals(want.list("piles").size, piles.size, "$at piles")
        want.list("piles").forEachIndexed { i, a ->
            val v = a.floats()
            val p = piles[i]
            assertEquals(v[0].toInt() to v[1].toInt(), p.cell to p.stones.size, at)
            near("pile dp", v[2], p.z, 0.02f) { "$at bob" }
            near("lean rad", v[3], p.lean, 0.002f) { at }
            near("pile dp", v[4], p.dx, 0.02f) { "$at dx" }
            near("pile dp", v[5], p.dy, 0.02f) { "$at dy" }
            near("pile dp", v[6], p.lift, 0.02f) { "$at lift" }
        }
        want.list("water").forEachIndexed { i, a -> near("water", a.jsonPrimitive.float, stage.water.height[57 + i * 397], 0.002f) { at } }
    }

    private companion object {
        val SKIPS = listOf(Touch.SKIP_1, Touch.SKIP_2, Touch.SKIP_3)
    }
}
