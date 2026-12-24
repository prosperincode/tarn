package com.prosperincode.tarn.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSCalendarIdentifierGregorian

private val calendar = NSCalendar(NSCalendarIdentifierGregorian)

internal actual fun today(): Int {
    val d = calendar.components(NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay, NSDate())
    return (d.year * 10000 + d.month * 100 + d.day).toInt()
}

internal actual fun dayLabel(day: Int): String {
    val parts = NSDateComponents().apply {
        year = (day / 10000).toLong()
        month = (day / 100 % 100).toLong()
        this.day = (day % 100).toLong()
    }
    val date = calendar.dateFromComponents(parts) ?: return "${day % 100}"
    return NSDateFormatter().apply { setLocalizedDateFormatFromTemplate("dMMM") }.stringFromDate(date)
}

/* an iPhone has no back button */
@Composable
internal actual fun OnBack(enabled: Boolean, act: () -> Unit) = Unit

/* needs the lake in Metal first */
@Composable
internal actual fun rememberStudio(serif: FontFamily): Studio? = null
