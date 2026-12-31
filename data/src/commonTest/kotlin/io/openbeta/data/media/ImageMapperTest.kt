package io.openbeta.data.media

import io.openbeta.data.testfixtures.remote.mediaEntityTag
import io.openbeta.data.testfixtures.remote.mediaFragment
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ImageMapperTest {

  @Test
  fun mapsMediaFragment() {
    val image = mediaFragment(
      id = "id",
      mediaUrl = "/photo.jpg",
      userId = "user",
      username = "climber",
      description = "Topo of the main wall",
      entityTags = listOf(
        mediaEntityTag(
          id = "climb-tag",
          targetId = "climb",
          type = 0,
          climbName = "Crack",
        ),
        null,
        mediaEntityTag(
          id = "area-tag",
          targetId = "area",
          type = 1,
          areaName = "Main Wall",
        ),
      ),
    ).toDomainModel(targetId = "other")

    assertEquals(
      Image(
        id = "id",
        url = "$MEDIA_BASE_URL/photo.jpg",
        username = "climber",
        userId = "user",
        description = "Topo of the main wall",
        tags = listOf(
          Image.Tag(
            id = "climb-tag",
            targetId = "climb",
            type = Image.Tag.Type.Climb,
            name = "Crack",
            path = emptyList(),
          ),
          Image.Tag(
            id = "area-tag",
            targetId = "area",
            type = Image.Tag.Type.Area,
            name = "Main Wall",
            path = emptyList(),
          ),
        ),
      ),
      image,
    )
  }

  @Test
  fun tagForTargetIsRemoved() {
    val image = mediaFragment(
      entityTags = listOf(mediaEntityTag(targetId = "climb"), mediaEntityTag(targetId = "other")),
    ).toDomainModel(targetId = "climb")

    assertEquals(listOf("other"), image.tags.map { it.targetId })
  }

  @Test
  fun missingUserAndTagsMapToDefaults() {
    val image = mediaFragment(
      userId = null,
      entityTags = null,
    ).toDomainModel(targetId = "climb")

    assertEquals("", image.username)
    assertEquals("", image.userId)
    assertEquals(emptyList(), image.tags)
  }

  @Test
  fun climbTagWithoutClimbNameThrows() {
    assertFailsWith<IllegalStateException> {
      mediaEntityTag(
        type = 0,
        climbName = null,
      ).toDomainModel()
    }
  }

  @Test
  fun unknownTagTypeThrows() {
    assertFailsWith<IllegalArgumentException> { mediaEntityTag(type = 2).toDomainModel() }
  }

  @Test
  fun mediaEntityTypeMapsToApiValue() {
    assertEquals(0, MediaEntityType.Climb.toApiValue())
    assertEquals(1, MediaEntityType.Area.toApiValue())
  }
}
