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

fun today() = Clock.System.now().toLocalDateTime(TimeZone.UTC).date

fun Long.toLocalDate() = Instant.fromEpochMilliseconds(this)
  .toLocalDateTime(TimeZone.UTC).date

fun LocalDate.toLong() = this.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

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
