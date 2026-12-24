package com.prosperincode.tarn.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import com.prosperincode.tarn.picture.LakePainter

/** What the screen needs to know about the lake. */
@Stable
internal class Glass {
    enum class Is { STARTING, DRAWING, MISSING }

    /** MISSING when this phone cannot draw the lake. The plain board is shown instead, and the game never notices. */
    var state by mutableStateOf(Is.STARTING)

    /** Sends the stage as it is now to be drawn. */
    var show: () -> Unit = {}
}

/** The lake, drawn by the graphics chip on a thread of its own. Numbers in it are set in [serif]. */
@Composable
internal expect fun LakeSurface(painter: LakePainter, glass: Glass, serif: FontFamily, modifier: Modifier)
