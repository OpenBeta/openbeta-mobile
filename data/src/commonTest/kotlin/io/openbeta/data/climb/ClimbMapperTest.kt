package io.openbeta.data.climb

import io.openbeta.data.location.Location
import io.openbeta.data.remote.type.SafetyEnum
import io.openbeta.data.testfixtures.remote.authorMetadataFragment
import io.openbeta.data.testfixtures.remote.climbFragment
import io.openbeta.data.testfixtures.remote.climbFragmentPitch
import io.openbeta.data.testfixtures.remote.gradesFragment
import io.openbeta.data.testfixtures.remote.ratingFragment
import io.openbeta.data.testfixtures.remote.typeFragment
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ClimbMapperTest {

  @Test
  fun mapsClimbFragment() {
    val fragment = climbFragment(
      uuid = "id",
      name = "Bolt Line",
      lat = 40.0,
      lng = -105.0,
      leftRightIndex = 2,
      authorMetadata = authorMetadataFragment(
        createdAt = 1_706_659_200_000L,
        updatedAt = 1_709_251_200_000L,
      ),
      pathTokens = listOf("USA", "Colorado"),
      ancestors = listOf("usa", "colorado"),
      description = "Fun",
      location = "Left side",
      protection = "Bolts",
      length = 25,
      boltsCount = 8,
      fa = "Someone",
      type = typeFragment(sport = true),
      grades = gradesFragment(
        yds = "5.10a",
        vscale = "V0",
      ),
      safety = SafetyEnum.PG13,
      rating = ratingFragment(
        average = 3.5,
        count = 2,
      ),
    )

    assertEquals(
      Climb(
        id = "id",
        metadata = Climb.Metadata(
          leftRightIndex = 2,
          createdAt = LocalDate(2024, 1, 31),
          updatedAt = LocalDate(2024, 3, 1),
        ),
        name = "Bolt Line",
        pathTokens = listOf("USA", "Colorado"),
        location = Location(
          latitude = 40.0,
          longitude = -105.0,
        ),
        ancestorIds = listOf("usa", "colorado"),
        description = Climb.Description(
          general = "Fun",
          location = "Left side",
          protection = "Bolts",
        ),
        length = 25,
        boltCount = 8,
        fa = "Someone",
        types = listOf(Type.SPORT),
        grade = "5.10a",
        safety = Safety.PG13,
        rating = Climb.Rating(
          average = 3.5,
          count = 2,
        ),
        userRating = 4,
        pitches = emptyList(),
      ),
      fragment.toDomainModel(userRating = 4),
    )
  }

  @Test
  fun missingOptionalFieldsMapToDefaults() {
    val climb = climbFragment(
      lat = null,
      authorMetadata = authorMetadataFragment(
        createdAt = null,
        updatedAt = null,
      ),
      pathTokens = null,
      ancestors = null,
      description = null,
      location = null,
      protection = null,
      length = 0,
      fa = null,
      grades = null,
    ).toDomainModel()

    assertNull(climb.location)
    assertEquals(
      Climb.Metadata(
        leftRightIndex = null,
        createdAt = null,
        updatedAt = null,
      ),
      climb.metadata,
    )
    assertEquals(emptyList(), climb.pathTokens)
    assertEquals(emptyList(), climb.ancestorIds)
    assertEquals(
      Climb.Description(
        general = "",
        location = "",
        protection = "",
      ),
      climb.description,
    )
    assertNull(climb.length)
    assertEquals("", climb.fa)
    assertNull(climb.grade)
    assertNull(climb.rating)
    assertNull(climb.userRating)
  }

  @Test
  fun boulderGradeUsesVScale() {
    val climb = climbFragment(
      type = typeFragment(bouldering = true),
      grades = gradesFragment(
        yds = "5.10a",
        vscale = "V3",
      ),
    ).toDomainModel()

    assertEquals("V3", climb.grade)
  }

  @Test
  fun boulderGradeFallsBackToYds() {
    assertEquals("5.10a", gradesFragment(yds = "5.10a").toGradeString(isBoulder = true))
  }

  @Test
  fun mapsSafety() {
    assertEquals(
      listOf(null, "PG", "PG13", "Runout", "Terrain", "R", "X"),
      listOf("UNSPECIFIED", "PG", "PG13", "runout", "terrain", "R", "X").map { rawValue ->
        SafetyEnum.safeValueOf(rawValue).toDomainModel()?.displayName
      },
    )
    assertNull(SafetyEnum.UNKNOWN__.toDomainModel())
  }

  @Test
  fun gradeTextIncludesSafety() {
    assertEquals("5.10a R", climbFragment(safety = SafetyEnum.R).toDomainModel().gradeText)
    assertEquals("5.10a", climbFragment(safety = SafetyEnum.UNSPECIFIED).toDomainModel().gradeText)
    assertEquals("5.10a", climbFragment(safety = null).toDomainModel().gradeText)
    assertNull(
      climbFragment(
        grades = null,
        safety = SafetyEnum.R,
      ).toDomainModel().gradeText,
    )
  }

  @Test
  fun mapsPitches() {
    val climb = climbFragment(
      pitches = listOf(
        climbFragmentPitch(
          pitchNumber = 1,
          description = "Slab",
          boltsCount = 4,
          length = 20,
          grades = gradesFragment(
            yds = "5.8",
            vscale = "V0",
          ),
          type = typeFragment(trad = true),
        ),
        null,
        climbFragmentPitch(pitchNumber = 2),
      ),
    ).toDomainModel()

    assertEquals(
      listOf(
        Pitch(
          id = "pitch-1",
          pitchNumber = 1,
          description = "Slab",
          length = 20,
          boltCount = 4,
          grade = "5.8",
          types = listOf(Type.TRAD),
        ),
        Pitch(
          id = "pitch-2",
          pitchNumber = 2,
          description = "",
          length = null,
          boltCount = null,
          grade = null,
          types = emptyList(),
        ),
      ),
      climb.pitches,
    )
  }

  @Test
  fun missingLengthDefaultsToTotalPitchLength() {
    val climb = climbFragment(
      length = 0,
      pitches = listOf(
        climbFragmentPitch(pitchNumber = 1, length = 20),
        climbFragmentPitch(pitchNumber = 2, length = 35),
      ),
    ).toDomainModel()

    assertEquals(55, climb.length)
  }

  @Test
  fun savedLengthIsKeptWhenPitchesHaveLengths() {
    val climb = climbFragment(
      length = 50,
      pitches = listOf(
        climbFragmentPitch(pitchNumber = 1, length = 20),
        climbFragmentPitch(pitchNumber = 2, length = 35),
      ),
    ).toDomainModel()

    assertEquals(50, climb.length)
  }

  @Test
  fun missingLengthStaysMissingWhenAPitchLengthIsUnknown() {
    val climb = climbFragment(
      length = 0,
      pitches = listOf(
        climbFragmentPitch(pitchNumber = 1, length = 20),
        climbFragmentPitch(pitchNumber = 2, length = null),
      ),
    ).toDomainModel()

    assertNull(climb.length)
  }

  @Test
  fun sortsPitchesByPitchNumber() {
    val climb = climbFragment(
      pitches = listOf(
        climbFragmentPitch(pitchNumber = 3),
        climbFragmentPitch(pitchNumber = 1),
        climbFragmentPitch(pitchNumber = 2),
      ),
    ).toDomainModel()

    assertEquals(listOf(1, 2, 3), climb.pitches.map { it.pitchNumber })
  }

  @Test
  fun mapsEveryType() {
    val fragment = typeFragment(
      aid = true,
      bouldering = true,
      alpine = true,
      deepwatersolo = true,
      ice = true,
      mixed = true,
      sport = true,
      snow = true,
      tr = true,
      trad = true,
    )

    assertEquals(
      listOf(
        Type.BOULDERING,
        Type.ALPINE,
        Type.DEEP_WATER_SOLO,
        Type.ICE,
        Type.MIXED,
        Type.SNOW,
        Type.SPORT,
        Type.TRAD,
        Type.TR,
        Type.AID,
      ),
      fragment.toDomainModels(),
    )
  }

  @Test
  fun unsetAndFalseTypesAreSkipped() {
    assertEquals(
      listOf(Type.TRAD),
      typeFragment(
        sport = false,
        trad = true,
      ).toDomainModels(),
    )
  }

  @Test
  fun toTypesParsesNames() {
    assertEquals(listOf(Type.SPORT, Type.DEEP_WATER_SOLO), listOf("SPORT", "DEEP_WATER_SOLO").toTypes())
  }
}
