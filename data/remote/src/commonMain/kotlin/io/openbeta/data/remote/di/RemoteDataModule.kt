package io.openbeta.data.remote.di

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.keyFields
import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.api.CacheKey
import com.apollographql.apollo.cache.normalized.api.CacheKeyGenerator
import com.apollographql.apollo.cache.normalized.api.CacheKeyGeneratorContext
import com.apollographql.apollo.cache.normalized.api.MemoryCacheFactory
import com.apollographql.apollo.cache.normalized.api.NormalizedCacheFactory
import com.apollographql.apollo.cache.normalized.api.TypePolicyCacheKeyGenerator
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.apollographql.apollo.cache.normalized.normalizedCache
import com.apollographql.apollo.cache.normalized.sql.SqlNormalizedCacheFactory
import com.apollographql.apollo.cache.normalized.writeToCacheAsynchronously
import io.openbeta.data.auth.authModule
import io.openbeta.data.remote.BuildKonfig
import io.openbeta.data.remote.area.AreaApolloDataSource
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.data.remote.climb.ClimbApolloDataSource
import io.openbeta.data.remote.climb.ClimbRemoteDataSource
import io.openbeta.data.remote.search.DefaultSearchDataSource
import io.openbeta.data.remote.search.SearchDataSource
import io.openbeta.data.remote.tick.TickApolloDataSource
import io.openbeta.data.remote.tick.TickRemoteDataSource
import io.openbeta.data.remote.user.IdTokenParser
import io.openbeta.data.remote.user.UserApolloDataSource
import io.openbeta.data.remote.user.UserRemoteDataSource
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

private const val MEMORY_CACHE_SIZE_BYTES = 10 * 1024 * 1024 // 10MB

val remoteDataModule = module {

  includes(
    typeSenseModule,
    authModule,
    networkMonitorModule,
  )

  single<Json> {
    Json {
      isLenient = true
      ignoreUnknownKeys = true
      encodeDefaults = true
    }
  }

  single<MemoryCacheFactory> {
    MemoryCacheFactory(MEMORY_CACHE_SIZE_BYTES)
  }

  single<SqlNormalizedCacheFactory> {
    SqlNormalizedCacheFactory()
  }

  single<NormalizedCacheFactory> {
    get<MemoryCacheFactory>()
      .chain(get<SqlNormalizedCacheFactory>())
  }

  single<ApolloClient> {
//    val cacheKeyGenerator = object : CacheKeyGenerator {
//      override fun cacheKeyForObject(
//        obj: Map<String, Any?>,
//        context: CacheKeyGeneratorContext,
//      ): CacheKey? {
//        val keyFields = context.field.type.rawType().keyFields()
//        val typeName = obj["__typename"].toString()
//        return if (context.field.name == "children" && typeName == "Area") {
//          CacheKey("AreaChild", keyFields.map { obj[it].toString() })
//        } else {
//          TypePolicyCacheKeyGenerator.cacheKeyForObject(
//            obj = obj,
//            context = context,
//          )
//        }
//      }
//    }
    ApolloClient.Builder()
      .normalizedCache(
        normalizedCacheFactory = get<NormalizedCacheFactory>(),
        //cacheKeyGenerator = cacheKeyGenerator,
      )
      .fetchPolicy(FetchPolicy.NetworkFirst)
      .writeToCacheAsynchronously(true)
      .serverUrl(BuildKonfig.API_HOST)
      .build()
  }

  singleOf(::DefaultSearchDataSource) bind SearchDataSource::class

  singleOf(::AreaApolloDataSource) bind AreaRemoteDataSource::class

  singleOf(::ClimbApolloDataSource) bind ClimbRemoteDataSource::class

  singleOf(::UserApolloDataSource) bind UserRemoteDataSource::class

  singleOf(::TickApolloDataSource) bind TickRemoteDataSource::class

  singleOf(::IdTokenParser)
}
