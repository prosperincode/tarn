package com.prosperincode.tarn.picture

/**
 * The colours of the lake, from `LIGHTS` in art.js. A light is three moments: before the board is touched (0), nearly solved
 * (0.55), and the sun or moon up (1). Everything in the picture takes its colour from here, so it always agrees on the hour.
 */
enum class Light(val title: String, private vararg val moments: FloatArray) {
    DAWN(
        "First light",
        moment(0x4D6283, 0xA59FB8, 0xE6BDA8, 0xFFD3A4, 0xD8C0BF, 0x22384C, 0x7089A0, 0xC9B4BD, 0x93A5C2,
            0xA3A0BA, 0x7F86A5, 0x56668A, 0x33455F, 0.34f, 0f, 0f, 0.03f),
        moment(0x5A7599, 0xD0B3B5, 0xFCCB98, 0xFFDCA6, 0xEFD0B6, 0x254052, 0x8297A6, 0xF3C49C, 0xA0B1C8,
            0xB9A7B4, 0x8F8DA4, 0x616D8B, 0x364A60, 0.66f, 0.5f, 0f, 0.085f),
        moment(0x6288B0, 0xE8BFB0, 0xFFD2A0, 0xFFECD2, 0xFCDCC2, 0x26495C, 0x8EA4AE, 0xFFDCAE, 0xA9BCD0,
            0xCBB0AC, 0xA1969F, 0x6E788D, 0x3A5062, 1f, 1f, 0f, 0.262f),
    ),
    MOON(
        "Moonrise",
        moment(0x131D3A, 0x2F3B66, 0x6A658F, 0xC9D3F2, 0x5F6890, 0x13213C, 0x3B507C, 0x7683AB, 0x7E92C0,
            0x454F7C, 0x323D66, 0x212C4D, 0x111A30, 0.26f, 0f, 0.45f, 0.03f),
        moment(0x111D39, 0x2D4169, 0x6B7EA6, 0xDBE5FC, 0x7588AE, 0x13233F, 0x3F5E88, 0x94A7CD, 0x8096C3,
            0x4A5C86, 0x34466E, 0x213152, 0x101C31, 0.48f, 0.55f, 0.75f, 0.09f),
        moment(0x10203D, 0x30507A, 0x86A0C2, 0xF3F7FF, 0x93A9C9, 0x142743, 0x456A93, 0xBCCFEE, 0x7E98C4,
            0x5A7199, 0x3E557D, 0x263A5C, 0x122036, 0.78f, 1f, 1f, 0.29f),
    );

    /** Its name in what is saved. */
    val id = name.lowercase()

    /** Blends the moments either side of [hour], 0 to 1, into [out]. */
    fun at(hour: Float, out: FloatArray) {
        val p = hour.coerceIn(0f, 1f)
        val late = p >= NEARLY
        val a = moments[if (late) 1 else 0]
        val b = moments[if (late) 2 else 1]
        val t = if (late) (p - NEARLY) / (1 - NEARLY) else p / NEARLY
        for (i in out.indices) out[i] = a[i] + (b[i] - a[i]) * t
    }

    companion object {
        fun named(id: String?): Light = entries.firstOrNull { it.id == id } ?: DAWN

        /** The hour when one pile is left. The release takes it from there to 1. */
        const val NEARLY = 0.55f

        /* where each colour starts in the blended numbers: red, green, blue, from 0 to 1 */
        const val SKY0 = 0
        const val SKY1 = 3
        const val SKY2 = 6
        const val SUN = 9
        const val MIST = 12
        const val DEEP = 15
        const val MID = 18
        const val KEY = 21
        const val AMB = 24

        /** Four colours, far to near. */
        const val HILLS = 27
        const val GLOW = 39
        const val DISC = 40
        const val STARS = 41

        /** How high the sun stands, in screen widths. */
        const val SUN_HEIGHT = 42
        const val SIZE = 43
    }
}

/* nine colours, four hills, then glow, disc, stars and the sun's height */
private fun moment(vararg v: Number) = FloatArray(Light.SIZE).also { out ->
    for (i in 0 until 13) rgb(v[i].toInt(), out, i * 3)
    for (i in 13 until v.size) out[i + 26] = v[i].toFloat()
}

internal fun rgb(hex: Int, out: FloatArray, at: Int) {
    out[at] = (hex shr 16 and 255) / 255f
    out[at + 1] = (hex shr 8 and 255) / 255f
    out[at + 2] = (hex and 255) / 255f
}
