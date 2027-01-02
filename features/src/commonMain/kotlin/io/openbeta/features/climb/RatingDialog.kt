package io.openbeta.features.climb

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.features.climb.ClimbUiAction.RatingDialogDismiss
import io.openbeta.features.climb.ClimbUiAction.RatingSaveClick
import io.openbeta.features.climb.ClimbUiAction.RatingStarsChange
import io.openbeta.features.common.StarRatingButtons
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_screen_rating_dialog_title
import openbeta.features.generated.resources.common_cancel_button_label
import openbeta.features.generated.resources.common_save_button_label
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun RatingDialog(
  state: RatingDialogState,
  userRating: Int?,
  onAction: (ClimbUiAction) -> Unit,
) = AlertDialog(
  onDismissRequest = { onAction(RatingDialogDismiss) },
  title = { Text(text = stringResource(Res.string.climb_screen_rating_dialog_title)) },
  text = {
    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center,
    ) {
      StarRatingButtons(
        selectedStars = state.stars,
        onStarsClick = { onAction(RatingStarsChange(it)) },
      )
    }
  },
  confirmButton = {
    TextButton(
      onClick = { onAction(RatingSaveClick) },
      enabled = state.stars != userRating,
    ) {
      Text(text = stringResource(Res.string.common_save_button_label))
    }
  },
  dismissButton = {
    TextButton(onClick = { onAction(RatingDialogDismiss) }) {
      Text(text = stringResource(Res.string.common_cancel_button_label))
    }
  },
)

@PreviewLightDark
@Composable
private fun RatingDialogPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    RatingDialog(
      state = RatingDialogState(stars = 3),
      userRating = null,
      onAction = {},
    )
  }
}
