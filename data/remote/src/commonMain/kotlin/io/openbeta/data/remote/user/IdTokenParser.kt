package io.openbeta.data.remote.user

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * Parses user information from a jwt id token received from authentication.
 */
class IdTokenParser(
  private val json: Json,
) {

  /**
   * Decodes and parses the user id from the jwt [idToken].
   */
  @OptIn(ExperimentalEncodingApi::class)
  fun parseUserIdFromIdToken(idToken: String): String {
    val base64 = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)
    // We only care about the jwt body.
    val body = idToken.split(".")[1]
    val decodedBody = base64.decode(body).decodeToString()

    // Grab the user id from the json representation of the jwt body
    val user = checkNotNull(json.parseToJsonElement(decodedBody)).jsonObject
    val metadata = checkNotNull(user["https://tacos.openbeta.io/user_metadata"]).jsonObject
    return checkNotNull(metadata["uuid"]).jsonPrimitive.content
  }
}
