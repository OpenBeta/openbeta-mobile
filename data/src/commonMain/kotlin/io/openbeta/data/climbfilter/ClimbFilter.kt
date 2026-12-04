package io.openbeta.data.climbfilter

import androidx.compose.runtime.Immutable
import io.openbeta.data.area.Area
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import kotlinx.collections.immutable.toImmutableList
import kotlin.uuid.Uuid

@Immutable
data class ClimbFilter(
  val id: String = Uuid.random().toString(),
  val minRopeGrade: YdsGrade = YdsGrade.FIVE_ZERO,
  val maxRopeGrade: YdsGrade = YdsGrade.FIVE_FIFTEEN_D,
  val minBoulderGrade: VScaleGrade = VScaleGrade.V_ZERO,
  val maxBoulderGrade: VScaleGrade = VScaleGrade.V_SEVENTEEN,
  val type: Type = Type.ALL,
  val pitches: Pitch = Pitch.ANY,
) {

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

fun List<Area.Climb>.filter(filter: ClimbFilter) = asSequence()
  .filter { climb ->
    if (climb.isBoulder) {
      // minIndex allows the VScaleGrades below V0 to be visible to the user as v0 is the lowest setting in the
      // filter sheet
      val minIndex = if (filter.minBoulderGrade <= VScaleGrade.V_ZERO) 0 else filter.minBoulderGrade.ordinal
      VScaleGrade.entries.slice(minIndex..filter.maxBoulderGrade.ordinal)
        .map { it.displayName }
        .contains(climb.grade)
    } else {
      YdsGrade.entries.slice(filter.minRopeGrade.ordinal..filter.maxRopeGrade.ordinal)
        .map { it.displayName }
        .contains(climb.grade)
    }
  }
  .filter { climb ->
    climb.isBoulder ||
      filter.pitches == ClimbFilter.Pitch.ANY ||
      filter.pitches.ordinal < ClimbFilter.Pitch.FIVE.ordinal &&
      climb.numberOfPitches == filter.pitches.ordinal ||
      filter.pitches == ClimbFilter.Pitch.FIVE &&
      climb.numberOfPitches >= ClimbFilter.Pitch.FIVE.ordinal
  }
  .filter { climb ->
    climb.isBoulder ||
      filter.type == ClimbFilter.Type.ALL ||
      climb.types.map { it.name }.contains(filter.type.name)
  }
  .toImmutableList()
