package com.prosperincode.tarn.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontFamily
import com.prosperincode.tarn.game.Keepsake

/** The phone's own date, as yyyymmdd. */
internal expect fun today(): Int

/** A date like `20261224` the way this phone writes a day and a short month. */
internal expect fun dayLabel(day: Int): String

/** A month like `202612` the way this phone writes a month and its year. */
internal expect fun monthLabel(month: Int): String

/** The day this phone's week begins with, 1 for Monday to 7 for Sunday, and a letter or two for each day from there. */
internal class Week(val start: Int, val letters: List<String>)

internal expect fun week(): Week

/** Runs [act] when the player goes back, while [enabled]. */
@Composable
internal expect fun OnBack(enabled: Boolean, act: () -> Unit)

/** A screen reader is on, or something else that asks the app what is on the screen. */
@Composable
internal expect fun listening(): Boolean

/** Draws finished pictures with the lake's own shaders, away from the game, so a picture never holds up a frame. */
internal interface Studio {
    /** A picture [w] by [h] dp with [scale] dots for each. Null if this phone could not draw it. */
    suspend fun make(keepsake: Keepsake, w: Int, h: Int, scale: Float): ImageBitmap?
}

/** Null on a phone that cannot draw the lake. Finished boards then get a plain picture. */
@Composable
internal expect fun rememberStudio(serif: FontFamily): Studio?

/** Where a picture can go from here. */
interface Outlet {
    /** The phone can put a picture in its gallery without asking for anything first. */
    val saves: Boolean

    /** True when the picture is in the gallery. */
    suspend fun save(picture: ImageBitmap): Boolean

    /** Lets the player choose an app to give the picture to. */
    suspend fun share(picture: ImageBitmap)
}
