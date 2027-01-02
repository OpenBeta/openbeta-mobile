package io.openbeta.features.ticklist

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickStyle

internal class TickListPreviewParameterProvider : PreviewParameterProvider<TickListUiState> {

  private val ticks = listOf(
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
      dateClimbed = 1_767_225_600_000,
      notes = "Pretty easy route.",
    ),
    Tick(
      id = "2",
      climbId = "1",
      isBoulder = false,
      userId = "otherId",
      userDisplayName = "Crimpy Carl",
      username = "crimpycarl",
      userAvatar = null,
      name = "",
      path = emptyList(),
      grade = "5.10b",
      style = TickStyle.TopRope,
      attemptType = null,
      dateClimbed = 1_767_225_600_000,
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
      dateClimbed = 1_767_225_600_000,
      notes = "Flashed it",
    ),
  )

  override val values: Sequence<TickListUiState> = sequenceOf(
    TickListContent.Loading,
    loaded(ticks = emptyList()),
    loaded(ticks = ticks),
    loaded(
      ticks = ticks,
      ownTicksFilterVisible = true,
    ),
    loaded(
      ticks = ticks.filter { it.userId == "id" },
      ownTicksFilterVisible = true,
      ownTicksFilterSelected = true,
    ),
    loaded(
      ticks = emptyList(),
      ownTicksFilterVisible = true,
      ownTicksFilterSelected = true,
    ),
    TickListContent.NetworkError,
    TickListContent.UnknownError,
  ).map { content -> TickListUiState(content = content, onAction = {}) }

  private fun loaded(
    ticks: List<Tick>,
    ownTicksFilterVisible: Boolean = false,
    ownTicksFilterSelected: Boolean = false,
  ) = TickListContent.Loaded(
    ticks = ticks,
    ownTicksFilterVisible = ownTicksFilterVisible,
    ownTicksFilterSelected = ownTicksFilterSelected,
  )
}
