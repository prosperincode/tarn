package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.Light
import kotlin.time.Clock

/**
 * The one switch of the free version. While it is off, everything is open, no ad is ever due and nothing is counted, so nobody can tell that
 * any of this is here.
 */
const val OFFERS = false

/** What the game knows about the one payment. */
enum class Payment {
    /** Google Play has not yet given this phone a complete list of purchases. */
    UNKNOWN,
    NOT_BOUGHT,

    /** Google Play's own window lies over the game. */
    ASKED,

    /** Google Play has the purchase, but not the money yet. */
    PENDING,
    BOUGHT,

    /** It was bought, and is no longer. When the app opens the next time it is simply not bought. */
    REFUNDED,
}

/**
 * Google Play's payments. Every answer comes back on the main thread, and may come late, twice or never.
 *
 * Whoever builds this confirms each finished purchase by itself, from either answer, and again until it has worked. Google gives the money back
 * otherwise. A purchase that is finished when nobody asked, such as a pending one of yesterday, calls for [Offers.look].
 */
interface Till {
    /** What a complete list of purchases says about the payment. */
    enum class Listed { NOTHING, PENDING, BOUGHT }

    /** What came of the window. Only [BOUGHT] and [PENDING] say that there is a purchase. */
    enum class Outcome { BOUGHT, PENDING, OWNED_ALREADY, CLOSED, REFUSED, CANNOT_PAY, NO_ANSWER }

    /** Asks for the purchases. Null is no complete list, whatever the reason. */
    fun look(answer: (Listed?) -> Unit)

    /** Opens the window. A purchase that was pending may be finished later, in a second answer. */
    fun buy(answer: (Outcome) -> Unit)
}

/** Google's ads. Every answer comes back on the main thread, and may come late, twice or never. */
interface Ads {
    enum class End { SEEN, CLOSED_EARLY, NONE_CAME }

    /** Google's library says that ads may be asked for. */
    val allowed: Boolean

    /** A full-screen ad for between two boards is there. */
    val loaded: Boolean

    /** Shows the ad that is [loaded]. It ends with [End.NONE_CAME] if it could not be shown. */
    fun show(over: (End) -> Unit)

    /** Loads and shows an ad that the player asked for. [earned] comes the moment its reward is the player's, [over] when nothing covers the game any more. */
    fun play(earned: () -> Unit, over: (End) -> Unit)
}

/** As if there were no network. */
object NoTill : Till {
    override fun look(answer: (Till.Listed?) -> Unit) = answer(null)
    override fun buy(answer: (Till.Outcome) -> Unit) = answer(Till.Outcome.NO_ANSWER)
}

/** As if there were no network. */
object NoAds : Ads {
    override val allowed get() = false
    override val loaded get() = false
    override fun show(over: (Ads.End) -> Unit) = over(Ads.End.NONE_CAME)
    override fun play(earned: () -> Unit, over: (Ads.End) -> Unit) = over(Ads.End.NONE_CAME)
}

/** What an ad that the player asks for can bring. */
sealed interface Extra {
    /** The next bonus board, [Album.newBonus]. Every other board on the sheet is open. */
    data class Bonus(val number: Int) : Extra
    data object Moonrise : Extra
    data object Hint : Extra
}

/**
 * What is free, what was opened, the state of the payment, and whether an ad is due. The design is section 13 of
 * `docs/game-overhaul/MASTER_BLUEPRINT.md`. Nothing here draws, waits or uses a network. Everything runs on the main thread.
 *
 * Only a complete list of purchases or a finished purchase changes what is known of the payment. Whatever else comes back leaves it as it was.
 *
 * Saved in [store]: `hints` is how many are left without an ad, `ad` when the last full-screen ad was closed, or began if it never ended, in milliseconds since 1970, and
 * `bonus` the highest bonus board opened. In [paid]: `paid`, 1 or 0, and nothing until Google Play has answered.
 *
 * @param paid has a file of its own that no backup takes along, so a new phone asks Google Play
 * @param now the time in milliseconds since 1970
 * @param on [OFFERS]
 */
class Offers(
    private val store: Store,
    private val settings: Settings,
    private val paid: Store,
    private val till: Till = NoTill,
    private val ads: Ads = NoAds,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val on: Boolean = OFFERS,
) {
    var payment: Payment = when (paid.get(PAID)) {
        "1" -> Payment.BOUGHT
        "0" -> Payment.NOT_BOUGHT
        else -> Payment.UNKNOWN
    }
        private set

    /** What it was before the window opened. */
    private var before = payment

    /* the list is asked for again and again, and answers can overtake each other. An older one must not take back a purchase */
    private var asked = 0
    private var outdated = 0

    /** The payment was taken back while this board is open. Ads come again with the next one. */
    private var spared = false

    /** Nothing has to be asked for: the player has paid, or there are no offers at all. */
    val everything: Boolean get() = !on || payment == Payment.BOUGHT

    fun has(light: Light): Boolean = everything || light != Light.MOON || settings.moonrise

    /** The highest bonus board that was opened. All up to there stay open. */
    val bonus: Int get() = store.get(BONUS)?.toIntOrNull() ?: 0

    /** Hints that need no ad: what is left of the first ones, and any that was earned and not shown yet. */
    val hints: Int get() = store.get(HINTS)?.toIntOrNull()?.takeIf { it in 0..MOST } ?: FREE

    /** Takes one hint, right before it is shown. False if there is none left, and then nothing happens. */
    fun takeHint(): Boolean {
        if (everything) return true
        val left = hints
        if (left > 0) store.put(HINTS, "${left - 1}")
        return left > 0
    }

    /** A board opens. */
    internal fun opened(bonus: Int?) {
        spared = false
        if (bonus != null && bonus > this.bonus) store.put(BONUS, "$bonus")
    }

    /* ---------- the payment ---------- */

    /** Asks Google Play what was bought: when the app opens or comes back, and when the player asks for it. */
    fun look() {
        val question = ++asked
        till.look { listed(question, it) }
    }

    /** The player taps the offer. */
    fun buy() {
        when (payment) {
            Payment.UNKNOWN -> look()
            Payment.NOT_BOUGHT, Payment.REFUNDED -> {
                before = payment
                payment = Payment.ASKED
                outdated = asked
                till.buy(::came)
            }
            Payment.ASKED, Payment.PENDING, Payment.BOUGHT -> Unit
        }
    }

    private fun listed(question: Int, list: Till.Listed?) {
        if (question <= outdated) return
        if (list == null) return back()
        outdated = question
        know(
            when (list) {
                Till.Listed.BOUGHT -> Payment.BOUGHT
                Till.Listed.PENDING -> Payment.PENDING
                Till.Listed.NOTHING -> if (payment == Payment.BOUGHT || payment == Payment.REFUNDED) Payment.REFUNDED else Payment.NOT_BOUGHT
            },
        )
    }

    private fun came(outcome: Till.Outcome) {
        when (outcome) {
            /* not asked about again: a list that lags behind would look as if the money had been given back */
            Till.Outcome.BOUGHT -> {
                outdated = asked
                return know(Payment.BOUGHT)
            }
            /* one that comes late must not take back a finished purchase */
            Till.Outcome.PENDING -> if (payment != Payment.BOUGHT) {
                outdated = asked
                know(Payment.PENDING)
            }
            /* the list says the rest */
            Till.Outcome.OWNED_ALREADY -> Unit
            Till.Outcome.CLOSED, Till.Outcome.REFUSED, Till.Outcome.CANNOT_PAY, Till.Outcome.NO_ANSWER -> back()
        }
        look()
    }

    /** Google Play had nothing to say. */
    private fun back() {
        if (payment == Payment.ASKED) payment = before
    }

    private fun know(to: Payment) {
        if (payment == Payment.BOUGHT && to != Payment.BOUGHT) spared = true
        payment = to
        val text = if (to == Payment.BOUGHT) "1" else "0"
        if (paid.get(PAID) != text) paid.put(PAID, text)
    }

    /* ---------- ads ---------- */

    /** An ad may come by itself on the finished picture of [session], before its buttons. Asked once, when the picture is there. */
    fun due(session: Session): Boolean =
        on && !spared && payment in ANSWERED && session.finishedNow && ads.allowed && ads.loaded && rested() && session.finishedBefore >= QUIET

    /** Shows the ad that was [due]. A payment may have come through since then, and then there is none. */
    fun show(over: () -> Unit) {
        if (everything) return over()
        val closed = opens()
        ads.show(once { end ->
            closed(end)
            over()
        })
    }

    /** Plays an ad for something the player asked for. It is written down the moment it is earned, so it is there even if the app is closed then. */
    fun play(extra: Extra, over: (Ads.End) -> Unit) {
        val reward = once<Unit> { earn(extra) }
        val closed = opens()
        ads.play({ reward(Unit) }, once { end ->
            closed(end)
            over(end)
        })
    }

    private fun earn(extra: Extra) = when (extra) {
        is Extra.Bonus -> if (extra.number > bonus) store.put(BONUS, "${extra.number}") else Unit
        Extra.Moonrise -> settings.moonrise = true
        Extra.Hint -> store.put(HINTS, "${(hints + 1).coerceAtMost(MOST)}")
    }

    /** An ad begins. Written down at once, because the app may be closed while it plays. What comes back is for its end. */
    private fun opens(): (Ads.End) -> Unit {
        val was = store.get(AD)
        store.put(AD, "${now()}")
        return { end -> store.put(AD, if (end == Ads.End.NONE_CAME) was ?: "0" else "${now()}") }
    }

    /** Two minutes have passed since the last full-screen ad, asked for or not. */
    private fun rested(): Boolean {
        val last = store.get(AD)?.toLongOrNull() ?: return true
        val time = now()
        /* the phone's clock was put back. Nobody knows how long ago the ad was, so the two minutes begin now */
        if (last > time) store.put(AD, "$time")
        return time - last >= REST
    }

    private fun <T> once(act: (T) -> Unit): (T) -> Unit {
        var done = false
        return {
            if (!done) {
                done = true
                act(it)
            }
        }
    }

    private companion object {
        const val PAID = "paid"
        const val HINTS = "hints"
        const val AD = "ad"
        const val BONUS = "bonus"

        /** Hints without an ad. */
        const val FREE = 3

        /** More hints than this come from a damaged save. */
        const val MOST = 99

        /** Different boards that are finished before an ad comes by itself. */
        const val QUIET = 10
        const val REST = 120_000L

        /** Google Play has said that it is not bought. */
        val ANSWERED = setOf(Payment.NOT_BOUGHT, Payment.PENDING, Payment.REFUNDED)
    }
}
