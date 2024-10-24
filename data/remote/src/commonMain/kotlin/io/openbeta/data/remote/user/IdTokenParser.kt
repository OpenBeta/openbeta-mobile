package io.openbeta.data.remote.user

import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * Parses user information from a jwt id token received from authentication.
 */
class IdTokenParser(
  private val json: Json,
) {

  /**
   * Decides and parses jwt [idToken] into a [User] object
   */
  @OptIn(ExperimentalEncodingApi::class)
  fun parseIdToken(idToken: String): User {
    val base64 = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)
    // We only care about the jwt body.
    val body = idToken.split(".")[1]
    val decodedBody = base64.decode(body).decodeToString()

    return json.decodeFromString<User>(decodedBody)
  }
}
