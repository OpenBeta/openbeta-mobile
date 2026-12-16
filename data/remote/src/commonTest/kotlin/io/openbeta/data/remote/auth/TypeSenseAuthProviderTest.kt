package io.openbeta.data.remote.auth

import io.ktor.client.request.HttpRequestBuilder
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class TypeSenseAuthProviderTest {

  @Test
  fun addsApiKeyHeader() = runTest {
    val request = HttpRequestBuilder()

    TypeSenseAuthProvider(apiKey = "key").addRequestHeaders(request, authHeader = null)

    assertEquals("key", request.headers[TYPE_SENSE_AUTH_HEADER])
  }
}
