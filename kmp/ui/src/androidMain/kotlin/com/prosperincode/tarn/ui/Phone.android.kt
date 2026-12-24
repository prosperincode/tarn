package com.prosperincode.tarn.ui

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import java.time.DateTimeException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

internal actual fun today(): Int = LocalDate.now().run { year * 10000 + monthValue * 100 + dayOfMonth }

internal actual fun dayLabel(day: Int): String = try {
    val here = Locale.getDefault()
    LocalDate.of(day / 10000, day / 100 % 100, day % 100).format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(here, "dMMM"), here))
} catch (e: DateTimeException) {
    /* a damaged save */
    "${day % 100}"
}

@Composable
internal actual fun OnBack(enabled: Boolean, act: () -> Unit) = BackHandler(enabled, act)
