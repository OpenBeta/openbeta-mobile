package io.openbeta.data.remote.di

import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.addDefaultResponseValidation
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import io.openbeta.data.remote.BuildKonfig
import io.openbeta.data.remote.auth.TYPE_SENSE_AUTH_HEADER
import io.openbeta.data.remote.auth.TypeSenseAuthProvider
import io.openbeta.data.remote.search.SearchApi
import io.openbeta.data.remote.search.createSearchApi
import io.openbeta.util.network.KermitKtorLogger
import kotlinx.serialization.json.Json
import org.koin.dsl.module

private const val REQUEST_TIMEOUT_MS = 15_000L // 15 seconds
private const val CONNECT_TIMEOUT_MS = 10_000L // 10 seconds
private const val SOCKET_TIMEOUT_MS = 15_000L // 15 seconds

internal val typeSenseModule = module {

  single<String>(TypeSenseApiKey) { BuildKonfig.TYPE_SENSE_API_KEY }

  single<String>(TypeSenseHost) { "https://typesense-01.openbeta.io/" }

  single<TypeSenseAuthProvider> {
    TypeSenseAuthProvider(get<String>(TypeSenseApiKey))
  }

  @Suppress("detekt:MissingUseCall")
  single<HttpClient>(TypeSense) {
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
        sanitizeHeader { it == TYPE_SENSE_AUTH_HEADER }
      }
      install(ContentNegotiation) {
        json(get<Json>())
      }
      install(Auth) {
        providers.add(get<TypeSenseAuthProvider>())
      }
      expectSuccess = true
    }
  }

  single<Ktorfit>(TypeSense) {
    Ktorfit.Builder()
      .httpClient(get<HttpClient>(TypeSense))
      .baseUrl(
        url = get<String>(TypeSenseHost),
        checkUrl = false,
      )
      .build()
  }

  single<SearchApi> {
    get<Ktorfit>(TypeSense).createSearchApi()
  }
}
