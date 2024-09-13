package io.openbeta.features.common

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.openbeta.ui.common.theme.OpenBetaTheme

@Preview
@Composable
private fun ImagePlaceholderPreview() = OpenBetaTheme {
  Surface {
    ImagePlaceholder(
      modifier = Modifier
        .padding(16.dp)
        .height(250.dp),
    )
  }
}
