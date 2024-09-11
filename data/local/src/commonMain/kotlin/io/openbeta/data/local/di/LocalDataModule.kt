package io.openbeta.data.local.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import io.openbeta.data.local.search.SearchHistoryDataSource
import io.openbeta.data.local.search.SearchHistoryDataStore
import okio.Path
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val localDataModule = module {

  includes(dataDirectoryModule)

  singleOf(::SearchHistoryDataStore) bind SearchHistoryDataSource::class

  single<String>(PreferencesFileName) { "preferences.preferences_pb" }

  single<DataStore<Preferences>> {
    PreferenceDataStoreFactory.createWithPath {
      get<Path>(PreferencesPath)
    }
  }
}
