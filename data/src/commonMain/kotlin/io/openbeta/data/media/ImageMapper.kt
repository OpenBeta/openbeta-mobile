package io.openbeta.data.media

import io.openbeta.data.local.media.ImageWithTags
import io.openbeta.data.remote.fragment.MediaFragment.EntityTag
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlin.jvm.JvmName
import io.openbeta.data.local.media.Image as LocalImage
import io.openbeta.data.local.media.Image.Tag as LocalImageTag
import io.openbeta.data.local.media.ImageWithTags as LocalImageWithTags
import io.openbeta.data.remote.fragment.MediaFragment as RemoteImage

private const val BASE_URL = "https://media.openbeta.io"

internal fun RemoteImage.toDomainModel(targetId: String) = Image(
  url = "$BASE_URL$mediaUrl",
  username = username ?: "",
  tags = entityTags?.toDomainModels()
    ?.filter { it.targetId != targetId }
    ?.toImmutableList() ?: persistentListOf(),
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
    path = ancestors.split(",").toImmutableList(),
  )
}

@JvmName("localImagesToDomainModels")
internal fun List<LocalImageWithTags>.toDomainModels(targetId: String? = null) = map {
  it.toDomainModel(targetId)
}

internal fun LocalImageWithTags.toDomainModel(targetId: String? = null) = Image(
  url = image.url,
  username = image.username,
  tags = if (targetId == null) {
    tags.toDomainModels()
  } else {
    tags.toDomainModels()
      // We don't need to display the id if it is for the current area
      .filter { it.targetId != targetId }
  }.toImmutableList(),
)

@JvmName("localTagsToDomainModels")
internal fun List<LocalImageTag>.toDomainModels() = map { it.toDomainModel() }

internal fun LocalImageTag.toDomainModel() = Image.Tag(
  id = id,
  targetId = targetId,
  type = Image.Tag.Type.valueOf(type),
  name = name,
  path = path.toImmutableList(),
)

internal fun List<Image>.toLocalModels() = mapIndexed { index, image ->
  image.toLocalModel(index)
}

internal fun Image.toLocalModel(index: Int) = ImageWithTags(
  image = LocalImage(
    url = url,
    username = username,
    index = index,
  ),
  tags = tags.toLocalModels(url),
)

internal fun List<Image.Tag>.toLocalModels(url: String) = map { it.toLocalModel(url) }

internal fun Image.Tag.toLocalModel(url: String) = LocalImageTag(
  id = id,
  targetId = targetId,
  name = name,
  imageUrl = url,
  type = type.toString(),
  path = path,
)
