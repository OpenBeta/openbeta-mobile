package io.openbeta.data.remote.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents the user that we receive from the id token
 */
@Serializable
class User(
  @SerialName("name")
  val name: String,
  @SerialName("nickname")
  val username: String,
  @SerialName("email")
  val email: String,
  @SerialName("https://tacos.openbeta.io/user_metadata")
  val metadata: Metadata,
  @SerialName("picture")
  val profileImage: String,
) {

  @Serializable
  data class Metadata(
    @SerialName("uuid")
    val id: String,
    @SerialName("bio")
    val bio: String,
  )
}
