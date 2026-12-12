package com.roy.ngong.util

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.format
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Date helpers shared by Android and iOS. They replace java.text.SimpleDateFormat and
 * java.time (Android-only) and produce the same text the app showed before.
 * Dates are stored as "yyyy-MM-dd" strings or as Instants, as before.
 */
object AppDates {
    private val timeZone: TimeZone get() = TimeZone.currentSystemDefault()

    /** Today as "yyyy-MM-dd". */
    fun todayIso(): String = today().toString()

    fun today(): LocalDate = Clock.System.todayIn(timeZone)

    fun now(): Instant = Clock.System.now()

    /** Parses "yyyy-MM-dd", or returns null if the text isn't a valid date. */
    fun parseIsoOrNull(text: String): LocalDate? =
        try { LocalDate.parse(text) } catch (_: IllegalArgumentException) { null }

    /** "yyyy-MM-dd" to the start of that day in the phone's time zone. */
    fun isoToInstantOrNull(text: String): Instant? = parseIsoOrNull(text)?.atStartOfDayIn(timeZone)

    /** An Instant as "yyyy-MM-dd" in the phone's time zone. */
    fun instantToIso(instant: Instant): String = instant.toLocalDateTime(timeZone).date.toString()

    fun instantToLocalDate(instant: Instant): LocalDate = instant.toLocalDateTime(timeZone).date

    /** e.g. "Sunday, December 7, 2025" (was "EEEE, MMMM d, yyyy"). */
    private val fullFormat = LocalDate.Format {
        dayOfWeek(DayOfWeekNames.ENGLISH_FULL); chars(", ")
        monthName(MonthNames.ENGLISH_FULL); char(' ')
        day(padding = Padding.NONE); chars(", ")
        year()
    }

    /** e.g. "December 7, 2025" (was "MMMM d, yyyy" / FormatStyle.LONG). */
    private val longFormat = LocalDate.Format {
        monthName(MonthNames.ENGLISH_FULL); char(' ')
        day(padding = Padding.NONE); chars(", ")
        year()
    }

    /** e.g. "Sun, Dec 7, 2025" (was "EEE, MMM d, yyyy"). */
    private val shortFormat = LocalDate.Format {
        dayOfWeek(DayOfWeekNames.ENGLISH_ABBREVIATED); chars(", ")
        monthName(MonthNames.ENGLISH_ABBREVIATED); char(' ')
        day(padding = Padding.NONE); chars(", ")
        year()
    }

    /** e.g. "December 2025" (was "MMMM yyyy"). */
    private val monthYearFormat = LocalDate.Format {
        monthName(MonthNames.ENGLISH_FULL); char(' ')
        year()
    }

    fun formatFull(date: LocalDate): String = date.format(fullFormat)
    fun formatLong(date: LocalDate): String = date.format(longFormat)
    fun formatShort(date: LocalDate): String = date.format(shortFormat)
    fun formatMonthYear(date: LocalDate): String = date.format(monthYearFormat)
    fun formatMonthYear(yearMonth: YearMonth): String = formatMonthYear(yearMonth.firstDay)

    /** e.g. "Mon" (was DayOfWeek.getDisplayName(TextStyle.SHORT, ...)). */
    fun shortDayName(dayOfWeek: DayOfWeek): String = DayOfWeekNames.ENGLISH_ABBREVIATED.names[dayOfWeek.ordinal]
}
