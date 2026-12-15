package io.openbeta.features.logbook

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickStyle
import kotlin.time.Clock

internal class LogbookPreviewParameterProvider : PreviewParameterProvider<LogbookUiState> {

  override val values: Sequence<LogbookUiState> = sequenceOf(
    LogbookUiState(
      username = null,
      content = LogbookContent.Loading,
      onAction = {},
    ),
    LogbookUiState(
      username = "madam honda",
      content = LogbookContent.Loading,
      onAction = {},
    ),
    LogbookUiState(
      username = null,
      content = LogbookContent.Loaded(
        isCurrentUser = true,
        ticks = emptyList(),
        totalTicks = 0,
        lastTickDate = null,
      ),
      onAction = {},
    ),
    LogbookUiState(
      username = "madam honda",
      content = LogbookContent.Loaded(
        isCurrentUser = true,
        ticks = listOf(
          Tick(
            id = "1",
            climbId = "1",
            isBoulder = false,
            userId = "id",
            userName = "Madam Honda",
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
            userName = "Madam Honda",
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
            userName = "Madam Honda",
            userAvatar = null,
            name = "Boulder",
            path = emptyList(),
            grade = "V3",
            style = null,
            attemptType = AttemptType.Send,
            dateClimbed = Clock.System.now().toEpochMilliseconds(),
            notes = "Sent this boulder.",
          ),
        ),
        totalTicks = 3,
        lastTickDate = Clock.System.now().toEpochMilliseconds(),
      ),
      onAction = {},
    ),
    LogbookUiState(
      username = null,
      content = LogbookContent.NetworkError,
      onAction = {},
    ),
    LogbookUiState(
      username = "madam honda",
      content = LogbookContent.UnknownError,
      onAction = {},
    ),
  )
}
