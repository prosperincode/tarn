package com.prosperincode.tarn.rules

/**
 * The web game's `seeded(seed)`: a 32-bit xorshift. The daily board depends on every bit of it.
 *
 * The seed is multiplied as a Double on purpose. Above 2^53 the product rounds, and that rounding is part of the answer.
 */
class Rng(seed: Long) {
    private var s: Int = (seed.toDouble() * 2654435761.0).rem(4294967296.0).toLong().toInt()

    init {
        if (s == 0) s = 1
        repeat(5) { next() }
    }

    /** From 0 up to but not including 1. */
    fun next(): Double {
        s = s xor (s shl 13)
        s = s xor (s ushr 17)
        s = s xor (s shl 5)
        return (s.toLong() and 0xFFFFFFFFL) / 4294967296.0
    }

    /** From [a] up to but not including [b]. Both must be 0 or more. */
    fun int(a: Int, b: Int): Int = (a + next() * (b - a)).toInt()

    fun <T> pick(list: List<T>): T = list[(next() * list.size).toInt()]

    /** Shuffles in place, from the last item down. */
    fun <T> shuffle(list: MutableList<T>): MutableList<T> {
        for (i in list.lastIndex downTo 1) {
            val j = (next() * (i + 1)).toInt()
            val held = list[i]
            list[i] = list[j]
            list[j] = held
        }
        return list
    }
}
