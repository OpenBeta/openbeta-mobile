package io.openbeta.features.climbfilter

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.data.climbfilter.ClimbFilter
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun ClimbFilterSheetClimbingPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    ClimbFilterSheetContent(
      climbFilter = ClimbFilter(
        minRopeGrade = YdsGrade.FIVE_SIX,
        maxRopeGrade = YdsGrade.FIVE_ELEVEN_B,
        type = ClimbFilter.Type.TRAD,
        pitches = ClimbFilter.Pitch.TWO,
      ),
      isBoulderingArea = false,
      onUiAction = {},
    )
  }
}

@PreviewLightDark
@Composable
private fun ClimbFilterSheetBoulderPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    ClimbFilterSheetContent(
      climbFilter = ClimbFilter(
        minBoulderGrade = VScaleGrade.V_TWO_PLUS,
        maxBoulderGrade = VScaleGrade.V_ELEVEN,
      ),
      isBoulderingArea = true,
      onUiAction = {},
    )
  }
}
