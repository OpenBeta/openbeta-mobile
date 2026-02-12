package io.openbeta.features.logbook

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickStyle
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.collections.immutable.persistentListOf
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@PreviewLightDark
@Composable
private fun LogbookScreenPreview(
  @PreviewParameter(LogbookPreviewParameterProvider::class)
  viewState: LogbookViewState,
) = OpenBetaTheme {
  LogbookScaffold(viewState = viewState, onUiAction = {})
}

private class LogbookPreviewParameterProvider : PreviewParameterProvider<LogbookViewState> {

  @OptIn(ExperimentalTime::class)
  override val values: Sequence<LogbookViewState> = sequenceOf(
    LogbookViewState.Loading(username = null),
    LogbookViewState.Loading(username = "madam honda"),
    LogbookViewState.Content(
      username = null,
      isCurrentUser = true,
      ticks = persistentListOf(),
      totalTicks = 0,
      lastTickDate = null,
    ),
    LogbookViewState.Content(
      username = "madam honda",
      isCurrentUser = true,
      ticks = persistentListOf(
        Tick(
          id = "1",
          climbId = "1",
          isBoulder = false,
          userId = "id",
          userName = "Madam Honda",
          userAvatar = null,
          name = "Easy Route",
          path = persistentListOf(),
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
          path = persistentListOf(),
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
          path = persistentListOf(),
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
    LogbookViewState.NetworkError(username = null),
    LogbookViewState.UnknownError(username = "madam honda"),
  )
}
