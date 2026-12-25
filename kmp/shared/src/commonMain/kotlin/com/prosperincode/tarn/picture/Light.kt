package com.prosperincode.tarn.picture

/**
 * The colours of the lake, from `LIGHTS` in art.js. A light is three moments: before the board is touched (0), nearly solved
 * (0.55), and the sun or moon up (1). Everything in the picture takes its colour from here, so it always agrees on the hour.
 * Each shore of the path but the first leans a little to colours of its own.
 */
enum class Light(val title: String, vararg moments: FloatArray) {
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

    /* the three moments as they are on each shore */
    private val places = Array(SHORES) { shore -> Array(moments.size) { moments[it].leaning(shore) } }

    /** Blends the moments either side of [hour], 0 to 1, into [out]. [shores] says how much of each shore is in the picture, 1 in all. */
    fun at(hour: Float, shores: FloatArray, out: FloatArray) {
        val p = hour.coerceIn(0f, 1f)
        val late = p >= NEARLY
        val t = if (late) (p - NEARLY) / (1 - NEARLY) else p / NEARLY
        out.fill(0f)
        for (n in 0 until SHORES) {
            val part = shores[n]
            if (part <= 0f) continue
            val a = places[n][if (late) 1 else 0]
            val b = places[n][if (late) 2 else 1]
            for (i in out.indices) out[i] += part * (a[i] + (b[i] - a[i]) * t)
        }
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

/* how far each colour leans on shores 2 to 5, in steps of 255: `LEAN` in art.js, where the rules for these numbers are. The nine colours in
   the order of Light, then the hills, far to near */
internal val LEAN = arrayOf(
    /* Moss: green in the shade and in the mist */
    floatArrayOf(-6f, 0f, -5f, -8f, 0f, -7f, -5f, 0f, -2f, 0f, 0f, 0f, -9f, 1f, -5f, -7f, 0f, -7f, -8f, 0f, -8f, 0f, 0f, 0f, -3f, 3f, -3f,
        -8f, 2f, -8f, -11f, 4f, -15f, -14f, 4f, -15f, -11f, 3f, -15f),
    /* Spires: cool and clear */
    floatArrayOf(-10f, -2f, 8f, -15f, -2f, 10f, -15f, -2f, 14f, -4f, 2f, 14f, -15f, -4f, 10f, 0f, 0f, 0f, -8f, 0f, 6f, 0f, 0f, 0f, -6f, 0f, 6f,
        -14f, -4f, 8f, -14f, -5f, 6f, -10f, -5f, 4f, -6f, -4f, 2f),
    /* Quartz: pale hills, a whiter sun, but no brighter one: its path lies behind the end line */
    floatArrayOf(-1f, -1f, -5f, -5f, -1f, -3f, -12f, 0f, 3f, -5f, 1f, 13f, -10f, 0f, 1f, -1f, -1f, -1f, -3f, -1f, -3f, -6f, 1f, 9f, 0f, 0f, 0f,
        14f, 15f, 12f, 14f, 15f, 12f, 12f, 14f, 10f, 8f, 10f, 8f),
    /* The ring: the deepest gold */
    floatArrayOf(6f, -2f, -10f, 11f, -4f, -15f, 8f, -3f, -15f, 7f, 1f, -8f, 9f, -3f, -15f, 0f, 0f, 0f, 5f, -1f, -9f, 6f, -2f, -12f, 0f, 0f, 0f,
        11f, -3f, -15f, 12f, -3f, -12f, 10f, -3f, -10f, 6f, -3f, -8f),
)

private fun FloatArray.leaning(shore: Int) = if (shore == 0) this else copyOf().also { for (i in 0 until Light.GLOW) it[i] = (it[i] + LEAN[shore - 1][i] / 255).coerceIn(0f, 1f) }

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
