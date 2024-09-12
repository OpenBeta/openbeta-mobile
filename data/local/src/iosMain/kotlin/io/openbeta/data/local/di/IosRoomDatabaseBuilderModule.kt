package io.openbeta.data.local.di

import androidx.room.Room
import androidx.room.RoomDatabase
import io.openbeta.data.local.db.OpenBetaDataBase
import okio.Path
import org.koin.dsl.module

internal actual val roomDatabaseBuilderModule = module {

  single<RoomDatabase.Builder<OpenBetaDataBase>> {
    val dbPath = get<Path>(DatabasePath)
    Room.databaseBuilder<OpenBetaDataBase>(dbPath.toString())
  }
}
