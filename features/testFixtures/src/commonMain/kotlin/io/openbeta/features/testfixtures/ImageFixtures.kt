package io.openbeta.features.testfixtures

import io.openbeta.data.media.Image

/**
 * @return an [Image.Tag] for a target of the given [type].
 */
fun imageTag(type: Image.Tag.Type) = Image.Tag(
  id = "tag",
  targetId = "target",
  type = type,
  name = "Target",
  path = listOf("USA", "Colorado"),
)
