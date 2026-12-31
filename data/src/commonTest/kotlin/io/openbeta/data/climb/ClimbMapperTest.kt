package io.openbeta.data.climb

import com.apollographql.apollo.api.Optional
import io.openbeta.data.location.Location
import io.openbeta.data.remote.type.DisciplineType
import io.openbeta.data.remote.type.GradeTypeInput
import io.openbeta.data.remote.type.SafetyEnum
import io.openbeta.data.testfixtures.remote.authorMetadataFragment
import io.openbeta.data.testfixtures.remote.climbFragment
import io.openbeta.data.testfixtures.remote.climbFragmentPitch
import io.openbeta.data.testfixtures.remote.gradesFragment
import io.openbeta.data.testfixtures.remote.typeFragment
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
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
        pitches = emptyList(),
      ),
      fragment.toDomainModel(),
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

  @Test
  fun minimalClimbInputOnlySetsNameAndDisciplines() {
    val input = newClimb(name = "  Bolt Line ").toInput(climbId = "climb")

    assertEquals(Optional.present("climb"), input.id)
    assertEquals(Optional.present("Bolt Line"), input.name)
    assertEquals(Optional.present(true), input.disciplines.getOrNull()?.sport)
    assertEquals(Optional.present(false), input.disciplines.getOrNull()?.trad)
    assertEquals(Optional.absent(), input.grade)
    assertEquals(Optional.absent(), input.leftRightIndex)
    assertEquals(Optional.absent(), input.length)
    assertEquals(Optional.absent(), input.boltsCount)
    assertEquals(Optional.absent(), input.description)
    assertEquals(Optional.absent(), input.location)
    assertEquals(Optional.absent(), input.protection)
    assertEquals(Optional.absent(), input.fa)
    assertEquals(Optional.absent(), input.pitches)
  }

  @Test
  fun climbInputIgnoresIdOfClimb() {
    val input = newClimb().copy(id = "ignored").toInput(climbId = "climb")

    assertEquals(Optional.present("climb"), input.id)
  }

  @Test
  fun allDisciplinesMapToClimbInputDisciplines() {
    val input = newClimb(types = Type.entries).toInput(climbId = "climb")

    val all = Optional.present(true)
    assertEquals(
      DisciplineType(
        trad = all,
        sport = all,
        bouldering = all,
        deepwatersolo = all,
        alpine = all,
        snow = all,
        ice = all,
        mixed = all,
        aid = all,
        tr = all,
      ),
      input.disciplines.getOrNull(),
    )
  }

  @Test
  fun optionalClimbFieldsAreSentWhenSet() {
    val input = newClimb().copy(
      metadata = Climb.Metadata(leftRightIndex = 3),
      grade = "5.10a",
      length = 25,
      boltCount = 8,
      fa = "A. Climber, 1990",
      description = Climb.Description(
        general = "Fun",
        location = "Left side",
        protection = " ",
      ),
    ).toInput(climbId = "climb")

    assertEquals(Optional.present("5.10a"), input.grade)
    assertEquals(Optional.present(3), input.leftRightIndex)
    assertEquals(Optional.present(25), input.length)
    assertEquals(Optional.present(8), input.boltsCount)
    assertEquals(Optional.present("A. Climber, 1990"), input.fa)
    assertEquals(Optional.present("Fun"), input.description)
    assertEquals(Optional.present("Left side"), input.location)
    assertEquals(Optional.absent(), input.protection)
  }

  @Test
  fun climbInputPitchesReferenceClimbAndGetNewIds() {
    val input = newClimb(types = listOf(Type.TRAD)).copy(
      pitches = listOf(
        newPitch(pitchNumber = 1, grade = "5.8").copy(id = "old-pitch", length = 30, boltCount = 0),
        newPitch(pitchNumber = 2, grade = "5.9").copy(description = "Traverse left"),
        newPitch(pitchNumber = 3),
      ),
    ).toInput(climbId = "climb")

    val pitches = input.pitches.getOrNull().orEmpty().filterNotNull()
    assertEquals(listOf(1, 2, 3), pitches.map { it.pitchNumber })
    assertEquals(listOf("climb", "climb", "climb"), pitches.map { it.parentId.getOrNull() })
    assertEquals(3, pitches.map { it.id }.toSet().size)
    pitches.forEach { pitch ->
      assertNotEquals("climb", pitch.id.getOrNull())
      assertNotEquals("old-pitch", pitch.id.getOrNull())
    }
    assertEquals(Optional.present(GradeTypeInput(yds = Optional.present("5.8"))), pitches[0].grades)
    assertEquals(Optional.present(30), pitches[0].length)
    assertEquals(Optional.present("Traverse left"), pitches[1].description)
    assertEquals(Optional.absent(), pitches[2].grades)
  }

  private fun newClimb(
    name: String = "Bolt Line",
    types: List<Type> = listOf(Type.SPORT),
  ) = Climb(
    name = name,
    description = Climb.Description(
      general = "",
      location = "",
      protection = "",
    ),
    length = null,
    boltCount = null,
    fa = "",
    types = types,
    grade = null,
    safety = null,
    pitches = emptyList(),
  )

  private fun newPitch(
    pitchNumber: Int,
    grade: String? = null,
  ) = Pitch(
    id = null,
    pitchNumber = pitchNumber,
    description = "",
    length = null,
    boltCount = null,
    grade = grade,
    types = listOf(Type.TRAD),
  )
}
