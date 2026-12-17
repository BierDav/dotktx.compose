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
import androidx.compose.material3.DatePickerDefaults
import System.DateTime
import System.DateTimeKind
import System.DayOfWeek
import System.Globalization.CultureInfo
import System.Globalization.DateTimeFormatInfo

// Concrete CLR version of skikoMain's expect PlatformDateFormat (DotKt has no intermediate source sets, so the
// skikoMain expect is dropped), backed by .NET's CultureInfo (ICU on Linux/Tizen; with
// InvariantGlobalization every culture falls back to the invariant one).
internal class PlatformDateFormat(private val locale: CalendarLocale) {
    private val culture: CultureInfo by lazy {
        try {
            CultureInfo.GetCultureInfo(locale.toLanguageTag())
        } catch (e: Throwable) {
            CultureInfo.InvariantCulture
        }
    }

    private val formatInfo: DateTimeFormatInfo
        get() = culture.DateTimeFormat

    val firstDayOfWeek: Int
        get() = isoDayNumber(formatInfo.FirstDayOfWeek)

    val weekdayNames: List<Pair<String, String>>
        get() {
            val full = formatInfo.DayNames // Sunday first
            val narrow = formatInfo.ShortestDayNames
            return List(DaysInWeek) { i ->
                val index = (i + 1) % DaysInWeek // Monday first, like the other actuals
                full[index].orEmpty() to narrow[index].orEmpty()
            }
        }

    fun formatWithPattern(utcTimeMillis: Long, pattern: String, cache: MutableMap<String, Any>): String =
        toDateTime(utcTimeMillis).ToString(icuToDotNetPattern(pattern), culture).orEmpty()

    fun formatWithSkeleton(utcTimeMillis: Long, skeleton: String, cache: MutableMap<String, Any>): String {
        val pattern =
            when (skeleton) {
                DatePickerDefaults.YearAbbrMonthDaySkeleton -> abbreviatedLongDatePattern()
                DatePickerDefaults.YearMonthWeekdayDaySkeleton -> formatInfo.LongDatePattern.orEmpty()
                DatePickerDefaults.YearMonthSkeleton -> formatInfo.YearMonthPattern.orEmpty()
                else -> icuToDotNetPattern(skeleton)
            }
        return toDateTime(utcTimeMillis).ToString(pattern, culture).orEmpty()
    }

    fun parse(
        date: String,
        pattern: String,
        locale: CalendarLocale,
        cache: MutableMap<String, Any>,
    ): CalendarDate? =
        try {
            val parsed = DateTime.ParseExact(date, icuToDotNetPattern(pattern), CultureInfo.InvariantCulture)
            calendarDateOfEpochDay(epochDayOf(parsed.Year, parsed.Month, parsed.Day))
        } catch (e: Throwable) {
            null
        }

    fun getDateInputFormat(): DateInputFormat = datePatternAsInputFormat(formatInfo.ShortDatePattern.orEmpty())

    fun is24HourFormat(): Boolean = 'H' in formatInfo.ShortTimePattern.orEmpty()

    /** The long date pattern without the weekday, with an abbreviated month ("MMM d, yyyy"). */
    private fun abbreviatedLongDatePattern(): String =
        formatInfo.LongDatePattern.orEmpty()
            .replace(Regex("d{3,4}[^dMy]*"), "")
            .replace("MMMM", "MMM")
            .trim(' ', ',')

    private fun toDateTime(utcTimeMillis: Long): DateTime {
        val date = calendarDateOfEpochDay(floorDiv(utcTimeMillis, MillisecondsIn24Hours))
        val millisOfDay = utcTimeMillis - floorDiv(utcTimeMillis, MillisecondsIn24Hours) * MillisecondsIn24Hours
        val seconds = (millisOfDay / 1000).toInt()
        return DateTime(
            date.year,
            date.month,
            date.dayOfMonth,
            seconds / 3600,
            (seconds / 60) % 60,
            seconds % 60,
            DateTimeKind.Utc,
        )
    }
}

private fun isoDayNumber(day: DayOfWeek): Int =
    when (day) {
        DayOfWeek.Monday -> 1
        DayOfWeek.Tuesday -> 2
        DayOfWeek.Wednesday -> 3
        DayOfWeek.Thursday -> 4
        DayOfWeek.Friday -> 5
        DayOfWeek.Saturday -> 6
        else -> 7
    }

/**
 * Translates the ICU/CLDR date pattern letters Material 3 uses into .NET custom format specifiers: weekday "E" is
 * "d" (ddd/dddd), stand-alone month "L" is "M", "a" (AM/PM) is "tt". Quoted literals are kept.
 */
internal fun icuToDotNetPattern(pattern: String): String {
    val out = StringBuilder()
    var i = 0
    var quoted = false
    while (i < pattern.length) {
        val c = pattern[i]
        if (c == '\'') {
            quoted = !quoted
            out.append(c)
            i++
            continue
        }
        if (quoted) {
            out.append(c)
            i++
            continue
        }
        var run = 1
        while (i + run < pattern.length && pattern[i + run] == c) run++
        when (c) {
            'E', 'e', 'c' -> out.append(if (run >= 4) "dddd" else "ddd")
            'L' -> out.append("M".repeat(run))
            'a' -> out.append("tt")
            else -> out.append(c.toString().repeat(run))
        }
        i += run
    }
    return out.toString()
}
