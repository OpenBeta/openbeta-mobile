package io.openbeta.features.climbfilter

import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface ClimbFilterUiAction : UiAction {
  data object ApplyClick : ClimbFilterUiAction

  data class TypeSelect(val index: Int) : ClimbFilterUiAction

  data class PitchSelect(val index: Int) : ClimbFilterUiAction

  data class MinRopeGradeSelect(val minRopeGrade: YdsGrade) : ClimbFilterUiAction

  data class MaxRopeGradeSelect(val maxRopeGrade: YdsGrade) : ClimbFilterUiAction

  data class MinBoulderGradeSelect(val minBoulderGrade: VScaleGrade) : ClimbFilterUiAction

  data class MaxBoulderGradeSelect(val maxBoulderGrade: VScaleGrade) : ClimbFilterUiAction

  data object ClearClick : ClimbFilterUiAction

  data object CancelClick : ClimbFilterUiAction
}
