package io.openbeta.data.testfixtures.remote

import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery

/**
 * @return a [UserQuery.GetUserPublicProfileByUuid] for a user with a complete profile.
 */
fun userQueryProfile(
  userUuid: String = "user-id",
  username: String = "username",
  displayName: String? = "Display Name",
  bio: String? = "Bio",
  avatar: String? = "/avatar.jpg",
) = UserQuery.GetUserPublicProfileByUuid(
  __typename = "UserPublicProfile",
  avatar = avatar,
  bio = bio,
  displayName = displayName,
  userUuid = userUuid,
  username = username,
  website = null,
)

/**
 * @return a [UserByUsernameQuery.Profile] for a user with a complete profile.
 */
fun userByUsernameProfile(
  userUuid: String = "user-id",
  username: String = "username",
  displayName: String? = "Display Name",
  bio: String? = "Bio",
  avatar: String? = "/avatar.jpg",
) = UserByUsernameQuery.Profile(
  __typename = "UserPublicProfile",
  avatar = avatar,
  bio = bio,
  displayName = displayName,
  userUuid = userUuid,
  username = username,
  website = null,
)
