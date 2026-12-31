package io.openbeta.data.testfixtures.remote

import io.openbeta.data.remote.fragment.MediaFragment

/**
 * @return a [MediaFragment] uploaded by a user with the given [entityTags].
 */
fun mediaFragment(
  id: String = "media-id",
  mediaUrl: String = "/image.jpg",
  userId: String? = "user-id",
  username: String = "username",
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
      username = username,
    )
  },
  entityTags = entityTags,
  id = id,
)

/**
 * @return a [MediaFragment.EntityTag] tagging media to an area or climb, where [type] 0 is a climb and 1 an area.
 */
fun mediaEntityTag(
  id: String = "tag-id",
  targetId: String = "target-id",
  type: Int = 0,
  areaName: String = "Area",
  climbName: String? = "Climb",
) = MediaFragment.EntityTag(
  __typename = "EntityTag",
  id = id,
  targetId = targetId,
  type = type,
  areaName = areaName,
  climbName = climbName,
)
