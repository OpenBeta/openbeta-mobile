package io.openbeta.data.auth

/**
 * Challenge that a passkey has to sign to sign the user in.
 *
 * @property session Identifies the challenge when signing in with the signed response.
 * @property requestJson WebAuthn request options as JSON.
 */
data class PasskeyChallenge(
  val session: String,
  val requestJson: String,
)
