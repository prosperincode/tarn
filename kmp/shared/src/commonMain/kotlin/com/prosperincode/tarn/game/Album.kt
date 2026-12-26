package com.prosperincode.tarn.game

import com.prosperincode.tarn.rules.Kind
import com.prosperincode.tarn.rules.PathBoard

/**
 * What the boards sheet and the pages behind it show, as keys of boards. The same as in `album.js`. A finished board can always be found again,
 * nothing is locked, and nothing here counts or marks what is missing.
 *
 * A day after [now] is never offered. If one was finished, because the phone's date was wrong, it is there again when that day comes.
 *
 * @param far the highest endless board that was finished, as it was saved. [opened] counts the bonus boards that were opened
 * @property now today, as yyyymmdd
 * @property finished every finished board. [Session.keepsake] has its picture, if there is one
 */
class Album internal constructor(
    val now: Int, val finished: Set<String>, val shores: List<Shore>, far: Int, opened: Int, private val spoken: (String) -> String,
) {
    val today: String = "${Kind.DAILY.code}$now"

    /** Finished days before today. Like all lists here, the latest first. */
    val days: List<String> = done(Kind.DAILY).filter { it != today && Days.real(number(it)) && number(it) <= now }
    val endless: List<String> = done(Kind.ENDLESS)
    val newEndless: String = "${Kind.ENDLESS.code}${maxOf(far, endless.firstOrNull()?.let(::number) ?: 0) + 1}"

    /** Every bonus board that was opened. */
    val bonus: List<String> = (maxOf(opened.coerceAtMost(MOST), done(Kind.BONUS).firstOrNull()?.let(::number) ?: 0) downTo 1).map { "${Kind.BONUS.code}$it" }
    val newBonus: String = "${Kind.BONUS.code}${bonus.size + 1}"

    /** What stands on the sheet itself: two rows. What does not is behind a button, so none is ever out of reach. */
    val topDays: List<String> = (listOf(today) + days).take(FIT)
    val topEndless: List<String> = (listOf(newEndless) + endless).take(FIT)
    val topBonus: List<String> = bonus.take(FIT)
    val moreEndless: Boolean get() = endless.size >= topEndless.size
    val moreBonus: Boolean get() = bonus.size > topBonus.size

    /** The months that can be looked at. */
    val months: IntRange = minOf(now / 100, Days.FIRST / 100, days.lastOrNull()?.let(::number)?.div(100) ?: Int.MAX_VALUE)..now / 100

    /** The month to begin with: that of the open day, or this one. */
    fun opening(here: String): Int = here.takeIf { it[0] == Kind.DAILY.code }?.let { number(it) / 100 }?.takeIf { it in months } ?: months.last

    /**
     * The days of a [month] up to today, with an empty place for each day of the week before the 1st. The week begins with the day [start], 1 for
     * Monday to 7 for Sunday.
     */
    fun calendar(month: Int, start: Int): List<String?> =
        List((Days.weekday(month * 100 + 1) + 7 - start) % 7) { null } + (1..Days.length(month)).map { month * 100 + it }.filter { it <= now }.map { "${Kind.DAILY.code}$it" }

    /** What a screen reader adds to the name of a finished board, such as ", finished, 2 of 3 resting places found". */
    fun found(key: String): String = if (key in finished) spoken(key) else ""

    private fun done(kind: Kind) = finished.filter { it[0] == kind.code && (kind == Kind.DAILY || number(it) <= MOST) }.sortedByDescending(::number)

    companion object {
        /** How many boards of one kind stand on the sheet itself: two rows of five, the new one among them. The rest is one tap further. */
        private const val FIT = 10

        /** Endless and bonus boards with a higher number come from a damaged save, and a list of them would never end. */
        private const val MOST = 9999

        private fun number(key: String) = key.drop(1).toInt()
    }
}

/**
 * A part of the path: the keys of its boards, in order. [open]: the player has come this far, to the board after the furthest finished one or by
 * opening one there. The others show their name until they are asked for more.
 */
class Shore(val number: Int, val boards: List<String>, val open: Boolean) {
    /** Says only what the shore is about, until the owner chooses other names. `shores` in `kit.js` has the same. */
    val name: String get() = NAMES.getOrElse(number - 1) { "Shore $number" }

    companion object {
        private val NAMES = listOf("Open water", "Moss", "Spires", "Quartz", "The ring")

        internal fun all(path: List<PathBoard>, finished: Set<String>, here: String): List<Shore> {
            val far = maxOf((path.indexOfLast { it.key in finished } + 1).coerceAtMost(path.lastIndex), path.indexOfFirst { it.key == here })
            return path.withIndex().groupBy { it.value.shore }.map { (number, boards) -> Shore(number, boards.map { it.value.key }, boards[0].index <= far) }
        }
    }
}
