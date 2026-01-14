package io.openbeta.data.auth.remote

/**
 * OAuth configuration for Auth0 PKCE flow.
 */
object OAuthConfig {
  const val AUTH0_DOMAIN = "openbeta.us.auth0.com"
  const val CLIENT_ID = "tMn2tDz0YomyMbeip51UGiNLa9NR3Hcc"
  const val REDIRECT_URI = "io.openbeta.app://callback"
  const val SCOPE = "openid profile email offline_access"

  /**
   * Builds the authorization URL for initiating the PKCE flow.
   */
  fun buildAuthorizationUrl(codeChallenge: String): String = "https://$AUTH0_DOMAIN/authorize?" +
    "response_type=code&" +
    "client_id=$CLIENT_ID&" +
    "redirect_uri=${encodeUri(REDIRECT_URI)}&" +
    "scope=${encodeUri(SCOPE)}&" +
    "code_challenge=$codeChallenge&" +
    "code_challenge_method=S256"

  private fun encodeUri(value: String): String = value
    .replace(":", "%3A")
    .replace("/", "%2F")
    .replace(" ", "%20")
}
