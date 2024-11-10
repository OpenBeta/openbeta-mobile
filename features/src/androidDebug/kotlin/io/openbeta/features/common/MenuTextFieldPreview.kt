package io.openbeta.features.common

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.openbeta.data.tick.AttemptType
import io.openbeta.ui.common.theme.OpenBetaTheme
import org.jetbrains.compose.resources.stringResource

@PreviewLightDark
@Composable
private fun MenuTextFieldPreview() = OpenBetaTheme {
  Surface {
    MenuTextField(
      modifier = Modifier.padding(16.dp),
      label = { Text("Attempt Type") },
      options = AttemptType.entries
        .map { stringResource(it.displayName) },
      selectedIndex = 0,
      onSelectedIndexChange = { },
    )
  }
}
