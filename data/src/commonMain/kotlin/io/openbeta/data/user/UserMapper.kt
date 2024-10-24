package io.openbeta.data.user

import io.openbeta.data.local.user.User as LocalUser
import io.openbeta.data.remote.user.User as RemoteUser

internal fun RemoteUser.toDomainModel() = User(
  id = metadata.id,
  name = name,
  username = username,
  email = email,
  bio = metadata.bio,
  profileImage = profileImage,
)

internal fun User.toLocalModel() = LocalUser(
  id = id,
  name = name,
  username = username,
  email = email,
  bio = bio,
  profileImage = profileImage,
)

internal fun LocalUser.toDomainModel() = User(
  id = id,
  name = name,
  username = username,
  email = email,
  bio = bio,
  profileImage = profileImage,
)
