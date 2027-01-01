package io.openbeta.data.tick

import io.openbeta.data.remote.UserTickDatesQuery
import io.openbeta.util.common.date.toLocalDate
import kotlinx.datetime.LocalDate

internal fun List<UserTickDatesQuery.UserTick>.toTickStats(): TickStats {
  val climbingDays = mapNotNull { (it.dateClimbed as? Long)?.toLocalDate() }
    .distinct()
    .sorted()

  return TickStats(
    totalTicks = size,
    firstTickDate = climbingDays.firstOrNull(),
    climbingDays = climbingDays.size,
    longestStreak = climbingDays.longestStreak(),
  )
}

private fun List<LocalDate>.longestStreak(): Int {
  // Both the day and the index go up by one within a streak, so their difference identifies the streak
  val streaks = withIndex().groupingBy { (index, day) -> day.toEpochDays() - index }
  return streaks.eachCount().values.maxOrNull() ?: 0
}
