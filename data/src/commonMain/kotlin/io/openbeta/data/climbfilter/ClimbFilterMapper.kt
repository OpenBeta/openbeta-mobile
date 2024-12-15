package io.openbeta.data.climbfilter

import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import io.openbeta.data.local.climbfilter.ClimbFilter as LocalClimbFilter

internal fun ClimbFilter.toLocalClimbFilter() = LocalClimbFilter(
  minRopeGrade = minRopeGrade.toString(),
  maxRopeGrade = maxRopeGrade.toString(),
  minBoulderGrade = minBoulderGrade.toString(),
  maxBoulderGrade = maxBoulderGrade.toString(),
  type = type.toString(),
  pitches = pitches.toString(),
)

internal fun LocalClimbFilter.toClimbFilter() = ClimbFilter(
  minRopeGrade = YdsGrade.valueOf(minRopeGrade),
  maxRopeGrade = YdsGrade.valueOf(maxRopeGrade),
  minBoulderGrade = VScaleGrade.valueOf(minBoulderGrade),
  maxBoulderGrade = VScaleGrade.valueOf(maxBoulderGrade),
  type = ClimbFilter.Type.valueOf(type),
  pitches = ClimbFilter.Pitch.valueOf(pitches),
)
