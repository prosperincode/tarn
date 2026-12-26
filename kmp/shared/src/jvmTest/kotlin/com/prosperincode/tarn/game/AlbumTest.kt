package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Board
import com.prosperincode.tarn.rules.PATH
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The boards sheet and the pages behind it: what can be found there, and how a board is waited for. The same as in tests/album.js. */
class AlbumTest {
    private class Notes(val map: MutableMap<String, String> = HashMap()) : Store {
        override fun get(key: String) = map[key]
        override fun put(key: String, value: String) { map[key] = value }
        override fun keys(): Set<String> = map.keys
    }

    private val some = Session.boardOf("e7")!!

    /** No board is made here: whatever is not on the path looks like [some]. */
    private fun session(done: Collection<String> = emptyList(), vararg more: Pair<String, String>) =
        Session(Notes(HashMap(done.associate { "done.$it" to "1" } + more)), make = { if (it[0] == 'p') Session.boardOf(it) else some })

    private fun LocalDate.number() = year * 10000 + monthValue * 100 + dayOfMonth
    private val today = LocalDate.of(2026, 12, 26)

    @Test
    fun aNewPlayerSeesOneOpenShore() {
        assertEquals(listOf(true, false, false, false, false), session().album(20261226).shores.map { it.open })
    }

    @Test
    fun shoresAreOpenAsFarAsThePlayerHasCome() {
        fun open(done: List<String>, here: String? = null) = session(done).apply { here?.let(::start) }.album(20261226).shores.count { it.open }
        assertEquals(listOf(1, 1, 2, 3, 5, 5), listOf(listOf("p101"), listOf("p109"), listOf("p110"), listOf("p103", "p305"), listOf("p410"), PATH.map { it.key }).map { open(it) })
        assertEquals(listOf(4, 2, 2), listOf(open(emptyList(), "p401"), open(listOf("p110"), "p103"), open(listOf("p110"), "e4")))
        assertEquals(1, open(listOf("p0", "p907")), "keys that have gone")
    }

    @Test
    fun everyFinishedBoardCanBeFoundAgain() {
        val days = List(130) { "d${today.minusDays(it * 3L).number()}" }
        val done = PATH.take(30).map { it.key } + days + List(70) { "e${it + 1}" } + List(20) { "b${it + 1}" }
        val a = session(done, "far" to "70", "bonus" to "21").album(today.number())
        val months = a.months.first / 100 * 12 + a.months.first % 100..a.months.last / 100 * 12 + a.months.last % 100
        val shown = a.shores.flatMap { it.boards } + a.endless + a.bonus + months.flatMap { a.calendar((it - 1) / 12 * 100 + (it - 1) % 12 + 1, 1) }.filterNotNull()
        assertEquals(emptySet(), done.toSet() - shown.toSet())
        assertEquals(shown.size, shown.toSet().size, "and none twice")
        assertEquals(days.drop(1), a.days, "the latest first")
        assertEquals(List(70) { "e${70 - it}" }, a.endless)
        assertEquals(List(21) { "b${21 - it}" } to "b22", a.bonus to a.newBonus)
        assertEquals(listOf(202602, 202612, 202612), listOf("d20260214", "d20270104", "e5").map(a::opening), "where all days begins")
        assertEquals("b4" to 4, session(listOf("b4"), "bonus" to "1").album(20261226).let { it.bonus.first() to it.bonus.size })
    }

    /** With one board more than fits on the sheet there is a way to the rest, and not before. */
    @Test
    fun nothingIsOutOfReachWhenTheSheetIsFull() {
        for (n in listOf(0, 1, 9, 10, 11)) session(List(n) { "e${it + 1}" } + List(n) { "b${it + 1}" }, "far" to "$n", "bonus" to "$n").album(20261226).let {
            assertEquals(it.endless, if (it.moreEndless) it.endless else it.topEndless.drop(1), "$n endless boards")
            assertEquals(it.bonus, if (it.moreBonus) it.bonus else it.topBonus, "$n bonus boards")
            assertEquals((n >= 10) to (n >= 11), it.moreEndless to it.moreBonus)
            assertEquals("e${n + 1}", it.topEndless.first())
        }
        assertEquals("d20261226", session(listOf("d20261226", "d20261225")).album(20261226).let { assertEquals(listOf("d20261226", "d20261225"), it.topDays); it.topDays.first() })
    }

    @Test
    fun aDamagedNumberDoesNoHarm() {
        assertEquals("e3", session(listOf("e1", "e2")).album(20261226).newEndless, "the count of endless boards was lost")
        val a = session(listOf("b2000000000", "e2000000000", "e4"), "bonus" to "2000000000").album(20261226)
        assertTrue(a.bonus.size < 10000)
        assertEquals(listOf("e4"), a.endless)
    }

    @Test
    fun aMonthHasItsDaysUnderTheirDaysOfTheWeek() {
        val a = session(listOf("d20190115")).album(20321231)
        var first = LocalDate.of(2019, 1, 1)
        while (first.year < 2033) {
            val month = first.number() / 100
            assertEquals(first.lengthOfMonth(), Days.length(month))
            assertEquals(first.plusMonths(1).number() / 100, Days.month(month, 1))
            assertEquals(first.minusMonths(1).number() / 100, Days.month(month, -1))
            for (start in listOf(1, 6, 7)) {
                val days = a.calendar(month, start)
                val empty = days.takeWhile { it == null }.size
                assertEquals(List(first.lengthOfMonth()) { "d${month * 100 + it + 1}" }, days.drop(empty))
                assertEquals(first.dayOfWeek.value, (empty + start - 1) % 7 + 1, "$month from $start")
                assertTrue(empty < 7 && days.size <= 42)
            }
            first = first.plusMonths(1)
        }
        var day = LocalDate.of(1970, 1, 1)
        while (day.year < 2110) {
            assertEquals(day.dayOfWeek.value, Days.weekday(day.number()), "$day")
            assertTrue(Days.real(day.number()))
            day = day.plusDays(1)
        }
    }

    @Test
    fun noDayAfterTodayIsOffered() {
        val done = listOf("d20261224", "d20270103", "d20261399", "d5", "d20260231", "dx")
        fun shown(now: Int) = session(done).album(now).let { a -> listOf(a.today) + a.days + a.months.filter { it % 100 in 1..12 }.flatMap { a.calendar(it, 1) }.filterNotNull() }
        assertTrue(shown(20261226).all { it.drop(1).toInt() in 20260101..20261226 })
        assertEquals("d20261226", shown(20261226).last())
        assertEquals(listOf("d20270103"), session(done).album(20270104).days.filter { it > "d2027" }, "it comes back when its day does")
        assertEquals(202601..202612, session(done).album(20261226).months)
        assertEquals(202511, session(listOf("d20251130")).album(20261226).months.first, "an earlier finished day")
        session(listOf("d20251130")).album(19700101).let {
            assertEquals(197001..197001, it.months, "a phone that thinks it is 1970")
            assertEquals(listOf("d19700101"), it.calendar(197001, 4))
        }
    }

    @Test
    fun aScreenReaderHearsWhatWasFound() {
        val one = PATH.first { it.board.ends == 1 }.key
        val three = PATH.first { it.board.ends == 3 }.key
        val a = session(listOf(one, "e1"), "done.$three" to "1 2", "done.d20261224" to "3 4", "done.b1" to "").album(20261226)
        assertEquals(", finished, every resting place found", a.found(one))
        assertEquals(", finished, 2 of 3 resting places found", a.found(three))
        assertEquals(", finished, 2 resting places found", a.found("d20261224"))
        assertEquals(", finished, 1 resting place found", a.found("e1"))
        assertEquals(", finished, 1 resting place found", a.found("b1"))
        assertEquals("", a.found("p110"))
    }

    /* ---------- waiting for a board ---------- */

    /** Another thread that answers when it is told to. */
    private class Bench(val session: Session) {
        val asked = LinkedHashMap<String, (Board?) -> Unit>()
        val told = ArrayList<String?>()
        val opened = ArrayList<String>()
        val maker = Maker(session, { key, there -> assertNull(asked.put(key, there), "$key twice") }, told::add)
        fun open(key: String) = maker.open(key) {
            assertTrue(session.ready(key), "$key would have been made on the main thread")
            opened += key
        }
        fun done(key: String, board: Board?) = asked.remove(key)!!(board)
    }

    @Test
    fun aBoardOpensAsSoonAsItIsThere() = with(Bench(session())) {
        open("p305")
        assertEquals(listOf("p305"), opened, "a board of the path at once")
        open("d20260301")
        assertEquals("d20260301" to listOf("p305"), maker.wanted.toString() to opened.toList())
        open("d20260302")
        open("p101")
        assertEquals(setOf("d20260301"), asked.keys.toSet(), "while one is waited for, asking for another changes nothing")
        done("d20260301", some)
        assertEquals(listOf("p305", "d20260301"), opened)
        assertEquals(listOf("d20260301", null), told)
        open("d20260301")
        assertEquals(3, opened.size, "and the next time at once")
        assertTrue(asked.isEmpty())
    }

    @Test
    fun aBoardThatComesTooLateIsNotOpened() = with(Bench(session())) {
        open("d20260301")
        maker.forget()
        open("d20260302")
        done("d20260301", some)
        assertEquals("d20260302" to emptyList<String>(), maker.wanted.toString() to opened.toList())
        assertTrue(session.ready("d20260301"), "but it is kept")
        maker.forget()
        /* asked for again while it is still being made: two who wait for the same one */
        open("d20260302")
        assertEquals(setOf("d20260302"), asked.keys.toSet())
        done("d20260302", some)
        assertEquals(listOf("d20260302"), opened, "once")
    }

    @Test
    fun aBoardThatDoesNotExistIsNeverOpened() = with(Bench(session())) {
        open("e-3")
        done("e-3", null)
        assertEquals("null" to emptyList<String>(), maker.wanted.toString() to opened.toList())
        maker.ahead(listOf("e-4", "e8"))
        done("e-4", null)
        assertEquals(setOf("e8"), asked.keys.toSet())
        done("e8", null)
        assertTrue(asked.isEmpty(), "not again and again")
    }

    @Test
    fun likelyBoardsAreMadeOneAfterAnother() = with(Bench(session())) {
        maker.ahead(listOf("d20261226", "p101", "e1", "b1"))
        assertEquals(setOf("d20261226"), asked.keys.toSet())
        /* a player who asks does not wait for them, and what is being made is not made twice */
        open("d20260105")
        assertEquals(setOf("d20261226", "d20260105"), asked.keys.toSet())
        done("d20260105", some)
        done("d20261226", some)
        assertEquals(setOf("e1"), asked.keys.toSet())
        open("e1")
        done("e1", some)
        assertEquals(listOf("d20260105", "e1"), opened)
        assertEquals(setOf("b1"), asked.keys.toSet())
        /* the sheet is closed: nothing new is begun while the player plays */
        maker.ahead(emptyList())
        done("b1", some)
        assertTrue(asked.isEmpty() && session.ready("b1"))
        maker.ahead(listOf("e2"))
        assertEquals(setOf("e2"), asked.keys.toSet(), "and another one goes on")
    }

    @Test
    fun onlyTheLastPicturesAreKept() {
        val r = Recent<Int, String>(3)
        for (i in 1..3) r[i] = "$i"
        assertEquals("1", r[1])
        r[4] = "4"
        assertNull(r[2], "the one that was not used for longest")
        r[1] = "one"
        assertEquals(listOf("one", "3", "4"), listOf(r[1], r[3], r[4]))
        assertEquals(3, r.size)
    }
}
