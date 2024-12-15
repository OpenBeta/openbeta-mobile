package io.openbeta.data.local.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room.RoomDatabase
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import io.openbeta.data.local.area.AreaDao
import io.openbeta.data.local.area.AreaLocalDataSource
import io.openbeta.data.local.area.AreaRoomDataSource
import io.openbeta.data.local.bookmark.AreaBookmarkDao
import io.openbeta.data.local.bookmark.AreaBookmarkLocalDataSource
import io.openbeta.data.local.bookmark.AreaBookmarkRoomDataSource
import io.openbeta.data.local.bookmark.ClimbBookmarkDao
import io.openbeta.data.local.bookmark.ClimbBookmarkLocalDataSource
import io.openbeta.data.local.bookmark.ClimbBookmarkRoomDataSource
import io.openbeta.data.local.climb.ClimbDao
import io.openbeta.data.local.climb.ClimbLocalDataSource
import io.openbeta.data.local.climb.ClimbRoomDataSource
import io.openbeta.data.local.climbfilter.ClimbFilterDao
import io.openbeta.data.local.climbfilter.ClimbFilterLocalDataSource
import io.openbeta.data.local.climbfilter.ClimbFilterRoomDataSource
import io.openbeta.data.local.db.OpenBetaDataBase
import io.openbeta.data.local.map.MapSettingsDataSource
import io.openbeta.data.local.map.MapSettingsDataStore
import io.openbeta.data.local.media.ImageDao
import io.openbeta.data.local.media.ImageLocalDataSource
import io.openbeta.data.local.media.ImageRoomDataSource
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

  singleOf(::SearchHistoryDataStore) bind SearchHistoryDataSource::class

  singleOf(::BundledSQLiteDriver) bind SQLiteDriver::class

  singleOf(::DatabaseLogger)

  single<OpenBetaDataBase> {
    get<RoomDatabase.Builder<OpenBetaDataBase>>()
      .addCallback(get<DatabaseLogger>())
      .fallbackToDestructiveMigration(true)
      .setDriver(get<SQLiteDriver>())
      .setQueryCoroutineContext(get<CoroutineContext>(IoContext))
      .build()
  }

  single<AreaDao> { get<OpenBetaDataBase>().areaDao }

  single<AreaBookmarkDao> { get<OpenBetaDataBase>().areaBookmarkDao }

  single<ClimbDao> { get<OpenBetaDataBase>().climbDao }

  single<ClimbBookmarkDao> { get<OpenBetaDataBase>().climbBookmarkDao }

  single<ClimbFilterDao> { get<OpenBetaDataBase>().climbFilterDao }

  single<ImageDao> { get<OpenBetaDataBase>().imageDao }

  single<UserDao> { get<OpenBetaDataBase>().userDao }

  singleOf(::AreaRoomDataSource) bind AreaLocalDataSource::class

  singleOf(::AreaBookmarkRoomDataSource) bind AreaBookmarkLocalDataSource::class

  singleOf(::ClimbRoomDataSource) bind ClimbLocalDataSource::class

  singleOf(::ClimbBookmarkRoomDataSource) bind ClimbBookmarkLocalDataSource::class

  singleOf(::ClimbFilterRoomDataSource) bind ClimbFilterLocalDataSource::class

  singleOf(::UserRoomDataSource) bind UserLocalDataSource::class

  singleOf(::ImageRoomDataSource) bind ImageLocalDataSource::class

  singleOf(::SettingsDataStore) bind SettingsDataSource::class

  singleOf(::MapSettingsDataStore) bind MapSettingsDataSource::class
}
