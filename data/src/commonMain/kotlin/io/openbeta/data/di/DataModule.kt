package io.openbeta.data.di

import io.openbeta.data.area.AreaDownloadService
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.area.AreaRepository
import io.openbeta.data.area.DefaultAreaDownloadService
import io.openbeta.data.area.DefaultAreaImagePagingSourceFactory
import io.openbeta.data.area.DefaultAreaRepository
import io.openbeta.data.auth.AuthenticationService
import io.openbeta.data.auth.DefaultAuthenticationService
import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.data.auth.remote.TokenService
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.bookmark.DefaultBookmarkRepository
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.data.climb.DefaultClimbImagePagingSourceFactory
import io.openbeta.data.climb.DefaultClimbRepository
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.data.climbfilter.DefaultClimbFilterRepository
import io.openbeta.data.featureflag.DefaultFeatureFlagRepository
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.local.bookmark.AreaBookmarkLocalDataSource
import io.openbeta.data.local.bookmark.ClimbBookmarkLocalDataSource
import io.openbeta.data.local.climbfilter.ClimbFilterLocalDataSource
import io.openbeta.data.local.di.localDataModule
import io.openbeta.data.local.download.DownloadedAreaLocalDataSource
import io.openbeta.data.local.featureflag.FeatureFlagDataSource
import io.openbeta.data.local.map.MapSettingsDataSource
import io.openbeta.data.local.search.SearchHistoryDataSource
import io.openbeta.data.local.settings.SettingsDataSource
import io.openbeta.data.local.user.UserLocalDataSource
import io.openbeta.data.map.CragMapAreaParser
import io.openbeta.data.map.DefaultMapSettingsRepository
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.media.DefaultImageRepository
import io.openbeta.data.media.DefaultImageUploadService
import io.openbeta.data.media.ImageRepository
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.remote.area.AreaImageRemoteDataSource
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.data.remote.climb.ClimbImageRemoteDataSource
import io.openbeta.data.remote.climb.ClimbRemoteDataSource
import io.openbeta.data.remote.di.remoteDataModule
import io.openbeta.data.remote.media.ImageDownloadService
import io.openbeta.data.remote.media.MediaRemoteDataSource
import io.openbeta.data.remote.media.SignedUrlService
import io.openbeta.data.remote.search.SearchDataSource
import io.openbeta.data.remote.tick.TickRemoteDataSource
import io.openbeta.data.remote.user.IdTokenParser
import io.openbeta.data.remote.user.UserRemoteDataSource
import io.openbeta.data.search.DefaultSearchHistoryRepository
import io.openbeta.data.search.DefaultSearchService
import io.openbeta.data.search.SearchHistoryRepository
import io.openbeta.data.search.SearchService
import io.openbeta.data.settings.DefaultSettingsRepository
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.data.tick.DefaultTickRepository
import io.openbeta.data.tick.TickRepository
import io.openbeta.data.user.DefaultUserImagePagingSourceFactory
import io.openbeta.data.user.DefaultUserRepository
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.data.user.UserRepository
import io.openbeta.data.user.UserUpdater
import io.openbeta.network.NetworkMonitor
import io.openbeta.util.common.platform.Platform
import io.openbeta.util.coroutines.di.IoContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext
import kotlin.time.Clock

val dataModule = module {

  includes(
    localDataModule,
    remoteDataModule,
  )

  single {
    DefaultSearchService(
      searchDataSource = get<SearchDataSource>(),
      downloadedAreaLocalDataSource = get<DownloadedAreaLocalDataSource>(),
      networkMonitor = get<NetworkMonitor>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind SearchService::class

  single {
    DefaultSearchHistoryRepository(
      dataSource = get<SearchHistoryDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind SearchHistoryRepository::class

  single {
    DefaultAreaRepository(
      remoteDataSource = get<AreaRemoteDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind AreaRepository::class

  single<AreaDownloadService> {
    DefaultAreaDownloadService(
      areaRemoteDataSource = get<AreaRemoteDataSource>(),
      downloadedAreaLocalDataSource = get<DownloadedAreaLocalDataSource>(),
      imageDownloadService = get<ImageDownloadService>(),
      coroutineContext = get<CoroutineContext>(IoContext),
      clock = Clock.System,
    )
  }

  single {
    DefaultClimbRepository(
      remoteDataSource = get<ClimbRemoteDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind ClimbRepository::class

  single {
    DefaultClimbFilterRepository(
      localDataSource = get<ClimbFilterLocalDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind ClimbFilterRepository::class

  single {
    DefaultSettingsRepository(
      dataSource = get<SettingsDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
      dynamicColorSchemeSupported = Platform.dynamicColorSchemeSupported,
    )
  } bind SettingsRepository::class

  single {
    DefaultUserRepository(
      localDataSource = get<UserLocalDataSource>(),
      remoteDataSource = get<UserRemoteDataSource>(),
      userImagePagingSourceFactory = get<UserImagePagingSourceFactory>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind UserRepository::class

  single {
    DefaultAuthenticationService(
      tokenService = get<TokenService>(),
      idTokenParser = get<IdTokenParser>(),
      tokensDataSource = get<TokensDataSource>(),
      userRepository = get<UserRepository>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind AuthenticationService::class

  single {
    DefaultBookmarkRepository(
      areaBookmarkLocalDataSource = get<AreaBookmarkLocalDataSource>(),
      climbBookmarkLocalDataSource = get<ClimbBookmarkLocalDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind BookmarkRepository::class

  single {
    DefaultTickRepository(
      userRepository = get<UserRepository>(),
      remoteDataSource = get<TickRemoteDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind TickRepository::class

  single<UserUpdater>(
    createdAtStart = true,
  ) {
    UserUpdater(
      userRepository = get<UserRepository>(),
      userLocalDataSource = get<UserLocalDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  }

  single<MapSettingsRepository>(
    createdAtStart = true,
  ) {
    DefaultMapSettingsRepository(
      dataSource = get<MapSettingsDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  }

  single<FeatureFlagRepository>(
    createdAtStart = true,
  ) {
    DefaultFeatureFlagRepository(
      dataSource = get<FeatureFlagDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  }

  single<ImageUploadService> {
    DefaultImageUploadService(
      signedUrlService = get<SignedUrlService>(),
      mediaRemoteDataSource = get<MediaRemoteDataSource>(),
      userRepository = get<UserRepository>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  }

  single<ImageRepository> {
    DefaultImageRepository(
      areaImageRemoteDataSource = get<AreaImageRemoteDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  }

  single<AreaImagePagingSourceFactory> {
    DefaultAreaImagePagingSourceFactory(
      areaImageRemoteDataSource = get<AreaImageRemoteDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  }

  single<ClimbImagePagingSourceFactory> {
    DefaultClimbImagePagingSourceFactory(
      climbImageRemoteDataSource = get<ClimbImageRemoteDataSource>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  }

  singleOf(::DefaultUserImagePagingSourceFactory) bind UserImagePagingSourceFactory::class

  singleOf(::CragMapAreaParser)
}
