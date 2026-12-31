package io.openbeta.data.auth.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
internal data class PasskeyTokenRequest(
  @SerialName("auth_session")
  val authSession: String,
  @SerialName("authn_response")
  val authnResponse: JsonObject,
  @SerialName("grant_type")
  val grantType: String = "urn:okta:params:oauth:grant-type:webauthn",
  @SerialName("client_id")
  val clientId: String = AUTH0_CLIENT_ID,
  @SerialName("realm")
  val realm: String = AUTH0_REALM,
  @SerialName("audience")
  val audience: String = AUTH0_AUDIENCE,
  @SerialName("scope")
  val scope: String = AUTH0_SCOPE,
)
