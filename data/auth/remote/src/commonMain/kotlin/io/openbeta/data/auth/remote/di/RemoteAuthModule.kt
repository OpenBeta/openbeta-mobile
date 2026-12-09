package io.openbeta.data.auth.remote.di

import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.addDefaultResponseValidation
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.data.auth.remote.DefaultTokenService
import io.openbeta.data.auth.remote.TokenApi
import io.openbeta.data.auth.remote.TokenService
import io.openbeta.data.auth.remote.createTokenApi
import io.openbeta.data.auth.remote.toBearerTokens
import io.openbeta.util.common.result.getOrNull
import io.openbeta.util.coroutines.di.IoContext
import io.openbeta.util.network.KermitKtorLogger
import kotlinx.serialization.json.Json
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

private const val REQUEST_TIMEOUT_MS = 30_000L // 30 seconds
private const val CONNECT_TIMEOUT_MS = 10_000L // 10 seconds
private const val SOCKET_TIMEOUT_MS = 30_000L // 30 seconds

val remoteAuthModule = module {

  single<String>(Auth0Host) { "https://openbeta.io/" }

  @Suppress("detekt:MissingUseCall")
  single<HttpClient> {
    HttpClient {
      addDefaultResponseValidation()
      install(HttpTimeout) {
        requestTimeoutMillis = REQUEST_TIMEOUT_MS
        connectTimeoutMillis = CONNECT_TIMEOUT_MS
        socketTimeoutMillis = SOCKET_TIMEOUT_MS
      }
      install(Logging) {
        logger = get<KermitKtorLogger>()
        level = LogLevel.INFO
        sanitizeHeader { it == HttpHeaders.Authorization }
      }
      install(ContentNegotiation) {
        json(get<Json>())
      }
      install(Auth) {
        bearer {
          loadTokens {
            val tokensDataSource = get<TokensDataSource>()
            val accessToken = tokensDataSource.getAccessToken()
            val refreshToken = tokensDataSource.getRefreshToken()

            if (accessToken.isNullOrEmpty() || refreshToken.isNullOrEmpty()) return@loadTokens null

            BearerTokens(
              accessToken = accessToken,
              refreshToken = refreshToken,
            )
          }
          refreshTokens {
            val bearerTokens = get<TokenService>().refreshToken()
              .getOrNull()
              ?.toBearerTokens()

            return@refreshTokens bearerTokens
          }
        }
      }
      expectSuccess = true
    }
  }

  @Suppress("detekt:MissingUseCall")
  single<HttpClient>(Unauthenticated) {
    HttpClient {
      addDefaultResponseValidation()
      install(HttpTimeout) {
        requestTimeoutMillis = REQUEST_TIMEOUT_MS
        connectTimeoutMillis = CONNECT_TIMEOUT_MS
        socketTimeoutMillis = SOCKET_TIMEOUT_MS
      }
      install(Logging) {
        logger = get<KermitKtorLogger>()
        level = LogLevel.INFO
        sanitizeHeader { it == "Secret" }
      }
      install(ContentNegotiation) {
        json(get<Json>())
      }
      expectSuccess = true
    }
  }

  single<Ktorfit>(Unauthenticated) {
    Ktorfit.Builder()
      .httpClient(get<HttpClient>(Unauthenticated))
      .baseUrl(
        url = get<String>(Auth0Host),
        checkUrl = false,
      )
      .build()
  }

  single<Ktorfit> {
    Ktorfit.Builder()
      .httpClient(get<HttpClient>())
      .baseUrl(
        url = get<String>(Auth0Host),
        checkUrl = false,
      )
      .build()
  }

  single<TokenApi> {
    get<Ktorfit>(Unauthenticated).createTokenApi()
  }

  single<DefaultTokenService> {
    DefaultTokenService(
      tokenApi = get<TokenApi>(),
      tokensDataSource = get<TokensDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind TokenService::class
}
