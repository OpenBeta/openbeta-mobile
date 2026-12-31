package io.openbeta.data.auth.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
internal data class PasskeyChallengeResponse(
  @SerialName("auth_session")
  val authSession: String,
  @SerialName("authn_params_public_key")
  val publicKeyParams: JsonObject,
)
