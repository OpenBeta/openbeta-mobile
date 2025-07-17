package io.openbeta.features.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.collections.immutable.persistentMapOf

@Preview
@Composable
private fun YdsGradeGraphPreview() = OpenBetaTheme {
  Surface {
    YdsGradeGraph(
      modifier = Modifier.fillMaxWidth()
        .height(250.dp),
      gradeToCountMap = persistentMapOf(
        "5.4" to 1,
        "5.5" to 3,
        "5.6" to 8,
        "5.7" to 21,
        "5.8" to 35,
        "5.9" to 7,
        "5.10" to 92,
        "5.11" to 23,
        "5.12" to 6,
        "5.13" to 1,
      ),
    )
  }
}
