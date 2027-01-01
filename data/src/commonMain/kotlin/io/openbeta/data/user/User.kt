package io.openbeta.data.user

/**
 * An OpenBeta user.
 *
 * @property id Unique id of the user.
 * @property name Full name of the user.
 * @property username Username of the user.
 * @property bio Bio the user wrote about themselves, empty if they haven't written one.
 * @property profileImage Url of the profile image of the user.
 */
data class User(
  val id: String,
  val name: String,
  val username: String,
  val bio: String,
  val profileImage: String?,
)
