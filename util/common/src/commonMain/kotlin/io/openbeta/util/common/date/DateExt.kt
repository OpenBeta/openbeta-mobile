package io.openbeta.util.common.date

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.offsetAt
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
fun today() = Clock.System.now().toLocalDateTime(TimeZone.UTC).date

@OptIn(ExperimentalTime::class)
fun Long.toLocalDate(timeZone: TimeZone = TimeZone.currentSystemDefault()) =
  Instant.fromEpochMilliseconds(this).toLocalDateTime(timeZone).date

@OptIn(ExperimentalTime::class)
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
  day()
  char('/')
  year()
}.format(this)

@Suppress("detekt:MagicNumber")
@OptIn(ExperimentalTime::class)
fun currentZoneOffsetMillis() = TimeZone.currentSystemDefault().offsetAt(Clock.System.now()).totalSeconds * 1000
