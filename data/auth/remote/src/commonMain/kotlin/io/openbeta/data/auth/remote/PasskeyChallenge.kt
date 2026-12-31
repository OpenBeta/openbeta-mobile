package io.openbeta.data.auth.remote

/**
 * Challenge that a passkey has to sign to get a [Token].
 *
 * @property session Identifies the challenge when sending the signed response.
 * @property requestJson WebAuthn request options as JSON.
 */
data class PasskeyChallenge(
  val session: String,
  val requestJson: String,
)
