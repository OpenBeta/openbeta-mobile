package io.openbeta.data.media

import io.openbeta.data.remote.fragment.MediaFragment.EntityTag
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlin.jvm.JvmName
import io.openbeta.data.local.media.Image.Tag as LocalImageTag
import io.openbeta.data.local.media.ImageWithTags as LocalImage
import io.openbeta.data.remote.fragment.MediaFragment as RemoteImage

private const val BASE_URL = "https://media.openbeta.io"

internal fun RemoteImage.toDomainModel() = Image(
  url = "$BASE_URL$mediaUrl",
  username = username ?: "",
  tags = entityTags?.toDomainModels() ?: persistentListOf(),
)

@JvmName("remoteTagsToDomainModels")
internal fun List<EntityTag?>.toDomainModels() = filterNotNull()
  .map { it.toDomainModel() }
  .toImmutableList()

internal fun EntityTag.toDomainModel(): Image.Tag {
  val type = Image.Tag.Type.fromTypeInt(this.type)
  val name = checkNotNull(if (type == Image.Tag.Type.Area) areaName else climbName)
  return Image.Tag(
    targetId = targetId,
    type = type,
    name = name,
    path = ancestors.split(",").toImmutableList(),
  )
}

@JvmName("localImagesToDomainModels")
internal fun List<LocalImage>.toDomainModels() = map {
  it.toDomainModel()
}.toImmutableList()

internal fun LocalImage.toDomainModel() = Image(
  url = image.url,
  username = image.username,
  tags = tags.toDomainModels(),
)

@JvmName("localTagsToDomainModels")
internal fun List<LocalImageTag>.toDomainModels() = map { it.toDomainModel() }
  .toImmutableList()

internal fun LocalImageTag.toDomainModel() = Image.Tag(
  targetId = targetId,
  type = Image.Tag.Type.valueOf(type),
  name = name,
  path = path.toImmutableList(),
)
