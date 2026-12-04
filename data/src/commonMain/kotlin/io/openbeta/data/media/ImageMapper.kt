package io.openbeta.data.media

import io.openbeta.data.remote.fragment.MediaFragment.EntityTag
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlin.jvm.JvmName
import io.openbeta.data.remote.fragment.MediaFragment as RemoteImage

internal fun RemoteImage.toDomainModel(targetId: String) = Image(
  url = "$MEDIA_BASE_URL$mediaUrl",
  username = user?.username.orEmpty(),
  userId = user?.userUuid.orEmpty(),
  tags = entityTags?.toDomainModels()
    ?.filter { it.targetId != targetId }
    ?.toImmutableList()
    ?: persistentListOf(),
)

@JvmName("remoteTagsToDomainModels")
internal fun List<EntityTag?>.toDomainModels() = filterNotNull()
  .map { it.toDomainModel() }

internal fun EntityTag.toDomainModel(): Image.Tag {
  val type = Image.Tag.Type.fromTypeInt(this.type)
  val name = checkNotNull(if (type == Image.Tag.Type.Area) areaName else climbName)
  return Image.Tag(
    id = id,
    targetId = targetId,
    type = type,
    name = name,
    path = persistentListOf(),
  )
}
