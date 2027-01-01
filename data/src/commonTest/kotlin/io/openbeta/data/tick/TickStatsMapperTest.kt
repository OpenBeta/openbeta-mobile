package io.openbeta.data.tick

import io.openbeta.data.remote.UserTickDatesQuery
import io.openbeta.util.common.date.toLong
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class TickStatsMapperTest {

  @Test
  fun noTicksHaveEmptyStats() {
    assertEquals(
      TickStats(
        totalTicks = 0,
        firstTickDate = null,
        climbingDays = 0,
        longestStreak = 0,
      ),
      emptyList<UserTickDatesQuery.UserTick>().toTickStats(),
    )
  }

  @Test
  fun ticksOnTheSameDayCountAsOneClimbingDay() {
    val day = LocalDate(2026, 12, 10)

    assertEquals(
      TickStats(
        totalTicks = 2,
        firstTickDate = day,
        climbingDays = 1,
        longestStreak = 1,
      ),
      ticks(day, day).toTickStats(),
    )
  }

  @Test
  fun undatedTicksOnlyCountTowardsTotal() {
    val day = LocalDate(2026, 12, 10)

    assertEquals(
      TickStats(
        totalTicks = 2,
        firstTickDate = day,
        climbingDays = 1,
        longestStreak = 1,
      ),
      ticks(null, day).toTickStats(),
    )
  }

  @Test
  fun longestStreakCanBeBeforeTheLatestTicks() {
    val stats = ticks(
      LocalDate(2026, 12, 14),
      LocalDate(2026, 12, 12),
      LocalDate(2026, 12, 11),
      LocalDate(2026, 12, 10),
    ).toTickStats()

    assertEquals(LocalDate(2026, 12, 10), stats.firstTickDate)
    assertEquals(4, stats.climbingDays)
    assertEquals(3, stats.longestStreak)
  }

  @Test
  fun streakContinuesIntoTheNextYear() {
    val stats = ticks(
      LocalDate(2027, 1, 1),
      LocalDate(2026, 12, 31),
    ).toTickStats()

    assertEquals(2, stats.longestStreak)
  }

  private fun ticks(vararg days: LocalDate?) = days.mapIndexed { index, day ->
    UserTickDatesQuery.UserTick(
      __typename = "TickType",
      _id = "tick-$index",
      dateClimbed = day?.toLong(),
    )
  }
}
