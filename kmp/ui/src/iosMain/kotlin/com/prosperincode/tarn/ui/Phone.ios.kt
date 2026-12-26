package com.prosperincode.tarn.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.UIKit.UIAccessibilityIsVoiceOverRunning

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

internal actual fun monthLabel(month: Int): String {
    val parts = NSDateComponents().apply {
        year = (month / 100).toLong()
        this.month = (month % 100).toLong()
        day = 1
    }
    val date = calendar.dateFromComponents(parts) ?: return "${month % 100}"
    return NSDateFormatter().apply { setLocalizedDateFormatFromTemplate("yMMMM") }.stringFromDate(date)
}

/* here the days are counted from Sunday, which is 1 */
internal actual fun week(): Week {
    val first = NSCalendar.currentCalendar.firstWeekday.toInt()
    val letters = NSDateFormatter().veryShortStandaloneWeekdaySymbols
    return Week((first + 5) % 7 + 1, List(7) { letters[(first - 1 + it) % 7].toString() })
}

/* an iPhone has no back button */
@Composable
internal actual fun OnBack(enabled: Boolean, act: () -> Unit) = Unit

/* asked once: whoever turns VoiceOver on in the middle of a board has to open the app again */
@Composable
internal actual fun listening(): Boolean = remember { UIAccessibilityIsVoiceOverRunning() }

/* needs the lake in Metal first */
@Composable
internal actual fun rememberStudio(serif: FontFamily): Studio? = null
