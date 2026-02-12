package io.openbeta.features.tick

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.RopedAttemptTypes
import io.openbeta.data.tick.TickStyle
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.collections.immutable.toImmutableList

@PreviewLightDark
@Composable
private fun TickDialogEmptyPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialogContent(
      viewState = TickViewState(
        editing = false,
        date = 0L,
        attemptTypeVisible = true,
        attemptTypes = RopedAttemptTypes.toImmutableList(),
      ),
      onUiAction = {},
    )
  }
}

@PreviewLightDark
@Composable
private fun TickDialogPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialogContent(
      viewState = TickViewState(
        editing = false,
        date = 0L,
        selectedStyle = TickStyle.Lead,
        styleVisible = true,
        attemptTypeVisible = true,
        attemptTypes = RopedAttemptTypes.toImmutableList(),
        attemptType = AttemptType.FellHung,
        notes = "Redpoint attempt, fell at the third bolt.",
      ),
      onUiAction = {},
    )
  }
}

@PreviewLightDark
@Composable
private fun TickDialogLoadingPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialogContent(
      viewState = TickViewState(
        editing = false,
        date = 0L,
        attemptTypes = RopedAttemptTypes.toImmutableList(),
        selectedStyle = TickStyle.Lead,
        styleVisible = true,
        attemptTypeVisible = true,
        attemptType = AttemptType.FellHung,
        notes = "Redpoint attempt, fell at the third bolt.",
        loading = true,
      ),
      onUiAction = {},
    )
  }
}
