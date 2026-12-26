package com.prosperincode.tarn.game

import com.prosperincode.tarn.game.Payment.*
import com.prosperincode.tarn.game.Till.Listed
import com.prosperincode.tarn.game.Till.Outcome
import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.rules.PATH
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What is open, the states of the payment and when an ad is due: 13.1, 13.3, 13.6 and 13.7 of the blueprint, with stand-ins for time, Google Play and ads. */
class OffersTest {
    private class Notes(vararg start: Pair<String, String>) : Store {
        val map = hashMapOf(*start)
        override fun get(key: String) = map[key]
        override fun put(key: String, value: String) { map[key] = value }
        override fun keys(): Set<String> = map.keys
    }

    /** Google Play that answers when the test says so. */
    private class Shop : Till {
        val looks = ArrayList<(Listed?) -> Unit>()
        val windows = ArrayList<(Outcome) -> Unit>()
        override fun look(answer: (Listed?) -> Unit) { looks += answer }
        override fun buy(answer: (Outcome) -> Unit) { windows += answer }
    }

    private class Film(override var allowed: Boolean = true, override var loaded: Boolean = true) : Ads {
        lateinit var earned: () -> Unit
        lateinit var over: (Ads.End) -> Unit
        override fun show(over: (Ads.End) -> Unit) { this.over = over }
        override fun play(earned: () -> Unit, over: (Ads.End) -> Unit) {
            this.earned = earned
            this.over = over
        }
    }

    private inner class Phone(val store: Notes = Notes(), val paid: Notes = Notes(), val on: Boolean = true) {
        val shop = Shop()
        val film = Film()
        var time = 1_800_000_000_000
        val settings = Settings(store)
        val offers = Offers(store, settings, paid, shop, film, { time }, on)
        val session by lazy { Session(store, settings, make = { if (it[0] == 'p') Session.boardOf(it) else some }, offers = offers) }

        fun listed(list: Listed?) {
            offers.look()
            shop.looks.last()(list)
        }

        fun finish(key: String) {
            session.start(key)
            session.board.sol.forEach(session::play)
        }

        fun reopened() = Phone(store, paid, on)
    }

    private val some = Session.boardOf("e7")!!

    /** A phone whose payment is in this state. */
    private fun at(state: Payment) = Phone(paid = Notes(*if (state == UNKNOWN) emptyArray() else arrayOf("paid" to if (state == BOUGHT || state == REFUNDED) "1" else "0"))).apply {
        when (state) {
            UNKNOWN, NOT_BOUGHT, BOUGHT -> Unit
            ASKED -> offers.buy()
            PENDING -> listed(Listed.PENDING)
            REFUNDED -> listed(Listed.NOTHING)
        }
        assertEquals(state, offers.payment)
    }

    private val saved = mapOf(UNKNOWN to null, NOT_BOUGHT to "0", ASKED to "0", PENDING to "0", BOUGHT to "1", REFUNDED to "0")

    /* ---------- the payment ---------- */

    @Test
    fun aCompleteListDecides() {
        val after = mapOf(
            UNKNOWN to listOf(NOT_BOUGHT, PENDING, BOUGHT),
            NOT_BOUGHT to listOf(NOT_BOUGHT, PENDING, BOUGHT),
            ASKED to listOf(NOT_BOUGHT, PENDING, BOUGHT),
            PENDING to listOf(NOT_BOUGHT, PENDING, BOUGHT),
            BOUGHT to listOf(REFUNDED, PENDING, BOUGHT),
            REFUNDED to listOf(REFUNDED, PENDING, BOUGHT),
        )
        for (from in Payment.entries) for ((list, to) in Listed.entries zip after.getValue(from)) with(at(from)) {
            listed(list)
            assertEquals(to to saved[to], offers.payment to paid.get("paid"), "$from, $list")
            shop.looks.last()(list)
            assertEquals(to, offers.payment, "$from, $list said twice")
            assertEquals(if (to == REFUNDED) NOT_BOUGHT else if (to == PENDING) NOT_BOUGHT else to, reopened().offers.payment, "$from, $list, and opened again")
        }
    }

    @Test
    fun noAnswerChangesNothing() {
        for (from in Payment.entries) with(at(from)) {
            listed(null)
            val stays = if (from == ASKED) NOT_BOUGHT else from
            assertEquals(stays to saved[from], offers.payment to paid.get("paid"), "$from")
            repeat(3) { listed(null) }
            offers.look()
            assertEquals(stays, offers.payment, "$from, and asked for good")
        }
    }

    @Test
    fun whatTheWindowSays() {
        val no = listOf(Outcome.CLOSED, Outcome.REFUSED, Outcome.CANNOT_PAY, Outcome.NO_ANSWER)
        for (before in listOf(NOT_BOUGHT, REFUNDED)) for (outcome in Outcome.entries) with(at(before)) {
            offers.buy()
            assertEquals(ASKED to "0", offers.payment to paid.get("paid"))
            val asked = shop.looks.size
            shop.windows.single()(outcome)
            val to = when (outcome) {
                Outcome.BOUGHT -> BOUGHT
                Outcome.PENDING -> PENDING
                Outcome.OWNED_ALREADY -> ASKED
                in no -> before
                else -> error(outcome)
            }
            assertEquals(to to saved[to], offers.payment to paid.get("paid"), "$before, $outcome")
            assertEquals(if (outcome == Outcome.BOUGHT) 0 else 1, shop.looks.size - asked, "Google Play is asked again after its window, $outcome")
            if (outcome == Outcome.OWNED_ALREADY) {
                shop.looks.last()(Listed.BOUGHT)
                assertEquals(BOUGHT to "1", offers.payment to paid.get("paid"))
            }
        }
    }

    @Test
    fun ownedAlreadyButNoListGoesBack() = with(at(NOT_BOUGHT)) {
        offers.buy()
        shop.windows.single()(Outcome.OWNED_ALREADY)
        shop.looks.last()(null)
        assertEquals(NOT_BOUGHT, offers.payment, "the offer can be tapped again")
    }

    @Test
    fun aTapOnTheOffer() {
        for (from in Payment.entries) with(at(from)) {
            val windows = shop.windows.size
            val looks = shop.looks.size
            offers.buy()
            val opens = from == NOT_BOUGHT || from == REFUNDED
            assertEquals(if (opens) 1 else 0, shop.windows.size - windows, "$from")
            assertEquals(if (from == UNKNOWN) 1 else 0, shop.looks.size - looks, "$from")
            assertEquals(if (opens) ASKED else from, offers.payment)
        }
    }

    @Test
    fun anAnswerThatWasOvertakenIsNotHeard() {
        with(at(NOT_BOUGHT)) {
            offers.look()
            offers.buy()
            offers.look()
            shop.windows.single()(Outcome.BOUGHT)
            for (late in shop.looks.take(2)) for (list in listOf(Listed.NOTHING, Listed.PENDING, null)) late(list)
            assertEquals(BOUGHT to "1", offers.payment to paid.get("paid"), "asked before the purchase, answered after it")
            shop.windows.single()(Outcome.BOUGHT)
            shop.windows.single()(Outcome.PENDING)
            shop.windows.single()(Outcome.CLOSED)
            assertEquals(BOUGHT, offers.payment, "nor what the window says late")
            listed(Listed.NOTHING)
            assertEquals(REFUNDED, offers.payment, "a new question is heard")
        }
        with(at(BOUGHT)) {
            offers.look()
            listed(Listed.NOTHING)
            shop.looks.first()(Listed.BOUGHT)
            assertEquals(REFUNDED, offers.payment, "two questions, answered in the wrong order")
        }
        with(at(NOT_BOUGHT)) {
            offers.look()
            listed(null)
            shop.looks.first()(Listed.BOUGHT)
            assertEquals(BOUGHT, offers.payment, "no answer to the second question does not silence the first")
        }
        with(at(NOT_BOUGHT)) {
            offers.look()
            offers.buy()
            shop.looks.single()(null)
            assertEquals(ASKED, offers.payment, "the window is still open")
        }
    }

    @Test
    fun aListFromBeforeAPendingPurchaseIsNotHeard() = with(at(NOT_BOUGHT)) {
        offers.buy()
        offers.look()
        shop.windows.single()(Outcome.PENDING)
        shop.looks.first()(Listed.NOTHING)
        assertEquals(PENDING, offers.payment)
    }

    @Test
    fun aPendingPurchaseIsFinishedLater() = with(at(NOT_BOUGHT)) {
        offers.buy()
        shop.windows.single()(Outcome.PENDING)
        assertFalse(offers.everything)
        shop.windows.single()(Outcome.BOUGHT)
        assertTrue(offers.everything)
    }

    @Test
    fun closedWhileTheWindowIsOpen() {
        assertEquals(NOT_BOUGHT, at(ASKED).reopened().offers.payment, "nothing was saved, and the next answer decides")
    }

    @Test
    fun withoutGooglePlayNothingEverChanges() {
        for ((kept, state) in listOf(null to UNKNOWN, "" to UNKNOWN, "yes" to UNKNOWN, "2" to UNKNOWN, "0" to NOT_BOUGHT, "1" to BOUGHT)) {
            val store = Notes()
            val paid = kept?.let { Notes("paid" to it) } ?: Notes()
            val o = Offers(store, Settings(store), paid, on = true)
            o.look()
            o.buy()
            assertEquals(state to kept, o.payment to paid.get("paid"), "saved: $kept")
        }
    }

    @Test
    fun thePaymentStandsInAFileOfItsOwn() = with(Phone()) {
        listed(Listed.BOUGHT)
        assertNull(store.get("paid"))
        assertEquals(mapOf("paid" to "1"), paid.map)
    }

    /* ---------- what is open ---------- */

    @Test
    fun onlyAFinishedPurchaseOpensEverything() {
        for (state in Payment.entries) with(at(state)) {
            assertEquals(state == BOUGHT, offers.everything, "$state")
            assertTrue(offers.has(Light.DAWN))
            assertEquals(state == BOUGHT, offers.has(Light.MOON), "$state")
        }
    }

    @Test
    fun whoeverHasMoonriseKeepsIt() {
        assertTrue(Phone(Notes("light" to "moon")).run { settings.light = Light.DAWN; reopened().offers.has(Light.MOON) }, "in use before there were offers")
        with(at(BOUGHT)) {
            settings.light = Light.MOON
            settings.light = Light.DAWN
            listed(Listed.NOTHING)
            assertTrue(offers.has(Light.MOON), "used while everything was open")
        }
        assertFalse(Phone(Notes("light" to "dawn")).offers.has(Light.MOON))
        assertFalse(Phone(Notes("light" to "?", "own.moon" to "?")).offers.has(Light.MOON))
    }

    @Test
    fun freeHintsAreCountedDown() = with(Phone()) {
        assertEquals(listOf(3, 2, 1, 0), List(4) { offers.hints.also { offers.takeHint() } })
        assertFalse(offers.takeHint())
        assertEquals(0, reopened().offers.hints)
        offers.play(Extra.Hint) {}
        film.earned()
        assertEquals(1, reopened().offers.hints, "an earned one waits, even if the app is closed")
        assertTrue(offers.takeHint())
        assertFalse(offers.takeHint())
        listed(Listed.BOUGHT)
        repeat(5) { assertTrue(offers.takeHint()) }
        listed(Listed.NOTHING)
        assertEquals(0, offers.hints)
    }

    @Test
    fun aDamagedNumberOfHintsIsThree() {
        for (kept in listOf("", "x", "-1", "100", "99999999999")) assertEquals(3, Phone(Notes("hints" to kept)).offers.hints, "'$kept'")
        assertEquals(4, Phone(Notes("hints" to "4")).offers.hints)
    }

    @Test
    fun whatAnAdEarnsIsWrittenDownAtOnceAndOnce() = with(Phone()) {
        session
        val ends = ArrayList<Ads.End>()
        offers.play(Extra.Bonus(1), ends::add)
        assertEquals("b1", session.album(20261226).newBonus)
        film.earned()
        assertEquals(listOf("b1") to "b2", reopened().session.album(20261226).let { it.bonus to it.newBonus }, "it stands on the sheet, though it was never opened")
        film.earned()
        repeat(2) { film.over(Ads.End.SEEN) }
        assertEquals(listOf(Ads.End.SEEN), ends)
        offers.play(Extra.Hint) {}
        repeat(3) { film.earned() }
        assertEquals(4, offers.hints)
        offers.play(Extra.Moonrise) {}
        film.over(Ads.End.CLOSED_EARLY)
        assertFalse(offers.has(Light.MOON), "closed too early")
        offers.play(Extra.Moonrise) {}
        film.over(Ads.End.SEEN)
        film.earned()
        assertTrue(reopened().offers.has(Light.MOON))
    }

    @Test
    fun nextAfterABonusBoard() {
        fun next(on: Boolean, vararg paid: Pair<String, String>) = Phone(paid = Notes(*paid), on = on).run {
            finish(PATH[0].key)
            finish("b2")
            session.following
        }
        assertEquals(PATH[1].key, next(on = true))
        assertEquals(PATH[1].key, next(on = true, "paid" to "0"))
        assertEquals("b3", next(on = true, "paid" to "1"))
        assertEquals("b3", next(on = false))
        val all = Phone(Notes(*PATH.map { "done.${it.key}" to "1" }.toTypedArray(), "far" to "4"))
        all.session.start("b1")
        assertEquals("e5", all.session.following, "the path is finished")
    }

    /* ---------- an ad between two boards ---------- */

    /** A player whose ad is due: [n] boards were finished before this one, and everything else is as it has to be. */
    private fun due(n: Int = 10, paid: String? = "0") = Phone(paid = paid?.let { Notes("paid" to it) } ?: Notes()).apply {
        for (i in 1..n) finish("e$i")
        finish("d20261226")
    }

    private fun Phone.due() = offers.due(session)

    @Test
    fun eachConditionAloneHoldsAnAdBack() {
        assertTrue(due().due())
        /* 1: ten different boards before this one */
        assertFalse(due(9).due())
        assertFalse(due(8).apply { repeat(4) { finish("e1") } }.due(), "the same board again is not another one")
        assertTrue(due(9).apply { finish("e1") }.due(), "ten are finished, and an old one is played again")
        assertFalse(due(9).apply { session.undo(); session.play(session.board.sol.last()) }.due(), "the last move of the tenth board, twice")
        /* 2: finished just now, by a move */
        assertFalse(due().reopened().due(), "the app was closed on the picture")
        assertFalse(due().apply { session.start("e1") }.due(), "a new board")
        assertFalse(due().apply { session.undo() }.due(), "taken back")
        assertFalse(due().apply { session.restart() }.due())
        /* 3: two minutes since the last ad */
        for ((ms, there) in listOf(0L to false, 119_999L to false, 120_000L to true)) with(due()) {
            offers.show {}
            film.over(Ads.End.SEEN)
            time += ms
            assertEquals(there, due(), "$ms ms after the last ad")
            assertEquals(there, reopened().let { again -> again.time = time; again.finish("e20"); again.due() }, "$ms ms, and the app was closed in between")
        }
        /* 4: an ad is there */
        assertFalse(due().apply { film.loaded = false }.due())
        /* 5: not paid, Google Play has answered, and ads are allowed */
        assertFalse(due(paid = "1").due())
        assertFalse(due(paid = null).due())
        assertFalse(due().apply { film.allowed = false }.due())
        assertTrue(due().apply { listed(null) }.due(), "no network now, but it answered before")
        assertTrue(due(paid = null).apply { listed(Listed.NOTHING) }.due())
    }

    @Test
    fun anAdInEachStateOfThePayment() {
        val want = mapOf(UNKNOWN to false, NOT_BOUGHT to true, ASKED to false, PENDING to true, BOUGHT to false, REFUNDED to true)
        for ((state, there) in want) with(at(state)) {
            for (i in 1..11) finish("e$i")
            assertEquals(there, due(), "$state")
        }
    }

    @Test
    fun afterARefundAdsComeWithTheNextBoard() {
        for (list in listOf(Listed.NOTHING, Listed.PENDING)) with(due(paid = "1")) {
            listed(list)
            assertFalse(due(), "$list: not on this picture")
            offers.buy()
            shop.windows.lastOrNull()?.invoke(Outcome.CLOSED)
            shop.looks.last()(list)
            assertFalse(due(), "$list: nor after another look at the offer")
            finish("e30")
            assertTrue(due(), "$list")
        }
    }

    @Test
    fun everyFullScreenAdCountsForTheTwoMinutes() {
        for ((end, counts) in listOf(Ads.End.SEEN to true, Ads.End.CLOSED_EARLY to true, Ads.End.NONE_CAME to false)) {
            with(due()) {
                offers.play(Extra.Hint) {}
                time += 5000
                film.over(end)
                assertEquals(if (counts) "$time" else "0", store.get("ad"), "asked for, $end")
                assertEquals(!counts, due())
            }
            with(due()) {
                var over = 0
                offers.show { over++ }
                repeat(2) { film.over(end) }
                assertEquals(1 to !counts, over to due(), "between two boards, $end")
            }
        }
    }

    @Test
    fun anAdThatTheAppWasClosedInCountsToo() {
        for (begin in listOf<Phone.() -> Unit>({ offers.show {} }, { offers.play(Extra.Hint) {} })) with(due()) {
            begin()
            for ((ms, there) in listOf(119_999L to false, 120_000L to true)) with(reopened()) {
                time += ms
                finish("e40")
                assertEquals(there, due(), "$ms")
            }
        }
        with(due()) {
            offers.show {}
            film.over(Ads.End.SEEN)
            val last = store.get("ad")
            time += 60_000
            offers.play(Extra.Hint) {}
            film.over(Ads.End.NONE_CAME)
            assertEquals(last, store.get("ad"), "one that never came changes nothing")
        }
    }

    @Test
    fun whoPaysBeforeTheAdBeginsSeesNone() = with(due()) {
        assertTrue(due())
        listed(Listed.BOUGHT)
        var over = 0
        offers.show { over++ }
        assertEquals(1 to null, over to store.get("ad"), "it was not shown, and the buttons come")
    }

    @Test
    fun aClockThatWasPutBackHoldsAdsForTwoMinutesOnly() = with(due()) {
        store.put("ad", "${time + 86_400_000}")
        assertFalse(due())
        time += 119_999
        assertFalse(due())
        time++
        assertTrue(due())
        store.put("ad", "soon")
        assertTrue(due(), "a damaged time is none")
    }

    /* ---------- the switch ---------- */

    @Test
    fun theGameAsItIsMadeHasNoOffers() {
        assertFalse(OFFERS, "it goes on in task 026, together with the offers on the sheet")
        val store = Notes()
        val settings = Settings(store)
        val offers = Offers(store, settings, Notes("paid" to "0"))
        assertTrue(offers.everything && offers.has(Light.MOON))
        for (s in listOf(Session(store), Session(store, settings, offers = offers))) assertEquals("b3", s.apply { start("b2") }.following)
    }

    /** Which files Android leaves out stands in the app, which has no tests. */
    @Test
    fun noBackupTakesThePaymentAlong() {
        val app = File(System.getProperty("tarn.app"))
        fun read(path: String) = app.resolve(path).readText()
        assertTrue("Offers(store, choices, PrefsStore(getSharedPreferences(\"paid\"," in read("kotlin/com/prosperincode/tarn/MainActivity.kt"))
        val manifest = read("AndroidManifest.xml")
        for ((entry, name, times) in listOf(Triple("fullBackupContent", "backup", 1), Triple("dataExtractionRules", "moving", 2))) {
            assertTrue("android:$entry=\"@xml/$name\"" in manifest)
            assertEquals(List(times) { "sharedpref" to "paid.xml" }, Regex("<exclude domain=\"(\\w+)\" path=\"([\\w.]+)\" />").findAll(read("res/xml/$name.xml")).map { it.groupValues[1] to it.groupValues[2] }.toList())
            assertFalse("<include" in read("res/xml/$name.xml"), "everything else is still taken along")
        }
    }

    @Test
    fun withTheSwitchOffEverythingIsOpenAndNothingIsCounted() {
        for (paid in listOf(null, "0", "1")) with(Phone(paid = paid?.let { Notes("paid" to it) } ?: Notes(), on = false)) {
            for (i in 1..12) finish("e$i")
            assertFalse(due())
            assertTrue(offers.everything && offers.has(Light.MOON))
            repeat(9) { assertTrue(offers.takeHint()) }
            assertEquals(3, offers.hints)
            assertNull(store.get("hints"))
        }
    }

    @Test
    fun whatWasOpenedWithTheSwitchOffStaysOpen() = with(Phone(on = false)) {
        session.start("b1")
        session.start("b2")
        settings.light = Light.MOON
        settings.light = Light.DAWN
        val later = Phone(store, paid)
        assertTrue(later.offers.has(Light.MOON))
        assertEquals(listOf("b2", "b1") to "b3", later.session.album(20261226).let { it.bonus to it.newBonus })
    }
}
