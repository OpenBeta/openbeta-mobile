package io.openbeta.data.remote.di

import com.apollographql.apollo.ApolloClient
import com.apollographql.cache.normalized.ApolloStore
import com.apollographql.cache.normalized.FetchPolicy.NetworkFirst
import com.apollographql.cache.normalized.api.CacheResolver
import com.apollographql.cache.normalized.api.NormalizedCacheFactory
import com.apollographql.cache.normalized.api.TypePolicyCacheKeyGenerator
import com.apollographql.cache.normalized.apolloStore
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.memory.MemoryCacheFactory
import com.apollographql.cache.normalized.normalizedCache
import com.apollographql.cache.normalized.sql.SqlNormalizedCacheFactory
import com.apollographql.ktor.ktorClient
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.openbeta.data.auth.authModule
import io.openbeta.data.remote.area.AreaApolloDataSource
import io.openbeta.data.remote.area.AreaImageApolloDataSource
import io.openbeta.data.remote.area.AreaImageRemoteDataSource
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.data.remote.cache.Cache
import io.openbeta.data.remote.cache.EntityRootCacheResolver
import io.openbeta.data.remote.cache.ManagedSqlNormalizedCacheFactory
import io.openbeta.data.remote.climb.ClimbApolloDataSource
import io.openbeta.data.remote.climb.ClimbImageApolloDataSource
import io.openbeta.data.remote.climb.ClimbImageRemoteDataSource
import io.openbeta.data.remote.climb.ClimbRemoteDataSource
import io.openbeta.data.remote.map.UserAgentMapResourceProvider
import io.openbeta.data.remote.media.CoilImageDownloadService
import io.openbeta.data.remote.media.DefaultSignedUrlService
import io.openbeta.data.remote.media.ImageDownloadService
import io.openbeta.data.remote.media.MediaApolloDataSource
import io.openbeta.data.remote.media.MediaRemoteDataSource
import io.openbeta.data.remote.media.SignedUrlApi
import io.openbeta.data.remote.media.SignedUrlService
import io.openbeta.data.remote.media.createSignedUrlApi
import io.openbeta.data.remote.search.DefaultSearchDataSource
import io.openbeta.data.remote.search.SearchDataSource
import io.openbeta.data.remote.tick.TickApolloDataSource
import io.openbeta.data.remote.tick.TickRemoteDataSource
import io.openbeta.data.remote.user.IdTokenParser
import io.openbeta.data.remote.user.UserApolloDataSource
import io.openbeta.data.remote.user.UserImageApolloDataSource
import io.openbeta.data.remote.user.UserImageRemoteDataSource
import io.openbeta.data.remote.user.UserRemoteDataSource
import io.openbeta.util.coroutines.di.IoContext
import io.openbeta.util.network.di.networkUtilModule
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.maplibre.compose.network.MapResourceProvider
import kotlin.coroutines.CoroutineContext

private const val MEMORY_CACHE_SIZE_BYTES = 30 * 1024 * 1024 // 30MB
private const val MAP_TILER_TIMEOUT_MS = 15_000L // 15 seconds

val remoteDataModule = module {

  includes(
    networkUtilModule,
    typeSenseModule,
    authModule,
    networkMonitorModule,
    platformContextModule,
    imageDiskCacheDirectoryModule,
    browsedImagesDirectoryModule,
    imageLoaderModule,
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

  single {
    ManagedSqlNormalizedCacheFactory(
      delegate = SqlNormalizedCacheFactory(name = apiCacheName),
    )
  }

  single<NormalizedCacheFactory> {
    get<MemoryCacheFactory>()
      .chain(get<ManagedSqlNormalizedCacheFactory>())
  }

  singleOf(::EntityRootCacheResolver) bind CacheResolver::class

  single<ApolloClient> {
    ApolloClient.Builder()
      .serverUrl(apiServerUrl)
      .ktorClient(get<HttpClient>())
      .normalizedCache(
        normalizedCacheFactory = get<NormalizedCacheFactory>(),
        cacheKeyGenerator = TypePolicyCacheKeyGenerator(
          typePolicies = Cache.typePolicies,
        ),
        cacheResolver = get<CacheResolver>(),
      )
      .fetchPolicy(NetworkFirst)
      .build()
  }

  single<ApolloStore> {
    get<ApolloClient>().apolloStore
  }

  single<SignedUrlApi> {
    get<Ktorfit>().createSignedUrlApi()
  }

  singleOf(::DefaultSearchDataSource) bind SearchDataSource::class

  singleOf(::AreaApolloDataSource) bind AreaRemoteDataSource::class

  singleOf(::ClimbApolloDataSource) bind ClimbRemoteDataSource::class

  singleOf(::UserApolloDataSource) bind UserRemoteDataSource::class

  singleOf(::UserImageApolloDataSource) bind UserImageRemoteDataSource::class

  singleOf(::TickApolloDataSource) bind TickRemoteDataSource::class

  singleOf(::AreaImageApolloDataSource) bind AreaImageRemoteDataSource::class

  singleOf(::ClimbImageApolloDataSource) bind ClimbImageRemoteDataSource::class

  singleOf(::MediaApolloDataSource) bind MediaRemoteDataSource::class

  singleOf(::IdTokenParser)

  singleOf(::DefaultSignedUrlService) bind SignedUrlService::class

  single<ImageDownloadService> {
    CoilImageDownloadService(
      imageLoader = get(qualifier = imageDownloader),
      platformContext = get(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  }

  @Suppress("detekt:MissingUseCall")
  single<HttpClient>(MapTiler) {
    HttpClient {
      install(HttpTimeout) {
        requestTimeoutMillis = MAP_TILER_TIMEOUT_MS
        connectTimeoutMillis = MAP_TILER_TIMEOUT_MS
        socketTimeoutMillis = MAP_TILER_TIMEOUT_MS
      }
    }
  }

  single<UserAgentMapResourceProvider> {
    UserAgentMapResourceProvider(get<HttpClient>(MapTiler))
  } bind MapResourceProvider::class
}
