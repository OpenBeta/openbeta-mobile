package io.openbeta.data.local.di

import androidx.room.RoomDatabase
import androidx.sqlite.SQLiteConnection
import co.touchlab.kermit.Logger

internal class DatabaseLogger : RoomDatabase.Callback() {

  private val logger = Logger.withTag("OpenBetaDatabase")

  override fun onCreate(connection: SQLiteConnection) {
    logger.i { "Database created" }
  }

  override fun onDestructiveMigration(connection: SQLiteConnection) {
    logger.w { "Falling back to destructive migration" }
  }

  override fun onOpen(connection: SQLiteConnection) {
    logger.d { "Database connection opened" }
  }
}
