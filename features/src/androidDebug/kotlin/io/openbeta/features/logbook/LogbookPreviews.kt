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
import kotlinx.datetime.Clock

@PreviewLightDark
@Composable
private fun LogbookScreenPreview(
  @PreviewParameter(LogbookPreviewParameterProvider::class)
  viewState: LogbookViewState,
) = OpenBetaTheme {
  LogbookScaffold(viewState = viewState)
}

private class LogbookPreviewParameterProvider() : PreviewParameterProvider<LogbookViewState> {

  override val values: Sequence<LogbookViewState> = sequenceOf(
    LogbookViewState.Loading,
    LogbookViewState.Content(ticks = persistentListOf()),
    LogbookViewState.Content(
      ticks = persistentListOf(
        Tick(
          id = "1",
          climbId = "1",
          name = "Easy Route",
          grade = "5.10a",
          style = TickStyle.Lead,
          attemptType = AttemptType.FellHung,
          dateClimbed = Clock.System.now().toEpochMilliseconds(),
          notes = "Pretty easy route.",
        ),
        Tick(
          id = "2",
          climbId = "2",
          name = "Harder Route",
          grade = "5.12b",
          style = TickStyle.TopRope,
          attemptType = null,
          dateClimbed = Clock.System.now().toEpochMilliseconds(),
          notes = "",
        ),
        Tick(
          id = "3",
          climbId = "3",
          name = "Boulder",
          grade = "V3",
          style = TickStyle.Send,
          attemptType = null,
          dateClimbed = Clock.System.now().toEpochMilliseconds(),
          notes = "Sent this boulder.",
        ),
      ),
    ),
    LogbookViewState.NetworkError,
    LogbookViewState.UnknownError,
  )
}
