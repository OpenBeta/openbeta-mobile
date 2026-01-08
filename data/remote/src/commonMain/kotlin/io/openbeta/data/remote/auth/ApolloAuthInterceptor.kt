package io.openbeta.data.remote.auth

import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpInterceptor
import com.apollographql.apollo.network.http.HttpInterceptorChain
import io.ktor.http.HttpStatusCode.Companion.Unauthorized
import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.data.auth.remote.TokenService
import io.openbeta.util.common.result.getOrNull
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class ApolloAuthInterceptor(
  private val tokensDataSource: TokensDataSource,
  private val tokenService: TokenService,
) : HttpInterceptor {

  private val mutex = Mutex()

  override suspend fun intercept(
    request: HttpRequest,
    chain: HttpInterceptorChain,
  ): HttpResponse {
    val token = mutex.withLock { tokensDataSource.getAccessToken() }

    val requestWithAuth = request.newBuilder()
      .apply { token?.let { addHeader("Authorization", "Bearer $it") } }
      .build()
    val response = chain.proceed(requestWithAuth)

    return if (response.statusCode == Unauthorized.value) {
      val token = tokenService.refreshToken().getOrNull() ?: return response
      val requestWithAuth = request.newBuilder()
        .addHeader("Authorization", "Bearer ${token.accessToken}")
        .build()

      chain.proceed(requestWithAuth)
    } else {
      response
    }
  }
}
