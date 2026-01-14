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
import io.ktor.serialization.kotlinx.json.json
import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.data.auth.remote.Auth0Api
import io.openbeta.data.auth.remote.DefaultTokenService
import io.openbeta.data.auth.remote.OAuthConfig
import io.openbeta.data.auth.remote.TokenService
import io.openbeta.data.auth.remote.createAuth0Api
import io.openbeta.data.auth.remote.toBearerTokens
import io.openbeta.util.common.result.getOrNull
import io.openbeta.util.coroutines.di.IoContext
import kotlinx.serialization.json.Json
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

val remoteAuthModule = module {

  // HttpClient for Auth0 API (no bearer auth needed for token endpoints)
  single<HttpClient>(Auth0HttpClient) {
    HttpClient {
      addDefaultResponseValidation()
      install(Logging) {
        logger = Logger.SIMPLE
        level = LogLevel.ALL
      }
      install(ContentNegotiation) {
        json(get<Json>())
      }
      expectSuccess = true
    }
  }

  // HttpClient for authenticated API calls (with bearer token)
  single<HttpClient> {
    HttpClient {
      addDefaultResponseValidation()
      install(Logging) {
        logger = Logger.SIMPLE
        level = LogLevel.ALL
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

  // Ktorfit for Auth0 API
  single<Ktorfit>(Auth0Ktorfit) {
    Ktorfit.Builder()
      .httpClient(get<HttpClient>(Auth0HttpClient))
      .baseUrl("https://${OAuthConfig.AUTH0_DOMAIN}/")
      .build()
  }

  single<Auth0Api> {
    get<Ktorfit>(Auth0Ktorfit).createAuth0Api()
  }

  single<DefaultTokenService> {
    DefaultTokenService(
      auth0Api = get<Auth0Api>(),
      tokensDataSource = get<TokensDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind TokenService::class
}
