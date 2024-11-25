package io.openbeta.util.common.date

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime

fun today() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

fun Long.toLocalDate(timeZone: TimeZone = TimeZone.currentSystemDefault()) =
  Instant.fromEpochMilliseconds(this).toLocalDateTime(timeZone).date

fun LocalDate.toLong(timeZone: TimeZone = TimeZone.currentSystemDefault()) =
  atStartOfDayIn(timeZone).toEpochMilliseconds()

fun LocalDate.monthYearFormat() = LocalDate.Format {
  monthName(MonthNames.ENGLISH_ABBREVIATED)
  char(' ')
  year()
}.format(this)

fun LocalDate.monthDayYearFormat() = LocalDate.Format {
  monthNumber(padding = Padding.NONE)
  char('/')
  dayOfMonth()
  char('/')
  year()
}.format(this)
