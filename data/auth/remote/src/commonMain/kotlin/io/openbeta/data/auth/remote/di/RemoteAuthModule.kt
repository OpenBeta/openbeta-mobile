package io.openbeta.data.auth.remote.di

import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.addDefaultResponseValidation
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.data.auth.remote.BuildKonfig
import io.openbeta.data.auth.remote.DefaultTokenService
import io.openbeta.data.auth.remote.TokenApi
import io.openbeta.data.auth.remote.TokenService
import io.openbeta.data.auth.remote.createTokenApi
import io.openbeta.data.auth.remote.toBearerTokens
import io.openbeta.util.common.result.getOrNull
import io.openbeta.util.coroutines.di.IoContext
import kotlinx.serialization.json.Json
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

val remoteAuthModule = module {

  single<String>(Auth0Host) { BuildKonfig.AUTH_HOST }

  single<HttpClient> {
    HttpClient {
      addDefaultResponseValidation()
      install(Logging) {
        logger = Logger.SIMPLE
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

  single<HttpClient>(Unauthenticated) {
    HttpClient {
      addDefaultResponseValidation()
      install(Logging) {
        logger = Logger.SIMPLE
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
      .baseUrl(get<String>(Auth0Host))
      .build()
  }

  single<Ktorfit> {
    Ktorfit.Builder()
      .httpClient(get<HttpClient>())
      .baseUrl(get<String>(Auth0Host))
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
