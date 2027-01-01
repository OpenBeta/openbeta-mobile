package io.openbeta.data.media

import io.openbeta.data.remote.fragment.MediaFragment.EntityTag
import kotlin.jvm.JvmName
import io.openbeta.data.remote.fragment.MediaFragment as RemoteImage

internal fun RemoteImage.toDomainModel(targetId: String) = Image(
  id = id,
  url = "$MEDIA_BASE_URL$mediaUrl",
  userId = user?.userUuid.orEmpty(),
  userDisplayName = user?.displayName,
  username = user?.username.orEmpty(),
  userAvatar = user?.avatar?.toAvatarUrl(),
  description = description,
  tags = entityTags?.toDomainModels()
    ?.filter { it.targetId != targetId }
    .orEmpty(),
)

@JvmName("remoteTagsToDomainModels")
internal fun List<EntityTag?>.toDomainModels() = filterNotNull()
  .mapNotNull { it.toDomainModel() }

/**
 * @return the domain model of this tag, or null if the tagged area or climb no longer exists.
 */
internal fun EntityTag.toDomainModel() = area?.let { area ->
  Image.Tag(
    id = id,
    targetId = area.uuid,
    type = Image.Tag.Type.Area,
    name = area.areaName,
    path = area.pathTokens.filterNotNull(),
  )
} ?: climb?.let { climb ->
  Image.Tag(
    id = id,
    targetId = climb.uuid,
    type = Image.Tag.Type.Climb,
    name = climb.name,
    path = climb.pathTokens.orEmpty(),
  )
}
