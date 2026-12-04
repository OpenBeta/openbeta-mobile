package io.openbeta.data.remote.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents the user that we receive from the id token.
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
