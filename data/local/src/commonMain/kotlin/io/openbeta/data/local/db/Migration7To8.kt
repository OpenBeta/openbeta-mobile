package io.openbeta.data.local.db

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import kotlin.time.Clock

/**
 * Adds the last updated time to downloaded areas. Existing downloads are set to the time of the migration.
 */
@Suppress("detekt:MagicNumber")
internal object Migration7To8 : Migration(
  startVersion = 7,
  endVersion = 8,
) {

  override fun migrate(connection: SQLiteConnection) {
    val now = Clock.System.now().toEpochMilliseconds()
    connection.execSQL("ALTER TABLE downloaded_areas ADD COLUMN lastUpdated INTEGER NOT NULL DEFAULT $now")
  }
}
