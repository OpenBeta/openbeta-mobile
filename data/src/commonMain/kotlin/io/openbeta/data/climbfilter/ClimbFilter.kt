package io.openbeta.data.climbfilter

import io.openbeta.data.area.Area
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class ClimbFilter(
  val id: String = Uuid.random().toString(),
  val minRopeGrade: YdsGrade = YdsGrade.FIVE_ZERO,
  val maxRopeGrade: YdsGrade = YdsGrade.FIVE_FIFTEEN_D,
  val minBoulderGrade: VScaleGrade = VScaleGrade.V_ZERO,
  val maxBoulderGrade: VScaleGrade = VScaleGrade.V_SEVENTEEN,
  val type: Type = Type.ALL,
  val pitches: Pitch = Pitch.ANY,
) {

  fun filter(climbs: List<Area.Climb>): ImmutableList<Area.Climb> {
    return climbs.filter { climb ->
      if (climb.isBoulder) {
        // minIndex allows the VScaleGrades below V0 to be visible to the user as v0 is the lowest setting in the climbFilterSheet
        val minIndex = if (minBoulderGrade <= VScaleGrade.V_ZERO) 0 else minBoulderGrade.ordinal
        VScaleGrade.entries.slice(minIndex..maxBoulderGrade.ordinal)
          .map { it.displayName }
          .contains(climb.grade)
      } else {
        YdsGrade.entries.slice(minRopeGrade.ordinal..maxRopeGrade.ordinal)
          .map { it.displayName }
          .contains(climb.grade)
      }
    }.filter { climb ->
      climb.isBoulder ||
        pitches == Pitch.ANY ||
        (pitches.ordinal < Pitch.FIVE.ordinal && climb.numberOfPitches == pitches.ordinal) ||
        (pitches == Pitch.FIVE && climb.numberOfPitches >= Pitch.FIVE.ordinal)
    }.filter { climb ->
      climb.isBoulder ||
        type == Type.ALL ||
        climb.types.map { it.name }.contains(type.name)
    }.toImmutableList()
  }

  enum class Type {
    ALL,
    AID,
    SPORT,
    TR,
    TRAD,
  }

  enum class Pitch {
    ANY,
    ONE,
    TWO,
    THREE,
    FOUR,
    FIVE,
  }
}
