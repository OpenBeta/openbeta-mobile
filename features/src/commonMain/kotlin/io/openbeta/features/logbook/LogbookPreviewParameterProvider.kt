package io.openbeta.features.logbook

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickStats
import io.openbeta.data.tick.TickStyle
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.datetime.LocalDate
import kotlin.time.Clock

internal val logbookPreviewTicks = listOf(
  Tick(
    id = "1",
    climbId = "1",
    isBoulder = false,
    userId = "id",
    userDisplayName = "Madam Honda",
    username = "madamhonda",
    userAvatar = null,
    name = "Easy Route",
    path = emptyList(),
    grade = "5.10a",
    style = TickStyle.Lead,
    attemptType = AttemptType.FellHung,
    dateClimbed = Clock.System.now().toEpochMilliseconds(),
    notes = "Pretty easy route.",
  ),
  Tick(
    id = "2",
    climbId = "2",
    isBoulder = false,
    userId = "id",
    userDisplayName = "Madam Honda",
    username = "madamhonda",
    userAvatar = null,
    name = "Harder Route",
    path = emptyList(),
    grade = "5.12b",
    style = TickStyle.TopRope,
    attemptType = null,
    dateClimbed = Clock.System.now().toEpochMilliseconds(),
    notes = "",
  ),
  Tick(
    id = "3",
    climbId = "3",
    isBoulder = true,
    userId = "id",
    userDisplayName = "Madam Honda",
    username = "madamhonda",
    userAvatar = null,
    name = "Boulder",
    path = emptyList(),
    grade = "V3",
    style = null,
    attemptType = AttemptType.Send,
    dateClimbed = Clock.System.now().toEpochMilliseconds(),
    notes = "Sent this boulder.",
  ),
)

internal val logbookPreviewTickStats = TickStats(
  totalTicks = 77,
  firstTickDate = LocalDate(2020, 11, 27),
  climbingDays = 37,
  longestStreak = 3,
)

internal class LogbookPreviewParameterProvider : PreviewParameterProvider<LogbookUiState> {

  override val values: Sequence<LogbookUiState> = sequenceOf(
    LogbookUiState(
      username = null,
      isCurrentUser = true,
      tickStats = null,
      ticks = emptyFlow(),
      onAction = {},
    ),
    LogbookUiState(
      username = "madam honda",
      isCurrentUser = true,
      tickStats = null,
      ticks = emptyFlow(),
      onAction = {},
    ),
  )
}
