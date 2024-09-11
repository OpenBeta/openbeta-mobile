package io.openbeta.data.remote.auth

import io.ktor.client.plugins.auth.AuthProvider
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.http.auth.HttpAuthHeader

private const val TypeSenseAuthHeader = "x-typesense-api-key"

internal class TypeSenseAuthProvider(
  private val apiKey: String,
) : AuthProvider {

  @Deprecated("Please use sendWithoutRequest function instead")
  override val sendWithoutRequest = true

  override suspend fun addRequestHeaders(
    request: HttpRequestBuilder,
    authHeader: HttpAuthHeader?,
  ) {
    request.headers.append(TypeSenseAuthHeader, apiKey)
  }

  override fun isApplicable(auth: HttpAuthHeader) = true
}
