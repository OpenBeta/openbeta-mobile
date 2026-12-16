package io.openbeta.data.map

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CragMapAreaParserTest {

  private val parser = CragMapAreaParser(Json { ignoreUnknownKeys = true })

  @Test
  fun parsesStringEncodedProperties() {
    val area = parser.parseCragMapArea(
      properties(
        climbs = """
          [
            {"name": "Bolt Line", "grade": {"yds": "5.10a"}, "discipline": {"sport": true}},
            {"name": "Highball", "grade": {"vscale": "V4"}, "discipline": {"bouldering": true}}
          ]
        """,
      ),
    )

    assertEquals(
      CragMapArea(
        id = "area-id",
        name = "Main Wall",
        path = listOf("USA", "Colorado", "Main Wall"),
        description = "Steep limestone",
        climbs = listOf(
          CragMapArea.Climb(
            name = "Bolt Line",
            grade = CragMapArea.Climb.Grade(yds = "5.10a"),
          ),
          CragMapArea.Climb(
            name = "Highball",
            grade = CragMapArea.Climb.Grade(vScale = "V4"),
            discipline = CragMapArea.Climb.Discipline(bouldering = true),
          ),
        ),
      ),
      area,
    )
  }

  @Test
  fun missingDescriptionDefaultsToEmpty() {
    val area = parser.parseCragMapArea(properties(content = "{}"))

    assertEquals("", area.description)
  }

  @Test
  fun missingPropertyThrows() {
    val properties = JsonObject(properties().filterKeys { it != "climbs" })

    assertFailsWith<NoSuchElementException> { parser.parseCragMapArea(properties) }
  }

  @Test
  fun climbTitleUsesGradeForDiscipline() {
    val grade = CragMapArea.Climb.Grade(
      yds = "5.9",
      vScale = "V2",
    )

    assertEquals(
      "Arete • 5.9",
      CragMapArea.Climb(
        name = "Arete",
        grade = grade,
      ).title,
    )
    assertEquals(
      "Arete • V2",
      CragMapArea.Climb(
        name = "Arete",
        grade = grade,
        discipline = CragMapArea.Climb.Discipline(bouldering = true),
      ).title,
    )
  }

  @Test
  fun climbTitleWithoutGradeIsName() {
    assertEquals("Project", CragMapArea.Climb(name = "Project").title)
  }

  private fun properties(
    content: String = """{"description": "Steep limestone"}""",
    climbs: String = "[]",
  ) = JsonObject(
    mapOf(
      "id" to JsonPrimitive("area-id"),
      "name" to JsonPrimitive("Main Wall"),
      "pathTokens" to JsonPrimitive("""["USA", "Colorado", "Main Wall"]"""),
      "content" to JsonPrimitive(content),
      "climbs" to JsonPrimitive(climbs),
    ),
  )
}
