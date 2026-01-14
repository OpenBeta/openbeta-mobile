package io.openbeta.data.auth.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request body for exchanging an authorization code for tokens using PKCE.
 */
@Serializable
internal data class CodeExchangeRequest(
  @SerialName("grant_type")
  val grantType: String = "authorization_code",
  @SerialName("client_id")
  val clientId: String,
  @SerialName("code")
  val code: String,
  @SerialName("code_verifier")
  val codeVerifier: String,
  @SerialName("redirect_uri")
  val redirectUri: String,
)

/**
 * Request body for refreshing tokens with Auth0 directly.
 */
@Serializable
internal data class Auth0RefreshRequest(
  @SerialName("grant_type")
  val grantType: String = "refresh_token",
  @SerialName("client_id")
  val clientId: String,
  @SerialName("refresh_token")
  val refreshToken: String,
)
