package com.prosperincode.tarn.picture

/**
 * If frames run late, the lake is drawn a little coarser: 2, then 1.6, 1.3 and 1 picture dots for each dp. It stops as soon as that
 * does not help, because then something else is slow.
 *
 * The steps and limits are those of `pacing()` in view.js. That one decides once, on the first board, which is the easiest to draw.
 * This one keeps watching, because a later board or a warm phone can need more.
 *
 * A window with many more dots than a phone's, such as a tablet's, begins coarser and keeps a number of its own, so a phone that is unfolded and
 * folded again is as sharp as before.
 */
class Pacing(start: Float) {
    var dots = start
        private set

    /** Coarser did not help, so it stays as it is until the app is opened again. */
    private var done = false
    private var time = 0f
    private var sum = 0f
    private var count = 0
    private var before = 0f
    private var from = start

    /** Takes the seconds since the last frame. True when [dots] has changed. */
    fun frame(seconds: Float): Boolean {
        time += minOf(seconds, 0.05f)
        /* a long gap is the app coming back, not a slow picture */
        if (done || seconds >= 0.05f || time < 1.5f) return false
        sum += seconds
        if (++count < 90) return false
        val mean = sum / count
        sum = 0f
        count = 0
        if (before > 0 && mean > before * 0.93f) {
            done = true
            dots = from
            return true
        }
        before = 0f
        if (mean <= 0.0195f || dots <= 1) return false
        before = mean
        from = dots
        dots = if (dots > 1.6f) 1.6f else if (dots > 1.3f) 1.3f else 1f
        return true
    }

    companion object {
        /** What a phone starts with, and what a window of more than [VAST] square dp does. */
        const val DOTS = 2f
        const val VAST_DOTS = 1.3f
        const val VAST = 700_000f
    }
}
