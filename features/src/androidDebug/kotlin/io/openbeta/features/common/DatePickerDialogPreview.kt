package io.openbeta.features.common

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun MenuTextFieldPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    DatePickerDialog(
      onDateSelected = { },
      onDismiss = { },
    )
  }
}
