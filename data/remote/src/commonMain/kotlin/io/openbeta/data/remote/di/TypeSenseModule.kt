package io.openbeta.data.remote.di

import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.addDefaultResponseValidation
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import io.openbeta.data.remote.BuildKonfig
import io.openbeta.data.remote.auth.TYPE_SENSE_AUTH_HEADER
import io.openbeta.data.remote.auth.TypeSenseAuthProvider
import io.openbeta.data.remote.search.SearchApi
import io.openbeta.data.remote.search.createSearchApi
import kotlinx.serialization.json.Json
import org.koin.dsl.module

internal val typeSenseModule = module {

  single<String>(TypeSenseApiKey) { BuildKonfig.TYPE_SENSE_API_KEY }

  single<String>(TypeSenseHost) { BuildKonfig.TYPE_SENSE_HOST }

  single<TypeSenseAuthProvider> {
    TypeSenseAuthProvider(get<String>(TypeSenseApiKey))
  }

  single<HttpClient>(TypeSense) {
    HttpClient {
      addDefaultResponseValidation()
      install(Logging) {
        logger = Logger.SIMPLE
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
      .baseUrl(get<String>(TypeSenseHost))
      .build()
  }

  single<SearchApi> {
    get<Ktorfit>(TypeSense).createSearchApi()
  }
}
