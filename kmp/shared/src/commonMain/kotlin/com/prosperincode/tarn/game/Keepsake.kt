package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.Light
import kotlin.math.roundToInt

/**
 * What a finished board's picture is drawn from: the light it was finished in, and its stones from the bottom up, in the order
 * this player gathered them. [text] is how it is saved: `dawn 12:0:1003:-12 5:1:950:4`, with each stone's id, kind, and size and
 * place in thousandths of a cell.
 */
class Keepsake private constructor(val text: String, val light: Light, val stones: List<Stone>) {
    constructor(light: Light, stones: List<Stone>) : this(
        (listOf(light.id) + stones.map { "${it.id}:${it.kind.ordinal}:${(it.size * 1000).roundToInt()}:${(it.dx * 1000).roundToInt()}" }).joinToString(" "),
        light, stones,
    )

    override fun equals(other: Any?) = other is Keepsake && other.text == text
    override fun hashCode() = text.hashCode()

    companion object {
        /** Null if [text] is damaged. The board still counts as finished then, only without its picture. */
        fun read(text: String?): Keepsake? {
            val parts = text?.split(' ') ?: return null
            val stones = parts.drop(1).map { s ->
                val v = s.split(':').map { it.toIntOrNull() ?: return null }
                if (v.size != 4 || v[0] < 0 || v[2] !in 1..2000 || v[3] !in -1000..1000) return null
                Stone(v[0], Kind.entries.getOrNull(v[1]) ?: return null, v[2] / 1000f, v[3] / 1000f)
            }
            return if (stones.isEmpty()) null else Keepsake(text, Light.named(parts[0]), stones)
        }
    }
}
