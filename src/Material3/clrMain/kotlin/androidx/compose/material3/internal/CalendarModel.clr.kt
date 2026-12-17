/*
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package androidx.compose.material3.internal

import androidx.compose.material3.CalendarLocale
import androidx.compose.material3.ExperimentalMaterial3Api

// Replaces skikoMain's CalendarModel.skiko.kt + KotlinxDatetimeCalendarModel.kt (CLR port): the date arithmetic
// is plain proleptic-Gregorian math in UTC, so the port does not depend on kotlinx-datetime. Localized names and
// patterns come from .NET's CultureInfo through PlatformDateFormat.

@ExperimentalMaterial3Api
internal actual fun createCalendarModel(locale: CalendarLocale): CalendarModel = ClrCalendarModel(locale)

@ExperimentalMaterial3Api
internal actual fun formatWithSkeleton(
    utcTimeMillis: Long,
    skeleton: String,
    locale: CalendarLocale,
    cache: MutableMap<String, Any>,
): String =
    PlatformDateFormat(locale).formatWithSkeleton(
        utcTimeMillis = utcTimeMillis,
        skeleton = skeleton,
        cache = cache,
    )

@OptIn(ExperimentalMaterial3Api::class)
internal class ClrCalendarModel(locale: CalendarLocale) : CalendarModel(locale) {
    private val platformDateFormat = PlatformDateFormat(locale)

    override val today: CalendarDate
        get() {
            val now = System.DateTime.Now
            val year = now.Year
            val month = now.Month
            val day = now.Day
            return CalendarDate(
                year = year,
                month = month,
                dayOfMonth = day,
                utcTimeMillis = epochDayOf(year, month, day) * MillisecondsIn24Hours,
            )
        }

    override val firstDayOfWeek: Int
        get() = platformDateFormat.firstDayOfWeek

    override val weekdayNames: List<Pair<String, String>>
        get() = platformDateFormat.weekdayNames

    override fun getDateInputFormat(locale: CalendarLocale): DateInputFormat =
        platformDateFormat.getDateInputFormat()

    override fun getCanonicalDate(timeInMillis: Long): CalendarDate =
        calendarDateOfEpochDay(floorDiv(timeInMillis, MillisecondsIn24Hours))

    override fun getMonth(timeInMillis: Long): CalendarMonth {
        val date = calendarDateOfEpochDay(floorDiv(timeInMillis, MillisecondsIn24Hours))
        return getMonth(date.year, date.month)
    }

    override fun getMonth(date: CalendarDate): CalendarMonth = getMonth(date.year, date.month)

    override fun getMonth(year: Int, month: Int): CalendarMonth {
        val firstDay = epochDayOf(year, month, 1)
        return CalendarMonth(
            year = year,
            month = month,
            numberOfDays = daysInMonth(year, month),
            daysFromStartOfWeekToFirstOfMonth =
                (isoDayOfWeek(firstDay) - firstDayOfWeek).let { if (it >= 0) it else 7 + it },
            startUtcTimeMillis = firstDay * MillisecondsIn24Hours,
        )
    }

    override fun getDayOfWeek(date: CalendarDate): Int =
        isoDayOfWeek(epochDayOf(date.year, date.month, date.dayOfMonth))

    override fun plusMonths(from: CalendarMonth, addedMonthsCount: Int): CalendarMonth {
        val monthIndex = from.year * 12 + (from.month - 1) + addedMonthsCount
        return getMonth(IntMath.floorDiv(monthIndex, 12), IntMath.floorMod(monthIndex, 12) + 1)
    }

    override fun minusMonths(from: CalendarMonth, subtractedMonthsCount: Int): CalendarMonth =
        plusMonths(from, -subtractedMonthsCount)

    override fun formatWithPattern(utcTimeMillis: Long, pattern: String, locale: CalendarLocale): String =
        platformDateFormat.formatWithPattern(utcTimeMillis, pattern, formatterCache)

    override fun parse(date: String, pattern: String, locale: CalendarLocale): CalendarDate? =
        platformDateFormat.parse(date, pattern, locale, formatterCache)
}

private object IntMath {
    fun floorDiv(a: Int, b: Int): Int {
        val q = a / b
        return if ((a % b != 0) && ((a < 0) != (b < 0))) q - 1 else q
    }

    fun floorMod(a: Int, b: Int): Int = a - floorDiv(a, b) * b
}

internal fun floorDiv(a: Long, b: Long): Long {
    val q = a / b
    return if ((a % b != 0L) && ((a < 0L) != (b < 0L))) q - 1 else q
}

internal fun isLeapYear(year: Int): Boolean = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

internal fun daysInMonth(year: Int, month: Int): Int =
    when (month) {
        2 -> if (isLeapYear(year)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

/** Days since 1970-01-01 of a proleptic Gregorian date (H. Hinnant's days_from_civil). */
internal fun epochDayOf(year: Int, month: Int, day: Int): Long {
    val y = (if (month <= 2) year - 1 else year).toLong()
    val era = floorDiv(y, 400L)
    val yoe = y - era * 400
    val mp = (month + 9) % 12
    val doy = (153 * mp + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097 + doe - 719468
}

/** ISO day of week (Monday = 1 ... Sunday = 7); 1970-01-01 was a Thursday. */
internal fun isoDayOfWeek(epochDay: Long): Int = (floorDiv(epochDay + 3, 7L).let { epochDay + 3 - it * 7 }).toInt() + 1

internal fun calendarDateOfEpochDay(epochDay: Long): CalendarDate {
    val z = epochDay + 719468
    val era = floorDiv(z, 146097L)
    val doe = z - era * 146097
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val day = (doy - (153 * mp + 2) / 5 + 1).toInt()
    val month = (if (mp < 10) mp + 3 else mp - 9).toInt()
    val year = (yoe + era * 400 + (if (month <= 2) 1 else 0)).toInt()
    return CalendarDate(
        year = year,
        month = month,
        dayOfMonth = day,
        utcTimeMillis = epochDay * MillisecondsIn24Hours,
    )
}
