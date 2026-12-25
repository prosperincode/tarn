package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.picture.SHORES
import kotlin.math.roundToInt

/**
 * What a finished board's picture is drawn from: the light it was finished in, the shore it was finished on, 1 to 5, and its stones from
 * the bottom up, in the order this player gathered them. [text] is how it is saved: `dawn 12:0:1003:-12 5:1:950:4`, with each stone's id,
 * kind, and size and place in thousandths of a cell. On any shore but the first it begins with `dawn:3`. A picture from before there were
 * five has no number, and is on the first.
 */
class Keepsake private constructor(val text: String, val light: Light, val stones: List<Stone>, val shore: Int) {
    constructor(light: Light, stones: List<Stone>, shore: Int = 1) : this(
        (listOf(if (shore == 1) light.id else "${light.id}:$shore") + stones.map { "${it.id}:${it.kind.ordinal}:${(it.size * 1000).roundToInt()}:${(it.dx * 1000).roundToInt()}" }).joinToString(" "),
        light, stones, shore,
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
            /* a damaged shore is no reason to lose the picture */
            val shore = parts[0].substringAfter(':', "").toIntOrNull()?.takeIf { it in 1..SHORES } ?: 1
            return if (stones.isEmpty()) null else Keepsake(text, Light.named(parts[0].substringBefore(':')), stones, shore)
        }
    }
}
