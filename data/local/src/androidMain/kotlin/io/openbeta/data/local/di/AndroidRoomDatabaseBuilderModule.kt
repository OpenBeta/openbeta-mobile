package io.openbeta.data.local.di

import androidx.room.Room
import androidx.room.RoomDatabase
import io.openbeta.data.local.db.OpenBetaDataBase
import okio.Path
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

internal actual val roomDatabaseBuilderModule = module {

  single<RoomDatabase.Builder<OpenBetaDataBase>> {
    Room.databaseBuilder<OpenBetaDataBase>(
      context = androidContext(),
      name = get<Path>(DatabasePath).toString(),
    )
  }
}
