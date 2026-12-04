package io.openbeta.data.remote.auth

import io.ktor.client.plugins.auth.AuthProvider
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.http.auth.HttpAuthHeader

internal const val TYPE_SENSE_AUTH_HEADER = "x-typesense-api-key"

internal class TypeSenseAuthProvider(
  private val apiKey: String,
) : AuthProvider {

  @Deprecated("Please use sendWithoutRequest function instead")
  override val sendWithoutRequest = true

  override suspend fun addRequestHeaders(
    request: HttpRequestBuilder,
    authHeader: HttpAuthHeader?,
  ) {
    request.headers.append(name = TYPE_SENSE_AUTH_HEADER, value = apiKey)
  }

  override fun isApplicable(auth: HttpAuthHeader) = true
}
