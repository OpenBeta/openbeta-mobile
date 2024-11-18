package io.openbeta.data.auth.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class TokenResponse(
  @SerialName("access_token")
  val accessToken: String,
  @SerialName("refresh_token")
  val refreshToken: String,
  @SerialName("id_token")
  val idToken: String,
  @SerialName("token_type")
  val tokenType: String,
  @SerialName("expires_in")
  val expiresIn: Int,
)
