package com.prosperincode.tarn.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import com.prosperincode.tarn.picture.LakePainter

/* The shaders still have to be rewritten in Metal, which needs a Mac to try. Until then an iPhone shows the plain board. */
@Composable
internal actual fun LakeSurface(painter: LakePainter, glass: Glass, serif: FontFamily, modifier: Modifier) {
    SideEffect { glass.state = Glass.Is.MISSING }
}
