package io.openbeta.data.auth.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PasskeyChallengeRequest(
  @SerialName("client_id")
  val clientId: String = AUTH0_CLIENT_ID,
  @SerialName("realm")
  val realm: String = AUTH0_REALM,
)
