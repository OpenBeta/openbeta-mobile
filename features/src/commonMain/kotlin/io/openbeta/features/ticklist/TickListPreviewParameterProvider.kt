package io.openbeta.features.ticklist

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickStyle
import kotlin.time.Clock

internal class TickListPreviewParameterProvider : PreviewParameterProvider<TickListUiState> {

  override val values: Sequence<TickListUiState> = sequenceOf(
    TickListContent.Loading,
    TickListContent.Loaded(ticks = emptyList()),
    TickListContent.Loaded(
      ticks = listOf(
        Tick(
          id = "1",
          climbId = "1",
          isBoulder = false,
          userId = "id",
          userDisplayName = "Madam Honda",
          username = "madamhonda",
          userAvatar = null,
          name = "",
          path = emptyList(),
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
          userDisplayName = "Madam Honda",
          username = "madamhonda",
          userAvatar = null,
          name = "",
          path = emptyList(),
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
          userDisplayName = "Madam Honda",
          username = "madamhonda",
          userAvatar = null,
          name = "",
          path = emptyList(),
          grade = null,
          style = TickStyle.Lead,
          attemptType = AttemptType.Flash,
          dateClimbed = Clock.System.now().toEpochMilliseconds(),
          notes = "Flashed it",
        ),
      ),
    ),
    TickListContent.NetworkError,
    TickListContent.UnknownError,
  ).map { content -> TickListUiState(content = content, onAction = {}) }
}
