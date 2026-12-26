package com.prosperincode.tarn.sound

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Which touch belongs to what, how a phone makes it, and what happens to two that come close together. */
class TouchTest {
    /** Stands where a phone's motor would. It fails if it is asked something its Android has no answer to. */
    private fun way(api: Int, beats: Boolean, ready: Boolean) = Way.of(
        api,
        { assertTrue(api >= 31, "Android $api does not know the low tick and the thud"); beats },
        { assertTrue(api >= 30, "Android $api cannot say which effects it has"); ready },
    )

    @Test
    fun eachPhoneGetsTheBestWayItHas() {
        for (api in 26..28) assertEquals(Way.PULSE, way(api, true, true), "Android $api")
        for (ready in listOf(true, false)) assertEquals(Way.READY, way(29, true, ready), "Android 29 has the effects and cannot be asked")
        assertEquals(Way.READY, way(30, true, true))
        assertEquals(Way.PULSE, way(30, true, false))
        for (api in 31..37) {
            assertEquals(Way.BEATS, way(api, true, true), "Android $api")
            assertEquals(Way.BEATS, way(api, true, false), "Android $api")
            assertEquals(Way.READY, way(api, false, true), "Android $api")
            assertEquals(Way.PULSE, way(api, false, false), "Android $api")
        }
    }

    @Test
    fun anOldPhoneFeelsOnlyLandings() =
        assertEquals(listOf(Touch.LAND_SOFT to 14, Touch.LAND to 18, Touch.LAND_DEEP to 24), Touch.entries.filter { it.pulse > 0 }.map { it to it.pulse })

    /** Whoever counts the skips must not count what comes before them, nor mistake the landing for one more. */
    @Test
    fun aSkipFeelsLikeNothingElseInItsMove() {
        val skips = listOf(Touch.SKIP_1, Touch.SKIP_2, Touch.SKIP_3)
        fun kinds(vararg touches: Touch) = touches.flatMap { it.beats }.map { it.kind }.toSet()
        assertEquals(setOf(Beat.Kind.LOW_TICK), kinds(Touch.AIM, Touch.PICK_UP))
        assertEquals(setOf(Beat.Kind.TICK), kinds(*skips.toTypedArray()))
        assertEquals(setOf(Beat.Kind.THUD), kinds(Touch.LAND_SOFT, Touch.LAND, Touch.LAND_DEEP, Touch.RELEASE))
        /* the ready-made effects have only one that is light, so there a pick-up and an aim feel like a skip */
        assertEquals(listOf(Touch.AIM, Touch.PICK_UP, Touch.UNDO) + skips, Touch.entries.filter { it.ready == Ready.TICK }.sortedBy { it in skips })
        assertEquals(listOf(Touch.LAND_SOFT, Touch.LAND), Touch.entries.filter { it.ready == Ready.CLICK })
        assertEquals(listOf(Touch.LAND_DEEP, Touch.RELEASE), Touch.entries.filter { it.ready == Ready.HEAVY_CLICK })
    }

    /** Android advises steps of 1.4 times or more, or they cannot be told apart. */
    @Test
    fun strengthsCanBeToldApart() {
        for (row in listOf(listOf(Touch.SKIP_1, Touch.SKIP_2, Touch.SKIP_3), listOf(Touch.LAND_SOFT, Touch.LAND, Touch.LAND_DEEP))) {
            assertEquals(1, row.map { it.beats.single().kind }.toSet().size)
            for ((a, b) in row.zipWithNext()) assertTrue(b.beats[0].strength / a.beats[0].strength > 1.39f, "$a and $b")
        }
        for (t in Touch.entries) for (b in t.beats) assertTrue(b.strength > 0 && b.strength <= 1, "$t")
        /* and two knocks need 50 ms between them to feel like two */
        assertEquals(2, Touch.RELEASE.beats.size)
        assertTrue(Touch.RELEASE.beats[1].wait >= 50)
    }

    @Test
    fun ofTwoTouchesCloseTogetherTheStrongerIsFelt() {
        val gap = Gap()
        assertTrue(gap.lets(Touch.LAND, 1000), "the first is always felt")
        assertFalse(gap.lets(Touch.LAND, 1000), "two piles land together")
        assertFalse(gap.lets(Touch.SKIP_3, 1049))
        assertTrue(gap.lets(Touch.SKIP_1, 1050))
        assertTrue(gap.lets(Touch.LAND_SOFT, 1060), "a stronger one takes over")
        assertFalse(gap.lets(Touch.SKIP_1, 1109), "counted from the one that took over")
        assertTrue(gap.lets(Touch.SKIP_1, 1110), "one that was left out does not count")
        for (a in Touch.entries) for (b in Touch.entries) {
            val two = Gap()
            two.lets(a, 0)
            assertEquals(b > a, two.lets(b, 49), "$a, then $b")
        }
        /* what matters most is what is lost last */
        assertEquals(listOf(Touch.LAND_SOFT, Touch.LAND, Touch.LAND_DEEP, Touch.RELEASE), Touch.entries.takeLast(4))
    }

    @Test
    fun everythingThatHappensHasItsTouchAndItsSoundInOneCall() {
        val felt = ArrayList<String>()
        val score = Score(object : Senses by Silence {
            override fun play(note: Note, wait: Float) { felt += "sound" }
            override fun touch(touch: Touch) { felt += touch.name }
        })

        fun asks(what: String, vararg want: Touch, does: Score.() -> Unit) {
            felt.clear()
            score.does()
            assertEquals("sound", felt.first(), what)
            assertEquals(want.map { it.name }, felt.filter { it != "sound" }, what)
        }
        for (n in 1..13) asks("a pile of $n", Touch.PICK_UP) { press(n) }
        asks("aim", Touch.AIM) { aim() }
        for (places in 2..5) for (nth in 1 until places) for (pile in listOf(true, false))
            asks("skip $nth of $places", listOf(Touch.SKIP_1, Touch.SKIP_2, Touch.SKIP_3, Touch.SKIP_3)[nth - 1]) { skip(places, nth, pile) }
        for (n in 2..3) asks("landing on $n", Touch.LAND_SOFT) { land(n) }
        for (n in 4..6) asks("landing on $n", Touch.LAND) { land(n) }
        for (n in 7..13) asks("landing on $n", Touch.LAND_DEEP) { land(n) }
        for (n in 0..9) asks("undo", Touch.UNDO) { undo(n) }
        asks("release", Touch.RELEASE) { release(listOf(1, 2, 3)) }
        asks("open water") { water() }
        asks("refused") { refuse() }
    }
}
