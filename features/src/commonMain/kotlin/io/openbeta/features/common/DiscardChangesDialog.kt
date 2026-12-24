package io.openbeta.features.common

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_discard_dialog_body
import openbeta.features.generated.resources.common_discard_dialog_confirm_button_label
import openbeta.features.generated.resources.common_discard_dialog_dismiss_button_label
import openbeta.features.generated.resources.common_discard_dialog_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DiscardChangesDialog(
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) = AlertDialog(
  onDismissRequest = onDismiss,
  title = { Text(stringResource(Res.string.common_discard_dialog_title)) },
  text = { Text(stringResource(Res.string.common_discard_dialog_body)) },
  confirmButton = {
    TextButton(onClick = onConfirm) {
      Text(stringResource(Res.string.common_discard_dialog_confirm_button_label))
    }
  },
  dismissButton = {
    TextButton(onClick = onDismiss) {
      Text(stringResource(Res.string.common_discard_dialog_dismiss_button_label))
    }
  },
)

@PreviewLightDark
@Composable
private fun DiscardChangesDialogPreview() = OpenBetaTheme {
  DiscardChangesDialog(
    onConfirm = {},
    onDismiss = {},
  )
}
