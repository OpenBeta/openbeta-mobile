package io.openbeta.features.climb

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.openbeta.data.climb.Type
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun ClimbInfoCardPreview() = OpenBetaTheme {
  Surface {
    ClimbInfoCard(
      modifier = Modifier.padding(16.dp),
      grade = "5.9",
      type = listOf(Type.TRAD, Type.AID),
      height = 700,
      pitches = 10,
    )
  }
}
