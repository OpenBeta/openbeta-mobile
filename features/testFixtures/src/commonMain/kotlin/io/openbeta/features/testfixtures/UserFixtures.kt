package io.openbeta.features.testfixtures

import io.openbeta.data.user.User

/**
 * @return a [User] with no profile image.
 */
fun user(id: String = "user") = User(
  id = id,
  name = "User",
  username = "username",
  bio = "Bio",
  profileImage = null,
)
