package com.prosperincode.tarn.sound

/** One small knock of the motor, as strong as [strength] from 0 to 1, [wait] milliseconds after the one before it has ended. */
class Beat(val kind: Kind, val strength: Float, val wait: Int = 0) {
    enum class Kind { LOW_TICK, TICK, THUD }
}

/** The effects every newer Android has ready. */
enum class Ready { TICK, CLICK, HEAVY_CLICK }

/**
 * Everything that can be felt, the weakest first. Each is written down in three ways, and [Way] says which one a phone gets:
 * [beats], [ready], or a [pulse] of so many milliseconds. A pulse of 0 is not felt at all.
 */
enum class Touch(val beats: List<Beat>, val ready: Ready, val pulse: Int = 0) {
    /** The thumb points somewhere the pile can land. Another kind than the skips, which often begin right after it: it would be counted with them. */
    AIM(Beat(Beat.Kind.LOW_TICK, 0.3f), Ready.TICK),
    PICK_UP(Beat(Beat.Kind.LOW_TICK, 0.4f), Ready.TICK),

    /** Each skip is a little stronger, up to the third. More than three strengths cannot be told apart. */
    SKIP_1(Beat(Beat.Kind.TICK, 0.35f), Ready.TICK),
    UNDO(Beat(Beat.Kind.TICK, 0.5f), Ready.TICK),
    SKIP_2(Beat(Beat.Kind.TICK, 0.5f), Ready.TICK),
    SKIP_3(Beat(Beat.Kind.TICK, 0.7f), Ready.TICK),

    /** A landing that makes 2 or 3 stones, 4 to 6, or more. */
    LAND_SOFT(Beat(Beat.Kind.THUD, 0.4f), Ready.CLICK, 14),
    LAND(Beat(Beat.Kind.THUD, 0.6f), Ready.CLICK, 18),
    LAND_DEEP(Beat(Beat.Kind.THUD, 0.85f), Ready.HEAVY_CLICK, 24),

    /** The sun lifts. */
    RELEASE(listOf(Beat(Beat.Kind.THUD, 0.5f), Beat(Beat.Kind.THUD, 0.8f, 90)), Ready.HEAVY_CLICK);

    constructor(beat: Beat, ready: Ready, pulse: Int = 0) : this(listOf(beat), ready, pulse)
}

/** How a phone makes its touches. Chosen once, when the app starts. */
enum class Way {
    BEATS, READY, PULSE;

    companion object {
        /**
         * [api]: the phone's version of Android. [beats]: whether its motor can do every [Beat.Kind]. If it lacks one, a touch with it
         * would not be felt at all. [ready]: whether it can do [Ready.TICK] and [Ready.CLICK], as far as the phone knows. A missing heavy
         * click is no reason to lose the skips. Neither is asked on a version that has no answer.
         */
        fun of(api: Int, beats: () -> Boolean, ready: () -> Boolean): Way = when {
            api >= 31 && beats() -> BEATS
            api == 29 || api >= 30 && ready() -> READY
            else -> PULSE
        }
    }
}

/** Two touches at almost the same moment, as when two piles land together, feel like one blur. Only the stronger is let through. */
class Gap {
    private var last: Touch? = null
    private var at = 0L

    /** Whether [touch] may be felt, [now] in milliseconds. A stronger one takes over from a weaker one that has just begun. */
    fun lets(touch: Touch, now: Long): Boolean {
        val before = last
        if (before != null && now - at < CLOSE && touch <= before) return false
        last = touch
        at = now
        return true
    }

    private companion object {
        const val CLOSE = 50
    }
}
