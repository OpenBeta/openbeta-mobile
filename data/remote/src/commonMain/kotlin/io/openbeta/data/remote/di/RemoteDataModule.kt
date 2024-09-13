package io.openbeta.data.remote.di

import com.apollographql.apollo.ApolloClient
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.addDefaultResponseValidation
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import io.openbeta.data.remote.BuildKonfig
import io.openbeta.data.remote.area.AreaApolloDataSource
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.data.remote.auth.TypeSenseAuthProvider
import io.openbeta.data.remote.climb.ClimbApolloDataSource
import io.openbeta.data.remote.climb.ClimbRemoteDataSource
import io.openbeta.data.remote.search.DefaultSearchDataSource
import io.openbeta.data.remote.search.SearchApi
import io.openbeta.data.remote.search.SearchDataSource
import io.openbeta.data.remote.search.createSearchApi
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val remoteDataModule = module {

  single<String>(TypeSenseApiKey) { BuildKonfig.TYPE_SENSE_API_KEY }

  single<String>(TypeSenseHost) { BuildKonfig.TYPE_SENSE_HOST }

  single<String>(OpenBetaHost) { "https://api.openbeta.io/" }

  single<Json> {
    Json {
      isLenient = true
      ignoreUnknownKeys = true
    }
  }

  single<TypeSenseAuthProvider> {
    TypeSenseAuthProvider(get<String>(TypeSenseApiKey))
  }

  single<HttpClient> {
    HttpClient {
      addDefaultResponseValidation()
      install(ContentNegotiation) {
        json(get<Json>())
      }
      install(Auth) {
        providers.add(get<TypeSenseAuthProvider>())
      }
      expectSuccess = true
    }
  }

  single<Ktorfit> {
    Ktorfit.Builder()
      .httpClient(get<HttpClient>())
      .baseUrl(get<String>(TypeSenseHost))
      .build()
  }

  single<SearchApi> {
    get<Ktorfit>().createSearchApi()
  }

  single<ApolloClient> {
    ApolloClient.Builder()
      .serverUrl(get<String>(OpenBetaHost))
      .build()
  }

  singleOf(::DefaultSearchDataSource) bind SearchDataSource::class

  singleOf(::AreaApolloDataSource) bind AreaRemoteDataSource::class

  singleOf(::ClimbApolloDataSource) bind ClimbRemoteDataSource::class
}
