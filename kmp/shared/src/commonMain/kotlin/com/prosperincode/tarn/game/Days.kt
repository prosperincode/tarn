package com.prosperincode.tarn.game

/** Days are numbers like 20261224, months like 202612. The same sums as in `album.js`, where the browser's calendar does them. */
object Days {
    /** The first day that can be played, unless an earlier one was finished. */
    const val FIRST = 20260101

    /** There is such a day. A damaged save may name one that never was. */
    fun real(day: Int): Boolean = day >= 19700101 && day / 100 % 100 in 1..12 && day % 100 in 1..length(day / 100)

    /** The month [by] months later, or earlier. */
    fun month(from: Int, by: Int): Int {
        val n = from / 100 * 12 + from % 100 - 1 + by
        return n / 12 * 100 + n % 12 + 1
    }

    /** How many days a month has. */
    fun length(month: Int): Int = when (month % 100) {
        2 -> (month / 100).let { if (it % 4 == 0 && (it % 100 != 0 || it % 400 == 0)) 29 else 28 }
        4, 6, 9, 11 -> 30
        else -> 31
    }

    /** 1 for Monday to 7 for Sunday. */
    fun weekday(day: Int): Int {
        /* a year that begins in March, so the odd day comes last */
        val month = (day / 100 % 100 + 9) % 12
        val year = day / 10000 - if (month > 9) 1 else 0
        return ((13 * month + 2) / 5 + day % 100 + year + year / 4 - year / 100 + year / 400 + 1) % 7 + 1
    }
}
