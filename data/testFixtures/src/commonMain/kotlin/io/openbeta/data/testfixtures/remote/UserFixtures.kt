package io.openbeta.data.testfixtures.remote

import io.openbeta.data.remote.fragment.UserFragment

/**
 * @return a [UserFragment] for a user with a complete profile.
 */
fun userFragment(
  userUuid: String = "user-id",
  username: String = "username",
  displayName: String? = "Display Name",
  bio: String? = "Bio",
  avatar: String? = "/avatar.jpg",
) = UserFragment(
  __typename = "UserPublicProfile",
  avatar = avatar,
  bio = bio,
  displayName = displayName,
  userUuid = userUuid,
  username = username,
  website = null,
)
