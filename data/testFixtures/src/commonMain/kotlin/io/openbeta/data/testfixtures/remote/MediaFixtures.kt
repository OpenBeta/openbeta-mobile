package io.openbeta.data.testfixtures.remote

import io.openbeta.data.remote.fragment.MediaFragment

/**
 * @return a [MediaFragment] uploaded by a user with the given [entityTags].
 */
fun mediaFragment(
  id: String = "media-id",
  mediaUrl: String = "/image.jpg",
  userId: String? = "user-id",
  displayName: String? = "Display Name",
  username: String = "username",
  avatar: String? = null,
  description: String? = null,
  entityTags: List<MediaFragment.EntityTag?>? = null,
) = MediaFragment(
  __typename = "MediaWithTags",
  mediaUrl = mediaUrl,
  size = 0,
  description = description,
  user = userId?.let { userUuid ->
    MediaFragment.User(
      __typename = "UserPublicProfile",
      userUuid = userUuid,
      displayName = displayName,
      username = username,
      avatar = avatar,
    )
  },
  entityTags = entityTags,
  id = id,
)

/**
 * @return a [MediaFragment.EntityTag] tagging media to the given [area] or [climb].
 */
fun mediaEntityTag(
  id: String = "tag-id",
  area: MediaFragment.Area? = null,
  climb: MediaFragment.Climb? = null,
) = MediaFragment.EntityTag(
  __typename = "EntityTag",
  id = id,
  area = area,
  climb = climb,
)

/**
 * @return a [MediaFragment.Area] that media is tagged with.
 */
fun mediaTagArea(
  uuid: String = "target-id",
  areaName: String = "Area",
  pathTokens: List<String?> = listOf("USA", "Area"),
) = MediaFragment.Area(
  __typename = "Area",
  areaName = areaName,
  pathTokens = pathTokens,
  uuid = uuid,
)

/**
 * @return a [MediaFragment.Climb] that media is tagged with.
 */
fun mediaTagClimb(
  uuid: String = "target-id",
  name: String = "Climb",
  pathTokens: List<String>? = listOf("USA", "Area"),
) = MediaFragment.Climb(
  __typename = "Climb",
  name = name,
  pathTokens = pathTokens,
  uuid = uuid,
)
