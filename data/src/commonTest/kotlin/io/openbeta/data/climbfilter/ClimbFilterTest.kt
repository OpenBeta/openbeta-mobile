package io.openbeta.data.climbfilter

import io.openbeta.data.area.Area
import io.openbeta.data.climb.Type
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import kotlin.test.Test
import kotlin.test.assertEquals

private val climbs = listOf(
  climb(
    id = "sport-5.9",
    grade = "5.9",
    types = listOf(Type.SPORT),
    numberOfPitches = 1,
  ),
  climb(
    id = "trad-5.10a",
    grade = "5.10a",
    types = listOf(Type.TRAD),
    numberOfPitches = 2,
  ),
  climb(
    id = "sport-trad-5.11d",
    grade = "5.11d",
    types = listOf(Type.SPORT, Type.TRAD),
    numberOfPitches = 5,
  ),
  climb(
    id = "tr-5.12a",
    grade = "5.12a",
    types = listOf(Type.TR),
    numberOfPitches = 12,
  ),
  climb(
    id = "ungraded",
    grade = null,
    types = listOf(Type.SPORT),
    numberOfPitches = 1,
  ),
  climb(
    id = "boulder-vb",
    grade = "VB",
    types = listOf(Type.BOULDERING),
    numberOfPitches = 1,
  ),
  climb(
    id = "boulder-v3",
    grade = "V3",
    types = listOf(Type.BOULDERING),
    numberOfPitches = 1,
  ),
  climb(
    id = "boulder-v6",
    grade = "V6",
    types = listOf(Type.BOULDERING),
    numberOfPitches = 1,
  ),
)

private val boulders = listOf("boulder-vb", "boulder-v3", "boulder-v6")

class ClimbFilterTest {

  @Test
  fun defaultFilterKeepsAllGradedClimbs() {
    assertEquals(
      listOf("sport-5.9", "trad-5.10a", "sport-trad-5.11d", "tr-5.12a") + boulders,
      climbs.filter(ClimbFilter()).ids(),
    )
  }

  @Test
  fun ropeGradeRangeIsInclusive() {
    val filter = ClimbFilter(
      minRopeGrade = YdsGrade.FIVE_TEN_A,
      maxRopeGrade = YdsGrade.FIVE_ELEVEN_D,
    )

    assertEquals(
      listOf("trad-5.10a", "sport-trad-5.11d") + boulders,
      climbs.filter(filter).ids(),
    )
  }

  @Test
  fun boulderGradeRangeIsInclusive() {
    val filter = ClimbFilter(
      minBoulderGrade = VScaleGrade.V_THREE,
      maxBoulderGrade = VScaleGrade.V_SIX,
    )

    assertEquals(
      listOf("sport-5.9", "trad-5.10a", "sport-trad-5.11d", "tr-5.12a", "boulder-v3", "boulder-v6"),
      climbs.filter(filter).ids(),
    )
  }

  @Test
  fun boulderGradesBelowV0AreRemovedWhenMinIsAboveV0() {
    val filter = ClimbFilter(minBoulderGrade = VScaleGrade.V_ONE)

    assertEquals(
      listOf("sport-5.9", "trad-5.10a", "sport-trad-5.11d", "tr-5.12a", "boulder-v3", "boulder-v6"),
      climbs.filter(filter).ids(),
    )
  }

  @Test
  fun onePitchFilterMatchesOnlySinglePitchClimbs() {
    assertEquals(
      listOf("sport-5.9") + boulders,
      climbs.filter(ClimbFilter(pitches = ClimbFilter.Pitch.ONE)).ids(),
    )
  }

  @Test
  fun twoPitchFilterMatchesTwoOrMorePitches() {
    assertEquals(
      listOf("trad-5.10a", "sport-trad-5.11d", "tr-5.12a") + boulders,
      climbs.filter(ClimbFilter(pitches = ClimbFilter.Pitch.TWO)).ids(),
    )
  }

  @Test
  fun fivePitchFilterMatchesFiveOrMorePitches() {
    assertEquals(
      listOf("sport-trad-5.11d", "tr-5.12a") + boulders,
      climbs.filter(ClimbFilter(pitches = ClimbFilter.Pitch.FIVE)).ids(),
    )
  }

  @Test
  fun typeFilterMatchesAnyOfTheClimbTypes() {
    assertEquals(
      listOf("trad-5.10a", "sport-trad-5.11d") + boulders,
      climbs.filter(ClimbFilter(type = ClimbFilter.Type.TRAD)).ids(),
    )
  }

  @Test
  fun localClimbFilterRoundTrips() {
    val filter = ClimbFilter(
      minRopeGrade = YdsGrade.FIVE_NINE,
      maxRopeGrade = YdsGrade.FIVE_TWELVE_A,
      minBoulderGrade = VScaleGrade.V_TWO,
      maxBoulderGrade = VScaleGrade.V_EIGHT,
      type = ClimbFilter.Type.SPORT,
      pitches = ClimbFilter.Pitch.THREE,
    )

    val roundTripped = filter.toLocalClimbFilter().toClimbFilter()

    assertEquals(filter, roundTripped.copy(id = filter.id))
  }

  private fun List<Area.Climb>.ids() = map { it.id }
}

private fun climb(
  id: String,
  grade: String?,
  types: List<Type>,
  numberOfPitches: Int,
) = Area.Climb(
  id = id,
  grade = grade,
  safety = null,
  rating = null,
  name = id,
  types = types,
  numberOfPitches = numberOfPitches,
  leftRightIndex = null,
)
