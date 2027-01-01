package io.openbeta.data.tick

import kotlinx.datetime.LocalDate

/**
 * Statistics about all the ticks a user has recorded.
 *
 * @property totalTicks Number of ticks, including those without a date.
 * @property firstTickDate Date of the earliest tick, or null if no tick has a date.
 * @property climbingDays Number of different days with at least one tick.
 * @property longestStreak Largest number of consecutive days with at least one tick.
 */
data class TickStats(
  val totalTicks: Int,
  val firstTickDate: LocalDate?,
  val climbingDays: Int,
  val longestStreak: Int,
)
