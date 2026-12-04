@file:Suppress("detekt:StringLiteralDuplication")

package io.openbeta.data.user

import io.openbeta.data.media.MEDIA_BASE_URL
import io.openbeta.data.local.user.User as LocalUser
import io.openbeta.data.remote.UserByUsernameQuery.Profile as RemoteProfile
import io.openbeta.data.remote.UserQuery.GetUserPublicProfileByUuid as RemoteUser

internal fun RemoteProfile.toDomainModel() = User(
  id = userUuid,
  name = displayName.orEmpty(),
  username = username,
  bio = bio.orEmpty(),
  profileImage = avatar?.let { "$MEDIA_BASE_URL$it" },
)

internal fun RemoteUser.toDomainModel() = User(
  id = userUuid,
  name = displayName.orEmpty(),
  username = username,
  bio = bio.orEmpty(),
  profileImage = avatar?.let { "$MEDIA_BASE_URL$it" },
)

internal fun User.toLocalModel() = LocalUser(
  id = id,
  name = name,
  username = username,
  bio = bio,
  profileImage = profileImage,
)

internal fun LocalUser.toDomainModel() = User(
  id = id,
  name = name,
  username = username,
  bio = bio,
  profileImage = profileImage?.let { "$MEDIA_BASE_URL$it" },
)
