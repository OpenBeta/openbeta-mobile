package io.openbeta.features.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.openbeta.features.area.fakeAreas
import io.openbeta.ui.common.theme.OpenBetaTheme

@Preview
@Composable
private fun YdsGradeGraphPreview() = OpenBetaTheme {
  Surface {
    YdsGradeGraph(
      modifier = Modifier.fillMaxWidth()
        .height(250.dp),
      gradeToCountMap = fakeAreas[0].gradeMap,
    )
  }
}
