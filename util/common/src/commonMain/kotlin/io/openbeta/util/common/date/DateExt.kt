package io.openbeta.util.common.date

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * @return the current date in UTC.
 */
fun today() = Clock.System.now().toLocalDateTime(TimeZone.UTC).date

/**
 * @return the date that the epoch milliseconds fall on in [timeZone].
 */
fun Long.toLocalDate(timeZone: TimeZone = TimeZoneContext.System.currentTimeZone()) =
  Instant.fromEpochMilliseconds(this).toLocalDateTime(timeZone).date

/**
 * @return the epoch milliseconds at the start of the date in [timeZone].
 */
fun LocalDate.toLong(timeZone: TimeZone = TimeZoneContext.System.currentTimeZone()) =
  atStartOfDayIn(timeZone).toEpochMilliseconds()

/**
 * @return the date formatted as an abbreviated month and year, e.g. "Jan 2024".
 */
fun LocalDate.monthYearFormat() = LocalDate.Format {
  monthName(MonthNames.ENGLISH_ABBREVIATED)
  char(' ')
  year()
}.format(this)

/**
 * @return the date formatted as month, day and year, e.g. "1/31/2024".
 */
fun LocalDate.monthDayYearFormat() = LocalDate.Format {
  monthNumber(padding = Padding.NONE)
  char('/')
  day()
  char('/')
  year()
}.format(this)

/**
 * @return the date formatted with the full month name, e.g. "January 31, 2024".
 */
fun LocalDate.longMonthDayYearFormat() = LocalDate.Format {
  monthName(MonthNames.ENGLISH_FULL)
  char(' ')
  day(padding = Padding.NONE)
  chars(", ")
  year()
}.format(this)

/**
 * @return the current offset of the system time zone from UTC in milliseconds.
 */
@Suppress("detekt:MagicNumber")
fun currentZoneOffsetMillis() =
  TimeZoneContext.System.currentTimeZone().offsetAt(Clock.System.now()).totalSeconds * 1000
