package io.openbeta.data.remote.user

import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val USER_METADATA_CLAIM = "https://tacos.openbeta.io/user_metadata"

class IdTokenParserTest {

  private val parser = IdTokenParser(Json)

  @Test
  fun parsesUserIdFromBody() {
    val idToken = idToken("""{"sub":"auth0|1","$USER_METADATA_CLAIM":{"uuid":"user-id"}}""")

    assertEquals("user-id", parser.parseUserIdFromIdToken(idToken))
  }

  @Test
  fun parsesBodyWithoutPadding() {
    val idToken = idToken("""{"$USER_METADATA_CLAIM":{"uuid":"a"}}""")

    assertEquals("a", parser.parseUserIdFromIdToken(idToken))
  }

  @Test
  fun missingUserMetadataThrows() {
    assertFailsWith<IllegalStateException> { parser.parseUserIdFromIdToken(idToken("""{"sub":"auth0|1"}""")) }
  }

  private fun idToken(body: String): String {
    val base64 = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)
    return listOf("""{"alg":"RS256"}""", body, "signature")
      .joinToString(".") { base64.encode(it.encodeToByteArray()) }
  }
}
