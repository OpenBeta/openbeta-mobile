package io.openbeta.data.remote.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents the user that we receive from the id token.
 *
 * @property id Unique id of the user.
 * @property name Full name of the user.
 * @property username Username of the user.
 * @property bio Bio the user wrote about themselves.
 * @property profileImage Url of the profile image of the user.
 */
@Serializable
data class User(
  @SerialName("userUuid")
  val id: String,
  @SerialName("displayName")
  val name: String,
  @SerialName("username")
  val username: String,
  @SerialName("bio")
  val bio: String,
  @SerialName("avatar")
  val profileImage: String,
)
