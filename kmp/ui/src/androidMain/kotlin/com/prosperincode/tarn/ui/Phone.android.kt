package com.prosperincode.tarn.ui

import android.text.format.DateFormat
import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.time.DateTimeException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

internal actual fun today(): Int = LocalDate.now().run { year * 10000 + monthValue * 100 + dayOfMonth }

internal actual fun dayLabel(day: Int): String = try {
    val here = Locale.getDefault()
    LocalDate.of(day / 10000, day / 100 % 100, day % 100).format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(here, "dMMM"), here))
} catch (e: DateTimeException) {
    /* a damaged save */
    "${day % 100}"
}

internal actual fun monthLabel(month: Int): String {
    val here = Locale.getDefault()
    return LocalDate.of(month / 100, month % 100, 1).format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(here, "yMMMM"), here))
}

internal actual fun week(): Week {
    val here = Locale.getDefault()
    val first = WeekFields.of(here).firstDayOfWeek
    return Week(first.value, List(7) { first.plus(it.toLong()).getDisplayName(TextStyle.NARROW, here) })
}

@Composable
internal actual fun OnBack(enabled: Boolean, act: () -> Unit) = BackHandler(enabled, act)

@Composable
internal actual fun listening(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(AccessibilityManager::class.java) }
    var on by remember(manager) { mutableStateOf(manager.isEnabled) }
    DisposableEffect(manager) {
        val changed = AccessibilityManager.AccessibilityStateChangeListener { on = it }
        manager.addAccessibilityStateChangeListener(changed)
        /* it may have changed before anybody listened */
        on = manager.isEnabled
        onDispose { manager.removeAccessibilityStateChangeListener(changed) }
    }
    return on
}
