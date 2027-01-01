package io.openbeta.data.media

import io.openbeta.data.testfixtures.remote.mediaEntityTag
import io.openbeta.data.testfixtures.remote.mediaFragment
import io.openbeta.data.testfixtures.remote.mediaTagArea
import io.openbeta.data.testfixtures.remote.mediaTagClimb
import kotlin.test.Test
import kotlin.test.assertEquals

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
          climb = mediaTagClimb(
            uuid = "climb",
            name = "Crack",
            pathTokens = listOf("USA", "Main Wall"),
          ),
        ),
        null,
        mediaEntityTag(
          id = "area-tag",
          area = mediaTagArea(
            uuid = "area",
            areaName = "Main Wall",
            pathTokens = listOf("USA", "Main Wall"),
          ),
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
            path = listOf("USA", "Main Wall"),
          ),
          Image.Tag(
            id = "area-tag",
            targetId = "area",
            type = Image.Tag.Type.Area,
            name = "Main Wall",
            path = listOf("USA", "Main Wall"),
          ),
        ),
      ),
      image,
    )
  }

  @Test
  fun tagForTargetIsRemoved() {
    val image = mediaFragment(
      entityTags = listOf(
        mediaEntityTag(climb = mediaTagClimb(uuid = "climb")),
        mediaEntityTag(climb = mediaTagClimb(uuid = "other")),
      ),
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
  fun tagOfMissingTargetIsRemoved() {
    val image = mediaFragment(entityTags = listOf(mediaEntityTag())).toDomainModel(targetId = "other")

    assertEquals(emptyList(), image.tags)
  }

  @Test
  fun mediaEntityTypeMapsToApiValue() {
    assertEquals(0, MediaEntityType.Climb.toApiValue())
    assertEquals(1, MediaEntityType.Area.toApiValue())
  }
}
