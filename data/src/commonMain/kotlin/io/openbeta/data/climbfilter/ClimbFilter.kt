package io.openbeta.data.climbfilter

import io.openbeta.data.area.Area
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import kotlin.uuid.Uuid

/**
 * Filter for which climbs to show.
 *
 * @property id Unique id of the filter.
 * @property minRopeGrade Lowest grade of roped climbs to show.
 * @property maxRopeGrade Highest grade of roped climbs to show.
 * @property minBoulderGrade Lowest grade of boulder problems to show.
 * @property maxBoulderGrade Highest grade of boulder problems to show.
 * @property type Discipline of roped climbs to show.
 * @property pitches Number of pitches of roped climbs to show.
 */
data class ClimbFilter(
  val id: String = Uuid.random().toString(),
  val minRopeGrade: YdsGrade = YdsGrade.FIVE_ZERO,
  val maxRopeGrade: YdsGrade = YdsGrade.FIVE_FIFTEEN_D,
  val minBoulderGrade: VScaleGrade = VScaleGrade.V_ZERO,
  val maxBoulderGrade: VScaleGrade = VScaleGrade.V_SEVENTEEN,
  val type: Type = Type.ALL,
  val pitches: Pitch = Pitch.ANY,
) {

  /**
   * Discipline of roped climbs to show.
   */
  @Suppress("UndocumentedPublicProperty")
  enum class Type {
    ALL,
    AID,
    SPORT,
    TR,
    TRAD,
  }

  /**
   * Number of pitches of roped climbs to show. The ordinal of each value is its minimum number of pitches,
   * except [ONE] which only matches single pitch climbs.
   */
  @Suppress("UndocumentedPublicProperty")
  enum class Pitch {
    ANY,
    ONE,
    TWO,
    THREE,
    FOUR,
    FIVE,
  }
}

/**
 * @return the climbs that match the given [filter]. Grade filters apply to all climbs while the type and pitch
 * filters only apply to roped climbs.
 */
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
      when (filter.pitches) {
        ClimbFilter.Pitch.ANY -> true
        ClimbFilter.Pitch.ONE -> climb.numberOfPitches == 1
        ClimbFilter.Pitch.TWO,
        ClimbFilter.Pitch.THREE,
        ClimbFilter.Pitch.FOUR,
        ClimbFilter.Pitch.FIVE,
        -> climb.numberOfPitches >= filter.pitches.ordinal
      }
  }
  .filter { climb ->
    climb.isBoulder ||
      filter.type == ClimbFilter.Type.ALL ||
      climb.types.map { it.name }.contains(filter.type.name)
  }
  .toList()
