package io.openbeta.data.auth.remote

/**
 * Tokens returned by the auth api.
 *
 * @property accessToken Token used to authorize api requests.
 * @property refreshToken Token used to get a new access token when it expires.
 * @property idToken Token that contains information about the signed in user.
 */
data class Token(
  val accessToken: String,
  val refreshToken: String,
  val idToken: String,
)
