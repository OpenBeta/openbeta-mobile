package io.openbeta.data.local.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room.RoomDatabase
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import io.openbeta.data.local.bookmark.AreaBookmarkDao
import io.openbeta.data.local.bookmark.AreaBookmarkLocalDataSource
import io.openbeta.data.local.bookmark.AreaBookmarkRoomDataSource
import io.openbeta.data.local.bookmark.ClimbBookmarkDao
import io.openbeta.data.local.bookmark.ClimbBookmarkLocalDataSource
import io.openbeta.data.local.bookmark.ClimbBookmarkRoomDataSource
import io.openbeta.data.local.climbfilter.ClimbFilterDao
import io.openbeta.data.local.climbfilter.ClimbFilterLocalDataSource
import io.openbeta.data.local.climbfilter.ClimbFilterRoomDataSource
import io.openbeta.data.local.db.Migration7To8
import io.openbeta.data.local.db.OpenBetaDataBase
import io.openbeta.data.local.download.DownloadSearchDao
import io.openbeta.data.local.download.DownloadedAreaDao
import io.openbeta.data.local.download.DownloadedAreaLocalDataSource
import io.openbeta.data.local.download.DownloadedAreaRoomDataSource
import io.openbeta.data.local.featureflag.FeatureFlagDataSource
import io.openbeta.data.local.featureflag.FeatureFlagDataStore
import io.openbeta.data.local.map.MapSettingsDataSource
import io.openbeta.data.local.map.MapSettingsDataStore
import io.openbeta.data.local.search.SearchHistoryDataSource
import io.openbeta.data.local.search.SearchHistoryDataStore
import io.openbeta.data.local.settings.SettingsDataSource
import io.openbeta.data.local.settings.SettingsDataStore
import io.openbeta.data.local.user.UserDao
import io.openbeta.data.local.user.UserLocalDataSource
import io.openbeta.data.local.user.UserRoomDataSource
import io.openbeta.util.coroutines.di.IoContext
import okio.Path
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

val localDataModule = module {

  includes(
    dataDirectoryModule,
    roomDatabaseBuilderModule,
  )

  single<String>(PreferencesFileName) { "preferences.preferences_pb" }

  single<String>(DatabaseFileName) { "openbeta_database" }

  single<DataStore<Preferences>> {
    PreferenceDataStoreFactory.createWithPath {
      get<Path>(PreferencesPath)
    }
  }

  single<DataStore<Preferences>>(FeatureFlagPreferences) {
    PreferenceDataStoreFactory.createWithPath {
      checkNotNull(get<Path>(PreferencesPath).parent) / "feature_flags.preferences_pb"
    }
  }

  singleOf(::SearchHistoryDataStore) bind SearchHistoryDataSource::class

  singleOf(::BundledSQLiteDriver) bind SQLiteDriver::class

  singleOf(::DatabaseLogger)

  single<OpenBetaDataBase> {
    get<RoomDatabase.Builder<OpenBetaDataBase>>()
      .addCallback(get<DatabaseLogger>())
      .addMigrations(Migration7To8)
      .fallbackToDestructiveMigration(true)
      .setDriver(get<SQLiteDriver>())
      .setQueryCoroutineContext(get<CoroutineContext>(IoContext))
      .build()
  }

  single<AreaBookmarkDao> { get<OpenBetaDataBase>().areaBookmarkDao }

  single<ClimbBookmarkDao> { get<OpenBetaDataBase>().climbBookmarkDao }

  single<ClimbFilterDao> { get<OpenBetaDataBase>().climbFilterDao }

  single<DownloadedAreaDao> { get<OpenBetaDataBase>().downloadedAreaDao }

  single<DownloadSearchDao> { get<OpenBetaDataBase>().downloadSearchDao }

  single<UserDao> { get<OpenBetaDataBase>().userDao }

  singleOf(::AreaBookmarkRoomDataSource) bind AreaBookmarkLocalDataSource::class

  singleOf(::ClimbBookmarkRoomDataSource) bind ClimbBookmarkLocalDataSource::class

  singleOf(::ClimbFilterRoomDataSource) bind ClimbFilterLocalDataSource::class

  singleOf(::DownloadedAreaRoomDataSource) bind DownloadedAreaLocalDataSource::class

  singleOf(::UserRoomDataSource) bind UserLocalDataSource::class

  singleOf(::SettingsDataStore) bind SettingsDataSource::class

  singleOf(::MapSettingsDataStore) bind MapSettingsDataSource::class

  single<FeatureFlagDataSource> {
    FeatureFlagDataStore(
      dataStore = get<DataStore<Preferences>>(FeatureFlagPreferences),
    )
  }
}
