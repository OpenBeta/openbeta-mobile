package io.openbeta.features.climbfilter

import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade

internal interface ClimbFilterSheetActionHandler {

  fun onApplyClick() = Unit

  fun onTypeSelect(index: Int) = Unit

  fun onPitchSelect(index: Int) = Unit

  fun onMinRopeGradeSelect(minRopeGrade: YdsGrade) = Unit

  fun onMaxRopeGradeSelect(maxRopeGrade: YdsGrade) = Unit

  fun onMinBoulderGradeSelect(minBoulderGrade: VScaleGrade) = Unit

  fun onMaxBoulderGradeSelect(maxBoulderGrade: VScaleGrade) = Unit

  fun onClearClick() = Unit

  fun onCancelClick() = Unit
}
