package io.openbeta.features.tick

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.RopedStyles
import io.openbeta.data.tick.TickStyle
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.collections.immutable.toImmutableList

@PreviewLightDark
@Composable
private fun TickDialogEmptyPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialogContent(
      modifier = Modifier.padding(16.dp),
      viewState = TickViewState(
        date = 0L,
        styles = RopedStyles.toImmutableList(),
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun TickDialogPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialogContent(
      modifier = Modifier.padding(16.dp),
      viewState = TickViewState(
        date = 0L,
        styles = RopedStyles.toImmutableList(),
        selectedStyle = TickStyle.Lead,
        attemptTypeVisible = true,
        attemptType = AttemptType.FellHung,
        notes = "Redpoint attempt, fell at the third bolt.",
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun TickDialogLoadingPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialogContent(
      modifier = Modifier.padding(16.dp),
      viewState = TickViewState(
        date = 0L,
        styles = RopedStyles.toImmutableList(),
        selectedStyle = TickStyle.Lead,
        attemptTypeVisible = true,
        attemptType = AttemptType.FellHung,
        notes = "Redpoint attempt, fell at the third bolt.",
        loading = true,
      ),
    )
  }
}
