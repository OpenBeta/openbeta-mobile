package io.openbeta.data.area

import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Safety
import io.openbeta.data.climb.Type
import io.openbeta.data.location.Location
import io.openbeta.data.remote.type.SafetyEnum
import io.openbeta.data.testfixtures.remote.areaFragment
import io.openbeta.data.testfixtures.remote.areaFragmentAggregate
import io.openbeta.data.testfixtures.remote.areaFragmentClimb
import io.openbeta.data.testfixtures.remote.areaFragmentOrganization
import io.openbeta.data.testfixtures.remote.areaQueryArea
import io.openbeta.data.testfixtures.remote.areaQueryChild
import io.openbeta.data.testfixtures.remote.authorMetadataFragment
import io.openbeta.data.testfixtures.remote.gradesFragment
import io.openbeta.data.testfixtures.remote.ratingFragment
import io.openbeta.data.testfixtures.remote.typeFragment
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AreaMapperTest {

  @Test
  fun mapsArea() {
    val area = areaQueryArea(
      areaFragment = areaFragment(
        uuid = "id",
        areaName = "Main Wall",
        imageByteSum = 2_048,
        description = "Steep",
        areaLocation = "Up the trail",
        pathTokens = listOf("USA", null, "Main Wall"),
        ancestors = listOf("usa", "main-wall"),
        authorMetadata = authorMetadataFragment(
          createdAt = 1_706_659_200_000L,
          updatedAt = 1_709_251_200_000L,
        ),
        lat = 40.0,
        lng = -105.0,
        leaf = true,
        leftRightIndex = 3,
        polygon = listOf(
          listOf(-105.1, 39.9),
          null,
          listOf(-104.9, null),
          listOf(-104.9, 40.1),
        ),
        totalClimbs = 1,
      ),
    ).toDomainModel()

    assertEquals(
      Area(
        id = "id",
        metadata = Area.Metadata(
          createdAt = LocalDate(2024, 1, 31),
          updatedAt = LocalDate(2024, 3, 1),
          isLeaf = true,
          leftRightIndex = 3,
        ),
        name = "Main Wall",
        description = "Steep",
        areaLocation = "Up the trail",
        path = listOf("USA", "Main Wall"),
        ancestorIds = listOf("usa", "main-wall"),
        gradeMap = emptyMap(),
        location = Location(
          latitude = 40.0,
          longitude = -105.0,
        ),
        polygon = listOf(
          Location(
            latitude = 39.9,
            longitude = -105.1,
          ),
          Location(
            latitude = 40.1,
            longitude = -104.9,
          ),
        ),
        climbCount = Area.ClimbCount(
          total = 1,
          sport = 0,
          trad = 0,
          tr = 0,
          bouldering = 0,
        ),
        children = emptyList(),
        climbs = emptyList(),
        organizations = emptyList(),
        imageByteSum = 2_048,
      ),
      area,
    )
  }

  @Test
  fun childrenAreSortedByName() {
    val area = areaQueryArea(
      children = listOf(
        areaQueryChild(
          uuid = "b",
          areaName = "Boulders",
          totalClimbs = 4,
          numberOfChildren = 2,
          leftRightIndex = 0,
        ),
        null,
        areaQueryChild(
          uuid = "a",
          areaName = "Approach",
          numberOfChildren = null,
        ),
      ),
    ).toDomainModel()

    assertEquals(
      listOf(
        Area.Child(
          id = "a",
          name = "Approach",
          totalClimbs = 0,
          numberOfChildren = 0,
          leftRightIndex = null,
        ),
        Area.Child(
          id = "b",
          name = "Boulders",
          totalClimbs = 4,
          numberOfChildren = 2,
          leftRightIndex = 0,
        ),
      ),
      area.children,
    )
  }

  @Test
  fun climbsAreSortedByLeftRightIndex() {
    val area = areaQueryArea(
      areaFragment = areaFragment(
        climbs = listOf(
          areaFragmentClimb(
            uuid = "right",
            leftRightIndex = 2,
          ),
          null,
          areaFragmentClimb(
            uuid = "left",
            leftRightIndex = 1,
          ),
        ),
      ),
    ).toDomainModel()

    assertEquals(listOf("left", "right"), area.climbs.map { it.id })
  }

  @Test
  fun mapsAreaClimb() {
    val climb = areaFragmentClimb(
      uuid = "id",
      name = "Highball",
      grades = gradesFragment(
        yds = "5.12a",
        vscale = "V5",
      ),
      safety = SafetyEnum.R,
      rating = ratingFragment(
        average = 3.5,
        count = 2,
      ),
      type = typeFragment(bouldering = true),
      numberOfPitches = 3,
      leftRightIndex = 4,
    ).toDomainModel()

    assertEquals(
      Area.Climb(
        id = "id",
        grade = "V5",
        safety = Safety.R,
        rating = Climb.Rating(
          average = 3.5,
          count = 2,
        ),
        name = "Highball",
        types = listOf(Type.BOULDERING),
        numberOfPitches = 3,
        leftRightIndex = 4,
      ),
      climb,
    )
    assertEquals("V5 R", climb.gradeText)
  }

  @Test
  fun climbWithoutPitchesHasOnePitch() {
    assertEquals(1, areaFragmentClimb(numberOfPitches = null).toDomainModel().numberOfPitches)
  }

  @Test
  fun mapsGradeMap() {
    val fragment = areaFragment(
      aggregate = areaFragmentAggregate(byGrade = mapOf("5.10a" to 3, null to 2, "5.11a" to null)),
    )

    assertEquals(mapOf("5.10a" to 3, "" to 2, "5.11a" to 0), fragment.getGradeMap())
  }

  @Test
  fun mapsClimbCount() {
    val fragment = areaFragment(
      totalClimbs = 10,
      aggregate = areaFragmentAggregate(
        sport = 3,
        trad = 2,
        bouldering = 5,
      ),
    )

    assertEquals(
      Area.ClimbCount(
        total = 10,
        sport = 3,
        trad = 2,
        tr = 0,
        bouldering = 5,
      ),
      fragment.getClimbCountDomainModel(),
    )
  }

  @Test
  fun bouldersOutnumberingRopedClimbsMakesBoulderingArea() {
    val bouldering = Area.ClimbCount(
      total = 4,
      sport = 1,
      trad = 1,
      tr = 0,
      bouldering = 3,
    )
    val roped = Area.ClimbCount(
      total = 4,
      sport = 1,
      trad = 1,
      tr = 0,
      bouldering = 2,
    )

    val area = areaQueryArea().toDomainModel()

    assertTrue(area.copy(climbCount = bouldering).isBoulderingArea)
    assertFalse(area.copy(climbCount = roped).isBoulderingArea)
  }

  @Test
  fun mapsOrganizations() {
    val fragment = areaFragment(
      organizations = listOf(
        areaFragmentOrganization(
          orgId = 42,
          displayName = "Climbing Coalition",
          description = "Access",
          website = "https://example.com",
          facebookLink = "https://facebook.com/example",
          instagramLink = "https://instagram.com/example",
        ),
        null,
      ),
    )

    assertEquals(
      listOf(
        Area.Organization(
          id = "42",
          name = "Climbing Coalition",
          website = "https://example.com",
          description = "Access",
          facebookUrl = "https://facebook.com/example",
          instagramUrl = "https://instagram.com/example",
        ),
      ),
      fragment.organizations?.toDomainModels(),
    )
  }

  @Test
  fun missingCreatedAtThrows() {
    val area = areaQueryArea(areaFragment(authorMetadata = authorMetadataFragment(createdAt = null)))

    assertFailsWith<IllegalStateException> { area.toDomainModel() }
  }

  @Test
  fun missingCoordinatesThrow() {
    val area = areaQueryArea(areaFragment(lat = null))

    assertFailsWith<IllegalStateException> { area.toDomainModel() }
  }
}
