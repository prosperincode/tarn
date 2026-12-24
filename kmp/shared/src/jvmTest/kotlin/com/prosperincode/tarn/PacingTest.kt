package com.prosperincode.tarn

import com.prosperincode.tarn.picture.Pacing
import kotlin.test.Test
import kotlin.test.assertEquals

class PacingTest {
    private fun settle(cost: (Float) -> Float): Float {
        val p = Pacing(2f)
        repeat(2000) { p.frame(cost(p.dots)) }
        return p.dots
    }

    @Test
    fun aFastPhoneKeepsTheSharpPicture() = assertEquals(2f, settle { 1 / 60f })

    @Test
    fun aSlowChipGetsACoarserOne() = assertEquals(1.3f, settle { dots -> maxOf(1 / 60f, 0.014f * dots) })

    /* coarser would only look worse */
    @Test
    fun ifCoarserDoesNotHelpItGoesBack() = assertEquals(2f, settle { 1 / 30f })

    @Test
    fun aHarderBoardLaterStillCounts() {
        val p = Pacing(2f)
        repeat(1000) { p.frame(1 / 60f) }
        repeat(1000) { p.frame(maxOf(1 / 60f, 0.0125f * p.dots)) }
        assertEquals(1.3f, p.dots)
    }
}
