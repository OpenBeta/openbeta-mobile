package io.openbeta.util.common.date

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals

class DateExtTest {

  @Test
  fun toLocalDateUsesTimeZone() {
    val millis = 1_706_659_200_000L

    assertEquals(LocalDate(2024, 1, 31), millis.toLocalDate(TimeZone.UTC))
    assertEquals(LocalDate(2024, 1, 30), millis.toLocalDate(TimeZone.of("America/Denver")))
  }

  @Test
  fun toLongReturnsStartOfDay() {
    assertEquals(1_706_659_200_000L, LocalDate(2024, 1, 31).toLong(TimeZone.UTC))
    assertEquals(1_706_684_400_000L, LocalDate(2024, 1, 31).toLong(TimeZone.of("America/Denver")))
  }

  @Test
  fun toLongAndToLocalDateRoundTrip() {
    val date = LocalDate(2024, 2, 29)
    val timeZone = TimeZone.of("Europe/Berlin")

    assertEquals(date, date.toLong(timeZone).toLocalDate(timeZone))
  }

  @Test
  fun monthYearFormatUsesAbbreviatedMonth() {
    assertEquals("Jan 2024", LocalDate(2024, 1, 31).monthYearFormat())
    assertEquals("Sep 1999", LocalDate(1999, 9, 1).monthYearFormat())
  }

  @Test
  fun monthDayYearFormatDoesNotPadMonth() {
    assertEquals("1/31/2024", LocalDate(2024, 1, 31).monthDayYearFormat())
    assertEquals("12/25/2023", LocalDate(2023, 12, 25).monthDayYearFormat())
  }

  @Test
  fun longMonthDayYearFormatUsesFullMonthAndDoesNotPadDay() {
    assertEquals("November 27, 2020", LocalDate(2020, 11, 27).longMonthDayYearFormat())
    assertEquals("March 1, 2024", LocalDate(2024, 3, 1).longMonthDayYearFormat())
  }
}
