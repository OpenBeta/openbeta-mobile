package io.openbeta.features.ticklist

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
private fun TickListScreenPreview(
  @PreviewParameter(TickListPreviewParameterProvider::class)
  viewState: TickListViewState,
) = OpenBetaTheme {
  TickListScaffold(viewState = viewState, onUiAction = {})
}

private class TickListPreviewParameterProvider : PreviewParameterProvider<TickListViewState> {

  @OptIn(ExperimentalTime::class)
  override val values: Sequence<TickListViewState> = sequenceOf(
    TickListViewState.Loading,
    TickListViewState.Content(ticks = persistentListOf()),
    TickListViewState.Content(
      ticks = persistentListOf(
        Tick(
          id = "1",
          climbId = "1",
          isBoulder = false,
          userId = "id",
          userName = "Madam Honda",
          userAvatar = null,
          name = "",
          path = persistentListOf(),
          grade = "5.10a",
          style = TickStyle.Lead,
          attemptType = AttemptType.FellHung,
          dateClimbed = Clock.System.now().toEpochMilliseconds(),
          notes = "Pretty easy route.",
        ),
        Tick(
          id = "2",
          climbId = "1",
          isBoulder = false,
          userId = "id",
          userName = "Madam Honda",
          userAvatar = null,
          name = "",
          path = persistentListOf(),
          grade = "5.10b",
          style = TickStyle.TopRope,
          attemptType = null,
          dateClimbed = Clock.System.now().toEpochMilliseconds(),
          notes = "",
        ),
        Tick(
          id = "3",
          climbId = "1",
          isBoulder = false,
          userId = "id",
          userName = "Madam Honda",
          userAvatar = null,
          name = "",
          path = persistentListOf(),
          grade = null,
          style = TickStyle.Lead,
          attemptType = AttemptType.Flash,
          dateClimbed = Clock.System.now().toEpochMilliseconds(),
          notes = "Flashed it",
        ),
      ),
    ),
    TickListViewState.NetworkError,
    TickListViewState.UnknownError,
  )
}
